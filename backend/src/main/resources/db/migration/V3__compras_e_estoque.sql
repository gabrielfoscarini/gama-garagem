CREATE TABLE compra (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    revisao integer NOT NULL DEFAULT 1,
    oficina_id integer REFERENCES configuracao_oficina,
    fornecedor_id integer NOT NULL REFERENCES fornecedor,
    usuario_id integer NOT NULL REFERENCES usuario,
    data_compra date NOT NULL,
    situacao text NOT NULL CHECK (situacao IN ('ABERTA','RECEBIDA')),
    origem text NOT NULL CHECK (origem IN ('MANUAL','XML')),
    chave_acesso_nfe text UNIQUE,
    numero_nota text,
    serie text,
    CHECK ((origem = 'XML') = (chave_acesso_nfe IS NOT NULL))
);

CREATE TABLE item_compra (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    compra_id integer NOT NULL REFERENCES compra,
    peca_id integer NOT NULL REFERENCES peca,
    descricao_historica text NOT NULL,
    unidade text NOT NULL,
    codigo_xml text,
    descricao_xml text,
    quantidade numeric(10,3) NOT NULL CHECK (quantidade > 0),
    custo_unitario numeric(20,10) NOT NULL CHECK (custo_unitario >= 0)
);
CREATE INDEX item_compra_compra_idx ON item_compra(compra_id);

CREATE TABLE recebimento (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    compra_id integer NOT NULL UNIQUE REFERENCES compra,
    usuario_id integer NOT NULL REFERENCES usuario,
    data_recebimento timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE movimento_estoque (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    peca_id integer NOT NULL REFERENCES peca,
    usuario_id integer NOT NULL REFERENCES usuario,
    confirmador_id integer REFERENCES usuario,
    item_compra_id integer UNIQUE REFERENCES item_compra,
    os_peca_id integer UNIQUE,
    chave_operacao uuid UNIQUE,
    origem text NOT NULL CHECK (origem IN ('COMPRA','OS','AJUSTE','SALDO_INICIAL')),
    direcao text NOT NULL CHECK (direcao IN ('ENTRADA','SAIDA')),
    quantidade numeric(10,3) NOT NULL CHECK (quantidade > 0),
    saldo_anterior numeric NOT NULL,
    saldo_posterior numeric NOT NULL,
    motivo text,
    data timestamptz NOT NULL DEFAULT now(),
    confirmado_negativo_em timestamptz,
    CHECK (saldo_posterior = saldo_anterior + CASE WHEN direcao='ENTRADA' THEN quantidade ELSE -quantidade END),
    CHECK ((origem='COMPRA') = (item_compra_id IS NOT NULL)),
    CHECK ((origem='OS') = (os_peca_id IS NOT NULL)),
    CHECK ((origem IN ('AJUSTE','SALDO_INICIAL')) = (chave_operacao IS NOT NULL)),
    CHECK (origem NOT IN ('AJUSTE','SALDO_INICIAL') OR (motivo IS NOT NULL AND btrim(motivo) <> '')),
    CHECK (origem NOT IN ('COMPRA','SALDO_INICIAL') OR direcao='ENTRADA'),
    CHECK (origem <> 'OS' OR direcao='SAIDA'),
    CHECK ((direcao='SAIDA' AND saldo_posterior<0) = (confirmador_id IS NOT NULL)),
    CHECK ((confirmador_id IS NULL) = (confirmado_negativo_em IS NULL))
);
CREATE INDEX movimento_peca_idx ON movimento_estoque(peca_id, id);
CREATE UNIQUE INDEX movimento_saldo_inicial_unico ON movimento_estoque(peca_id) WHERE origem='SALDO_INICIAL';
