insert into category (name) values ('School'), ('Home') on conflict (name) do nothing;
insert into task (title, category_id) select 'Prepare presentation', id from category where name = 'School';
