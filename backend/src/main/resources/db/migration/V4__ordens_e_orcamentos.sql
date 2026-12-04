CREATE TABLE ordem_servico (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    numero text GENERATED ALWAYS AS (id::text) STORED UNIQUE,
    veiculo_id integer NOT NULL REFERENCES veiculo,
    cliente_atendimento_id integer NOT NULL REFERENCES cliente,
    situacao text NOT NULL CHECK (situacao IN ('ABERTA','AGUARDANDO_APROVACAO','APROVADA','RECUSADA','EM_EXECUCAO','CONCLUIDA','ENTREGUE')),
    quilometragem integer NOT NULL CHECK (quilometragem >= 0),
    queixa text NOT NULL CHECK (btrim(queixa) <> ''),
    diagnostico text,
    abertura timestamptz NOT NULL DEFAULT now(),
    conclusao timestamptz,
    entrega timestamptz
);
CREATE INDEX ordem_por_veiculo ON ordem_servico(veiculo_id, abertura);
CREATE INDEX ordem_por_conclusao ON ordem_servico(conclusao);

CREATE TABLE versao_orcamento (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    os_id integer NOT NULL REFERENCES ordem_servico,
    usuario_id integer NOT NULL REFERENCES usuario,
    numero integer NOT NULL CHECK (numero > 0),
    tipo text NOT NULL CHECK (tipo IN ('INICIAL','REVISAO')),
    situacao text NOT NULL CHECK (situacao IN ('RASCUNHO','ENVIADA','APROVADA','RECUSADA')),
    total_anterior numeric(12,2) NOT NULL,
    total_proposto numeric(12,2) NOT NULL,
    criacao timestamptz NOT NULL DEFAULT now(),
    envio timestamptz,
    itens_apresentados jsonb NOT NULL DEFAULT '[]',
    UNIQUE(os_id, numero)
);
CREATE UNIQUE INDEX uma_proposta_em_preparacao ON versao_orcamento(os_id) WHERE situacao IN ('RASCUNHO','ENVIADA');

CREATE TABLE os_peca (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    versao_id integer NOT NULL REFERENCES versao_orcamento,
    peca_id integer NOT NULL REFERENCES peca,
    substitui_id integer REFERENCES os_peca,
    descricao_historica text NOT NULL,
    quantidade numeric(10,3) NOT NULL CHECK (quantidade > 0),
    preco_unitario numeric(12,2) NOT NULL CHECK (preco_unitario >= 0),
    utilizada_em timestamptz,
    UNIQUE(versao_id, substitui_id)
);
CREATE TABLE os_servico (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    versao_id integer NOT NULL REFERENCES versao_orcamento,
    servico_id integer NOT NULL REFERENCES servico,
    substitui_id integer REFERENCES os_servico,
    descricao_historica text NOT NULL,
    valor numeric(12,2) NOT NULL CHECK (valor >= 0),
    executado_em timestamptz,
    UNIQUE(versao_id, substitui_id)
);
CREATE TABLE link_orcamento (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    versao_id integer NOT NULL REFERENCES versao_orcamento,
    emissor_id integer NOT NULL REFERENCES usuario,
    token_hash text NOT NULL UNIQUE,
    criado_em timestamptz NOT NULL DEFAULT now(),
    expira_em timestamptz NOT NULL,
    revogado_em timestamptz,
    usado_em timestamptz
);
CREATE UNIQUE INDEX um_link_vigente ON link_orcamento(versao_id) WHERE revogado_em IS NULL AND usado_em IS NULL;

CREATE TABLE decisao_orcamento (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    versao_id integer NOT NULL UNIQUE REFERENCES versao_orcamento,
    usuario_id integer REFERENCES usuario,
    link_id integer UNIQUE REFERENCES link_orcamento,
    resposta text NOT NULL CHECK (resposta IN ('APROVADA','RECUSADA')),
    origem text NOT NULL CHECK (origem IN ('INTERNA','LINK')),
    meio text NOT NULL,
    respondente text NOT NULL,
    valor_apresentado numeric(12,2) NOT NULL,
    respondida_em timestamptz NOT NULL,
    registrada_em timestamptz NOT NULL DEFAULT now(),
    cpf_informado text,
    email_informado text,
    versao_termos text,
    aceitou_termos boolean,
    CHECK ((origem='INTERNA' AND usuario_id IS NOT NULL AND link_id IS NULL)
        OR (origem='LINK' AND link_id IS NOT NULL AND usuario_id IS NULL AND cpf_informado IS NOT NULL
        AND email_informado IS NOT NULL AND versao_termos IS NOT NULL AND (resposta='RECUSADA' OR aceitou_termos IS TRUE)))
);
CREATE TABLE evento_os (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    os_id integer NOT NULL REFERENCES ordem_servico,
    usuario_id integer REFERENCES usuario,
    versao_id integer REFERENCES versao_orcamento,
    os_peca_id integer REFERENCES os_peca,
    os_servico_id integer REFERENCES os_servico,
    tipo text NOT NULL,
    estado_anterior text,
    estado_novo text,
    data timestamptz NOT NULL DEFAULT clock_timestamp(),
    descricao text NOT NULL
);
CREATE INDEX evento_por_ordem ON evento_os(os_id, data, id);

-- A vigência deriva exclusivamente de versões decididas. Uma substituição recusada preserva a linha anterior.
CREATE VIEW linha_orcamento AS
WITH linhas AS (
    SELECT id, versao_id, 'PECA'::text AS tipo, peca_id AS catalogo_id, substitui_id,
           descricao_historica AS descricao, quantidade, preco_unitario, utilizada_em AS executado_em
    FROM os_peca
    UNION ALL
    SELECT id, versao_id, 'SERVICO', servico_id, substitui_id, descricao_historica, 1, valor, executado_em FROM os_servico
)
SELECT l.*, v.os_id, round(l.quantidade*l.preco_unitario,2) AS subtotal,
       v.situacao='APROVADA' AND NOT EXISTS (
           SELECT 1 FROM linhas s JOIN versao_orcamento r ON r.id=s.versao_id
           WHERE r.situacao='APROVADA' AND s.tipo=l.tipo AND s.substitui_id=l.id
       ) AS vigente,
       EXISTS (
           SELECT 1 FROM linhas s JOIN versao_orcamento r ON r.id=s.versao_id
           WHERE r.situacao='ENVIADA' AND s.tipo=l.tipo AND s.substitui_id=l.id
       ) AS bloqueada
FROM linhas l JOIN versao_orcamento v ON v.id=l.versao_id;

ALTER TABLE movimento_estoque ADD CONSTRAINT movimento_linha_os_fk FOREIGN KEY (os_peca_id) REFERENCES os_peca(id);
