package br.com.gamagaragem.ordens;

import br.com.gamagaragem.acesso.AcessoOficina;
import java.util.*;
import java.io.*;
import javax.imageio.ImageIO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import static br.com.gamagaragem.ordens.OrdemDados.*;

@RestController
@RequestMapping("/api/v1/os/{os}")
public class Evidencias {
    private final OrdemDados dados;
    private final JdbcTemplate sql;
    private final AcessoOficina acesso;
    public Evidencias(JdbcTemplate sql,OrdemDados dados,AcessoOficina acesso){this.dados=dados;this.sql=sql;this.acesso=acesso;}
    private void etapa(int os,String momento){
        String estado=dados.bloquear(os);
        if("EXECUCAO".equals(momento))acesso.exigirOperacional();else acesso.exigirAtendimento();
        boolean permitido=switch(momento){
            case "ENTRADA" -> estado.equals("ABERTA");
            case "EXECUCAO" -> Set.of("APROVADA","EM_EXECUCAO").contains(estado);
            case "ENTREGA" -> estado.equals("CONCLUIDA"); default -> false;};
        if(!permitido)throw conflito("O momento informado não corresponde à etapa atual da OS.");
    }
    @GetMapping("/evidencias") public Object listar(@PathVariable int os){
        acesso.exigirEquipe();
        var fotos=sql.queryForList("select e.id,e.momento,e.data,e.legenda,u.nome as autor from evidencia_os e join usuario u on u.id=e.usuario_id where os_id=? order by e.id",os);
        var itens=sql.queryForList("select c.id,c.momento,c.data,c.item,c.resposta,u.nome as autor from checklist_os c join usuario u on u.id=c.usuario_id where os_id=? order by c.id",os);
        return Map.of("fotos",fotos,"itens",itens);
    }
    public record Item(@NotBlank String momento,@NotBlank String item,@NotBlank String resposta){}
    @PostMapping("/checklists") @Transactional @ResponseStatus(HttpStatus.CREATED)
    public void registrar(@PathVariable int os,@Valid @RequestBody Item item){
        etapa(os,item.momento());
        sql.update("insert into checklist_os(os_id,usuario_id,momento,item,resposta) values(?,?,?,?,?)",os,acesso.id(),item.momento(),item.item(),item.resposta());
    }
    @PostMapping("/fotos") @Transactional @ResponseStatus(HttpStatus.CREATED)
    public void foto(@PathVariable int os,@RequestParam String momento,@RequestParam(defaultValue="") String legenda,@RequestParam MultipartFile arquivo) throws IOException {
        etapa(os,momento);
        if(arquivo.isEmpty()||arquivo.getSize()>5*1024*1024)throw invalido("Selecione uma foto JPEG ou PNG de até 5 MB.");
        byte[] bytes=arquivo.getBytes();
        try(var stream=ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))){
            var leitores=ImageIO.getImageReaders(stream);
            if(!leitores.hasNext())throw invalido("Formato de foto inválido.");
            var leitor=leitores.next();
            try{
                leitor.setInput(stream);
                String formato=leitor.getFormatName().toLowerCase(Locale.ROOT);
                if(!Set.of("jpeg","png").contains(formato)||(long)leitor.getWidth(0)*leitor.getHeight(0)>20000000L)throw invalido("Use JPEG ou PNG com até 20 megapixels.");
                // Regrava os pixels e elimina metadados pessoais, como localização da câmera.
                var limpo=new ByteArrayOutputStream();
                ImageIO.write(leitor.read(0),formato,limpo);
                sql.update("insert into evidencia_os(os_id,usuario_id,momento,legenda,tipo,arquivo) values(?,?,?,?,?,?)",os,acesso.id(),momento,legenda,"image/"+formato,limpo.toByteArray());
            } finally {leitor.dispose();}
        }catch(IOException e){throw invalido("Não foi possível ler a fotografia.");}
    }
    @GetMapping("/fotos/{id}") public ResponseEntity<byte[]> imagem(@PathVariable int os,@PathVariable int id){
        acesso.exigirEquipe();
        var linhas=sql.query("select tipo,arquivo from evidencia_os where id=? and os_id=?",
            (rs,n)->ResponseEntity.ok().contentType(MediaType.parseMediaType(rs.getString(1))).cacheControl(CacheControl.noStore()).body(rs.getBytes(2)),id,os);
        return linhas.stream().findFirst().orElseThrow(()->ausente("Foto"));
    }
}
