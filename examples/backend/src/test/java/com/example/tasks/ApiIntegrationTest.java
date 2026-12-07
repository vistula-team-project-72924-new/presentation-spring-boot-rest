package com.example.tasks;

import com.example.tasks.model.Task;
import com.example.tasks.repository.CategoryRepository;
import com.example.tasks.repository.TaskRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.*;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ApiIntegrationTest {
    @Container @ServiceConnection
    static PostgreSQLContainer db = new PostgreSQLContainer("postgres:17");

    @Autowired MockMvc mvc;
    @Autowired TaskRepository tasks;
    @MockitoSpyBean CategoryRepository categories;

    @BeforeEach
    void clean() { tasks.deleteAll(); categories.deleteAll(); }

    long create(String path, String json) throws Exception {
        String body = mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }
    long category(String name) throws Exception { return create("/api/categories", "{\"name\":\"" + name + "\"}"); }
    long task(long cat) throws Exception { return create("/api/tasks", "{\"title\":\"Demo\",\"categoryId\":" + cat + "}"); }

    @Test
    void crudAndFilter() throws Exception {
        long cat = category("School");
        long id = task(cat);
        mvc.perform(put("/api/tasks/" + id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Done demo\",\"done\":true,\"categoryId\":" + cat + "}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/tasks?done=true&q=DEMO&categoryId=" + cat))
                .andExpect(jsonPath("$[0].title").value("Done demo"));
        mvc.perform(get("/api/tasks?done=false")).andExpect(jsonPath("$").isEmpty());
        mvc.perform(delete("/api/tasks/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/tasks/" + id)).andExpect(status().isNotFound());
    }
    @Test
    void validationAndConflicts() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.categoryId").exists());
        long cat = category("Work");
        task(cat);
        mvc.perform(delete("/api/categories/" + cat)).andExpect(status().isConflict());
    }
    @Test
    void failedMergeRollsBack() throws Exception {
        long source = category("A"), target = category("B");
        long id = task(source);
        doThrow(new IllegalStateException("boom")).when(categories).deleteById(anyLong());
        Assertions.assertThrows(Exception.class,
                () -> mvc.perform(post("/api/categories/" + source + "/merge-into/" + target)));
        assertThat(tasks.search(source, null, "")).extracting(Task::getId).containsExactly(id);
    }
    @Test
    void renameAndMerge() throws Exception {
        long source = category("Old"), target = category("New");
        long id = task(source);
        mvc.perform(put("/api/categories/" + target).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Renamed\"}")).andExpect(jsonPath("$.name").value("Renamed"));
        mvc.perform(post("/api/categories/" + source + "/merge-into/" + target)).andExpect(status().isNoContent());
        mvc.perform(get("/api/tasks/" + id)).andExpect(jsonPath("$.categoryName").value("Renamed"));
        mvc.perform(get("/api/categories/" + source)).andExpect(status().isNotFound());
    }
}
