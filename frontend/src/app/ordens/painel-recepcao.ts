import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { OficinaApi } from '../oficina-api';
import { numeroOS } from './modelos';

interface AtendimentoTV { numero: string; modelo: string; etapa: string; }

@Component({
  selector: 'app-painel-recepcao', styleUrls: ['./telas.css', './externo.css'],
  template: `
    <header class="faixa"><span class="marca"><i class="icone-marca" aria-hidden="true"></i>GaMa Garagem</span></header>
    <main class="painel">
      @if (restrito()) {
        <h1>Acesso de exibição necessário</h1><p>Entre com a conta do painel da recepção.</p><a href="/">Acessar a oficina</a>
      } @else {
        <h1>{{ offline() ? 'Painel sem conexão' : 'Acompanhamento de veículos' }}</h1>
        <p aria-live="polite">
          @if (offline()) { Atualização interrompida. @if (atualizado()) { Últimos dados das {{ atualizado() }}. } }
          @else if (atualizado()) { Atualizado às {{ atualizado() }} }
          @else { Consultando os atendimentos… }
        </p>
        @if (linhas().length) {
          <table><thead><tr><th scope="col">OS</th><th scope="col">Veículo</th><th scope="col">Etapa</th></tr></thead>
            <tbody>@for (l of linhas(); track l.numero) {
              <tr><td>{{ numeroOS(l.numero) }}</td><td>{{ l.modelo }}</td>
                <td [attr.data-etapa]="l.etapa">{{ l.etapa }}</td></tr>
            }</tbody>
          </table>
        } @else if (atualizado() && !offline()) { <p class="os-cartao">Nenhum veículo em atendimento.</p> }
      }
    </main>`
})
export class PainelRecepcao implements OnInit, OnDestroy {
  private readonly api = inject(OficinaApi);
  private timer?: ReturnType<typeof setInterval>;
  private carregando = false;
  private encerrado = false;
  readonly linhas = signal<AtendimentoTV[]>([]);
  readonly atualizado = signal('');
  readonly offline = signal(false);
  readonly restrito = signal(false);
  readonly numeroOS = numeroOS;

  ngOnInit() {
    void this.atualizar();
    this.timer = setInterval(() => void this.atualizar(), 15_000);
  }
  ngOnDestroy() { this.encerrado = true; clearInterval(this.timer); }

  async atualizar() {
    if (this.carregando || this.encerrado) return;
    this.carregando = true;
    try {
      const linhas = await this.api.get<AtendimentoTV[]>('/recepcao/painel');
      if (this.encerrado) return;
      this.linhas.set(linhas); this.offline.set(false); this.restrito.set(false);
      this.atualizado.set(new Intl.DateTimeFormat('pt-BR', { hour: '2-digit', minute: '2-digit' }).format(new Date()));
    } catch (erro) {
      if (this.encerrado) return;
      if (erro instanceof HttpErrorResponse && (erro.status === 401 || erro.status === 403)) {
        this.linhas.set([]); this.atualizado.set(''); this.restrito.set(true);
      } else this.offline.set(true);
    } finally { this.carregando = false; }
  }
}
