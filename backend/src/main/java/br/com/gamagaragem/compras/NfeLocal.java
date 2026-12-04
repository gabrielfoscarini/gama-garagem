package br.com.gamagaragem.compras;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;
import org.xml.sax.helpers.DefaultHandler;
import static br.com.gamagaragem.compras.ValidacaoCompra.*;

final class NfeLocal {
    static final int LIMITE = 2 * 1024 * 1024;
    private static final String NS = "http://www.portalfiscal.inf.br/nfe";
    record Linha(String codigo, String descricao, String unidade, BigDecimal quantidade, BigDecimal custo) {}
    record Nota(String chave, String numero, String serie, LocalDate data, String emitente, String documento,
                String destinatario, String cnpjDestinatario, List<Linha> itens) {}

    static Nota ler(byte[] arquivo) {
        try {
            var fabrica=DocumentBuilderFactory.newInstance();
            fabrica.setNamespaceAware(true);
            fabrica.setXIncludeAware(false);
            fabrica.setExpandEntityReferences(false);
            fabrica.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING,true);
            fabrica.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true);
            fabrica.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD,"");
            fabrica.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA,"");
            var parser=fabrica.newDocumentBuilder();
            parser.setErrorHandler(new DefaultHandler());
            Element raiz=parser.parse(new ByteArrayInputStream(arquivo)).getDocumentElement();
            Element nfe="nfeProc".equals(raiz.getLocalName()) ? campo(raiz,"NFe") : raiz;
            if (!"NFe".equals(nfe.getLocalName()) || !NS.equals(nfe.getNamespaceURI())) throw new IllegalArgumentException();
            Element info=campo(nfe,"infNFe"), ide=campo(info,"ide"), emit=campo(info,"emit"), dest=campo(info,"dest");
            String id=info.getAttribute("Id");
            if (!id.matches("NFe[0-9]{44}")) throw invalido("A chave da NF-e deve conter 44 dígitos.");
            if (!"55".equals(texto(ide,"mod"))) throw invalido("Selecione uma NF-e de mercadorias, modelo 55.");
            String chave=id.substring(3);
            if (!digitoCorreto(chave)) throw invalido("O dígito verificador da chave da NF-e é inválido.");
            List<Linha> itens=new ArrayList<>();
            for (Element det : filhos(info,"det")) {
                Element prod=campo(det,"prod");
                var linha=new Linha(texto(prod,"cProd"),texto(prod,"xProd"),texto(prod,"uCom"),
                    new BigDecimal(texto(prod,"qCom")),new BigDecimal(texto(prod,"vUnCom")));
                quantidade(linha.quantidade());
                custo(linha.custo());
                itens.add(linha);
            }
            if (itens.isEmpty()) throw invalido("A NF-e não contém itens.");
            String emissao=opcional(ide,"dhEmi");
            if (emissao.isEmpty()) emissao=texto(ide,"dEmi");
            String documento=opcional(emit,"CNPJ");
            if (documento.isEmpty()) documento=texto(emit,"CPF");
            return new Nota(chave,texto(ide,"nNF"),texto(ide,"serie"),LocalDate.parse(emissao.substring(0,10)),
                texto(emit,"xNome"),documento,opcional(dest,"xNome"),texto(dest,"CNPJ"),List.copyOf(itens));
        } catch (org.springframework.web.server.ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw invalido("Confira o formato do arquivo e selecione um XML de NF-e com identificação, emitente, destinatário e itens.");
        }
    }

    private static boolean digitoCorreto(String chave) {
        int soma=0, peso=2;
        for (int i=42;i>=0;i--) {
            soma+=(chave.charAt(i)-'0')*peso;
            peso = peso == 9 ? 2 : peso+1;
        }
        int resto=soma%11;
        return chave.charAt(43)-'0' == (resto<2 ? 0 : 11-resto);
    }

    private static List<Element> filhos(Element pai,String nome) {
        List<Element> elementos=new ArrayList<>();
        for (Node n=pai.getFirstChild();n!=null;n=n.getNextSibling())
            if (n instanceof Element e && nome.equals(e.getLocalName()) && NS.equals(e.getNamespaceURI())) elementos.add(e);
        return elementos;
    }
    private static Element campo(Element pai,String nome) {
        var encontrados=filhos(pai,nome);
        if (encontrados.size()!=1) throw new IllegalArgumentException();
        return encontrados.getFirst();
    }
    private static String texto(Element pai,String nome) {
        String valor=campo(pai,nome).getTextContent().strip();
        if (valor.isEmpty()) throw new IllegalArgumentException();
        return valor;
    }
    private static String opcional(Element pai,String nome) {
        return filhos(pai,nome).isEmpty() ? "" : texto(pai,nome);
    }
}
