CREATE TABLE usuario (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email text NOT NULL UNIQUE,
    nome text NOT NULL,
    senha_hash text NOT NULL,
    perfil text NOT NULL CHECK (perfil IN ('ADMINISTRADOR', 'ATENDENTE', 'MECANICO')),
    ativo boolean NOT NULL
);

CREATE TABLE cliente (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome text,
    cpf text,
    telefone text
);
