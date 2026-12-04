import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ClientesTela } from './clientes';
import { OficinaApi } from '../oficina-api';

describe('Clientes', () => {
  const api = { get: vi.fn().mockResolvedValue([]), listar: vi.fn(), cadastrar: vi.fn(), consultar: vi.fn() };
  beforeEach(() => {
    vi.resetAllMocks();
    api.listar.mockResolvedValue({ clientes: [], total: 0, paginas: 0 });
    TestBed.configureTestingModule({ imports: [ClientesTela], providers: [{ provide: OficinaApi, useValue: api }] });
  });

  it('exibe a lista vazia, cadastra e mostra o identificador devolvido pela API', async () => {
    const tela = TestBed.createComponent(ClientesTela);
    await tela.whenStable();
    expect(tela.nativeElement.textContent).toContain('Nenhum cliente encontrado');
    const componente = tela.componentInstance;
    componente.novo();
    componente.dados.cpf = 'DOCUMENTO-TESTE';
    api.cadastrar.mockResolvedValue({ ...componente.dados, id: 17 });
    await componente.salvar();
    await tela.whenStable();
    expect(tela.nativeElement.textContent).toContain('Cadastro #17');
    expect(tela.nativeElement.textContent).toContain('DOCUMENTO-TESTE');
  });

  it('aponta o formulário vazio sem gravar', async () => {
    const tela = TestBed.createComponent(ClientesTela);
    await tela.whenStable();
    tela.componentInstance.novo();
    await tela.componentInstance.salvar();
    await tela.whenStable();
    expect(api.cadastrar).not.toHaveBeenCalled();
    expect(tela.nativeElement.querySelector('[role="alert"]').textContent).toContain('cadastro está vazio');
  });

  it('preserva os dados para corrigir ou repetir uma gravação que falhou', async () => {
    const tela = TestBed.createComponent(ClientesTela);
    await tela.whenStable();
    tela.componentInstance.novo();
    tela.componentInstance.dados.nome = 'Cadastro de teste';
    api.cadastrar.mockRejectedValue(new HttpErrorResponse({ status: 503, error: { mensagem: 'Banco indisponível.' } }));
    await tela.componentInstance.salvar();
    expect(tela.componentInstance.erro()).toBe('Banco indisponível.');
    expect(tela.componentInstance.dados.nome).toBe('Cadastro de teste');
    expect(tela.componentInstance.tela()).toBe('novo');
  });
});
