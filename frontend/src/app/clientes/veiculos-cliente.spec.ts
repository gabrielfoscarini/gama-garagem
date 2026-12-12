import { TestBed } from '@angular/core/testing';
import { expect, it, vi } from 'vitest';
import { VeiculosCliente } from './veiculos-cliente';
import { OficinaApi } from '../oficina-api';

it('abre o histórico e exibe titulares atual e anterior', async () => {
  const get = vi.fn().mockResolvedValueOnce([{id:7, placa:'ABC1234'}]).mockResolvedValueOnce({
    titulares:[{id:2,nomeCliente:'Ana',inicio:'2026-01-01',fim:null},{id:1,nomeCliente:'Beto',inicio:'2025-01-01',fim:'2026-01-01'}], ordens:[]
  });
  TestBed.configureTestingModule({providers:[{provide:OficinaApi,useValue:{get}}]});
  const tela = TestBed.createComponent(VeiculosCliente);
  tela.componentRef.setInput('clienteId', 4);
  await tela.whenStable();
  const historico = [...tela.nativeElement.querySelectorAll('button')]
    .find((b: HTMLButtonElement) => b.textContent?.trim() === 'Histórico') as HTMLButtonElement;
  expect(historico, 'o botão Histórico precisa existir na linha do veículo').toBeDefined();
  historico.click();
  await tela.whenStable();
  expect(get).toHaveBeenCalledWith('/veiculos/7/historico');
  for(const texto of ['Ana','Beto','Em aberto']) expect(tela.nativeElement.textContent).toContain(texto);
});
