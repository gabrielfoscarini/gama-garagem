import { Component, Input, OnChanges, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { OficinaApi, ListaClientes } from '../oficina-api';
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
  veiculos:{titulo:'Veículos',novo:'Novo veículo',campos:[campo('placa','Placa'),campo('tipo','Tipo'),campo('modelo','Modelo')]},
  usuarios:{titulo:'Usuários e perfis',novo:'Novo usuário',campos:[campo('nome','Nome'),campo('email','E-mail','email'),campo('perfil','Perfil','perfil'),campo('ativo','Ativo','checkbox')]},
  oficina:{titulo:'Dados da oficina',novo:'Editar oficina',campos:[campo('nome','Nome da oficina'),campo('cnpj','CNPJ')]}
};
@Component({selector:'app-cadastros',imports:[FormsModule,DatePipe],templateUrl:'./cadastros.html'})
export class Cadastros implements OnChanges {
  @Input() secao='pecas'; @Input() perfil='';
  api=inject(OficinaApi); acao=new Operacao();
  lista=signal<Registro[]>([]); editando=signal(false); id:number|null=null; form:Registro={}; busca='';
  historico=signal<{titulares:Registro[];ordens:Registro[]}|null>(null);
  carro:Registro={}; clientes=signal<{id:number;nome:string|null}[]>([]); termo=''; titular:number|null=null;
  get config(){return catalogos[this.secao];}
  get linhas(){return this.lista().filter(r=>this.config.campos.some(c=>String(r[c.chave]??'').toLocaleLowerCase().includes(this.busca.toLocaleLowerCase())));}
  ngOnChanges(){this.editando.set(false);this.historico.set(null);this.lista.set([]);this.busca='';void this.acao.executar(()=>this.atualizar());}
  async atualizar(){const secao=this.secao;const data=await this.api.get<Registro|Registro[]>('/'+secao);if(this.secao===secao)this.lista.set(Array.isArray(data)?data:[data]);}
  editar(r?:Registro){this.acao.erro.set('');this.id=r?Number(r['id']):null;this.form={};
    for(const c of this.config.campos)this.form[c.chave]=r?.[c.chave]??(c.tipo==='checkbox'?true:c.tipo==='perfil'?'ATENDENTE':null);
    this.editando.set(true);this.titular=null;if(this.secao==='veiculos'&&!r)void this.buscarClientes();}
  buscarClientes(){return this.acao.executar(async()=>this.clientes.set((await this.api.get<ListaClientes>('/clientes?nome='+encodeURIComponent(this.termo))).clientes));}
  salvar(){return this.acao.executar(async()=>{const path='/'+this.secao;const dados={...this.form};
    if(this.secao==='veiculos'&&!this.id)dados['clienteId']=this.titular;
    if(this.secao==='oficina')await this.api.put(path,dados);else if(this.id)await this.api.put(path+'/'+this.id,dados);else await this.api.post(path,dados);
    await this.atualizar();this.editando.set(false);this.acao.aviso.set('Cadastro salvo.');});}
  async periodos(){this.historico.set(await this.api.get('/veiculos/'+this.carro['id']+'/historico'));}
  abrirHistorico(r:Registro){return this.acao.executar(async()=>{this.carro=r;this.titular=null;await this.periodos();
    this.clientes.set((await this.api.listar('',0)).clientes);});}
  transferir(){return this.acao.executar(async()=>{await this.api.post('/veiculos/'+this.carro['id']+'/titularidades',{clienteId:this.titular});
    await this.periodos();await this.atualizar();this.titular=null;this.acao.aviso.set('Troca de proprietário registrada.');});}
}
