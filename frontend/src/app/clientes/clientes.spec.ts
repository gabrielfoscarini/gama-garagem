import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ClientesTela } from './clientes';
import { OficinaApi } from '../oficina-api';

describe('Clientes', () => {
  const api = { get: vi.fn().mockResolvedValue([]), listar: vi.fn(), put: vi.fn(), cadastrar: vi.fn(), consultar: vi.fn() };
  beforeEach(() => {
    vi.resetAllMocks();
    api.listar.mockResolvedValue({ clientes: [], total: 0, paginas: 0 });
    TestBed.configureTestingModule({ imports: [ClientesTela], providers: [{ provide: OficinaApi, useValue: api }] });
  });

  const resumo = (dados: Partial<Record<string, unknown>>) =>
    ({ id: 1, nome: 'Cliente', telefone: null, veiculos: 0, ordensAbertas: 0, ultimaVisita: null, ...dados });

  it('resume a frota, os atendimentos em aberto e a última visita em uma linha', async () => {
    const tela = TestBed.createComponent(ClientesTela);
    await tela.whenStable();
    expect(tela.componentInstance.contexto(resumo({ veiculos: 2, ordensAbertas: 1, ultimaVisita: '2026-11-28' })))
      .toBe('2 veículos · 1 atendimento em aberto · esteve aqui em 28/11');
    expect(tela.componentInstance.contexto(resumo({ veiculos: 1, ordensAbertas: 2, ultimaVisita: '2026-12-04' })))
      .toBe('1 veículo · 2 atendimentos em aberto · esteve aqui em 04/12');
  });

  it('não deixa separador solto no cliente sem veículo e sem atendimento', async () => {
    const tela = TestBed.createComponent(ClientesTela);
    await tela.whenStable();
    const linha = tela.componentInstance.contexto(resumo({}));
    expect(linha).toBe('Sem veículo cadastrado');
    expect(linha).not.toContain(' ·  · ');
    expect(linha.trim().endsWith('·')).toBe(false);
  });

  it('não escreve "undefined" quando a API não traz as contagens', async () => {
    const tela = TestBed.createComponent(ClientesTela);
    await tela.whenStable();
    const antigo = { id: 9, nome: 'Cliente de API antiga', telefone: '45 3277-1180' } as never;
    const linha = tela.componentInstance.contexto(antigo);
    expect(linha).toBe('Sem veículo cadastrado');
    expect(linha).not.toContain('undefined');
    expect(linha).not.toContain('NaN');
  });

  it('consulta ao digitar, sem botão, e sempre a partir da primeira página', async () => {
    const tela = TestBed.createComponent(ClientesTela);
    await tela.whenStable();
    api.listar.mockClear();
    tela.componentInstance.pagina.set(3);
    vi.useFakeTimers();
    try {
      tela.componentInstance.filtrar('ana');
      expect(api.listar).not.toHaveBeenCalled();
      await vi.advanceTimersByTimeAsync(400);
      expect(api.listar).toHaveBeenCalledWith('ana', 0);
    } finally { vi.useRealTimers(); }
  });

  it('descarta a resposta antiga que chega depois da mais recente', async () => {
    const tela = TestBed.createComponent(ClientesTela);
    await tela.whenStable();
    let liberarAntiga!: (v: unknown) => void;
    let liberarNova!: (v: unknown) => void;
    api.listar
      .mockImplementationOnce(() => new Promise(resolve => { liberarAntiga = resolve; }))
      .mockImplementationOnce(() => new Promise(resolve => { liberarNova = resolve; }));
    const antiga = tela.componentInstance.carregar('a', 0);
    const nova = tela.componentInstance.carregar('ab', 0);
    liberarNova({ clientes: [resumo({ id: 2, nome: 'Resultado novo' })], total: 1, paginas: 1 });
    await nova;
    liberarAntiga({ clientes: [resumo({ id: 1, nome: 'Resultado antigo' })], total: 1, paginas: 1 });
    await antiga;
    expect(tela.componentInstance.lista()?.clientes[0].nome).toBe('Resultado novo');
  });

  it('reserva o destaque de ação principal para um único botão da ficha', async () => {
    const tela = TestBed.createComponent(ClientesTela);
    await tela.whenStable();
    api.consultar.mockResolvedValue({ id: 5, nome: 'Ana', cpf: null, telefone: '123' });
    await tela.componentInstance.consultar(5);
    await tela.whenStable();
    expect(tela.nativeElement.querySelectorAll('.primario').length).toBe(1);
    const abas = [...tela.nativeElement.querySelectorAll('[role="tab"], nav button')];
    expect(abas.some((b: HTMLElement) => b.getAttribute('aria-current') === 'page')).toBe(true);
  });

  it('busca pendente não tira o usuário da ficha nem do formulário', async () => {
    const tela = TestBed.createComponent(ClientesTela);
    await tela.whenStable();
    const c = tela.componentInstance;
    api.consultar.mockResolvedValue({ id: 5, nome: 'Ana', cpf: null, telefone: '1' });
    vi.useFakeTimers();
    try {
      c.filtrar('ana');
      await c.consultar(5);
      await vi.advanceTimersByTimeAsync(400);
      expect(c.tela()).toBe('detalhe');
      c.voltar();
      await vi.advanceTimersByTimeAsync(0);
      c.filtrar('be');
      c.novo();
      await vi.advanceTimersByTimeAsync(400);
      expect(c.tela()).toBe('novo');
    } finally { vi.useRealTimers(); }
  });

  it('mostra o ano quando a última visita é de outro ano', async () => {
    const tela = TestBed.createComponent(ClientesTela);
    await tela.whenStable();
    const ano = new Date().getFullYear();
    expect(tela.componentInstance.contexto(resumo({ veiculos: 1, ultimaVisita: `${ano - 1}-03-07` })))
      .toBe(`1 veículo · esteve aqui em 07/03/${ano - 1}`);
    expect(tela.componentInstance.contexto(resumo({ veiculos: 1, ultimaVisita: `${ano}-03-07` })))
      .toBe('1 veículo · esteve aqui em 07/03');
  });

  it('avisa que está consultando na primeira carga', async () => {
    api.listar.mockReturnValue(new Promise(() => {}));
    const tela = TestBed.createComponent(ClientesTela);
    tela.detectChanges();
    await Promise.resolve();
    tela.detectChanges();
    expect(tela.nativeElement.textContent).toContain('Consultando');
  });

  it('exibe a lista vazia, cadastra e mostra o identificador devolvido pela API', async () => {
    const tela = TestBed.createComponent(ClientesTela);
    await tela.whenStable();
    expect(tela.nativeElement.textContent).toContain('Nenhum cliente encontrado');
    const componente = tela.componentInstance;
    componente.novo();
    componente.dados.cpf = 'DOCUMENTO-TESTE';
    api.cadastrar.mockResolvedValue({ ...componente.dados, id: 17 });
    await componente.salvar();
    await tela.whenStable();
    expect(tela.nativeElement.textContent).toContain('Cadastro #17');
    expect(tela.nativeElement.textContent).toContain('DOCUMENTO-TESTE');
  });

  it('edita o cliente e abre a ficha atualizada', async () => {
    const fixture = TestBed.createComponent(ClientesTela);
    await fixture.whenStable();
    const tela = fixture.componentInstance;
    const cliente = {id: 17, nome: 'Ana', cpf: null, telefone: '123'};
    tela.editar(cliente);
    expect(tela.dados.telefone).toBe('123');
    tela.dados.nome = 'Ana Silva';
    api.put.mockResolvedValue({...cliente, nome: 'Ana Silva'});
    await tela.salvar();
    await fixture.whenStable();
    expect(api.put).toHaveBeenCalledWith('/clientes/17', {nome:'Ana Silva', cpf:'', telefone:'123'});
    expect(fixture.nativeElement.textContent).toContain('Ana Silva');
    expect(api.cadastrar).not.toHaveBeenCalled();
  });

  it('aponta o formulário vazio sem gravar', async () => {
    const tela = TestBed.createComponent(ClientesTela);
    await tela.whenStable();
    tela.componentInstance.novo();
    await tela.componentInstance.salvar();
    await tela.whenStable();
    expect(api.cadastrar).not.toHaveBeenCalled();
    expect(tela.nativeElement.querySelector('[role="alert"]').textContent).toContain('cadastro está vazio');
  });

  it('preserva os dados para corrigir ou repetir uma gravação que falhou', async () => {
    const tela = TestBed.createComponent(ClientesTela);
    await tela.whenStable();
    tela.componentInstance.novo();
    tela.componentInstance.dados.nome = 'Cadastro de teste';
    api.cadastrar.mockRejectedValue(new HttpErrorResponse({ status: 503, error: { mensagem: 'Banco indisponível.' } }));
    await tela.componentInstance.salvar();
    expect(tela.componentInstance.erro()).toBe('Banco indisponível.');
    expect(tela.componentInstance.dados.nome).toBe('Cadastro de teste');
    expect(tela.componentInstance.tela()).toBe('novo');
  });
});
