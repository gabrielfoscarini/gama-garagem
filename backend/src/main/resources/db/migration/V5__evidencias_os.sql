create table evidencia_os (
 id integer generated always as identity primary key, os_id integer not null references ordem_servico,
 usuario_id integer not null references usuario, momento text not null check(momento in ('ENTRADA','EXECUCAO','ENTREGA')),
 data timestamptz not null default now(), legenda text not null, tipo text not null, arquivo bytea not null
);
create table checklist_os (
 id integer generated always as identity primary key, os_id integer not null references ordem_servico,
 usuario_id integer not null references usuario, momento text not null check(momento in ('ENTRADA','EXECUCAO','ENTREGA')),
 data timestamptz not null default now(), item text not null, resposta text not null
);
