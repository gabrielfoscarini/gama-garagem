import { TestBed } from '@angular/core/testing';
import { RouterTestingHarness } from '@angular/router/testing';
import { describe, expect, it, vi } from 'vitest';
import { appConfig } from '../app.config';
import { OficinaApi } from '../oficina-api';

describe('Documentos do histórico', () => {
  async function montar(perfil: string) {
    const data = '2026-12-04T12:00:00Z';
    const dados: Record<string, unknown> = {
      '/estoque': [{id: 3, descricao: 'Filtro', codigo: 'FT', saldo: 9}],
      '/estoque/3': [{id: 1, compraId: 17, data}, {id: 2, osId: 25, numeroOs: '25', data}],
      '/compras/17': {compra: {id: 17, fornecedor: 'Distribuidora', situacao: 'RECEBIDA', total: 20}, itens: []},
      '/compras/18': {compra: {id: 18, fornecedor: 'Segundo fornecedor', situacao: 'RECEBIDA', total: 30}, itens: []},
      '/os/25': {id: 25, numero: '25', propostas: [], situacao: 'CONCLUIDA', queixa: 'Ruído de teste'},
      '/os/25/evidencias': {fotos: [], itens: []}
    };
    const get = vi.fn(async (path: string) => dados[path] ?? []);
    TestBed.configureTestingModule({providers: [...appConfig.providers, {provide: OficinaApi, useValue: {
      sessao: async () => ({perfil, nome: 'Teste'}), get
    }}]});
    const nav = await RouterTestingHarness.create('/oficina/estoque');
    await nav.fixture.whenStable();
    nav.routeNativeElement!.querySelector<HTMLButtonElement>('table button')!.click();
    await nav.fixture.whenStable();
    return {nav, get};
  }

  it('abre a compra e a OS identificadas no movimento', async () => {
    const {nav} = await montar('ATENDENTE');
    const href = (texto: string) => [...nav.routeNativeElement!.querySelectorAll('a')]
      .find(a => a.textContent.trim() === texto)!.getAttribute('href')!;
    const compra = href('Compra #17');
    const os = href('OS #25');
    await nav.navigateByUrl(compra);
    await nav.fixture.whenStable();
    expect(nav.routeNativeElement!.textContent).toContain('Compra #17 · Distribuidora');
    await nav.navigateByUrl('/oficina/compras/18');
    await nav.fixture.whenStable();
    expect(nav.routeNativeElement!.textContent).toContain('Compra #18 · Segundo fornecedor');
    await nav.navigateByUrl(os);
    await nav.fixture.whenStable();
    expect(nav.routeNativeElement!.textContent).toContain('Ruído de teste');
  });

  it('mostra o número ao mecânico e restringe o acesso direto à compra', async () => {
    const {nav, get} = await montar('MECANICO');
    expect(nav.routeNativeElement!.textContent).toContain('Compra #17');
    expect(nav.routeNativeElement!.querySelector('a[href="/oficina/compras/17"]')).toBeNull();
    expect(nav.routeNativeElement!.querySelector('a[href="/oficina/ordens/25"]')).toBeTruthy();
    await nav.navigateByUrl('/oficina/compras/17');
    await nav.fixture.whenStable();
    expect(nav.routeNativeElement!.textContent).toContain('Acesso restrito');
    expect(get).not.toHaveBeenCalledWith('/compras/17');
  });
});
