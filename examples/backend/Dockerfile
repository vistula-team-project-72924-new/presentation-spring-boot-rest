# build context: the examples/ folder
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app/backend
COPY backend/pom.xml .
COPY backend/src src
COPY frontend ../frontend
COPY database ../database
RUN mvn -B -q package -DskipTests
FROM eclipse-temurin:21-jre
COPY --from=build /app/backend/target/task-manager-0.0.1-SNAPSHOT.jar /app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
