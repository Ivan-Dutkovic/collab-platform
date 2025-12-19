create table if not exists tenants
(
    id         bigserial
    primary key,
    name       varchar(255) not null
    unique,
    created_at timestamp default CURRENT_TIMESTAMP
    );

create table if not exists users
(
    id            bigserial
    primary key,
    email         varchar(255) not null
    unique,
    password_hash varchar(255) not null,
    first_name    varchar(255) not null,
    last_name     varchar(255) not null,
    created_at    timestamp default CURRENT_TIMESTAMP
    );

create table if not exists projects
(
    id          bigserial
    primary key,
    tenant_id   bigint       not null
    constraint fk_projects_tenant
    references tenants
    on delete cascade,
    name        varchar(255) not null,
    description varchar(255),
    created_by  bigint
    constraint fk_projects_user
    references users
    on delete set null,
    created_at  timestamp default CURRENT_TIMESTAMP
    );

create table if not exists user_project
(
    project_id bigint not null
    constraint fk_project_user_project
    references projects
    on delete cascade,
    user_id    bigint not null
    constraint fk_project_user_user
    references users
    on delete cascade,
    constraint project_user_pkey
    primary key (project_id, user_id)
    );

create table if not exists user_tenant
(
    role      varchar(255),
    tenant_id bigint not null
    constraint fk_user_tenant_tenant
    references tenants
    on delete cascade,
    user_id   bigint not null
    constraint fk_user_tenant_user
    references users
    on delete cascade,
    primary key (tenant_id, user_id)
    );

create table if not exists admins
(
    user_id bigint not null
    primary key
    constraint fk_admins_user
    references users
    on delete cascade
);

create table if not exists tenant_invites
(
    id                 bigserial
    primary key,
    tenant_id          bigint                                         not null
    references tenants
    on delete cascade,
    invited_user_id    bigint                                         not null
    references users
    on delete cascade,
    invited_by_user_id bigint                                         not null
    references users
    on delete set null,
    token              varchar(255)                                   not null
    unique,
    expires_at         timestamp default (now() + '7 days'::interval) not null
    );

create table if not exists categories
(
    id         bigserial
    primary key,
    project_id bigint              not null
    references projects
    on delete cascade,
    name       varchar(255)        not null,
    position   integer   default 0 not null,
    created_at timestamp default CURRENT_TIMESTAMP
    );

create table if not exists tasks
(
    id          bigserial
    primary key,
    project_id  bigint                                         not null
    constraint fk_tasks_project
    references projects
    on delete cascade,
    title       varchar(255)                                   not null,
    description varchar(255),
    status      varchar(255) default 'TODO'::character varying not null,
    created_at  timestamp    default CURRENT_TIMESTAMP,
    due_date    timestamp,
    category_id bigint                                         not null
    constraint fk_tasks_category
    references categories
    on delete cascade,
    position    integer      default 1                         not null
    );

create table if not exists user_task
(
    task_id bigint not null
    constraint fk_user_task_task
    references tasks
    on delete cascade,
    user_id bigint not null
    constraint fk_user_task_user
    references users
    on delete cascade,
    primary key (task_id, user_id)
    );

create table if not exists task_items
(
    id           bigserial
    primary key,
    task_id      bigint                  not null
    constraint fk_task_items_task
    references tasks
    on delete cascade,
    description  varchar(255)            not null,
    is_completed boolean   default false not null,
    created_at   timestamp default CURRENT_TIMESTAMP,
    position     integer   default 1     not null
    );

create table if not exists refresh_tokens
(
    id         bigserial
    primary key,
    user_id    bigint       not null
    references users
    on delete cascade,
    token      varchar(255) not null
    unique,
    expires_at timestamp    not null,
    created_at timestamp default CURRENT_TIMESTAMP
    );

