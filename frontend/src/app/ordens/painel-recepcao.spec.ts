import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { afterEach, expect, it, vi } from 'vitest';
import { OficinaApi } from '../oficina-api';
import { PainelRecepcao } from './painel-recepcao';

afterEach(() => vi.useRealTimers());

it('distingue a etapa por texto, e não apenas por cor', async () => {
  const get = vi.fn().mockResolvedValue([
    { numero: '17', modelo: 'VW Gol', etapa: 'Em diagnóstico' },
    { numero: '18', modelo: 'Chevrolet Onix', etapa: 'Pronto para retirada' }
  ]);
  TestBed.configureTestingModule({ providers: [{ provide: OficinaApi, useValue: { get } }] });
  const tela = TestBed.createComponent(PainelRecepcao);
  tela.detectChanges();
  await Promise.resolve();
  tela.detectChanges();
  const etapas = [...tela.nativeElement.querySelectorAll('[data-etapa]')] as HTMLElement[];
  expect(etapas.map(celula => celula.getAttribute('data-etapa')))
    .toEqual(['Em diagnóstico', 'Pronto para retirada']);
  for (const celula of etapas) expect(celula.textContent?.trim()).toBeTruthy();
  tela.destroy();
});

it('atualiza a cada 15 s, conserva a última leitura offline e apaga os dados ao perder a permissão', async () => {
  vi.useFakeTimers();
  const linhas = [{ numero: '17', modelo: 'Carro de teste', etapa: 'Em diagnóstico' }];
  const get = vi.fn().mockResolvedValueOnce(linhas)
    .mockRejectedValueOnce(new HttpErrorResponse({ status: 0 }))
    .mockResolvedValueOnce([])
    .mockRejectedValueOnce(new HttpErrorResponse({ status: 403 }));
  TestBed.configureTestingModule({providers: [{provide: OficinaApi, useValue: {get}}]});
  const tela = TestBed.createComponent(PainelRecepcao);
  tela.detectChanges();
  await Promise.resolve();
  tela.detectChanges();
  expect(tela.nativeElement.textContent).toContain('Carro de teste');
  await vi.advanceTimersByTimeAsync(14_999);
  expect(get).toHaveBeenCalledTimes(1);
  await vi.advanceTimersByTimeAsync(1);
  tela.detectChanges();
  expect(tela.nativeElement.textContent).toContain('Painel sem conexão');
  expect(tela.nativeElement.textContent).toContain('Carro de teste');
  await vi.advanceTimersByTimeAsync(15_000);
  tela.detectChanges();
  expect(tela.nativeElement.textContent).toContain('Nenhum veículo');
  expect(tela.nativeElement.textContent).not.toContain('Carro de teste');
  await vi.advanceTimersByTimeAsync(15_000);
  tela.detectChanges();
  expect(tela.nativeElement.textContent).toContain('Acesso de exibição necessário');
  tela.destroy();
  await vi.advanceTimersByTimeAsync(30_000);
  expect(get).toHaveBeenCalledTimes(4);
});
