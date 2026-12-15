-- Acelera as contagens da lista de clientes (atendimentos em aberto e ultima visita).
CREATE INDEX ordem_por_cliente ON ordem_servico(cliente_atendimento_id, abertura);
