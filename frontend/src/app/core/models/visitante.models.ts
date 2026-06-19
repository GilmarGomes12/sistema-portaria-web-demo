export interface PerfilVisitanteResponse {
  id: number;
  nome: string;
  rg?: string;
  telefone?: string;
}

export interface PerfilVisitanteRequest {
  nome: string;
  rg?: string;
  telefone?: string;
}

/** Resumo para a tabela de listagem */
export interface VisitaResumo {
  id: number;
  codigo: string;
  nomeVisitante: string;
  bloco: string;
  apartamento: string;
  dataVisita: string;   // ISO date
  horaEntrada: string;  // HH:mm:ss
  horaSaida?: string;
  quemAutorizou: string;
  observacoes?: string;
}

/** Dados completos de uma visita */
export interface VisitaResponse {
  id: number;
  codigo: string;
  nomeVisitante: string;
  bloco: string;
  apartamento: string;
  dataVisita: string;
  horaEntrada: string;
  horaSaida?: string;
  quemAutorizou: string;
  observacoes?: string;
  perfilId?: number;
  moradorId?: number;
  nomeMorador?: string;
}

export interface VisitaRequest {
  codigo?: string;
  nomeVisitante: string;
  bloco: string;
  apartamento: string;
  dataVisita?: string;
  horaEntrada?: string;
  horaSaida?: string;
  quemAutorizou: string;
  observacoes?: string;
  perfilId?: number;
  moradorId?: number;
}
