import { Component, Input, OnInit, computed, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { menuOficina } from './menu-oficina';
import { icones } from './icones';
import { NavigationStart, Router, RouterLink } from '@angular/router';
import { Cadastros } from './cadastros/cadastros';
import { OrdensTela } from './ordens/ordens';
import { RelatorioOS } from './ordens/relatorio';
import { PainelRecepcao } from './ordens/painel-recepcao';
import { ComprasTela } from './compras/compras';
import { FormsModule } from '@angular/forms';
import { ClientesTela } from './clientes/clientes';
import { OficinaApi, Sessao, mensagemErro } from './oficina-api';

interface Janela {
  id: string; secao: string; documento?: string; titulo: string;
  x: number; y: number; camada: number; minimizada: boolean; maximizada: boolean;
}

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
  readonly icones = icones;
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

  private router = inject(Router);
  janelas: Janela[] = [];
  private camada = 0;
  private arrasto?: {id: string; dx: number; dy: number};
  get atual(){ return this.frente?.secao ?? this.secao; }
  get frente(){return this.janelas.filter(j=>!j.minimizada).reduce<Janela|undefined>((a,b)=>!a || a.camada<b.camada?b:a,undefined);}
  ngOnChanges(){if(this.sessao()) this.abrirRota();}
  abrirRota(){
    const opcao=this.grupos().flatMap(g=>g.opcoes).find(o=>o.secao===this.secao);
    if(!opcao)return;
    const id=this.secao+'/'+(this.documento??'');
    let j=this.janelas.find(j=>j.id===id);
    if(!j){
      const deslocamento=12+(this.janelas.length%5)*12;
      j={id,secao:this.secao,documento:this.documento,titulo:opcao.nome,x:deslocamento,y:deslocamento,camada:0,minimizada:false,maximizada:false};
      this.janelas.push(j);
    }
    this.ativar(j);
  }
  ativar(j: Janela){j.minimizada=false;j.camada=++this.camada;}
  fechar(j: Janela){
    this.janelas=this.janelas.filter(atual=>atual!==j);
    const proxima=this.frente;
    void this.router.navigate(proxima?['/oficina',proxima.secao,...(proxima.documento?[proxima.documento]:[])]:['/']);
  }
  iniciarArrasto(e: PointerEvent,j: Janela){
    if(j.maximizada || e.button!==0 || (e.target as Element).closest('button'))return;
    (e.currentTarget as HTMLElement).setPointerCapture(e.pointerId);
    this.arrasto={id:j.id,dx:e.clientX-j.x,dy:e.clientY-j.y};
  }
  mover(e: PointerEvent,j: Janela,painel: HTMLElement){
    if(this.arrasto?.id!==j.id || !e.buttons)return;
    const mesa=painel.parentElement!;
    j.x=Math.max(0,Math.min(mesa.clientWidth-painel.offsetWidth,e.clientX-this.arrasto.dx));
    j.y=Math.max(0,Math.min(mesa.clientHeight-painel.offsetHeight,e.clientY-this.arrasto.dy));
  }
  soltar(){this.arrasto=undefined;}
  get grupoAtual(){return this.grupos().find(grupo => grupo.opcoes.some(opcao => opcao.secao === this.atual))?.id;}
  get permitido(){return !this.secao || this.grupos().some(g=>g.opcoes.some(o=>o.secao===this.secao));}
  private readonly api = inject(OficinaApi);
  readonly sessao = signal<Sessao | null>(null);
  readonly ocupado = signal(false);
  readonly inicializando = signal(true);
  readonly aviso = signal('');
  email = '';
  senha = '';

  async ngOnInit() {
    try { this.sessao.set(await this.api.sessao()); this.abrirRota(); }
    catch (erro) {
      if (!(erro instanceof HttpErrorResponse && erro.status === 401)) this.aviso.set(mensagemErro(erro));
    } finally { this.inicializando.set(false); }
  }

  async entrar() {
    if (this.ocupado()) return;
    this.ocupado.set(true);
    this.aviso.set('');
    try {
      this.sessao.set(await this.api.entrar(this.email.trim(), this.senha)); this.janelas=[]; await this.router.navigateByUrl('/');
    } catch (erro) { this.aviso.set(mensagemErro(erro)); }
    finally { this.senha = ''; this.ocupado.set(false); }
  }

  async sair() {
    if (this.ocupado()) return;
    this.ocupado.set(true);
    try { await this.api.sair(); this.janelas=[]; this.sessao.set(null); this.aviso.set(''); }
    catch (erro) {
      if (erro instanceof HttpErrorResponse && erro.status === 401) this.expirada();
      else this.aviso.set(mensagemErro(erro));
    } finally { this.ocupado.set(false); }
  }

  expirada() { this.janelas=[]; this.sessao.set(null); this.aviso.set('Sua sessão terminou. Entre novamente.'); }
}
