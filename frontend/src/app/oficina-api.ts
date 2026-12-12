import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';

export interface Sessao { nome: string; perfil: 'ADMINISTRADOR' | 'ATENDENTE' | 'MECANICO' | 'EXIBICAO'; }
export interface DadosCliente { nome: string | null; cpf: string | null; telefone: string | null; }
export interface Cliente extends DadosCliente { id: number; }
export interface ResumoCliente {
  id: number; nome: string | null; telefone: string | null;
  veiculos: number; ordensAbertas: number; ultimaVisita: string | null;
}
export interface ListaClientes { clientes: ResumoCliente[]; total: number; paginas: number; }

export function mensagemErro(erro: unknown): string {
  if (erro instanceof HttpErrorResponse && typeof erro.error?.mensagem === 'string') return erro.error.mensagem;
  return 'Não foi possível concluir a operação. Confira a conexão e tente novamente.';
}

@Injectable({ providedIn: 'root' })
export class OficinaApi {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/v1';

  get<T>(caminho: string) { return firstValueFrom(this.http.get<T>(this.base + caminho)); }
  post<T>(caminho: string, corpo: unknown) { return this.enviar<T>(caminho, corpo); }
  put<T>(caminho: string, corpo: unknown) { return this.enviar<T>(caminho, corpo, 'PUT'); }
  delete<T>(caminho: string) { return this.enviar<T>(caminho, null, 'DELETE'); }

  private async enviar<T>(caminho: string, corpo: unknown, metodo = 'POST'): Promise<T> {
    const { token } = await firstValueFrom(this.http.get<{ token: string }>(this.base + '/sessao/csrf'));
    return firstValueFrom(this.http.request<T>(metodo, this.base + caminho, { body: corpo, headers: { 'X-CSRF-TOKEN': token } }));
  }

  sessao() { return firstValueFrom(this.http.get<Sessao>(this.base + '/sessao')); }

  async entrar(email: string, senha: string) {
    await this.enviar<void>('/sessao/entrar', new HttpParams().set('email', email).set('senha', senha));
    return this.sessao();
  }

  sair() { return this.enviar<void>('/sessao/sair', null); }

  listar(nome: string, pagina: number) {
    return firstValueFrom(this.http.get<ListaClientes>(this.base + '/clientes', { params: { nome, pagina } }));
  }

  consultar(id: number) { return firstValueFrom(this.http.get<Cliente>(this.base + '/clientes/' + id)); }
  cadastrar(dados: DadosCliente) { return this.enviar<Cliente>('/clientes', dados); }
}
