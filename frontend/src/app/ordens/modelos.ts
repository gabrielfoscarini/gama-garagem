import { signal } from '@angular/core';
import { mensagemErro } from '../oficina-api';

export type Resposta = 'APROVADA' | 'RECUSADA';
export type TipoItem = 'PECA' | 'SERVICO';

export interface Veiculo { id: number; placa: string; modelo: string; clienteId: number | null; nomeCliente: string | null; }
export interface Peca { id: number; codigo: string; descricao: string; unidade: string; precoVenda: number; }
export interface Servico { id: number; descricao: string; valorPadrao: number; }
export interface ResumoOS {
  id: number; numero: string; situacao: string; veiculoId: number; modelo: string; placa: string | null;
  cliente: string | null; abertura: string; conclusao: string | null; entrega: string | null;
}
export interface LinhaEntrada {
  tipo: TipoItem; catalogoId: number; quantidade: number; precoUnitario: number; substituiId?: number | null;
}
export interface Linha extends LinhaEntrada {
  id: number; descricao: string; subtotal: number; vigente: boolean; bloqueada: boolean;
  executadoEm: string | null; versaoId: number; saldo: number | null;
}
export interface Decisao {
  resposta: Resposta; meio: string; respondente: string; valorApresentado: number;
  respondidaEm: string; registradaEm: string; origem: string; autor: string | null;
}
export interface Proposta {
  id: number; numero: number; tipo: 'INICIAL' | 'REVISAO'; situacao: string;
  totalAnterior: number; totalProposto: number; criacao: string; envio: string | null; decisao: Decisao | null; linhas: Linha[];
}
export interface Evento {
  tipo: string; descricao: string; data: string; estadoAnterior: string | null;
  estadoNovo: string | null; autor: string | null; versaoId: number | null;
}
export interface Ordem extends ResumoOS {
  queixa: string; quilometragem: number; diagnostico: string | null; totalAprovado: number;
  propostas: Proposta[]; linhas: Linha[]; eventos: Evento[];
}
export interface OrcamentoPublico {
  oficina: string; numeroOs: string; modelo: string; versao: number; tipo: 'INICIAL' | 'REVISAO';
  totalAnterior: number; totalProposto: number; termos: string;
  linhas: Pick<Linha, 'descricao' | 'tipo' | 'quantidade' | 'precoUnitario' | 'subtotal'>[];
  decisao: { resposta: Resposta; respondidaEm: string } | null;
}

const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });
const horario = new Intl.DateTimeFormat('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
export const reais = (valor: number) => moeda.format(valor);
const numero = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 3 });
/** Quantidade em português, sem casas decimais falsas: 10 e não 10.000, que se leria dez mil. */
export const quantidade = (valor: number | null | undefined) => valor == null ? '—' : numero.format(Number(valor));
export const instante = (valor: string | null) => valor ? horario.format(new Date(valor)) : '—';
export function dataLocal(data: Date): string {
  return [data.getFullYear(), String(data.getMonth() + 1).padStart(2, '0'), String(data.getDate()).padStart(2, '0')].join('-');
}
export function agoraLocal() {
  const d = new Date();
  return dataLocal(d) + 'T' + String(d.getHours()).padStart(2, '0') + ':' + String(d.getMinutes()).padStart(2, '0');
}
const situacoes: Record<string, string> = {
  ABERTA: 'Aberta', AGUARDANDO_APROVACAO: 'Aguardando aprovação', APROVADA: 'Aprovada', RECUSADA: 'Recusada',
  EM_EXECUCAO: 'Em execução', CONCLUIDA: 'Concluída', ENTREGUE: 'Entregue', RASCUNHO: 'Rascunho', ENVIADA: 'Aguardando resposta'
};
export const situacao = (valor: string | null) => valor ? (situacoes[valor] ?? valor) : '—';
export const numeroOS = (numero: string) => numero.startsWith('#') ? numero : '#' + numero;

export class Operacao {
  readonly ocupado = signal(false);
  readonly erro = signal('');
  readonly aviso = signal('');

  async executar(acao: () => Promise<void>) {
    if (this.ocupado()) return;
    this.ocupado.set(true); this.erro.set(''); this.aviso.set('');
    try { await acao(); }
    catch (erro) { this.erro.set(mensagemErro(erro)); }
    finally { this.ocupado.set(false); }
  }
}
