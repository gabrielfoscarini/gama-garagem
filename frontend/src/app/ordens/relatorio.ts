import { exportarExcel } from '../exportar-excel';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { OficinaApi } from '../oficina-api';
import { dataLocal, instante, numeroOS, Operacao, reais } from './modelos';

interface Relatorio { registros: { numero: string; cliente: string | null; modelo: string; conclusao: string; pecas: number; servicos: number; total: number }[]; total: number; }

@Component({
  selector: 'app-relatorio-os', imports: [FormsModule], styleUrl: './telas.css',
  template: `
    <div class="caminho">Oficina <span>/</span> Relatórios</div><h1>OS concluídas</h1>
    <p class="sub">Consulte os valores executados pelo período da conclusão técnica.</p>
    <form class="os-cartao" (ngSubmit)="consultar()" #form="ngForm">
      <div class="grupo"><label>Data inicial<input type="date" name="inicio" [(ngModel)]="inicio" required></label>
        <label>Data final<input type="date" name="fim" [(ngModel)]="fim" required></label>
        <button class="primario" [disabled]="acao.ocupado() || form.invalid">Consultar relatório</button></div>
    </form>
    @if (acao.erro()) { <p class="erro" role="alert">{{ acao.erro() }}</p> }
    @if (resultado(); as r) {
      <section class="os-cartao"><div class="entre"><h2>Resultados · {{ periodo() }}</h2><strong>Total {{ reais(r.total) }}</strong><button (click)="exportar(r)">Exportar para Excel</button></div>
        @if (r.registros.length) {
          <div class="rolagem"><table><thead><tr><th>OS</th><th>Conclusão</th><th>Cliente</th><th>Veículo</th><th>Peças</th><th>Serviços</th><th>Total</th></tr></thead>
            <tbody>@for (linha of r.registros; track linha.numero) {
              <tr><td>{{ numeroOS(linha.numero) }}</td><td>{{ instante(linha.conclusao) }}</td><td>{{ linha.cliente || '—' }}</td>
                <td>{{ linha.modelo }}</td><td>{{ reais(linha.pecas) }}</td><td>{{ reais(linha.servicos) }}</td><td>{{ reais(linha.total) }}</td></tr>
            }</tbody></table></div>
        } @else { <p>Nenhuma OS concluída no período.</p> }
      </section>
    }`
})
export class RelatorioOS {
  private readonly api = inject(OficinaApi);
  readonly acao = new Operacao();
  readonly resultado = signal<Relatorio | null>(null);
  readonly periodo = signal('');
  inicio = dataLocal(new Date(new Date().getFullYear(), new Date().getMonth(), 1));
  fim = dataLocal(new Date());
  readonly reais = reais; readonly instante = instante; readonly numeroOS = numeroOS;
  exportar(r:Relatorio){return this.acao.executar(()=>exportarExcel('OS concluídas',['OS','Conclusão','Cliente','Veículo','Peças','Serviços','Total'],r.registros.map(l=>[l.numero,instante(l.conclusao),l.cliente??'',l.modelo,l.pecas,l.servicos,l.total]),r.total));}
  consultar() {
    if (!this.inicio || !this.fim || this.inicio > this.fim) { this.acao.erro.set('Informe um período válido.'); return; }
    const inicio = this.inicio, fim = this.fim;
    return this.acao.executar(async () => {
      this.resultado.set(null);
      this.resultado.set(await this.api.get<Relatorio>('/relatorios/os?' + new URLSearchParams({ inicio, fim })));
      this.periodo.set(inicio.split('-').reverse().join('/') + ' a ' + fim.split('-').reverse().join('/'));
    });
  }
}
