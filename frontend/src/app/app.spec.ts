import { provideRouter } from '@angular/router';
import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { App } from './app';
import { OficinaApi } from './oficina-api';

describe('Acesso à oficina', () => {
  const api = { sessao: vi.fn(), entrar: vi.fn(), sair: vi.fn(), listar: vi.fn(), get: vi.fn() };
  beforeEach(() => {
    vi.resetAllMocks();
    TestBed.configureTestingModule({ imports: [App], providers: [provideRouter([]), { provide: OficinaApi, useValue: api }] });
  });

  it('mostra o formulário ao abrir sem sessão', async () => {
    api.sessao.mockRejectedValue(new HttpErrorResponse({ status: 401 }));
    const tela = TestBed.createComponent(App);
    await tela.whenStable();
    expect(tela.nativeElement.querySelector('h1').textContent).toContain('Acesse sua oficina');
    expect(tela.nativeElement.querySelector('[role="alert"]')).toBeNull();
  });

  it('mantém dados de clientes fora da área do mecânico', async () => {
    api.get.mockResolvedValue([]);
    api.sessao.mockResolvedValue({ nome: 'Teste', perfil: 'MECANICO' });
    const tela = TestBed.createComponent(App);
    await tela.whenStable();
    expect(tela.nativeElement.querySelector('h1').textContent).toContain('Ordens de serviço');
    expect(tela.nativeElement.querySelector('a[href="/oficina/clientes"]')).toBeNull();
    expect(api.listar).not.toHaveBeenCalled();
  });
});
