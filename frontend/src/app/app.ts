import { Component, Input, OnInit, computed, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { menuOficina } from './menu-oficina';
import { NavigationStart, Router, RouterLink } from '@angular/router';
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
  templateUrl: './app.html',
  host: { '(document:click)': 'cliqueNaPagina($event)' }
})
export class App implements OnInit {
  @Input() documento?: string;
  @Input() secao = '';
  readonly menuAberto = signal<string | null>(null);
  readonly grupos = computed(() => {
    const perfil = this.sessao()?.perfil;
    if (!perfil) return [];
    return menuOficina.map(grupo => ({
      ...grupo, opcoes: grupo.opcoes.filter(opcao => opcao.perfis.includes(perfil))
    })).filter(grupo => grupo.opcoes.length > 0);
  });

  constructor() {
    inject(Router).events.pipe(takeUntilDestroyed()).subscribe(evento => {
      if (evento instanceof NavigationStart) this.menuAberto.set(null);
    });
  }

  alternarMenu(id: string) {
    this.menuAberto.update(aberto => aberto === id ? null : id);
  }

  cliqueNaPagina(evento: MouseEvent) {
    if (evento.target instanceof Element && !evento.target.closest('.menu-grupo')) this.menuAberto.set(null);
  }

  aoSairDoGrupo(evento: FocusEvent, id: string) {
    const grupo = evento.currentTarget as HTMLElement;
    if (this.menuAberto() === id && !grupo.contains(evento.relatedTarget as Node | null)) this.menuAberto.set(null);
  }

  fecharComEscape(evento: Event, botao: HTMLButtonElement) {
    if (!this.menuAberto()) return;
    evento.preventDefault();
    this.menuAberto.set(null);
    botao.focus();
  }

  get atual(){ return this.secao || (this.sessao()?.perfil==='MECANICO'?'ordens':'clientes'); }
  get grupoAtual(){return this.grupos().find(grupo => grupo.opcoes.some(opcao => opcao.secao === this.atual))?.id;}
  get permitido(){return Boolean(this.grupoAtual);}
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
