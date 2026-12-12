package br.com.gamagaragem;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import static org.assertj.core.api.Assertions.assertThat;

class ClientesApiTest extends ApiTestBase {
    static final String SCHEMA = "teste_" + UUID.randomUUID().toString().replace("-", "");
    String schema() { return SCHEMA; }
    @DynamicPropertySource
    static void banco(DynamicPropertyRegistry props) { configurar(props, SCHEMA); }

    @Test
    void cadastroPersisteEConsultaPorIdENome() throws Exception {
        assertThat(entrar("atendente@example.invalid", SENHA)).isEqualTo(204);
        String dados = "{\"nome\":\" Oficina de teste \",\"cpf\":\"DOC-TESTE\",\"telefone\":\"RAMAL-TESTE\"}";
        var salvo = criar(dados);
        assertThat(salvo.statusCode()).isEqualTo(201);
        String caminho = salvo.headers().firstValue("location").orElseThrow();
        assertThat(json.readTree(get(caminho).body()).get("nome").asString()).isEqualTo("Oficina de teste");
        assertThat(json.readTree(get(CLIENTES + "?nome=OFICINA").body()).get("total").asLong()).isEqualTo(1);
        assertThat(get(CLIENTES).body()).doesNotContain("DOC-TESTE", "\"cpf\"");
        assertThat(sql.queryForObject("select telefone from cliente where nome = ?", String.class, "Oficina de teste"))
            .isEqualTo("RAMAL-TESTE");
    }

    @Test
    void naoImpoeCpfUnicoNemCampoIndividualObrigatorio() throws Exception {
        assertThat(entrar(ADMIN, SENHA)).isEqualTo(204);
        assertThat(criar("{\"cpf\":\"DOC-REPETIDO\"}").statusCode()).isEqualTo(201);
        assertThat(criar("{\"cpf\":\"DOC-REPETIDO\"}").statusCode()).isEqualTo(201);
        assertThat(criar("{\"telefone\":\"RAMAL\"}").statusCode()).isEqualTo(201);
        assertThat(criar("{\"nome\":\"Somente nome\"}").statusCode()).isEqualTo(201);
    }

    @Test
    void recusaConteudoVazioIncompativelEConsultaInvalida() throws Exception {
        assertThat(entrar(ADMIN, SENHA)).isEqualTo(204);
        assertThat(criar("{\"nome\":\"    \"}").statusCode()).isEqualTo(422);
        assertThat(criar("{\"nome\":\"teste\\u0000\"}").statusCode()).isEqualTo(422);
        assertThat(criar("{").statusCode()).isEqualTo(400);
        assertThat(criar("{\"cpf\":123}").statusCode()).isEqualTo(400);
        assertThat(criar("{\"campoInexistente\":42}").statusCode()).isEqualTo(400);
        assertThat(get(CLIENTES + "/2147483647").statusCode()).isEqualTo(404);
        assertThat(get(CLIENTES + "?pagina=-1").statusCode()).isEqualTo(400);
        assertThat(json.readTree(get(CLIENTES + "?nome=nenhuma-correspondencia").body()).get("clientes").size()).isZero();
    }

    @Test
    void exigeSessaoContaAtivaEPerfilDeAtendimento() throws Exception {
        assertThat(get(CLIENTES).statusCode()).isEqualTo(401);
        assertThat(entrar(ADMIN, "senha-incorreta")).isEqualTo(401);
        assertThat(entrar("mecanico@example.invalid", SENHA)).isEqualTo(204);
        assertThat(get(CLIENTES).statusCode()).isEqualTo(403);
        assertThat(criar("{\"nome\":\"Teste restrito\"}").statusCode()).isEqualTo(403);
        sql.update("update usuario set ativo = false where email = 'mecanico@example.invalid'");
        assertThat(get(SESSAO).statusCode()).isEqualTo(401);
        novaSessao();
        assertThat(entrar("mecanico@example.invalid", SENHA)).isEqualTo(401);
    }

    @Test
    void falhaDePersistenciaRetornaMensagemSemDetalheInterno() throws Exception {
        assertThat(entrar(ADMIN, SENHA)).isEqualTo(204);
        sql.execute("alter table cliente rename to cliente_indisponivel");
        try {
            var resposta = get(CLIENTES);
            assertThat(resposta.statusCode()).isEqualTo(503);
            assertThat(resposta.body()).contains("banco de dados").doesNotContain("PSQLException", "SQLState", "select ");
        } finally {
            sql.execute("alter table cliente_indisponivel rename to cliente");
        }
    }

    @Test
    void consultaPaginadaOrdenaCadastrosETrataCaracteresLiteraisNaBusca() throws Exception {
        assertThat(entrar(ADMIN, SENHA)).isEqualTo(204);
        sql.update("insert into cliente(nome) select 'GRUPO_TESTE%' || i from generate_series(1, 21) i");
        sql.update("insert into cliente(nome) values ('GRUPOXTESTE-Outro')");
        var primeira = json.readTree(get(CLIENTES + "?nome=grupo_teste%25").body());
        var segunda = json.readTree(get(CLIENTES + "?nome=grupo_teste%25&pagina=1").body());
        assertThat(primeira.get("total").asInt()).isEqualTo(21);
        assertThat(primeira.get("clientes").size()).isEqualTo(20);
        assertThat(segunda.get("clientes").size()).isEqualTo(1);
        assertThat(primeira.get("clientes").get(19).get("id").asInt())
            .isGreaterThan(segunda.get("clientes").get(0).get("id").asInt());
    }

    @Test
    void falhaAoConsultarPerfilNaoLiberaOsDadosDoCadastro() throws Exception {
        assertThat(entrar(ADMIN, SENHA)).isEqualTo(204);
        sql.execute("alter table usuario rename to usuario_indisponivel");
        try {
            var resposta = get(CLIENTES);
            assertThat(resposta.statusCode()).isEqualTo(503);
            assertThat(resposta.body()).contains("banco de dados").doesNotContain("clientes", "PSQLException");
        } finally {
            sql.execute("alter table usuario_indisponivel rename to usuario");
        }
    }

    @Test
    void protegeGravacaoEEncerraSessao() throws Exception {
        assertThat(entrar(ADMIN, SENHA)).isEqualTo(204);
        assertThat(post(CLIENTES, "{}", "application/json", false).statusCode()).isEqualTo(403);
        assertThat(post(SESSAO + "/sair", "", "application/x-www-form-urlencoded", true).statusCode()).isEqualTo(204);
        assertThat(get(CLIENTES).statusCode()).isEqualTo(401);
    }

    @Test
    void compraAprovacaoEstoqueETitularidadePassamPelaApi() throws Exception {
        assertThat(entrar(ADMIN,SENHA)).isEqualTo(204);
        var base="/api/v1/";
        int cliente=enviar(CLIENTES,java.util.Map.of("nome","CLIENTE DO ATENDIMENTO"),201).get("id").asInt();
        int outro=enviar(CLIENTES,java.util.Map.of("nome","TITULAR POSTERIOR"),201).get("id").asInt();
        int carro=enviar(base+"veiculos",java.util.Map.of("placa","TESTE-OS","modelo","MODELO DE TESTE","tipo","Carro","clienteId",cliente),201).get("id").asInt();
        int peca=enviar(base+"pecas",java.util.Map.of("codigo","P-OS","descricao","PEÇA TESTE","unidade","UN","custoCadastro",3,"precoVenda",10),201).get("id").asInt();
        int fornecedor=enviar(base+"fornecedores",java.util.Map.of("nome","FORNECEDOR TESTE"),201).get("id").asInt();
        int compra=enviar(base+"compras",java.util.Map.of("fornecedorId",fornecedor,"data","2026-12-04","itens",java.util.List.of(java.util.Map.of("pecaId",peca,"quantidade",2,"custo",3))),201).get("id").asInt();
        assertThat(sql.queryForObject("select count(*) from movimento_estoque where peca_id=?",Integer.class,peca)).isZero();
        var revisao=json.readTree(get(base+"compras/"+compra).body()).get("compra").get("revisao").asInt();
        var receber=base+"compras/"+compra+"/recebimento";
        enviar(receber,java.util.Map.of("revisao",revisao),200); enviar(receber,java.util.Map.of("revisao",revisao),409);
        var os=enviar(base+"os",java.util.Map.of("veiculoId",carro,"quilometragem",10,"queixa","TESTE"),201).get("id").asInt();
        var rota=base+"os/"+os;
        enviar(rota+"/checklists",java.util.Map.of("momento","ENTRADA","item","Chaves","resposta","Conferidas"),201);
        int proposta=enviar(rota+"/propostas",java.util.Map.of("enviar",true,"linhas",java.util.List.of(java.util.Map.of("tipo","PECA","catalogoId",peca,"quantidade",3,"precoUnitario",10))),201).get("id").asInt();
        var linha=json.readTree(get(rota).body()).get("linhas").get(0).get("id").asInt();
        String usar=rota+"/pecas/"+linha+"/utilizacao";
        enviar(usar,java.util.Map.of("saldoAnterior",2,"confirmarNegativo",true),409);
        var versao=rota+"/propostas/"+proposta;
        String link=enviar(versao+"/links",java.util.Map.of("validadeHoras",24),200).get("caminho").asString();
        var publico=base+"publico/orcamentos/"+link.substring(link.lastIndexOf('/')+1);
        novaSessao();
        assertThat(json.readTree(get(publico).body()).get("totalProposto").asInt()).isEqualTo(30);
        var resposta=java.util.Map.of("resposta","APROVADA","respondente","TESTE","cpf","DOCUMENTO DECLARADO","email","teste@example.invalid","aceitouTermos",true);
        enviar(publico+"/decisao",resposta,200); enviar(publico+"/decisao",resposta,409);
        assertThat(entrar(ADMIN,SENHA)).isEqualTo(204);
        assertThat(json.readTree(get(rota).body()).get("situacao").asString()).isEqualTo("APROVADA");
        enviar(usar,java.util.Map.of("saldoAnterior",2,"confirmarNegativo",false),409);
        enviar(usar,java.util.Map.of("saldoAnterior",2,"confirmarNegativo",true),200);
        enviar(usar,java.util.Map.of("saldoAnterior",2,"confirmarNegativo",true),200);
        assertThat(sql.queryForObject("select saldo_posterior from movimento_estoque where os_peca_id=?",Integer.class,linha)).isEqualTo(-1);
        assertThat(sql.queryForObject("select confirmador_id is not null and confirmado_negativo_em is not null from movimento_estoque where os_peca_id=?",Boolean.class,linha)).isTrue();
        enviar(rota+"/conclusao",java.util.Map.of(),200); enviar(rota+"/entrega",java.util.Map.of(),200);
        enviar(base+"veiculos/"+carro+"/titularidades",java.util.Map.of("clienteId",outro),201);
        var historico=json.readTree(get(base+"veiculos/"+carro+"/historico").body());
        assertThat(historico.get("titulares").size()).isEqualTo(2);
        assertThat(historico.get("titulares").get(0).get("clienteId").asInt()).isEqualTo(outro);
        assertThat(historico.get("titulares").get(0).get("fim").isNull()).isTrue();
        assertThat(historico.get("titulares").get(1).get("fim").isNull()).isFalse();
        assertThat(historico.get("ordens").get(0).get("clienteId").asInt()).isEqualTo(cliente);
        assertThat(json.readTree(get(rota).body()).get("cliente").asString()).isEqualTo("CLIENTE DO ATENDIMENTO");
    }

    @Test
    void revisaoPendenteBloqueiaExecucaoERecusaPreservaPrecoOriginal() throws Exception {
        assertThat(entrar(ADMIN,SENHA)).isEqualTo(204);
        int cliente=enviar(CLIENTES,java.util.Map.of("nome","CADASTRO REVISAO"),201).get("id").asInt();
        int v=enviar("/api/v1/veiculos",java.util.Map.of("placa","REV TESTE","modelo","TESTE","tipo","Moto","clienteId",cliente),201).get("id").asInt();
        int s=enviar("/api/v1/servicos",java.util.Map.of("descricao","SERVICO TESTE","valorPadrao",10),201).get("id").asInt();
        int os=enviar("/api/v1/os",java.util.Map.of("veiculoId",v,"quilometragem",0,"queixa","REVISAO"),201).get("id").asInt();
        String caminho="/api/v1/os/"+os;
        var linha=new java.util.HashMap<String,Object>(java.util.Map.of("tipo","SERVICO","catalogoId",s,"quantidade",1,"precoUnitario",10));
        var proposta=java.util.Map.of("enviar",true,"linhas",java.util.List.of(linha));
        int inicial=enviar(caminho+"/propostas",proposta,201).get("id").asInt();
        var decisao=new java.util.HashMap<String,Object>(java.util.Map.of("resposta","APROVADA","meio","Telefone","respondente","PESSOA TESTE","respondidaEm","2026-12-04T10:00:00-03:00"));
        enviar(caminho+"/propostas/"+inicial+"/decisao",decisao,200);
        int original=json.readTree(get(caminho).body()).get("linhas").get(0).get("id").asInt();
        linha.put("precoUnitario",20);linha.put("substituiId",original);
        int revisao=enviar(caminho+"/propostas",proposta,201).get("id").asInt();
        String executar=caminho+"/servicos/"+original+"/execucao";
        enviar(executar,java.util.Map.of(),409);enviar(caminho+"/conclusao",java.util.Map.of(),409);
        decisao.put("resposta","RECUSADA");
        enviar(caminho+"/propostas/"+revisao+"/decisao",decisao,200);
        enviar(executar,java.util.Map.of(),200);enviar(caminho+"/conclusao",java.util.Map.of(),200);
        assertThat(json.readTree(get(caminho).body()).get("totalAprovado").asInt()).isEqualTo(10);
        assertThat(get("/api/v1/recepcao/painel").statusCode()).isEqualTo(403);
        sql.update("insert into usuario(email,nome,senha_hash,perfil,ativo) values(?,?,?,'EXIBICAO',true)","tv@example.invalid","TV de teste",senhas.encode(SENHA));
        novaSessao();assertThat(entrar("tv@example.invalid",SENHA)).isEqualTo(204);
        var painel=json.readTree(get("/api/v1/recepcao/painel").body());
        assertThat(painel.size()).isGreaterThan(0);
        for(var item:painel) assertThat(item.propertyNames()).containsExactlyInAnyOrder("numero","modelo","etapa");
        assertThat(get(caminho).statusCode()).isEqualTo(403);
    }

    @Test
    void xmlExigeConferenciaEDestinatarioESoRecebimentoMovimenta() throws Exception {
        assertThat(entrar(ADMIN,SENHA)).isEqualTo(204);
        String xml="""
            <NFe xmlns="http://www.portalfiscal.inf.br/nfe"><infNFe Id="NFe00000000000000000000000000000000000000000000">
            <ide><mod>55</mod><nNF>1</nNF><serie>1</serie><dEmi>2026-12-04</dEmi></ide>
            <emit><xNome>FORNECEDOR DE TESTE</xNome><CNPJ>00000000000000</CNPJ></emit>
            <dest><CNPJ>00000000000001</CNPJ></dest><det><prod><cProd>X</cProd><xProd>ITEM XML</xProd>
            <uCom>UN</uCom><qCom>2</qCom><vUnCom>4.5</vUnCom></prod></det></infNFe></NFe>
            """;
        String rota="/api/v1/compras/importacoes-xml";
        assertThat(post(rota,xml,"application/xml",true).statusCode()).isEqualTo(422);
        sql.update("update configuracao_oficina set cnpj='00000000000001' where id=1");
        int f=enviar("/api/v1/fornecedores",java.util.Map.of("nome","FORNECEDOR DE TESTE","documento","00000000000000"),201).get("id").asInt();
        int p=enviar("/api/v1/pecas",java.util.Map.of("codigo","X-XML","descricao","ITEM XML","unidade","UN","custoCadastro",4,"precoVenda",6),201).get("id").asInt();
        var res=post(rota,xml,"application/xml",true);assertThat(res.statusCode()).as(res.body()).isEqualTo(200);
        assertThat(post(rota,xml.replace("00000000000001</CNPJ>", "00000000000002</CNPJ>"),"application/xml",true).statusCode()).isEqualTo(422);
        var previa=json.readTree(res.body()).get("id").asString();
        int compra=enviar(rota+"/confirmar",java.util.Map.of("previa",previa,"fornecedorId",f,"pecas",java.util.List.of(p)),201).get("id").asInt();
        assertThat(post(rota,xml,"application/xml",true).statusCode()).isEqualTo(409);
        assertThat(sql.queryForObject("select count(*) from movimento_estoque where peca_id=?",Integer.class,p)).isZero();
        int revisao=json.readTree(get("/api/v1/compras/"+compra).body()).get("compra").get("revisao").asInt();
        enviar("/api/v1/compras/"+compra+"/recebimento",java.util.Map.of("revisao",revisao),200);
        assertThat(json.readTree(get("/api/v1/estoque/"+p).body()).get(0).get("saldoPosterior").asInt()).isEqualTo(2);
    }

    @Test
    void listaDeClientesTrazContagens() throws Exception {
        assertThat(entrar("atendente@example.invalid", SENHA)).isEqualTo(204);
        int comMovimento = json.readTree(criar("{\"nome\":\"Contagem Alfa\"}").body()).get("id").asInt();
        int semNada = json.readTree(criar("{\"nome\":\"Contagem Beta\"}").body()).get("id").asInt();
        int primeiro = enviar("/api/v1/veiculos", java.util.Map.of("placa", "CTG-0001", "modelo", "MODELO CONTAGEM",
            "tipo", "Carro", "clienteId", comMovimento), 201).get("id").asInt();
        enviar("/api/v1/veiculos", java.util.Map.of("placa", "CTG-0002", "modelo", "MODELO CONTAGEM",
            "tipo", "Moto", "clienteId", comMovimento), 201);
        enviar("/api/v1/os", java.util.Map.of("veiculoId", primeiro, "quilometragem", 100, "queixa", "CONTAGEM"), 201);

        var lista = json.readTree(get(CLIENTES + "?nome=Contagem").body()).get("clientes");
        var alfa = acharCliente(lista, comMovimento);
        var beta = acharCliente(lista, semNada);
        assertThat(alfa.get("veiculos").asInt()).isEqualTo(2);
        assertThat(alfa.get("ordensAbertas").asInt()).isEqualTo(1);
        assertThat(alfa.get("ultimaVisita").isNull()).isFalse();
        assertThat(beta.get("veiculos").asInt()).isZero();
        assertThat(beta.get("ordensAbertas").asInt()).isZero();
        assertThat(beta.get("ultimaVisita").isNull()).isTrue();

        novaSessao();
        assertThat(entrar("mecanico@example.invalid", SENHA)).isEqualTo(204);
        assertThat(get(CLIENTES).statusCode()).isEqualTo(403);
    }

    private tools.jackson.databind.JsonNode acharCliente(tools.jackson.databind.JsonNode lista, int id) {
        for (var cliente : lista) if (cliente.get("id").asInt() == id) return cliente;
        throw new AssertionError("Cliente " + id + " ausente da listagem: " + lista);
    }
}
