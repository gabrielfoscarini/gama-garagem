import { exportarExcel } from '../exportar-excel';
import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { OficinaApi } from '../oficina-api';
import { Operacao, reais, instante, dataLocal, quantidade } from '../ordens/modelos';

interface Peca {id:number;descricao:string;codigo:string;unidade:string;custoCadastro:number;saldo:number}
interface Compra {id:number;fornecedor:string;data:string;total:number;situacao:string;revisao:number;fornecedorId:number}
interface Item {pecaId:number;quantidade:number;custo:number;descricao?:string;saldo?:number}
interface ItemRecebimento extends Item {id:number;recebida:number}
interface Movimento {compraId:number|null;osId:number|null;numeroOs:string|null;confirmador:string|null;id:number;origem:string;direcao:string;quantidade:number;saldoAnterior:number;saldoPosterior:number;responsavel:string;data:string;motivo:string}
interface Previa {id:string;fornecedorId:number|null;nota:{emitente:string;destinatario:string;chave:string;itens:{codigo:string;descricao:string;unidade:string;quantidade:number;custo:number}[]}}
interface Relatorio {itens:{compraId:number;fornecedor:string;descricao:string;quantidade:number;custo:number;subtotal:number;recebimento:string}[];total:number}
@Component({selector:'app-compras',imports:[FormsModule,RouterLink],templateUrl:'./compras.html'})
export class ComprasTela implements OnInit {
  @Input() documento?: string;
  @Input() secao='compras'; @Input() perfil=''; api=inject(OficinaApi);acao=new Operacao();reais=reais;instante=instante;quantidade=quantidade;
  compras=signal<Compra[]>([]);pecas=signal<Peca[]>([]);fornecedores=signal<{id:number;nome:string}[]>([]);
  detalhe=signal<{compra:Compra;itens:ItemRecebimento[]}|null>(null);vista=signal('lista');selecionada=signal<Peca|null>(null);
  movimentos=signal<Movimento[]>([]);relatorio=signal<Relatorio|null>(null);previa=signal<Previa|null>(null);
  inicio=dataLocal(new Date());fim=this.inicio;data=this.inicio;fornecedorId:number|null=null;itens:Item[]=[];pecaId:number|null=null;qtd=1;custo=0;
  sentido='ENTRADA';origem='AJUSTE';motivo='';confirmado=false;chave=crypto.randomUUID();associacoes:number[]=[];busca='';
  ngOnInit(){return this.acao.executar(async()=>{
    if(this.secao==='compras' && this.documento) await this.carregarDetalhe(Number(this.documento));
    await this.carregar();
  });}
  async carregar(){
    if(this.secao==='estoque')this.pecas.set(await this.api.get('/estoque'));
    if(this.secao==='recebimentos'){this.compras.set((await this.api.get<Compra[]>('/compras')).filter(c=>c.situacao!=='RECEBIDA'));}
    if(this.secao==='compras'){this.compras.set(await this.api.get('/compras'));this.pecas.set(await this.api.get('/pecas'));this.fornecedores.set(await this.api.get('/fornecedores'));}
  }
  quantidades:Record<number,number|null>={};
  private async carregarDetalhe(id:number){this.detalhe.set(await this.api.get('/compras/'+id));this.quantidades={};this.vista.set('detalhe');}
  abrir(id:number){return this.acao.executar(()=>this.carregarDetalhe(id));}
  nova(){this.detalhe.set(null);this.itens=[];this.fornecedorId=null;this.data=dataLocal(new Date());this.vista.set('form');}
  editar(){const d=this.detalhe()!;this.itens=d.itens.map(i=>({pecaId:i.pecaId,quantidade:i.quantidade,custo:i.custo}));this.data=d.compra.data;this.fornecedorId=d.compra.fornecedorId;this.vista.set('form');}
  adicionar(){if(!this.pecaId||!(this.qtd>0)||this.custo<0)return;this.itens.push({pecaId:this.pecaId,quantidade:this.qtd,custo:this.custo});}
  nome(id:number){return this.pecas().find(p=>p.id===id)?.descricao;}
  salvar(){return this.acao.executar(async()=>{const c=this.detalhe()?.compra;const pedido={data:this.data,fornecedorId:this.fornecedorId,itens:this.itens,revisao:c?.revisao};
    if(c)await this.api.put('/compras/'+c.id,pedido);else await this.api.post('/compras',pedido);
    await this.carregar();this.vista.set('lista');this.acao.aviso.set('Compra registrada para conferência.');});}
  receber(parcial=false){return this.acao.executar(async()=>{const c=this.detalhe()!.compra;await this.api.post('/compras/'+c.id+'/recebimento',{revisao:c.revisao,...(parcial?{quantidades:Object.fromEntries(Object.entries(this.quantidades).filter(([,v])=>v!=null && v!==0))}:{})});await this.carregar();this.vista.set('lista');this.acao.aviso.set('Entrada registrada no estoque.');});}
  arquivo(ev:Event){const file=(ev.target as HTMLInputElement).files?.[0];if(file)void this.acao.executar(async()=>{
    this.previa.set(null);const p=await this.api.post<Previa>('/compras/importacoes-xml',file);this.previa.set(p);this.fornecedorId=p.fornecedorId;this.associacoes=[];});}
  importar(){return this.acao.executar(async()=>{await this.api.post('/compras/importacoes-xml/confirmar',{previa:this.previa()!.id,fornecedorId:this.fornecedorId,pecas:this.associacoes});await this.carregar();this.vista.set('lista');});}
  historico(p:Peca){return this.acao.executar(async()=>{const movimentos=await this.api.get<Movimento[]>('/estoque/'+p.id);this.movimentos.set(movimentos);this.selecionada.set(p);this.origem='AJUSTE';this.qtd=1;this.motivo='';this.confirmado=false;this.chave=crypto.randomUUID();});}
  previsto(){return (this.selecionada()?.saldo??0)+(this.sentido==='SAIDA'?-1:1)*this.qtd;}
  ajustar(){return this.acao.executar(async()=>{const p=this.selecionada()!;try{await this.api.post('/estoque/ajustes',{pecaId:p.id,origem:this.origem,direcao:this.sentido,quantidade:this.qtd,saldoAnterior:p.saldo,motivo:this.motivo,confirmarNegativo:this.confirmado,chaveOperacao:this.chave});}
    catch(err){await this.carregar();this.selecionada.set(this.pecas().find(x=>x.id===p.id)??null);this.confirmado=false;throw err;}
    await this.carregar();this.selecionada.set(null);this.acao.aviso.set('Movimento registrado.');});}
  exportar(r:Relatorio){return this.acao.executar(()=>exportarExcel('Compras recebidas',['Compra','Data de recebimento','Fornecedor','Peça','Quantidade','Custo unitário','Subtotal'],r.itens.map(i=>[i.compraId,instante(i.recebimento),i.fornecedor,i.descricao,i.quantidade,i.custo,i.subtotal]),r.total));}
  consultar(){return this.acao.executar(async()=>this.relatorio.set(await this.api.get('/relatorios/compras?inicio='+this.inicio+'&fim='+this.fim)));}
}
