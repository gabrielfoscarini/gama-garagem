import { TestBed } from '@angular/core/testing';
import { expect, it, vi } from 'vitest';
import { OficinaApi } from '../oficina-api';
import { ComprasTela } from './compras';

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
