import { VeiculosCliente } from './veiculos-cliente';
import { Component, OnInit, inject, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Cliente, ListaClientes, OficinaApi, mensagemErro } from '../oficina-api';

@Component({ selector: 'app-clientes', imports: [FormsModule, VeiculosCliente], templateUrl: './clientes.html' })
export class ClientesTela implements OnInit {
  private readonly api = inject(OficinaApi);
  readonly sessaoExpirada = output<void>();
  readonly tela = signal<'lista' | 'novo' | 'detalhe'>('lista');
  readonly lista = signal<ListaClientes | null>(null);
  readonly detalhe = signal<Cliente | null>(null);
  readonly abaDetalhe = signal<'dados' | 'veiculos'>('dados');
  readonly pagina = signal(0);
  readonly ocupado = signal(false);
  readonly erro = signal('');
  readonly aviso = signal('');
  busca = '';
  private filtroAplicado = '';
  dados = { nome: '', cpf: '', telefone: '' };

  ngOnInit() { void this.carregar('', 0); }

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

  carregar(filtro: string, pagina: number) {
    return this.executar(async () => {
      const encontrados = await this.api.listar(filtro.trim(), pagina);
      this.lista.set(encontrados);
      this.filtroAplicado = filtro.trim();
      this.pagina.set(pagina);
      this.tela.set('lista');
    });
  }

  paginar(passo: number) { return this.carregar(this.filtroAplicado, this.pagina() + passo); }

  editandoId: number|null = null;
  editar(c:Cliente) {
    this.novo(); this.editandoId=c.id;
    this.dados={nome:c.nome??'',cpf:c.cpf??'',telefone:c.telefone??''};
  }
  novo() {
    this.editandoId=null;
    this.dados = { nome: '', cpf: '', telefone: '' };
    this.erro.set(''); this.aviso.set(''); this.tela.set('novo');
  }

  consultar(id: number) {
    return this.executar(async () => { this.detalhe.set(await this.api.consultar(id)); this.abaDetalhe.set('dados'); this.tela.set('detalhe'); });
  }

  salvar() {
    if (!Object.values(this.dados).some(valor => valor.trim())) {
      this.erro.set('O cadastro está vazio. Preencha algum dado do cliente.');
      return;
    }
    return this.executar(async () => {
      this.detalhe.set(this.editandoId ? await this.api.put<Cliente>('/clientes/'+this.editandoId,this.dados) : await this.api.cadastrar(this.dados));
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
