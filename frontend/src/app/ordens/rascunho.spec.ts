import { TestBed } from '@angular/core/testing';
import { expect, it, vi } from 'vitest';
import { OficinaApi } from '../oficina-api';
import { OrdensTela } from './ordens';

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
