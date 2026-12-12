import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { expect,it,vi } from 'vitest';
import { OficinaApi } from '../oficina-api';
import { PropostaPublica } from './proposta-publica';

function montar(){
  const api={get:vi.fn(),post:vi.fn()};
  TestBed.configureTestingModule({providers:[{provide:OficinaApi,useValue:api}]});
  const fixture=TestBed.createComponent(PropostaPublica);
  fixture.componentRef.setInput('token','teste');
  const tela=fixture.componentInstance;
  tela.nome='Ana'; tela.cpf='123'; tela.email='ana@example.invalid';
  return {api,tela};
}
it('exige aceite para aprovar',async()=>{
  const {api,tela}=montar(); await tela.decidir('APROVADA');
  expect(api.post).not.toHaveBeenCalled(); expect(tela.erro()).toContain('aceite');
});
it('mostra link vencido ao receber 410',async()=>{
  const {api,tela}=montar(); api.get.mockRejectedValue(new HttpErrorResponse({status:410}));
  await tela.carregar(); expect(tela.vencido()).toBe(true);
});
it('recarrega a decisão já registrada ao receber 409',async()=>{
  const {api,tela}=montar(); api.post.mockRejectedValue(new HttpErrorResponse({status:409}));
  api.get.mockResolvedValue({decisao:{resposta:'APROVADA'}});
  await tela.decidir('RECUSADA'); expect(tela.proposta()?.decisao?.resposta).toBe('APROVADA');
});
