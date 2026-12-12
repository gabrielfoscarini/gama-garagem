ALTER TABLE veiculo DROP CONSTRAINT veiculo_placa_key;
CREATE UNIQUE INDEX veiculo_placa_ativa ON veiculo(placa) WHERE ativo;
