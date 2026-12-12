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
    expect(tela.nativeElement.querySelector('h1').textContent).toContain('GaMa Garagem');
    expect(tela.nativeElement.querySelector('a[href="/oficina/clientes"]')).toBeNull();
    const grupos = [...tela.nativeElement.querySelectorAll('.menu-botao')].map(b => b.textContent.trim());
    expect(grupos).toEqual(['Cadastros', 'Operacional', 'Estoque']);
    expect(api.listar).not.toHaveBeenCalled();
  });

  it('desenha o ícone de cada grupo em SVG, sem imagem externa', async () => {
    api.get.mockResolvedValue([]);
    api.sessao.mockResolvedValue({ nome: 'Admin', perfil: 'ADMINISTRADOR' });
    const tela = TestBed.createComponent(App);
    await tela.whenStable();
    const botoes = [...tela.nativeElement.querySelectorAll('.menu-botao')];
    expect(botoes.length).toBe(5);
    for (const botao of botoes) expect(botao.querySelector('svg')).not.toBeNull();
    expect(tela.nativeElement.querySelector('.menu-oficina img')).toBeNull();
  });

  it('agrupa as telas e fecha o menu por troca, clique fora e Escape', async () => {
    api.get.mockResolvedValue([]);
    api.sessao.mockResolvedValue({ nome: 'Admin', perfil: 'ADMINISTRADOR' });
    const tela = TestBed.createComponent(App);
    tela.componentRef.setInput('secao', 'usuarios');
    await tela.whenStable();
    const nav: HTMLElement = tela.nativeElement.querySelector('nav');
    const botoes = [...nav.querySelectorAll('button')];
    expect(botoes.map(b => b.textContent?.trim())).toEqual(['Cadastros','Operacional','Estoque','Relatórios','Suporte']);
    const links = [...nav.querySelectorAll('a')];
    expect(new Set(links.map(a => a.pathname)).size).toBe(15);
    expect(nav.querySelector('a[aria-current="page"]')?.textContent).toBe('Usuários e perfis');
    const [cadastros, operacional] = botoes;
    const opcoes = nav.querySelector<HTMLUListElement>('#menu-cadastros')!;
    expect(opcoes.hidden).toBe(true);
    cadastros.click();
    await tela.whenStable();
    expect(opcoes.hidden).toBe(false);
    operacional.click();
    await tela.whenStable();
    expect(opcoes.hidden).toBe(true);
    expect(operacional.getAttribute('aria-expanded')).toBe('true');
    tela.nativeElement.querySelector('main').click();
    await tela.whenStable();
    expect(operacional.getAttribute('aria-expanded')).toBe('false');
    cadastros.click();
    await tela.whenStable();
    const cliente = opcoes.querySelector('a')!;
    cliente.focus();
    cliente.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape', bubbles: true }));
    await tela.whenStable();
    expect(opcoes.hidden).toBe(true);
    expect(document.activeElement).toBe(cadastros);
  });
});
