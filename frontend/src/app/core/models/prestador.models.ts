export type CategoriaPrestador =
  | 'FUNCIONARIO_FIXO'
  | 'FUNCIONARIO_EVENTUAL'
  | 'PRESTADOR_CONDOMINIO'
  | 'PRESTADOR_MANUTENCAO'
  | 'PRESTADOR_ENTREGA'
  | 'OUTROS';

export type Periodicidade =
  | 'DIARIA'
  | 'SEMANAL'
  | 'QUINZENAL'
  | 'MENSAL'
  | 'BIMESTRAL'
  | 'ESPORADICA';

export type LocalServico = 'APARTAMENTO' | 'CONDOMINIO';

export const CATEGORIA_LABELS: Record<CategoriaPrestador, string> = {
  FUNCIONARIO_FIXO:       'Funcionário Fixo',
  FUNCIONARIO_EVENTUAL:   'Funcionário Eventual',
  PRESTADOR_CONDOMINIO:   'Prestador do Condomínio',
  PRESTADOR_MANUTENCAO:   'Prestador de Manutenção',
  PRESTADOR_ENTREGA:      'Prestador de Entrega',
  OUTROS:                 'Outros',
};

export const PERIODICIDADE_LABELS: Record<Periodicidade, string> = {
  DIARIA:      'Diária',
  SEMANAL:     'Semanal',
  QUINZENAL:   'Quinzenal',
  MENSAL:      'Mensal',
  BIMESTRAL:   'Bimestral',
  ESPORADICA:  'Esporádica',
};

/** Resumo para a tabela de listagem */
export interface PrestadorResumo {
  id: number;
  nomePrestador: string;
  rg: string;
  telefone: string;
  nomeEmpresa?: string;
  servico?: string;
  localServico: LocalServico;
  bloco?: string;
  apartamento?: string;
  dataHoraEntrada: string;   // ISO OffsetDateTime
  dataHoraSaida?: string;
  quemAutorizou: string;
  categoria?: CategoriaPrestador;
}

/** Dados completos de um registro de visita */
export interface PrestadorResponse {
  id: number;
  nomePrestador: string;
  rg: string;
  telefone: string;
  nomeEmpresa?: string;
  servico?: string;
  localServico: LocalServico;
  bloco?: string;
  apartamento?: string;
  dataHoraEntrada: string;
  dataHoraSaida?: string;
  quemAutorizou: string;
  observacoes?: string;
  // Dados do perfil
  perfilId?: number;
  categoria?: CategoriaPrestador;
  periodicidade?: Periodicidade;
  servicoPadrao?: string;
  totalVisitas?: number;
  ultimaVisita?: string;
  // Dados do morador
  moradorId?: number;
  nomeMorador?: string;
}

/** Payload para criar ou atualizar um registro de visita */
export interface PrestadorRequest {
  nomePrestador: string;
  rg: string;
  telefone: string;
  nomeEmpresa?: string;
  servico?: string;
  localServico: LocalServico;
  bloco?: string;
  apartamento?: string;
  dataHoraEntrada?: string;
  dataHoraSaida?: string;
  quemAutorizou: string;
  observacoes?: string;
  perfilId?: number;
  moradorId?: number;
}

/** Perfil permanente do prestador */
export interface PerfilPrestadorResponse {
  id: number;
  nomeEmpresa: string;
  nomePrestador: string;
  rg: string;
  telefone: string;
  categoria: CategoriaPrestador;
  periodicidade: Periodicidade;
  servicoPadrao?: string;
  observacoes?: string;
  ativo: boolean;
  totalVisitas: number;
  ultimaVisita?: string;
  dataCadastro: string;
}

export interface PerfilPrestadorRequest {
  nomeEmpresa: string;
  nomePrestador: string;
  rg: string;
  telefone: string;
  categoria?: CategoriaPrestador;
  periodicidade?: Periodicidade;
  servicoPadrao?: string;
  observacoes?: string;
}
