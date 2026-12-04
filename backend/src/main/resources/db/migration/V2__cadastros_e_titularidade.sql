ALTER TABLE usuario DROP CONSTRAINT usuario_perfil_check;
ALTER TABLE usuario ADD CONSTRAINT usuario_perfil_check
    CHECK (perfil IN ('ADMINISTRADOR', 'ATENDENTE', 'MECANICO', 'EXIBICAO'));

CREATE TABLE configuracao_oficina (
    id integer PRIMARY KEY CHECK (id = 1),
    nome text NOT NULL,
    cnpj text UNIQUE
);
INSERT INTO configuracao_oficina (id, nome) VALUES (1, 'GaMa Garagem');

CREATE TABLE fornecedor (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome text NOT NULL,
    documento text UNIQUE,
    telefone text
);
CREATE TABLE peca (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo text NOT NULL UNIQUE,
    descricao text NOT NULL,
    unidade text NOT NULL,
    custo_cadastro numeric(12,2) NOT NULL CHECK (custo_cadastro >= 0),
    preco_venda numeric(12,2) NOT NULL CHECK (preco_venda >= 0)
);
CREATE TABLE servico (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    descricao text NOT NULL,
    valor_padrao numeric(12,2) NOT NULL CHECK (valor_padrao >= 0)
);
CREATE TABLE veiculo (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    placa text NOT NULL UNIQUE,
    tipo text NOT NULL,
    modelo text NOT NULL
);
CREATE TABLE titularidade_veiculo (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    veiculo_id integer NOT NULL REFERENCES veiculo,
    cliente_id integer NOT NULL REFERENCES cliente,
    usuario_id integer NOT NULL REFERENCES usuario,
    inicio timestamptz NOT NULL DEFAULT clock_timestamp(),
    fim timestamptz,
    CHECK (fim IS NULL OR fim > inicio),
    -- Intervalos unitários de IDs permitem usar GiST nativo, inclusive em instalação sem extensões.
    EXCLUDE USING gist (int8range(veiculo_id::bigint, veiculo_id::bigint, '[]') WITH &&,
                        tstzrange(inicio, fim, '[)') WITH &&)
);
CREATE UNIQUE INDEX titularidade_atual ON titularidade_veiculo (veiculo_id) WHERE fim IS NULL;
CREATE INDEX titularidade_por_cliente ON titularidade_veiculo (cliente_id);
