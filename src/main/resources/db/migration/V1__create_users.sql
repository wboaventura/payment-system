create sequence users_seq start with 1 increment by 50;

create table users (
    id bigint primary key,
    name varchar(255) not null,
    email varchar(255) not null unique,
    password varchar(255) not null,
    verification_code varchar(64),
    enabled boolean not null,
    role varchar(20) not null
);