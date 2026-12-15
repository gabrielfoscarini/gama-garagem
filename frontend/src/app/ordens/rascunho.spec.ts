import { TestBed } from '@angular/core/testing';
import { expect, it, vi } from 'vitest';
import { OficinaApi } from '../oficina-api';
import { OrdensTela } from './ordens';

it('abre uma OS com o veículo, a queixa e a quilometragem e mostra o resumo', async () => {
  const os = {id: 25, queixa: 'Ruído', situacao: 'ABERTA', propostas: []};
  const api = {get: vi.fn(async (rota: string) => rota === '/os/25' ? os : []),
    post: vi.fn().mockResolvedValue({id: 25})};
  TestBed.configureTestingModule({providers: [{provide: OficinaApi, useValue: api}]});
  const tela = TestBed.createComponent(OrdensTela).componentInstance;
  tela.modo = 'abrir-os';
  await tela.ngOnInit();
  expect(tela.novo).toBe(true);
  tela.veiculoId = 8;
  tela.queixa = 'Ruído';
  tela.quilometragem = 12000;
  await tela.criar();
  expect(api.post).toHaveBeenCalledWith('/os', {veiculoId: 8, queixa: 'Ruído', quilometragem: 12000});
  expect(tela.os()?.id).toBe(25);
  expect(tela.aba()).toBe('resumo');
  expect(tela.novo).toBe(false);
});

it('mantém versão, situação e total visíveis ao trocar entre Produto e Serviço', async () => {
  const linha = {id:12,tipo:'PECA',catalogoId:3,quantidade:1,precoUnitario:4,subtotal:4,substituiId:null,
    vigente:false,bloqueada:false,executadoEm:null,versaoId:1,descricao:'Filtro de óleo',saldo:0};
  const os = {id:5,numero:'5',situacao:'ABERTA',modelo:'Gol',placa:'ABC-1234',cliente:'Ana',queixa:'Ruído',
    quilometragem:100,diagnostico:null,totalAprovado:0,linhas:[linha],eventos:[],
    propostas:[{id:1,numero:2,tipo:'INICIAL',situacao:'RASCUNHO',totalAnterior:0,totalProposto:4,
      criacao:'',envio:null,decisao:null,linhas:[linha]}]};
  const api = {get: vi.fn(async (path: string) => path === '/os/5' ? os : []), post: vi.fn()};
  TestBed.configureTestingModule({providers:[{provide:OficinaApi,useValue:api}]});
  const fixture = TestBed.createComponent(OrdensTela);
  const tela = fixture.componentInstance;
  tela.perfil = 'ATENDENTE';
  await tela.carregar(5);
  tela.aba.set('proposta');
  await fixture.whenStable();

  const faixa = () => fixture.nativeElement.querySelector('.faixa-orcamento') as HTMLElement | null;
  expect(faixa(), 'a faixa do orçamento precisa existir').not.toBeNull();
  for (const texto of ['Versão 2', 'Rascunho', '4,00']) expect(faixa()!.textContent).toContain(texto);

  tela.trocarPainel('SERVICO');
  await fixture.whenStable();
  for (const texto of ['Versão 2', 'Rascunho', '4,00']) expect(faixa()!.textContent).toContain(texto);
});

it('adiciona ao rascunho, substitui linha e envia para decisão',async()=>{
  const linha={id:12,tipo:'PECA',catalogoId:3,quantidade:1,precoUnitario:4,substituiId:null};
  const os={id:5,propostas:[{situacao:'RASCUNHO',linhas:[linha]}]};
  const api={get:vi.fn(async(path:string)=>path==='/os/5'?os:{}),post:vi.fn()};
  TestBed.configureTestingModule({providers:[{provide:OficinaApi,useValue:api}]});
  const tela=TestBed.createComponent(OrdensTela).componentInstance;
  await tela.carregar(5);
  tela.trocarPainel('PECA'); tela.catalogoId=9; tela.substituiId=7; tela.preco=8;
  await tela.adicionar();
  expect(api.post).toHaveBeenCalledWith('/os/5/propostas',{enviar:false,linhasAnteriores:['PECA:12'],
    linhas:[expect.objectContaining({catalogoId:3}),{tipo:'PECA',catalogoId:9,quantidade:1,precoUnitario:8,substituiId:7}]});
  await tela.enviarOrcamento();
  expect(api.post).toHaveBeenLastCalledWith('/os/5/propostas',expect.objectContaining({enviar:true,linhas:[expect.objectContaining({catalogoId:3})]}));
});

it('usa um único destaque âmbar no orçamento editável', async () => {
  const linha = {id:12,tipo:'PECA',catalogoId:3,quantidade:1,precoUnitario:4,subtotal:4,substituiId:null,
    vigente:false,bloqueada:false,executadoEm:null,versaoId:1,descricao:'Filtro',saldo:0};
  const os = {id:5,numero:'5',situacao:'ABERTA',modelo:'Gol',placa:'ABC1234',cliente:'Ana',queixa:'x',quilometragem:1,
    diagnostico:null,totalAprovado:0,linhas:[linha],eventos:[],
    propostas:[{id:1,numero:1,tipo:'INICIAL',situacao:'RASCUNHO',totalAnterior:0,totalProposto:4,criacao:'',envio:null,decisao:null,linhas:[linha]}]};
  const api = {get: vi.fn(async (p: string) => p === '/os/5' ? os : []), post: vi.fn()};
  TestBed.configureTestingModule({providers:[{provide:OficinaApi,useValue:api}]});
  const fixture = TestBed.createComponent(OrdensTela);
  fixture.componentInstance.perfil = 'ATENDENTE';
  await fixture.componentInstance.carregar(5);
  fixture.componentInstance.aba.set('proposta');
  fixture.componentInstance.trocarPainel('PECA');
  await fixture.whenStable();
  const ambar = [...fixture.nativeElement.querySelectorAll('.primario')].map((b: HTMLElement) => b.textContent?.trim());
  expect(ambar).toEqual(['Enviar para decisão']);
  expect(fixture.nativeElement.textContent.match(/R\$\s?4,00/g)?.length ?? 0).toBeGreaterThan(0);
  expect(fixture.nativeElement.textContent).not.toContain('Total proposto');
});
