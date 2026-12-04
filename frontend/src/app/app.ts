import { Component, Input, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { Cadastros } from './cadastros/cadastros';
import { OrdensTela } from './ordens/ordens';
import { RelatorioOS } from './ordens/relatorio';
import { PainelRecepcao } from './ordens/painel-recepcao';
import { ComprasTela } from './compras/compras';
import { FormsModule } from '@angular/forms';
import { ClientesTela } from './clientes/clientes';
import { OficinaApi, Sessao, mensagemErro } from './oficina-api';

@Component({
  selector: 'app-root',
  imports: [FormsModule, RouterLink, ClientesTela, Cadastros, OrdensTela, RelatorioOS, ComprasTela, PainelRecepcao],
  templateUrl: './app.html'
})
export class App implements OnInit {
  @Input() documento?: string;
  @Input() secao = '';
  readonly links = [
    ['ordens','Ordens de serviço','ATM'],['clientes','Clientes','AT'],['veiculos','Veículos','AT'],
    ['pecas','Peças e produtos','ATM'],['servicos','Serviços','ATM'],['fornecedores','Fornecedores','ATM'],
    ['compras','Compras','AT'],['estoque','Estoque','ATM'],['relatorio-compras','Compras recebidas','AT'],
    ['relatorio-os','OS concluídas','AT'],['oficina','Dados da oficina','A'],['usuarios','Usuários e perfis','A']
  ];
  get permitidos() {
    const papel=this.sessao()?.perfil;
    const letra=papel==='ADMINISTRADOR'?'A':papel==='ATENDENTE'?'T':papel==='MECANICO'?'M':'X';
    return this.links.filter(l=>l[2].includes(letra));
  }
  get atual(){ return this.secao || (this.sessao()?.perfil==='MECANICO'?'ordens':'clientes'); }
  get permitido(){return this.permitidos.some(l=>l[0]===this.atual);}
  private readonly api = inject(OficinaApi);
  readonly sessao = signal<Sessao | null>(null);
  readonly ocupado = signal(false);
  readonly inicializando = signal(true);
  readonly aviso = signal('');
  email = '';
  senha = '';

  async ngOnInit() {
    try { this.sessao.set(await this.api.sessao()); }
    catch (erro) {
      if (!(erro instanceof HttpErrorResponse && erro.status === 401)) this.aviso.set(mensagemErro(erro));
    } finally { this.inicializando.set(false); }
  }

  async entrar() {
    if (this.ocupado()) return;
    this.ocupado.set(true);
    this.aviso.set('');
    try {
      this.sessao.set(await this.api.entrar(this.email.trim(), this.senha));
    } catch (erro) { this.aviso.set(mensagemErro(erro)); }
    finally { this.senha = ''; this.ocupado.set(false); }
  }

  async sair() {
    if (this.ocupado()) return;
    this.ocupado.set(true);
    try { await this.api.sair(); this.sessao.set(null); this.aviso.set(''); }
    catch (erro) {
      if (erro instanceof HttpErrorResponse && erro.status === 401) this.expirada();
      else this.aviso.set(mensagemErro(erro));
    } finally { this.ocupado.set(false); }
  }

  expirada() { this.sessao.set(null); this.aviso.set('Sua sessão terminou. Entre novamente.'); }
}
