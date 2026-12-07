create table category (
  id bigint generated always as identity primary key,
  name varchar(50) not null unique
);
create table task (
  id bigint generated always as identity primary key,
  title varchar(120) not null,
  done boolean not null default false,
  due_date date,
  category_id bigint not null references category(id)
);
create index idx_task_category on task(category_id);
