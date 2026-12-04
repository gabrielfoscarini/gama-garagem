import { Component, OnChanges, inject, input, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { OficinaApi, mensagemErro } from '../oficina-api';
import { OrcamentoPublico, Resposta, instante, numeroOS, reais } from './modelos';

@Component({
  selector: 'app-proposta-publica', imports: [FormsModule],
  templateUrl: './proposta-publica.html', styleUrls: ['./telas.css', './externo.css']
})
export class PropostaPublica implements OnChanges {
  private readonly api = inject(OficinaApi);
  readonly token = input.required<string>();
  readonly proposta = signal<OrcamentoPublico | null>(null);
  readonly ocupado = signal(false);
  readonly vencido = signal(false);
  readonly erro = signal('');
  readonly reais = reais;
  readonly instante = instante;
  readonly numeroOS = numeroOS;
  nome = ''; email = ''; cpf = ''; aceitou = false;

  ngOnChanges() { void this.carregar(); }

  async carregar() {
    const token = this.token();
    this.proposta.set(null); this.erro.set(''); this.vencido.set(false); this.ocupado.set(true);
    this.nome = ''; this.email = ''; this.cpf = ''; this.aceitou = false;
    try {
      const proposta = await this.api.get<OrcamentoPublico>('/publico/orcamentos/' + encodeURIComponent(token));
      if (this.token() === token) this.proposta.set(proposta);
    } catch (erro) {
      if (this.token() === token) this.tratar(erro);
    } finally { if (this.token() === token) this.ocupado.set(false); }
  }

  async decidir(resposta: Resposta) {
    if (this.ocupado() || this.vencido() || this.proposta()?.decisao) return;
    if (!this.nome.trim() || !this.cpf.trim() || !this.email.trim()) {
      this.erro.set('Preencha os dados de identificação para registrar sua decisão.'); return;
    }
    if (resposta === 'APROVADA' && !this.aceitou) {
      this.erro.set('Leia e aceite as condições para aprovar o orçamento.'); return;
    }
    const token = this.token();
    const caminho = '/publico/orcamentos/' + encodeURIComponent(token);
    this.ocupado.set(true); this.erro.set('');
    try {
      const retorno = await this.api.post<OrcamentoPublico>(caminho + '/decisao', {
        resposta, respondente: this.nome.trim(), email: this.email.trim(), cpf: this.cpf.trim(),
        aceitouTermos: resposta === 'APROVADA' && this.aceitou
      });
      if (this.token() === token) this.proposta.set(retorno);
    } catch (erro) {
      if (this.token() !== token) return;
      if (erro instanceof HttpErrorResponse && erro.status === 409) {
        await this.carregar();
        if (!this.proposta()?.decisao && !this.vencido()) this.erro.set(mensagemErro(erro));
      } else this.tratar(erro);
    } finally { if (this.token() === token) this.ocupado.set(false); }
  }

  private tratar(erro: unknown) {
    if (erro instanceof HttpErrorResponse && (erro.status === 410 || erro.status === 404)) {
      this.proposta.set(null); this.vencido.set(true); return;
    }
    this.erro.set(mensagemErro(erro));
  }
}
