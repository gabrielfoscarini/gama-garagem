import { DatePipe } from '@angular/common';
import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { OficinaApi } from '../oficina-api';
import { Operacao } from '../ordens/modelos';

interface Veiculo { id: number; placa: string; modelo: string; tipo: string; }
interface Historico { titulares: Record<string,string|null>[]; ordens: Record<string,string|null>[]; }
interface ClienteBusca { id: number; nome: string | null; }
@Component({selector:'app-veiculos-cliente', imports:[FormsModule, DatePipe],template:`
  <section class="cartao ficha"><h2>Veículos do cliente</h2>
    @if(acao.erro()){<p role="alert" class="erro">{{acao.erro()}}</p>}
    @if(acao.aviso()){<p role="status" class="sucesso">{{acao.aviso()}}</p>}
    @for(v of veiculos();track v.id){<div class="veiculo-linha">
      <div class="veiculo-identidade"><span class="placa">{{v.placa}}</span>
        <span class="veiculo-modelo"><strong>{{v.modelo}}</strong><small>{{v.tipo}}</small></span></div>
      <div class="acoes veiculo-acoes"><button type="button" (click)="abrirHistorico(v)" [disabled]="acao.ocupado()">Histórico</button>
      <button type="button" (click)="editar(v)">Editar</button>
      <button type="button" (click)="iniciarTransferencia(v)">Transferir</button>
      <button type="button" (click)="exclusao=v">Excluir</button></div></div>}
    @empty{@if(!acao.ocupado() && !acao.erro()){<p>Nenhum veículo vinculado.</p>}}
    @if(historico(); as h){<h3>Histórico · {{h.placa}}</h3><section class="cartao"><h2>Titularidades do veículo</h2><table><tr><th>Titular</th><th>Desde</th><th>Até</th><th>Registrado por</th></tr>
@for(r of h.titulares;track r['id']){<tr><td>{{r['nomeCliente'] || 'Cliente #'+r['clienteId']}}</td><td>{{''+r['inicio']|date:'dd/MM/yyyy HH:mm'}}</td><td>{{r['fim']?(''+r['fim']|date:'dd/MM/yyyy HH:mm'):'Em aberto'}}</td><td>{{r['responsavel']}}</td></tr>}</table></section>
<section class="cartao"><h2>Atendimentos deste veículo</h2>@for(r of h.ordens;track r['id']){<p>OS #{{r['numero']}} · {{r['nomeCliente']}} · {{r['situacao']}}</p>}@empty{<p>Nenhum atendimento registrado.</p>}</section>
<button (click)="historico.set(null)">Fechar histórico</button>}
    @if(exclusao; as v){<div class="cartao ficha"><p>Excluir {{v.placa}} do cadastro? O histórico de atendimentos será preservado.</p>
      <div class="acoes"><button type="button" class="secundario" (click)="excluir(v)">Confirmar exclusão</button><button type="button" (click)="exclusao=null">Cancelar</button></div></div>}
    @if(transferencia; as v){<form class="cartao ficha" (ngSubmit)="transferir(v)">
      <h3>Transferir {{v.placa}}</h3><label>Buscar novo titular<input name="buscaCliente" [(ngModel)]="buscaCliente"></label>
      <button type="button" (click)="buscarClientes()">Buscar clientes</button>
      <label>Novo titular<select name="novoTitular" required [(ngModel)]="novoTitular"><option [ngValue]="null">Selecione</option>
      @for(c of clientes();track c.id){<option [ngValue]="c.id">{{c.nome || 'Cliente sem nome'}} (#{{c.id}})</option>}</select></label>
      <div class="acoes"><button class="primario" [disabled]="!novoTitular || acao.ocupado()">Transferir veículo</button><button type="button" (click)="transferencia=null">Cancelar</button></div></form>}
    @if(!formulario && !transferencia){<button type="button" (click)="novo()">Cadastrar veículo</button>}
    @if(formulario){<form (ngSubmit)="salvar()" #form="ngForm"><h3>{{editandoId ? 'Editar veículo' : 'Novo veículo'}}</h3>
      <label>Placa<input name="placa" required [(ngModel)]="dados.placa"></label>
      <label>Modelo<input name="modelo" required [(ngModel)]="dados.modelo"></label>
      <label>Tipo<input name="tipo" required [(ngModel)]="dados.tipo"></label>
      <div class="acoes"><button class="primario" [disabled]="form.invalid || acao.ocupado()">Salvar veículo</button>
      <button type="button" (click)="formulario=false">Cancelar</button></div></form>}
  </section>`})
export class VeiculosCliente implements OnInit {
  @Input({required:true}) clienteId!:number;
  private api=inject(OficinaApi);
  acao=new Operacao(); formulario=false; editandoId:number|null=null;
  transferencia:Veiculo|null=null; exclusao:Veiculo|null=null;
  buscaCliente=''; novoTitular:number|null=null;
  dados={placa:'',modelo:'',tipo:''};
  veiculos=signal<Veiculo[]>([]); clientes=signal<ClienteBusca[]>([]);
  historico = signal<(Historico & {placa:string}) | null>(null);
  abrirHistorico(v:Veiculo) {
    return this.acao.executar(async () => {
      this.historico.set(null);
      const dados = await this.api.get<Historico>('/veiculos/'+v.id+'/historico');
      this.historico.set({...dados, placa:v.placa});
    });
  }
  ngOnInit(){return this.acao.executar(()=>this.carregar());}
  private async carregar(){this.historico.set(null);this.veiculos.set(await this.api.get('/veiculos?clienteId='+this.clienteId));}
  novo(){this.editandoId=null;this.dados={placa:'',modelo:'',tipo:''};this.formulario=true;}
  editar(v:Veiculo){this.editandoId=v.id;this.dados={placa:v.placa,modelo:v.modelo,tipo:v.tipo};this.formulario=true;}
  salvar(){return this.acao.executar(async()=>{
    if(this.editandoId) await this.api.put('/veiculos/'+this.editandoId,this.dados);
    else await this.api.post('/veiculos',{...this.dados,clienteId:this.clienteId});
    this.formulario=false;await this.carregar();this.acao.aviso.set('Veículo salvo.');
  });}
  iniciarTransferencia(v:Veiculo){this.transferencia=v;this.formulario=false;this.novoTitular=null;this.clientes.set([]);this.buscaCliente='';}
  buscarClientes(){return this.acao.executar(async()=>{const lista=await this.api.listar(this.buscaCliente,0);
    this.clientes.set(lista.clientes.filter(c=>c.id!==this.clienteId));});}
  transferir(v:Veiculo){if(!this.novoTitular)return;return this.acao.executar(async()=>{
    await this.api.post('/veiculos/'+v.id+'/titularidades',{clienteId:this.novoTitular});
    this.transferencia=null;await this.carregar();this.acao.aviso.set('Veículo transferido para o novo titular.');
  });}
  excluir(v:Veiculo){return this.acao.executar(async()=>{await this.api.delete('/veiculos/'+v.id);
    this.exclusao=null;await this.carregar();this.acao.aviso.set('Veículo excluído do cadastro. O histórico foi preservado.');});}
}
