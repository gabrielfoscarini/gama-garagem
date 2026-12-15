import { Component, Input, OnChanges, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { OficinaApi } from '../oficina-api';
import { Operacao } from '../ordens/modelos';

type Valor = string | number | boolean | null;
interface Registro { [chave: string]: Valor; }
interface Campo { chave: string; titulo: string; tipo?: string; }
interface Catalogo { titulo: string; novo: string; campos: Campo[]; }
const campo=(chave:string,titulo:string,tipo='text'):Campo=>({chave,titulo,tipo});
const catalogos:Record<string,Catalogo>={
  pecas:{titulo:'Peças e produtos',novo:'Nova peça',campos:[campo('codigo','Código'),campo('descricao','Descrição'),campo('unidade','Unidade'),campo('custoCadastro','Custo (R$)','number'),campo('precoVenda','Preço de venda (R$)','number')]},
  servicos:{titulo:'Serviços',novo:'Novo serviço',campos:[campo('descricao','Descrição'),campo('valorPadrao','Valor padrão (R$)','number')]},
  fornecedores:{titulo:'Fornecedores',novo:'Novo fornecedor',campos:[campo('nome','Nome'),campo('documento','Documento'),campo('telefone','Telefone')]},
  usuarios:{titulo:'Usuários e perfis',novo:'Novo usuário',campos:[campo('nome','Nome'),campo('email','E-mail','email'),campo('perfil','Perfil','perfil'),campo('ativo','Ativo','checkbox')]},
  oficina:{titulo:'Dados da oficina',novo:'Editar oficina',campos:[campo('nome','Nome da oficina'),campo('cnpj','CNPJ')]}
};
let campos = 0;
@Component({selector:'app-cadastros',imports:[FormsModule],templateUrl:'./cadastros.html'})
export class Cadastros implements OnChanges {
  readonly idBusca = 'busca-' + (++campos);
  @Input() secao='pecas'; @Input() perfil='';
  api=inject(OficinaApi); acao=new Operacao();
  lista=signal<Registro[]>([]); editando=signal(false); id:number|null=null; form:Registro={}; busca='';
  get config(){return catalogos[this.secao];}
  get camposVisiveis(){
    return this.secao==='pecas' && this.perfil==='MECANICO'
      ? this.config.campos.filter(c=>!['precoVenda','custoCadastro'].includes(c.chave))
      : this.config.campos;
  }
  get linhas(){return this.lista().filter(r=>this.camposVisiveis.some(c=>String(r[c.chave]??'').toLocaleLowerCase().includes(this.busca.toLocaleLowerCase())));}
  ngOnChanges(){this.editando.set(false);this.lista.set([]);this.busca='';void this.acao.executar(()=>this.atualizar());}
  async atualizar(){const secao=this.secao;const data=await this.api.get<Registro|Registro[]>('/'+secao);if(this.secao===secao)this.lista.set(Array.isArray(data)?data:[data]);}
  editar(r?:Registro){this.acao.erro.set('');this.id=r?Number(r['id']):null;this.form={};
    for(const c of this.config.campos)this.form[c.chave]=r?.[c.chave]??(c.tipo==='checkbox'?true:c.tipo==='perfil'?'ATENDENTE':null);
    this.editando.set(true);}
  salvar(){return this.acao.executar(async()=>{const path='/'+this.secao;const dados={...this.form};
    if(this.secao==='oficina')await this.api.put(path,dados);else if(this.id)await this.api.put(path+'/'+this.id,dados);else await this.api.post(path,dados);
    await this.atualizar();this.editando.set(false);this.acao.aviso.set('Cadastro salvo.');});}
}
