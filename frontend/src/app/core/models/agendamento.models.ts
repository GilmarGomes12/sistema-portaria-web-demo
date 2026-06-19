import { PageResponse } from './morador.models';

export type PeriodoReserva = 'MANHA' | 'TARDE' | 'NOITE';
export type StatusAgendamento = 'ATIVO' | 'CANCELADO';
export type TipoDocumentoAgendamento = 'TERMO_RESPONSABILIDADE' | 'REGULAMENTO';

export const PERIODO_LABELS: Record<PeriodoReserva, string> = {
  MANHA: 'Manhã',
  TARDE: 'Tarde',
  NOITE: 'Noite',
};

export const LOCAIS_RESERVA: string[] = [
  'Salão de Festas',
  'Quadra',
  'Mudança',
  'Quiosque Bloco 1',
  'Quiosque Bloco 2',
  'Quiosque Bloco 3',
  'Quiosque Bloco 4',
];

export interface AgendamentoResumo {
  id: number;
  codigo: string;
  nomeMorador: string;
  bloco: string;
  apartamento: string;
  dataReserva: string; // ISO date YYYY-MM-DD
  localReserva: string;
  periodo: PeriodoReserva;
  telefoneContato?: string;
  status: StatusAgendamento;
  criadoEm: string;
}

export interface AgendamentoResponse {
  id: number;
  codigo: string;
  nomeMorador: string;
  bloco: string;
  apartamento: string;
  dataReserva: string;
  localReserva: string;
  periodo: PeriodoReserva;
  telefoneContato?: string;
  emailContato?: string;
  observacoes?: string;
  status: StatusAgendamento;
  moradorId?: number;
  criadoEm: string;
  atualizadoEm: string;
}

export interface AgendamentoRequest {
  nomeMorador: string;
  bloco: string;
  apartamento: string;
  dataReserva: string;
  localReserva: string;
  periodo: PeriodoReserva;
  telefoneContato?: string;
  emailContato?: string;
  observacoes?: string;
  moradorId?: number;
}

export interface DocumentoAgendamentoResponse {
  id: number;
  tipo: TipoDocumentoAgendamento;
  nomeArquivo: string;
  tamanhoBytes: number;
  versao: number;
  ativo: boolean;
  dataUpload: string;
  usuarioUpload: string;
}

export type { PageResponse };
