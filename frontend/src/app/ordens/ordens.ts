import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { OficinaApi } from '../oficina-api';
import { Operacao, Ordem, ResumoOS, Veiculo, Peca, Servico, LinhaEntrada, Linha, Proposta, reais, instante, situacao, agoraLocal } from './modelos';

interface Evidencias { fotos:{id:number;legenda:string;momento:string;data:string;autor:string}[]; itens:{id:number;momento:string;item:string;resposta:string;autor:string}[]; }
let campos = 0;
@Component({selector:'app-ordens',imports:[FormsModule,RouterLink],templateUrl:'./ordens.html',styleUrl:'./telas.css'})
export class OrdensTela implements OnInit {
  readonly idBusca = 'busca-' + (++campos);
  @Input() modo='ordens';
  get tituloConsulta(){return this.modo==='orcamentos'?'Orçamentos':this.modo==='fechar-os'?'Fechamento de OS':'Ordens de serviço';}
  @Input() documento?: string;
  @Input() perfil=''; private api=inject(OficinaApi); acao=new Operacao(); reais=reais; instante=instante; situacao=situacao;
  lista=signal<ResumoOS[]>([]); os=signal<Ordem|null>(null); veiculos=signal<Veiculo[]>([]); pecas=signal<Peca[]>([]); servicos=signal<Servico[]>([]);
  aba=signal('lista');novo=false; veiculoId:number|null=null; queixa=''; quilometragem=0; diagnostico=''; busca='';
  painel:'DADOS'|'PECA'|'SERVICO'='DADOS'; filtroItem='';
  get tipo(): 'PECA'|'SERVICO'{return this.painel==='SERVICO'?'SERVICO':'PECA';}
  get rascunho(){return this.os()?.propostas.find(p=>p.situacao==='RASCUNHO');}
  get versoesDecididasOuEnviadas(){return this.os()?.propostas.filter(p=>p.situacao!=='RASCUNHO')??[];}
  get linhas(){return this.rascunho?.linhas??[];}
  get itensDoPainel(){const itens=this.editavel?this.linhas:(this.rascunho??this.os()?.propostas[0])?.linhas??[];return itens.filter(l=>l.tipo===this.tipo);}
  get editavel(){const o=this.os();return !!o && this.atendimento && ['ABERTA','APROVADA','EM_EXECUCAO'].includes(o.situacao) && !o.propostas.some(p=>p.situacao==='ENVIADA');}
  get catalogo(){const termo=this.filtroItem.trim().toLocaleLowerCase();return (this.tipo==='PECA'?this.pecas():this.servicos()).filter(c=>(c.descricao+' '+('codigo' in c?c.codigo:'')).toLocaleLowerCase().includes(termo));}
  trocarPainel(p:'DADOS'|'PECA'|'SERVICO'){this.painel=p;this.filtroItem='';this.catalogoId=null;this.substituiId=null;this.quantidade=1;this.preco=0;}
  catalogoId:number|null=null; quantidade=1; preco=0; substituiId:number|null=null;
  respondente=''; meio='Telefone';hora=agoraLocal(); validade=24; link=signal(''); negativo:number|null=null; versaoLink=0;
  item='';resposta='';legenda='';arquivo:File|null=null; evidencias=signal<Evidencias>({fotos:[],itens:[]});
  get atendimento(){return this.perfil!=='MECANICO';} get tecnico(){return this.perfil!=='ATENDENTE';}
  get momento(){return ({ABERTA:'ENTRADA',APROVADA:'EXECUCAO',EM_EXECUCAO:'EXECUCAO',CONCLUIDA:'ENTREGA'} as Record<string,string>)[this.os()?.situacao??''];}
  get registrarEvidencia(){return this.momento && (this.momento==='EXECUCAO'?this.tecnico:this.atendimento);}
  ngOnInit(){this.novo=this.modo==='abrir-os';return this.acao.executar(async()=>{
    if(this.documento) await this.carregarResumo(Number(this.documento));
    this.lista.set(await this.api.get('/os'));this.veiculos.set(await this.api.get('/veiculos'));this.pecas.set(await this.api.get('/pecas'));this.servicos.set(await this.api.get('/servicos'));});}
  async carregar(id:number){const o=await this.api.get<Ordem>('/os/'+id);this.os.set(o);this.diagnostico=o.diagnostico??'';this.negativo=null;
    this.evidencias.set(await this.api.get('/os/'+id+'/evidencias'));}
  atualizarAtendimento=()=>this.carregar(this.os()!.id);
  abrir(id:number){return this.acao.executar(()=>this.carregarResumo(id));}
  private async carregarResumo(id:number){await this.carregar(id);this.aba.set(this.modo==='orcamentos'?'proposta':this.modo==='fechar-os'?'execucao':'resumo');this.link.set('');this.trocarPainel('DADOS');}
  voltar(){return this.acao.executar(async()=>{this.lista.set(await this.api.get('/os'));this.aba.set('lista');this.novo=false;this.os.set(null);});}
  criar(){return this.acao.executar(async()=>{const r=await this.api.post<{id:number}>('/os',{veiculoId:this.veiculoId,queixa:this.queixa,quilometragem:this.quilometragem});
    await this.carregar(r.id);this.aba.set('resumo');this.novo=false;this.trocarPainel('DADOS');this.link.set('');this.queixa='';});}
  get caminho(){return '/os/'+this.os()!.id;}
  gravar(rota:string,corpo:unknown=null,put=false){return this.acao.executar(async()=>{try{if(put)await this.api.put(this.caminho+rota,corpo);else await this.api.post(this.caminho+rota,corpo);}
    finally{await this.carregar(this.os()!.id);}this.acao.aviso.set('Registro salvo.');});}
  escolher(){const p=this.pecas().find(p=>p.id===this.catalogoId);const s=this.servicos().find(s=>s.id===this.catalogoId);this.preco=this.tipo==='PECA'?p?.precoVenda??0:s?.valorPadrao??0;}
  adicionar(){
    if(!this.catalogoId)return;
    const item={tipo:this.tipo,catalogoId:this.catalogoId,quantidade:this.tipo==='PECA'?this.quantidade:1,precoUnitario:this.preco,substituiId:this.substituiId};
    return this.persistir([...this.linhas,item],false);
  }
  remover(item:Linha){return this.persistir(this.linhas.filter(l=>l!==item),false);}
  enviarOrcamento(){return this.persistir(this.linhas,true);}
  private persistir(itens:LinhaEntrada[],enviar:boolean){
    return this.acao.executar(async()=>{
      const id=this.os()!.id;
      const linhas=itens.map(({tipo,catalogoId,quantidade,precoUnitario,substituiId})=>({tipo,catalogoId,quantidade,precoUnitario,substituiId}));
      const linhasAnteriores=this.linhas.map(l=>l.tipo+':'+l.id);
      try{await this.api.post('/os/'+id+'/propostas',{enviar,linhas,linhasAnteriores});}
      finally{await this.carregar(id);}
      this.catalogoId=null;this.substituiId=null;this.preco=0;this.quantidade=1;
      this.acao.aviso.set(enviar?'Proposta enviada para decisão.':'Orçamento atualizado.');
    });
  }
  decidir(p:Proposta,resposta:string){return this.gravar('/propostas/'+p.id+'/decisao',{resposta,respondente:this.respondente,meio:this.meio,respondidaEm:new Date(this.hora).toISOString()});}
  gerar(p:Proposta){return this.acao.executar(async()=>{const r=await this.api.post<{caminho:string}>(this.caminho+'/propostas/'+p.id+'/links',{validadeHoras:this.validade});
    this.link.set(location.origin+r.caminho);this.versaoLink=p.id;});}
  copiar(){return this.acao.executar(async()=>{await navigator.clipboard.writeText(this.link());this.acao.aviso.set('Link copiado.');});}
  executar(l:Linha){return l.tipo==='PECA'?this.gravar('/pecas/'+l.id+'/utilizacao',{saldoAnterior:l.saldo,confirmarNegativo:this.negativo===l.id}):this.gravar('/servicos/'+l.id+'/execucao');}
  foto(){if(!this.arquivo)return;const fd=new FormData();fd.set('arquivo',this.arquivo);fd.set('momento',this.momento);fd.set('legenda',this.legenda);return this.gravar('/fotos',fd);}
}
