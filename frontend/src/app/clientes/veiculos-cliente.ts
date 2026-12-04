import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { OficinaApi } from '../oficina-api';
import { Operacao } from '../ordens/modelos';

interface Veiculo {id:number; placa:string; modelo:string; tipo:string}
@Component({selector:'app-veiculos-cliente', imports:[FormsModule],template:`
  <section class="cartao ficha"><h2>Veículos do cliente</h2>
    @if(acao.erro()){<p role="alert" class="erro">{{acao.erro()}}</p>}
    @for(v of veiculos();track v.id){<p><strong>{{v.placa}}</strong> · {{v.modelo}} · {{v.tipo}}</p>}
    @empty{@if(!acao.ocupado() && !acao.erro()){<p>Nenhum veículo vinculado.</p>}}
    @if(!formulario){<button (click)="formulario=true">Cadastrar veículo deste cliente</button>}
    @else{<form (ngSubmit)="salvar()" #form="ngForm">
      <label>Placa<input name="placa" required [(ngModel)]="dados.placa"></label>
      <label>Modelo<input name="modelo" required [(ngModel)]="dados.modelo"></label>
      <label>Tipo<input name="tipo" required [(ngModel)]="dados.tipo"></label>
      <div class="acoes"><button class="primario" [disabled]="form.invalid || acao.ocupado()">Salvar e vincular veículo</button>
      <button type="button" (click)="formulario=false">Cancelar</button></div></form>}
  </section>`})
export class VeiculosCliente implements OnInit {
  @Input({required:true}) clienteId!:number;
  private api=inject(OficinaApi);
  acao=new Operacao(); formulario=false;
  dados={placa:'',modelo:'',tipo:''};
  veiculos=signal<Veiculo[]>([]);
  ngOnInit(){return this.acao.executar(()=>this.carregar());}
  private async carregar(){this.veiculos.set(await this.api.get('/veiculos?clienteId='+this.clienteId));}
  salvar(){return this.acao.executar(async()=>{
    await this.api.post('/veiculos',{...this.dados,clienteId:this.clienteId});
    this.formulario=false;this.dados={placa:'',modelo:'',tipo:''};await this.carregar();
  });}
}
