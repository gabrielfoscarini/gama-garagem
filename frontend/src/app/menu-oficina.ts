import type { Sessao } from './oficina-api';

interface Opcao {
  secao: string;
  nome: string;
  perfis: readonly Sessao['perfil'][];
}

interface Grupo {
  id: string;
  nome: string;
  opcoes: Opcao[];
}

const equipe = ['ADMINISTRADOR', 'ATENDENTE', 'MECANICO'] as const;
const atendimento = ['ADMINISTRADOR', 'ATENDENTE'] as const;
const administrador = ['ADMINISTRADOR'] as const;

export const menuOficina: Grupo[] = [
  { id: 'cadastros', nome: 'Cadastros', opcoes: [
    { secao: 'clientes', nome: 'Clientes', perfis: atendimento },
    { secao: 'fornecedores', nome: 'Fornecedores', perfis: equipe },
    { secao: 'pecas', nome: 'Peças e produtos', perfis: equipe },
    { secao: 'servicos', nome: 'Serviços', perfis: equipe },
    { secao: 'veiculos', nome: 'Veículos', perfis: atendimento }
  ] },
  { id: 'operacional', nome: 'Operacional', opcoes: [
    { secao: 'abrir-os', nome: 'Abertura de OS', perfis: atendimento },
    { secao: 'ordens', nome: 'Consulta de OS', perfis: equipe },
    { secao: 'fechar-os', nome: 'Fechamento de OS', perfis: equipe },
    { secao: 'orcamentos', nome: 'Orçamentos', perfis: equipe }
  ] },
  { id: 'estoque', nome: 'Estoque', opcoes: [
    { secao: 'estoque', nome: 'Saldos e movimentos', perfis: equipe },
    { secao: 'compras', nome: 'Compras', perfis: atendimento },
    { secao: 'recebimentos', nome: 'Recebimento de mercadorias', perfis: atendimento }
  ] },
  { id: 'relatorios', nome: 'Relatórios', opcoes: [
    { secao: 'relatorio-compras', nome: 'Compras recebidas', perfis: atendimento },
    { secao: 'relatorio-os', nome: 'OS concluídas', perfis: atendimento }
  ] },
  { id: 'suporte', nome: 'Suporte', opcoes: [
    { secao: 'oficina', nome: 'Dados da oficina', perfis: administrador },
    { secao: 'usuarios', nome: 'Usuários e perfis', perfis: administrador }
  ] }
];
