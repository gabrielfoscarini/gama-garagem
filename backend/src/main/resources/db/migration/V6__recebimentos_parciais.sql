ALTER TABLE recebimento DROP CONSTRAINT recebimento_compra_id_key;
CREATE INDEX recebimento_por_compra ON recebimento(compra_id,id DESC);
ALTER TABLE movimento_estoque DROP CONSTRAINT movimento_estoque_item_compra_id_key;
ALTER TABLE movimento_estoque ADD COLUMN recebimento_id integer REFERENCES recebimento;
UPDATE movimento_estoque m SET recebimento_id=r.id FROM item_compra i JOIN recebimento r ON r.compra_id=i.compra_id WHERE m.item_compra_id=i.id;
ALTER TABLE movimento_estoque ADD CHECK ((origem='COMPRA')=(recebimento_id IS NOT NULL)), ADD UNIQUE(item_compra_id,recebimento_id);
ALTER TABLE compra DROP CONSTRAINT compra_situacao_check, ADD CHECK(situacao IN ('ABERTA','PARCIAL','RECEBIDA'));
