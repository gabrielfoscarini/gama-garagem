package br.com.gamagaragem;

import java.net.http.*;
import java.util.*;
import java.util.concurrent.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import static org.assertj.core.api.Assertions.assertThat;

class AceitacaoOficinaTest extends ApiTestBase {
    static final String SCHEMA = "aceitacao_" + UUID.randomUUID().toString().replace("-", "");
    static final String API = "/api/v1/";
    static final String AJUSTES = API + "estoque/ajustes";
    String schema() { return SCHEMA; }
    @DynamicPropertySource
    static void banco(DynamicPropertyRegistry props) { configurar(props, SCHEMA); }

    void login(String email) throws Exception {
        novaSessao();
        assertThat(entrar(email, SENHA)).isEqualTo(204);
    }
    JsonNode ler(String rota) throws Exception {
        var r = get(rota);
        assertThat(r.statusCode()).as("%s: %s", rota, r.body()).isEqualTo(200);
        return json.readTree(r.body());
    }
    int criar(String recurso, Map<String,Object> corpo) throws Exception {
        return enviar(API + recurso, corpo, 201).get("id").asInt();
    }
    int peca() throws Exception {
        return criar("pecas",Map.of("codigo",UUID.randomUUID().toString(),"descricao","Filtro de teste",
                "unidade","UN","custoCadastro",2,"precoVenda",7));
    }
    int servico() throws Exception {
        return criar("servicos",Map.of("descricao","Serviço de teste","valorPadrao",5));
    }
    String abrirOs() throws Exception {
        int c = criar("clientes",Map.of("nome","Cliente de teste"));
        int v = criar("veiculos",Map.of("placa",UUID.randomUUID().toString().substring(0,8),"modelo","Modelo de teste","tipo","Carro","clienteId",c));
        return API+"os/"+criar("os",Map.of("veiculoId",v,"quilometragem",10,"queixa","Ruído em teste"));
    }
    Map<String,Object> linha(String tipo,int id,int preco) {
        return Map.of("tipo",tipo,"catalogoId",id,"quantidade",1,"precoUnitario",preco);
    }
    @Test
    void rascunhoPersisteCadaInclusaoEBloqueiaEdicaoDesatualizada() throws Exception {
        login(ADMIN);
        String os=abrirOs();
        var itens=new ArrayList<Map<String,Object>>();
        var anteriores=new ArrayList<String>();
        for(int i=0;i<6;i++){
            itens.add(i<3?linha("PECA",peca(),7):linha("SERVICO",servico(),5));
            enviar(os+"/propostas",Map.of("enviar",false,"linhas",itens,"linhasAnteriores",anteriores),201);
            var proposta=ler(os).get("propostas").get(0);
            assertThat(proposta.get("situacao").asString()).isEqualTo("RASCUNHO");
            assertThat(proposta.get("linhas").size()).isEqualTo(i+1);
            anteriores.clear();
            for(var l:proposta.get("linhas")) anteriores.add(l.get("tipo").asString()+":"+l.get("id").asInt());
        }
        enviar(os+"/propostas",Map.of("enviar",false,"linhas",List.of(),"linhasAnteriores",List.of()),409);
        assertThat(ler(os).get("propostas").get(0).get("totalProposto").asInt()).isEqualTo(36);
        enviar(os+"/propostas",Map.of("enviar",false,"linhas",List.of(),"linhasAnteriores",anteriores),201);
        assertThat(ler(os).get("propostas").size()).isZero();
    }
    int propor(String os,List<Map<String,Object>> linhas) throws Exception {
        return enviar(os+"/propostas",Map.of("enviar",true,"linhas",linhas),201).get("id").asInt();
    }
    Map<String,Object> manual(String resposta) {
        return Map.of("resposta",resposta,"meio","Telefone","respondente","Pessoa de teste",
                "respondidaEm","2026-12-04T12:00:00-03:00");
    }
    void decidir(String os,int versao,String resposta) throws Exception {
        enviar(os+"/propostas/"+versao+"/decisao",manual(resposta),200);
    }
    String execucao(String os,int versao,String tipo) throws Exception {
        for (var l : ler(os).get("linhas")) {
            if(l.get("versaoId").asInt()==versao && l.get("tipo").asString().equals(tipo))
                return os+(tipo.equals("PECA")?"/pecas/":"/servicos/")+l.get("id").asInt()+(tipo.equals("PECA")?"/utilizacao":"/execucao");
        }
        throw new AssertionError("Linha da versão ausente");
    }
    Map<String,Object> uso(int saldo,boolean confirmar) {return Map.of("saldoAnterior",saldo,"confirmarNegativo",confirmar);}
    Map<String,Object> ajuste(int p,String origem,String sentido,int qtd,int saldo,String motivo,boolean negativo) {
        return new HashMap<>(Map.of("pecaId",p,"origem",origem,"direcao",sentido,"quantidade",qtd,"saldoAnterior",saldo,
                "motivo",motivo,"confirmarNegativo",negativo,"chaveOperacao",UUID.randomUUID().toString()));
    }
    JsonNode historico(int p) throws Exception {return ler(API+"estoque/"+p);}
    int compra(int p,int qtd) throws Exception {
        int f=criar("fornecedores",Map.of("nome","Fornecedor de teste"));
        return criar("compras",Map.of("fornecedorId",f,"data","2026-12-04","itens",List.of(Map.of("pecaId",p,"quantidade",qtd,"custo",2))));
    }
    void receber(int c,int status) throws Exception {
        int revisao=ler(API+"compras/"+c).get("compra").get("revisao").asInt();
        enviar(API+"compras/"+c+"/recebimento",Map.of("revisao",revisao),status);
    }
    @Test
    void recebimentosParciaisUsamApenasAQuantidadeEntregue() throws Exception {
        login(ADMIN);
        int p=peca(), c=compra(p,10);
        String rota=API+"compras/"+c;
        var detalhe=ler(rota);
        int item=detalhe.get("itens").get(0).get("id").asInt();
        int revisao=detalhe.get("compra").get("revisao").asInt();
        var parcial=Map.of("revisao",revisao,"quantidades",Map.of(item,4));
        enviar(rota+"/recebimento",parcial,200);
        enviar(rota+"/recebimento",parcial,409);
        detalhe=ler(rota);
        assertThat(detalhe.get("compra").get("situacao").asString()).isEqualTo("PARCIAL");
        assertThat(detalhe.get("itens").get(0).get("recebida").asInt()).isEqualTo(4);
        enviar(rota+"/recebimento",Map.of("revisao",revisao+1,"quantidades",Map.of(item,7)),409);
        receber(c,200);
        sql.update("update recebimento set data_recebimento=timestamptz '2040-01-01 12:00:00-03' where compra_id=?",c);
        var relatorio=ler(API+"relatorios/compras?inicio=2040-01-01&fim=2040-01-01");
        assertThat(relatorio.get("itens").size()).isEqualTo(2);
        assertThat(relatorio.get("total").asInt()).isEqualTo(20);
        assertThat(historico(p).size()).isEqualTo(2);
        assertThat(historico(p).get(0).get("saldoPosterior").asInt()).isEqualTo(10);
        assertThat(ler(rota).get("compra").get("situacao").asString()).isEqualTo("RECEBIDA");
    }

    @Test
    void recebimentoUsoERastreio() throws Exception {
        login(ADMIN);
        int p=peca(), c=compra(p,10);
        assertThat(historico(p).size()).isZero();
        login("mecanico@example.invalid");
        enviar(API+"compras/"+c+"/recebimento",Map.of("revisao",0),403);
        assertThat(get(API+"compras/"+c).statusCode()).isEqualTo(403);
        login(ADMIN);
        receber(c,200); receber(c,409);
        var entrada=historico(p);
        assertThat(entrada.size()).isOne();
        assertThat(entrada.get(0).get("saldoPosterior").asInt()).isEqualTo(10);
        assertThat(entrada.get(0).get("compraId").asInt()).isEqualTo(c);
        var os=abrirOs();
        int v=propor(os,List.of(linha("PECA",p,7)));
        decidir(os,v,"APROVADA");
        var rota=execucao(os,v,"PECA");
        enviar(rota,uso(10,false),200); enviar(rota,uso(10,false),200);
        var h=historico(p);
        assertThat(h.size()).isEqualTo(2);
        assertThat(h.get(0).get("saldoPosterior").asInt()).isEqualTo(9);
        assertThat(API+"os/"+h.get(0).get("osId").asInt()).isEqualTo(os);
        assertThat(h.get(0).get("numeroOs")).isEqualTo(ler(os).get("numero"));
    }

    @Test
    void ajustesPermissoesEHistorico() throws Exception {
        login(ADMIN);
        int p=peca();
        var inicial=ajuste(p,"SALDO_INICIAL","ENTRADA",10,0,"",false);
        enviar(AJUSTES,inicial,200); enviar(AJUSTES,inicial,200);
        assertThat(historico(p).size()).isOne();
        enviar(AJUSTES,ajuste(p,"SALDO_INICIAL","ENTRADA",1,10,"",false),409);
        enviar(AJUSTES,ajuste(p,"AJUSTE","SAIDA",0,10,"Conferência",false),422);
        enviar(AJUSTES,ajuste(p,"AJUSTE","SAIDA",1,10," ",false),422);
        var saida=ajuste(p,"AJUSTE","SAIDA",1,10,"Conferência",false);
        for (var perfil:List.of("atendente","mecanico")) {
            login(perfil+"@example.invalid"); enviar(AJUSTES,saida,403);
        }
        login(ADMIN);
        enviar(AJUSTES,saida,200);
        var movimento=historico(p).get(0);
        assertThat(movimento.get("saldoPosterior").asInt()).isEqualTo(9);
        assertThat(movimento.get("motivo").asString()).isEqualTo("Conferência");
        assertThat(movimento.get("responsavel").asString()).isNotBlank();
        assertThat(movimento.get("data").asString()).isNotBlank();
        assertThat(movimento.get("compraId").isNull() && movimento.get("osId").isNull()).isTrue();
        var editar=rota(API+"estoque/ajustes/"+movimento.get("id").asInt())
                .header("Content-Type","application/json").header("X-CSRF-TOKEN",ler(SESSAO+"/csrf").get("token").asString())
                .PUT(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(saida))).build();
        assertThat(navegador.send(editar,HttpResponse.BodyHandlers.ofString()).statusCode()).isIn(404,405);
        saida.put("quantidade",2); enviar(AJUSTES,saida,409);
        enviar(AJUSTES,ajuste(p,"AJUSTE","ENTRADA",2,9,"Recontagem",false),200);
        var negativo=ajuste(p,"AJUSTE","SAIDA",12,11,"Perda",false);
        enviar(AJUSTES,negativo,409); negativo.put("confirmarNegativo",true); enviar(AJUSTES,negativo,200);
        var h=historico(p);
        assertThat(h.size()).isEqualTo(4);
        assertThat(h.get(1).get("saldoPosterior").asInt()).isEqualTo(11);
        assertThat(h.get(0).get("saldoPosterior").asInt()).isEqualTo(-1);
        assertThat(h.get(0).get("confirmador").asString()).isNotBlank();
    }

    void falhar(String tabela,String evento) {
        sql.execute("create or replace function falha_teste() returns trigger language plpgsql as $$ begin raise exception 'Falha de teste'; end $$");
        sql.execute("create trigger falha_teste after "+evento+" on "+tabela+" for each row execute function falha_teste()");
    }
    @Test
    void falhasTransacionaisPermitemRepeticao() throws Exception {
        login(ADMIN);
        int p=peca();
        var ajuste=ajuste(p,"AJUSTE","ENTRADA",1,0,"Contagem",false);
        falhar("movimento_estoque","insert");
        try { enviar(AJUSTES,ajuste,503); } finally { sql.execute("drop trigger falha_teste on movimento_estoque"); }
        assertThat(historico(p).size()).isZero();
        enviar(AJUSTES,ajuste,200); enviar(AJUSTES,ajuste,200);
        var os=abrirOs();
        int v=propor(os,List.of(linha("PECA",p,7)));
        decidir(os,v,"APROVADA");
        var anterior=ler(os).get("linhas").get(0);
        var linhaRevisada=new HashMap<>(linha("PECA",p,9));
        linhaRevisada.put("substituiId",anterior.get("id").asInt());
        int revisao=propor(os,List.of(linhaRevisada));
        var usar=execucao(os,revisao,"PECA");
        enviar(usar,uso(1,false),409);
        assertThat(ler(os).get("totalAprovado").asInt()).isEqualTo(7);
        decidir(os,revisao,"APROVADA");
        assertThat(ler(os).get("totalAprovado").asInt()).isEqualTo(9);
        enviar(execucao(os,v,"PECA"),uso(1,false),409);
        falhar("os_peca","update");
        try { enviar(usar,uso(1,false),503); } finally { sql.execute("drop trigger falha_teste on os_peca"); }
        assertThat(historico(p).size()).isOne();
        var antes=ler(os);
        assertThat(antes.get("situacao").asString()).isEqualTo("APROVADA");
        for(var linha:antes.get("linhas")) assertThat(linha.get("executadoEm").isNull()).isTrue();
        enviar(usar,uso(1,false),200);
        assertThat(historico(p).get(0).get("saldoPosterior").asInt()).isZero();
    }

    record Pedido(HttpClient cliente,HttpRequest requisicao) {
        int executar(CountDownLatch partida) throws Exception {
            partida.await(5,TimeUnit.SECONDS);
            return cliente.send(requisicao,HttpResponse.BodyHandlers.ofString()).statusCode();
        }
    }
    Pedido preparar(String caminho,Object corpo) throws Exception {
        var token=ler(SESSAO+"/csrf").get("token").asString();
        return new Pedido(navegador,rota(caminho).timeout(java.time.Duration.ofSeconds(15))
                .header("Content-Type","application/json").header("X-CSRF-TOKEN",token)
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(corpo))).build());
    }
    List<Integer> disputar(Pedido a,Pedido b) throws Exception {
        var partida=new CountDownLatch(1);
        try(var threads=Executors.newFixedThreadPool(2)){
            var um=threads.submit(()->a.executar(partida));
            var dois=threads.submit(()->b.executar(partida));
            partida.countDown();
            return List.of(um.get(20,TimeUnit.SECONDS),dois.get(20,TimeUnit.SECONDS));
        }
    }
    void disputarUltimaUnidade(boolean ajustar) throws Exception {
        login(ADMIN);
        int p=peca();
        enviar(AJUSTES,ajuste(p,"SALDO_INICIAL","ENTRADA",1,0,"",false),200);
        var os=abrirOs();
        int v=propor(os,List.of(linha("PECA",p,7)));
        decidir(os,v,"APROVADA");
        var primeira=execucao(os,v,"PECA");
        var pedidoA=preparar(primeira,uso(1,false));
        login(ADMIN);
        var segunda=AJUSTES;
        var corpo=ajuste(p,"AJUSTE","SAIDA",1,1,"Conferência",false);
        if(!ajustar){
            var outra=abrirOs();
            int adicional=propor(outra,List.of(linha("PECA",p,7)));
            decidir(outra,adicional,"APROVADA");
            segunda=execucao(outra,adicional,"PECA");
            corpo=new HashMap<>(uso(1,false));
        }
        var resultados=disputar(pedidoA,preparar(segunda,corpo));
        assertThat(resultados).containsExactlyInAnyOrder(200,409);
        assertThat(historico(p).get(0).get("saldoPosterior").asInt()).isZero();
        boolean repetirSegunda=resultados.get(1)==409;
        var repetir=repetirSegunda ? corpo : new HashMap<>(uso(0,false));
        repetir.put("saldoAnterior",0); repetir.put("confirmarNegativo",true);
        var caminho=repetirSegunda ? segunda : primeira;
        enviar(caminho,repetir,200); enviar(caminho,repetir,200);
        var h=historico(p);
        assertThat(h.size()).isEqualTo(3);
        assertThat(h.get(0).get("saldoPosterior").asInt()).isEqualTo(-1);
        assertThat(h.get(0).get("confirmador").asString()).isNotBlank();
    }
    @Test void duasOrdensDisputamUltimaUnidade() throws Exception { disputarUltimaUnidade(false); }
    @Test void ajusteEOrdemDisputamUltimaUnidade() throws Exception { disputarUltimaUnidade(true); }

    @Test
    void relatorioDeComprasIncluiOsDoisLimites() throws Exception {
        login(ADMIN);
        int p=peca(), primeiro=compra(p,2), ultimo=compra(p,3), fora=compra(p,8);
        int pendente=compra(p,10);
        sql.update("update compra set data_compra=date '2030-05-10' where id=?",pendente);
        receber(primeiro,200); receber(ultimo,200); receber(fora,200);
        enviar(AJUSTES,ajuste(p,"AJUSTE","ENTRADA",1,13,"Inventário",false),200);
        sql.update("update movimento_estoque set data='2030-05-10 12:00:00-03'::timestamptz where origem='AJUSTE' and peca_id=?",p);
        sql.update("update recebimento set data_recebimento=?::timestamptz where compra_id=?","2030-05-01 00:00:00-03",primeiro);
        sql.update("update recebimento set data_recebimento=?::timestamptz where compra_id=?","2030-05-31 23:59:59-03",ultimo);
        sql.update("update recebimento set data_recebimento=?::timestamptz where compra_id=?","2030-06-01 00:00:00-03",fora);
        var rel=ler(API+"relatorios/compras?inicio=2030-05-01&fim=2030-05-31");
        assertThat(rel.get("itens").size()).isEqualTo(2);
        assertThat(rel.get("itens").get(0).get("compraId").asInt()).isEqualTo(primeiro);
        assertThat(rel.get("itens").get(1).get("compraId").asInt()).isEqualTo(ultimo);
        assertThat(rel.get("total").asInt()).isEqualTo(10);
        for (var recurso:List.of("os","compras")) {
            var r=API+"relatorios/"+recurso;
            assertThat(get(r+"?inicio=&fim=").statusCode()).isBetween(400,499);
            assertThat(get(r+"?inicio=2030-05-30&fim=2030-05-01").statusCode()).isEqualTo(422);
            assertThat(ler(r+"?inicio=1990-05-01&fim=1990-05-01").get("total").asInt()).isZero();
        }
        login("mecanico@example.invalid");
        for (var recurso:List.of("os","compras")) {
            assertThat(get(API+"relatorios/"+recurso+"?inicio=2030-05-01&fim=2030-05-31").statusCode()).isEqualTo(403);
        }
    }

    String link(String os,int versao) throws Exception {
        String caminho=enviar(os+"/propostas/"+versao+"/links",Map.of("validadeHoras",1),200).get("caminho").asString();
        return API+"publico/orcamentos/"+caminho.substring(caminho.lastIndexOf('/')+1);
    }
    Map<String,Object> externa(String resposta,boolean aceite) {
        return new HashMap<>(Map.of("resposta",resposta,"respondente","Pessoa declarada","cpf","Documento de teste",
                "email","pessoa@example.invalid","aceitouTermos",aceite));
    }
    @Test
    void linksExpiradosSubstituidosEDecisoesConcorrentes() throws Exception {
        login(ADMIN);
        String os=abrirOs();
        int v=propor(os,List.of(linha("SERVICO",servico(),5)));
        String antigo=link(os,v), vencido=link(os,v);
        assertThat(get(antigo).statusCode()).isEqualTo(410);
        sql.update("update link_orcamento set expira_em=now()-interval '1 minute' where versao_id=? and revogado_em is null",v);
        assertThat(get(vencido).statusCode()).isEqualTo(410);
        enviar(vencido+"/decisao",externa("APROVADA",true),410);
        String atual=link(os,v);
        var atendente=preparar(os+"/propostas/"+v+"/decisao",manual("RECUSADA"));
        novaSessao();
        var cliente=preparar(atual+"/decisao",externa("APROVADA",true));
        var respostas=disputar(cliente,atendente);
        assertThat(List.of(List.of(200,409),List.of(410,200))).contains(respostas);
        assertThat(sql.queryForObject("select count(*) from decisao_orcamento where versao_id=?",Integer.class,v)).isOne();
        enviar(atual+"/decisao",externa("APROVADA",true),respostas.get(0)==200?409:410);
        login(ADMIN);
        assertThat(ler(os).get("situacao").asString()).isEqualTo(respostas.get(0)==200?"APROVADA":"RECUSADA");
    }
    @Test
    void recusaSemAceitePreservaHistoricoEBloqueiaExecucao() throws Exception {
        login(ADMIN);
        var os=abrirOs();
        int v=propor(os,List.of(linha("SERVICO",servico(),5)));
        var executar=execucao(os,v,"SERVICO");
        var caminho=link(os,v)+"/decisao";
        novaSessao();
        enviar(caminho,externa("APROVADA",false),422);
        var incompleta=externa("RECUSADA",false);
        incompleta.remove("cpf");
        enviar(caminho,incompleta,422);
        enviar(caminho,externa("RECUSADA",false),200); enviar(caminho,externa("RECUSADA",false),409);
        login(ADMIN);
        enviar(executar,Map.of(),409);
        var detalhe=ler(os);
        assertThat(detalhe.get("situacao").asString()).isEqualTo("RECUSADA");
        var decisao=detalhe.get("propostas").get(0).get("decisao");
        assertThat(decisao.get("origem").asString()).isEqualTo("LINK");
        assertThat(decisao.get("email").asString()).isEqualTo("pessoa@example.invalid");
        assertThat(decisao.get("respondente").asString()).isEqualTo("Pessoa declarada");
        assertThat(decisao.get("cpf").asString()).isEqualTo("Documento de teste");
        assertThat(sql.queryForObject("select aceitou_termos from decisao_orcamento where versao_id=?",Boolean.class,v)).isFalse();
    }

    void fotoEChecklist(String os,String momento) throws Exception {
        enviar(os+"/checklists",Map.of("momento",momento,"item","Conferência","resposta","Verificado"),201);
        var foto=new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(2,2,BufferedImage.TYPE_INT_RGB),"png",foto);
        String limite="foto-"+UUID.randomUUID();
        String cabecalho="--"+limite+"\r\nContent-Disposition: form-data; name=\"arquivo\"; filename=\"teste.png\"\r\nContent-Type: image/png\r\n\r\n";
        var arquivo=HttpRequest.BodyPublishers.concat(HttpRequest.BodyPublishers.ofString(cabecalho),
                HttpRequest.BodyPublishers.ofByteArray(foto.toByteArray()),HttpRequest.BodyPublishers.ofString("\r\n--"+limite+"--\r\n"));
        var pedido=rota(os+"/fotos?momento="+momento).header("X-CSRF-TOKEN",ler(SESSAO+"/csrf").get("token").asString())
                .header("Content-Type","multipart/form-data; boundary="+limite).POST(arquivo).build();
        assertThat(navegador.send(pedido,HttpResponse.BodyHandlers.ofString()).statusCode()).isEqualTo(201);
    }

    @Test
    void adicionaisEvidenciasRelatorioEPainelAposEntrega() throws Exception {
        login(ADMIN);
        var os=abrirOs();
        fotoEChecklist(os,"ENTRADA");
        int s=servico(), p=peca();
        int inicial=propor(os,List.of(linha("SERVICO",s,5),linha("PECA",p,7)));
        decidir(os,inicial,"APROVADA");
        enviar(execucao(os,inicial,"SERVICO"),Map.of(),200);
        enviar(os+"/conclusao",Map.of(),409);
        enviar(execucao(os,inicial,"PECA"),uso(0,true),200);
        fotoEChecklist(os,"EXECUCAO");
        int adicional=propor(os,List.of(linha("PECA",p,11),linha("SERVICO",s,13)));
        String uso=execucao(os,adicional,"PECA");
        enviar(uso,uso(-1,true),409); enviar(os+"/conclusao",Map.of(),409);
        decidir(os,adicional,"APROVADA");
        enviar(uso,uso(-1,true),200); enviar(uso,uso(-1,true),200);
        enviar(execucao(os,adicional,"SERVICO"),Map.of(),200);
        int recusado=propor(os,List.of(linha("SERVICO",s,50)));
        decidir(os,recusado,"RECUSADA");
        enviar(execucao(os,recusado,"SERVICO"),Map.of(),409);
        assertThat(ler(os).get("totalAprovado").asInt()).isEqualTo(36);
        assertThat(historico(p).size()).isEqualTo(2);
        enviar(os+"/conclusao",Map.of(),200);
        fotoEChecklist(os,"ENTREGA");
        var evidencias=ler(os+"/evidencias");
        for(var tipo:List.of("fotos","itens")){
            var dados=evidencias.get(tipo);
            assertThat(dados.size()).isEqualTo(3);
            var momentos=new ArrayList<String>();
            for(var item:dados) {
                momentos.add(item.get("momento").asString());
                assertThat(item.get("data").asString()).isNotBlank();
                assertThat(item.get("autor").asString()).isNotBlank();
                if(tipo.equals("fotos")){
                    var r=navegador.send(rota(os+"/fotos/"+item.get("id").asInt()).GET().build(),HttpResponse.BodyHandlers.ofByteArray());
                    assertThat(r.headers().firstValue("Content-Type")).contains("image/png");
                    assertThat(ImageIO.read(new java.io.ByteArrayInputStream(r.body())).getWidth()).isEqualTo(2);
                }else assertThat(item.get("resposta").asString()).isEqualTo("Verificado");
            }
            assertThat(momentos).containsExactly("ENTRADA","EXECUCAO","ENTREGA");
        }
        String numero=ler(os).get("numero").asString();
        sql.update("insert into usuario(email,nome,senha_hash,perfil,ativo) values(?,?,?,'EXIBICAO',true)",
                "painel@example.invalid","TV",senhas.encode(SENHA));
        login("painel@example.invalid");
        var ativos=ler(API+"recepcao/painel");
        assertThat(ativos.toString()).contains("\"numero\":\""+numero+"\"");
        for(var item:ativos) assertThat(item.propertyNames()).containsExactlyInAnyOrder("numero","modelo","etapa");
        login(ADMIN);
        enviar(os+"/entrega",Map.of(),200);
        sql.update("update ordem_servico set conclusao='2020-07-01 23:59:59-03'::timestamptz where numero=?",numero);
        var rel=ler(API+"relatorios/os?inicio=2020-07-01&fim=2020-07-01");
        assertThat(rel.get("registros").size()).isOne();
        var item=rel.get("registros").get(0);
        assertThat(item.get("numero").asString()).isEqualTo(numero);
        assertThat(item.get("pecas").asInt()).isEqualTo(18);
        assertThat(item.get("servicos").asInt()).isEqualTo(18);
        assertThat(rel.get("total").asInt()).isEqualTo(36);
        login("painel@example.invalid");
        for(var ativo:ler(API+"recepcao/painel"))assertThat(ativo.get("numero").asString()).isNotEqualTo(numero);
    }

    java.net.http.HttpResponse<String> alterar(String metodo,String caminho,Object corpo) throws Exception {
        var token=ler(SESSAO+"/csrf").get("token").asString();
        return navegador.send(rota(caminho).header("X-CSRF-TOKEN",token).header("Content-Type","application/json")
            .method(metodo,HttpRequest.BodyPublishers.ofString(json.writeValueAsString(corpo))).build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test void placaUnicaSomenteEntreAtivos() throws Exception {
        login(ADMIN);
        int c=criar("clientes",Map.of("nome","Cliente placa"));
        var carro=new HashMap<String,Object>(Map.of("clienteId",c,"placa","ABC-9090","tipo","Carro","modelo","Teste"));
        int id=criar("veiculos",carro);
        carro.put("placa","abc9090");
        assertThat(enviar(API+"veiculos",carro,409).get("mensagem").asString()).isEqualTo("Já existe um veículo ativo com esta placa.");
        carro.put("placa","XYZ9090");
        int outro=criar("veiculos",carro);
        assertThat(alterar("PUT",API+"veiculos/"+outro,Map.of("placa","ABC9090","tipo","Carro","modelo","Teste")).statusCode()).isEqualTo(409);
        assertThat(alterar("DELETE",API+"veiculos/"+id,null).statusCode()).isEqualTo(204);
        carro.put("placa","ABC9090");
        assertThat(criar("veiculos",carro)).isNotEqualTo(id);
    }


    @Test void administracaoExigePerfilEPreservaUltimoAdministrador() throws Exception {
        int id=sql.queryForObject("select id from usuario where email=?",Integer.class,ADMIN);
        String rota=API+"usuarios";
        var dados=new HashMap<String,Object>(Map.of("nome","Administrador","email",ADMIN,"perfil","ADMINISTRADOR","ativo",false));
        for(String perfil:List.of("mecanico","atendente")){
            login(perfil+"@example.invalid");
            enviar(rota,dados,403);
            assertThat(alterar("PUT",rota+"/"+id,dados).statusCode()).isEqualTo(403);
        }
        login(ADMIN);
        assertThat(alterar("PUT",rota+"/"+id,dados).statusCode()).isEqualTo(409);
        dados.put("ativo",true); dados.put("perfil","ATENDENTE");
        assertThat(alterar("PUT",rota+"/"+id,dados).statusCode()).isEqualTo(409);
        var segundo=new HashMap<>(dados);
        segundo.put("perfil","ADMINISTRADOR"); segundo.put("email","segundo@example.invalid"); segundo.put("senha",SENHA);
        int outro=criar("usuarios",segundo);
        segundo.put("ativo",false);
        assertThat(alterar("PUT",rota+"/"+outro,segundo).statusCode()).isEqualTo(204);
    }


    @Test void limitaValidadeEHorarioDaDecisao() throws Exception {
        login(ADMIN);
        String os=abrirOs();
        String proposta=os+"/propostas/"+propor(os,List.of(linha("SERVICO",servico(),5)));
        enviar(proposta+"/links",Map.of("validadeHoras",721),422);
        enviar(proposta+"/links",Map.of("validadeHoras",720),200);
        var resposta=new HashMap<>(manual("APROVADA"));
        resposta.put("respondidaEm",java.time.OffsetDateTime.now().plusMinutes(10).toString());
        enviar(proposta+"/decisao",resposta,422);
        resposta.put("respondidaEm",java.time.OffsetDateTime.now().plusMinutes(4).toString());
        enviar(proposta+"/decisao",resposta,200);
    }


    @Test void catalogoDePecasRespeitaPerfil() throws Exception {
        login(ADMIN);
        peca();
        for(String email:List.of(ADMIN,"atendente@example.invalid","mecanico@example.invalid")){
            login(email);
            var campos=ler(API+"pecas").get(0).propertyNames();
            if(email.startsWith("mecanico")) assertThat(campos).containsExactlyInAnyOrder("id","codigo","descricao","unidade");
            else assertThat(campos).contains("custoCadastro","precoVenda");
        }
    }


    @Test void exclusaoPreservaOsETitularidade() throws Exception {
        login(ADMIN);
        String os=abrirOs();
        int id=ler(os).get("veiculoId").asInt();
        String rota=API+"veiculos/"+id;
        assertThat(alterar("PUT",rota,Map.of("placa","HIS9080","modelo","Novo modelo","tipo","Carro")).statusCode()).isEqualTo(204);
        assertThat(ler(os).get("modelo").asString()).isEqualTo("Novo modelo");
        assertThat(alterar("DELETE",rota,null).statusCode()).isEqualTo(204);
        for(var carro:ler(API+"veiculos")) assertThat(carro.get("id").asInt()).isNotEqualTo(id);
        enviar(API+"os",Map.of("veiculoId",id,"queixa","Nova","quilometragem",1),404);
        var historico=ler(rota+"/historico");
        assertThat(historico.get("titulares").size()).isOne();
        assertThat(historico.get("ordens").get(0).get("id").asInt()).isEqualTo(ler(os).get("id").asInt());
    }

    @Test void editarClienteValidaDadosEIdentificador() throws Exception {
        login(ADMIN);
        String rota=CLIENTES+"/"+criar("clientes",Map.of("nome","Antes"));
        assertThat(alterar("PUT",rota,Map.of("nome","Depois")).statusCode()).isEqualTo(200);
        assertThat(ler(rota).get("nome").asString()).isEqualTo("Depois");
        assertThat(alterar("PUT",rota,Map.of()).statusCode()).isEqualTo(422);
        assertThat(alterar("PUT",CLIENTES+"/-1",Map.of("nome","Ausente")).statusCode()).isEqualTo(404);
    }

    @Test void atualizarOficinaExigeAdministrador() throws Exception {
        var dados=Map.of("nome","Oficina de teste","cnpj","12345678000190");
        for(String email:List.of("atendente@example.invalid","mecanico@example.invalid",ADMIN)){
            login(email);
            assertThat(alterar("PUT",API+"oficina",dados).statusCode()).isEqualTo(email.equals(ADMIN)?204:403);
        }
    }

}
