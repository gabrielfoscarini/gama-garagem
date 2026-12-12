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
