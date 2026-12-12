package br.com.gamagaragem.ordens;

import br.com.gamagaragem.acesso.AcessoOficina;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.OffsetDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static br.com.gamagaragem.ordens.OrdemDados.*;

@RestController
@Transactional
@RequestMapping("/api/v1")
public class Decisoes {
    private final OrdemDados dados;
    private final JdbcTemplate sql;
    private final AcessoOficina acesso;
    private final SecureRandom aleatorio=new SecureRandom();
    private static final String TERMOS="Autorizo a execução dos itens e valores desta versão do orçamento.";
    public Decisoes(JdbcTemplate sql,OrdemDados dados,AcessoOficina acesso){this.dados=dados; this.sql=sql; this.acesso=acesso;}

    @PostMapping("/os/{os}/propostas/{versao}/links")
    public Object emitir(@PathVariable int os,@PathVariable int versao,@Valid @RequestBody PedidosOs.Validade p){
        acesso.exigirAtendimento(); dados.bloquear(os); enviada(os,versao);
        byte[] bytes=new byte[32]; aleatorio.nextBytes(bytes);
        String token=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sql.update("update link_orcamento set revogado_em=now() where versao_id=? and revogado_em is null and usado_em is null",versao);
        sql.update("insert into link_orcamento(versao_id,emissor_id,token_hash,expira_em) values (?,?,?,now()+make_interval(hours=>?))",
            versao,acesso.id(),hash(token),p.validadeHoras());
        return Map.of("caminho","/orcamento/"+token);
    }
    private static String hash(String token){
        try {return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));}
        catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
    }
    @PostMapping("/os/{os}/propostas/{versao}/decisao")
    public void manual(@PathVariable int os,@PathVariable int versao,@Valid @RequestBody PedidosOs.Manual p){
        acesso.exigirAtendimento();
        if (p.respondidaEm().isAfter(OffsetDateTime.now().plusMinutes(5)))
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "A data da resposta excede a tolerância de cinco minutos no futuro.");
        String estado=dados.bloquear(os); enviada(os,versao);
        sql.update("""
            insert into decisao_orcamento(versao_id,usuario_id,resposta,origem,meio,respondente,valor_apresentado,respondida_em)
            select id,?,?,'INTERNA',?,?,total_proposto,? from versao_orcamento where id=?
            """,acesso.id(),p.resposta().name(),p.meio(),p.respondente(),p.respondidaEm(),versao);
        sql.update("update link_orcamento set revogado_em=now() where versao_id=? and revogado_em is null",versao);
        finalizar(os,versao,estado,p.resposta(),acesso.id());
    }
    private void enviada(int os,int versao){
        if(!Boolean.TRUE.equals(sql.queryForObject("select exists(select from versao_orcamento where id=? and os_id=? and situacao='ENVIADA')",
            Boolean.class,versao,os))) throw conflito("A versão não está aguardando decisão.");
    }
    private void finalizar(int os,int versao,String estado,PedidosOs.Resposta resposta,Integer autor){
        String nova=estado.equals("AGUARDANDO_APROVACAO")?resposta.name():estado;
        sql.update("update versao_orcamento set situacao=? where id=?",resposta.name(),versao);
        dados.mudarSituacao(os,nova);
        dados.evento(os,autor,versao,"DECISAO",estado,nova,resposta==PedidosOs.Resposta.APROVADA?"Proposta aprovada":"Proposta recusada",null,null);
    }
    private Map<String,Object> link(String token){
        var l=sql.queryForList("""
            select l.id,l.versao_id,v.os_id,l.usado_em is not null as usado,
              l.revogado_em is not null or l.expira_em <= clock_timestamp() as vencido
            from link_orcamento l join versao_orcamento v on v.id=l.versao_id where token_hash=?
            """,hash(token)).stream().findFirst().orElseThrow(()->ausente("Link"));
        if(Boolean.TRUE.equals(l.get("vencido"))) throw new ResponseStatusException(HttpStatus.GONE,"Link vencido ou substituído. Solicite novo envio.");
        return l;
    }
    @GetMapping("/publico/orcamentos/{token}")
    public Object consultar(@PathVariable String token){
        var l=link(token); int v=(int)l.get("versao_id");
        var p=sql.queryForMap("""
            select c.nome as oficina,o.numero as "numeroOs",a.modelo,v.numero as versao,v.tipo,
            v.total_anterior as "totalAnterior",v.total_proposto as "totalProposto"
            from versao_orcamento v join ordem_servico o on o.id=v.os_id join veiculo a on a.id=o.veiculo_id
            cross join configuracao_oficina c where v.id=?
            """,v);
        p.put("termos",TERMOS);
        p.put("linhas",sql.queryForList("""
            select x.* from versao_orcamento v cross join lateral jsonb_to_recordset(v.itens_apresentados)
            as x(tipo text,descricao text,quantidade numeric,"precoUnitario" numeric,subtotal numeric) where v.id=?
            """,v));
        p.put("decisao",sql.queryForList("select resposta,respondida_em as \"respondidaEm\" from decisao_orcamento where link_id=?",l.get("id"))
            .stream().findFirst().orElse(null));
        return p;
    }
    @PostMapping("/publico/orcamentos/{token}/decisao")
    public Object responder(@PathVariable String token,@Valid @RequestBody PedidosOs.Externa p){
        var inicial=link(token); int os=(int)inicial.get("os_id"); String estado=dados.bloquear(os);
        var l=link(token); int versao=(int)l.get("versao_id"); enviada(os,versao);
        if(p.resposta()==PedidosOs.Resposta.APROVADA && !p.aceitouTermos()) throw invalido("Aceite as condições para aprovar.");
        sql.update("""
            insert into decisao_orcamento(versao_id,link_id,resposta,origem,meio,respondente,valor_apresentado,respondida_em,
            cpf_informado,email_informado,versao_termos,aceitou_termos)
            select id,?,?,'LINK','Link',?,total_proposto,now(),?,?,'1',? from versao_orcamento where id=?
            """,l.get("id"),p.resposta().name(),p.respondente(),p.cpf(),p.email(),p.aceitouTermos(),versao);
        sql.update("update link_orcamento set usado_em=now() where id=?",l.get("id"));
        finalizar(os,versao,estado,p.resposta(),null); return consultar(token);
    }
}
