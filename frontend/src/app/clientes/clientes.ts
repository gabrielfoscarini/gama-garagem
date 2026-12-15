import { VeiculosCliente } from './veiculos-cliente';
import { Component, OnDestroy, OnInit, inject, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Cliente, ListaClientes, OficinaApi, ResumoCliente, mensagemErro } from '../oficina-api';

const ATRASO_DA_BUSCA = 250;

@Component({ selector: 'app-clientes', imports: [FormsModule, VeiculosCliente], templateUrl: './clientes.html' })
export class ClientesTela implements OnInit, OnDestroy {
  private readonly api = inject(OficinaApi);
  readonly sessaoExpirada = output<void>();
  readonly tela = signal<'lista' | 'novo' | 'detalhe'>('lista');
  readonly lista = signal<ListaClientes | null>(null);
  readonly detalhe = signal<Cliente | null>(null);
  readonly abaDetalhe = signal<'dados' | 'veiculos'>('dados');
  readonly pagina = signal(0);
  readonly ocupado = signal(false);
  readonly buscando = signal(false);
  readonly erro = signal('');
  readonly aviso = signal('');
  busca = '';
  private filtroAplicado = '';
  private sequencia = 0;
  private temporizador?: ReturnType<typeof setTimeout>;
  dados = { nome: '', cpf: '', telefone: '' };

  ngOnInit() { void this.carregar('', 0); }
  ngOnDestroy() { clearTimeout(this.temporizador); }

  /** Segunda linha do cliente na lista: só as partes que existem, sem separador solto. */
  contexto(cliente: ResumoCliente): string {
    const partes: string[] = [];
    const veiculos = Number(cliente.veiculos) || 0;
    const abertas = Number(cliente.ordensAbertas) || 0;
    partes.push(veiculos === 0 ? 'Sem veículo cadastrado' : veiculos === 1 ? '1 veículo' : `${veiculos} veículos`);
    if (abertas === 1) partes.push('1 atendimento em aberto');
    else if (abertas > 1) partes.push(`${abertas} atendimentos em aberto`);
    if (cliente.ultimaVisita) {
      const [ano, mes, dia] = cliente.ultimaVisita.split('-');
      const outroAno = Number(ano) !== new Date().getFullYear();
      if (dia && mes) partes.push(`esteve aqui em ${dia}/${mes}${outroAno ? '/' + ano : ''}`);
    }
    return partes.join(' · ');
  }

  /** Busca enquanto se digita: espera a digitação parar e recomeça da primeira página. */
  filtrar(texto: string) {
    this.busca = texto;
    clearTimeout(this.temporizador);
    this.temporizador = setTimeout(() => void this.carregar(texto, 0), ATRASO_DA_BUSCA);
  }

  /** Ao sair da lista, a busca que ainda não respondeu deixa de valer. */
  private cancelarBusca() {
    clearTimeout(this.temporizador);
    this.sequencia++;
    this.buscando.set(false);
  }

  private async executar(operacao: () => Promise<void>) {
    if (this.ocupado()) return;
    this.ocupado.set(true);
    this.erro.set('');
    this.aviso.set('');
    try { await operacao(); }
    catch (erro) {
      if (erro instanceof HttpErrorResponse && erro.status === 401) this.sessaoExpirada.emit();
      else this.erro.set(mensagemErro(erro));
    } finally { this.ocupado.set(false); }
  }

  /**
   * Consulta a lista. Cada chamada recebe um número de ordem: uma resposta que
   * chega depois de outra mais recente é descartada em vez de sobrescrever a tela.
   */
  async carregar(filtro: string, pagina: number) {
    const pedido = ++this.sequencia;
    this.buscando.set(true);
    this.erro.set('');
    this.aviso.set('');
    try {
      const encontrados = await this.api.listar(filtro.trim(), pagina);
      if (pedido !== this.sequencia) return;
      this.lista.set(encontrados);
      this.filtroAplicado = filtro.trim();
      this.pagina.set(pagina);
      this.tela.set('lista');
    } catch (erro) {
      if (pedido !== this.sequencia) return;
      if (erro instanceof HttpErrorResponse && erro.status === 401) this.sessaoExpirada.emit();
      else this.erro.set(mensagemErro(erro));
    } finally {
      if (pedido === this.sequencia) this.buscando.set(false);
    }
  }

  paginar(passo: number) { return this.carregar(this.filtroAplicado, this.pagina() + passo); }

  editandoId: number | null = null;
  editar(c: Cliente) {
    this.novo(); this.editandoId = c.id;
    this.dados = { nome: c.nome ?? '', cpf: c.cpf ?? '', telefone: c.telefone ?? '' };
  }
  novo() {
    this.cancelarBusca();
    this.editandoId = null;
    this.dados = { nome: '', cpf: '', telefone: '' };
    this.erro.set(''); this.aviso.set(''); this.tela.set('novo');
  }

  consultar(id: number) {
    this.cancelarBusca();
    return this.executar(async () => {
      this.detalhe.set(await this.api.consultar(id)); this.abaDetalhe.set('dados'); this.tela.set('detalhe');
    });
  }

  salvar() {
    if (!Object.values(this.dados).some(valor => valor.trim())) {
      this.erro.set('O cadastro está vazio. Preencha algum dado do cliente.');
      return;
    }
    return this.executar(async () => {
      this.detalhe.set(this.editandoId ? await this.api.put<Cliente>('/clientes/' + this.editandoId, this.dados) : await this.api.cadastrar(this.dados));
      this.busca = '';
      this.filtroAplicado = '';
      this.pagina.set(0);
      this.tela.set('detalhe');
      this.abaDetalhe.set('dados');
      this.aviso.set(this.editandoId ? 'Cliente atualizado.' : 'Cliente cadastrado.');
    });
  }

  voltar() { return this.carregar(this.filtroAplicado, this.pagina()); }
}
