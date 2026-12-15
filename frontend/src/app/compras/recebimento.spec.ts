import { TestBed } from '@angular/core/testing';
import { expect, it, vi } from 'vitest';
import { OficinaApi } from '../oficina-api';
import { ComprasTela } from './compras';

it('separa comprado, já recebido, chegou agora e pendente na ficha da compra', async () => {
  const detalhe = {
    compra: { id: 8, revisao: 2, fornecedor: 'Autopeças', situacao: 'ABERTA', total: 100 },
    itens: [{ id: 3, pecaId: 1, descricao: 'Filtro de óleo', quantidade: 10, recebida: 4, custo: 5, saldo: 0 }]
  };
  const api = { get: vi.fn(async (path: string) => path === '/compras/8' ? detalhe : []), post: vi.fn() };
  TestBed.configureTestingModule({ providers: [{ provide: OficinaApi, useValue: api }] });
  const fixture = TestBed.createComponent(ComprasTela);
  fixture.componentInstance.secao = 'recebimentos';
  await fixture.componentInstance.abrir(8);
  await fixture.whenStable();
  const cabecalhos = [...fixture.nativeElement.querySelectorAll('th')].map((t: HTMLElement) => t.textContent?.trim());
  for (const titulo of ['Comprado', 'Já recebido', 'Chegou agora', 'Pendente']) expect(cabecalhos).toContain(titulo);
  expect(fixture.nativeElement.querySelectorAll('td.numero').length).toBeGreaterThan(0);
  const destacados = [...fixture.nativeElement.querySelectorAll('.primario')] as HTMLElement[];
  expect(destacados.map(b => b.textContent?.trim())).toEqual(['Receber quantidades informadas']);
});

it('mostra quantidades sem casas decimais falsas, em português', async () => {
  const detalhe = { compra: { id: 9, revisao: 1, fornecedor: 'X', situacao: 'PARCIAL', total: 10 },
    itens: [{ id: 3, pecaId: 1, descricao: 'Filtro', quantidade: 10, recebida: 4, custo: 1, saldo: 4 },
            { id: 4, pecaId: 2, descricao: 'Óleo', quantidade: 2.5, recebida: 0.75, custo: 1, saldo: 0 }] };
  const api = { get: vi.fn(async (path: string) => path === '/compras/9' ? detalhe : []), post: vi.fn() };
  TestBed.configureTestingModule({ providers: [{ provide: OficinaApi, useValue: api }] });
  const fixture = TestBed.createComponent(ComprasTela);
  fixture.componentInstance.secao = 'recebimentos';
  await fixture.componentInstance.abrir(9);
  await fixture.whenStable();
  const linhas = [...fixture.nativeElement.querySelectorAll('tr')].slice(1).map((tr: HTMLElement) =>
    [...tr.querySelectorAll('td')].slice(0, 5).map(td => td.textContent?.replace(/\s/g, ' ').trim()));
  expect(linhas[0]).toEqual(['Filtro', '10', 'R$ 1,00', '4', '6']);
  expect(linhas[1]).toEqual(['Óleo', '2,5', 'R$ 1,00', '0,75', '1,75']);
});

it.each([true,false])('recebe quantidades informadas ou todo o restante (parcial=%s)', async parcial=>{
  const detalhe={compra:{id:8,revisao:2},itens:[]};
  const api={get:vi.fn(async(path:string)=>path==='/compras/8'?detalhe:[]),post:vi.fn()};
  TestBed.configureTestingModule({providers:[{provide:OficinaApi,useValue:api}]});
  const tela=TestBed.createComponent(ComprasTela).componentInstance;
  tela.secao='recebimentos';
  await tela.abrir(8);
  tela.quantidades={3:4,7:0};
  await tela.receber(parcial);
  expect(api.post).toHaveBeenCalledWith('/compras/8/recebimento',parcial?{revisao:2,quantidades:{3:4}}:{revisao:2});
});
