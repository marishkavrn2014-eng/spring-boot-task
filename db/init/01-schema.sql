-- Schema for the spring-boot-task users database (Spring Security JDBC format).
create table users (
    username varchar(255) primary key,   -- user email
    password varchar(255) not null,      -- BCrypt hash (salt is embedded)
    enabled  boolean      not null
);
create table authorities (
    username  varchar(255) not null references users (username),
    authority varchar(50)  not null,
    constraint uq_authorities unique (username, authority)
);
