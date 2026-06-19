export type TipoOcupacao = 'PROPRIETARIO' | 'LOCATARIO';

export interface VeiculoDto {
  id?: number;
  marca?: string;
  modelo?: string;
  cor?: string;
  placa?: string;
}

export interface OcupanteDto {
  id?: number;
  nome: string;
  parentesco?: string;
  dataNasc?: string; // ISO date string
  celular?: string;
}

/** Resumo para tabela de listagem */
export interface MoradorResumo {
  id: number;
  bloco: string;
  apartamento: string;
  nome: string;
  tipoOcupacao: TipoOcupacao;
  dataCadastro?: string;
}

/** Resumo de ex-morador com campos de saída */
export interface ExMoradorResumo {
  id: number;
  bloco: string;
  apartamento: string;
  nome: string;
  tipoOcupacao: TipoOcupacao;
  dataCadastro?: string;
  dataSaida?: string;   // OffsetDateTime serializado como ISO string
  motivoSaida?: string;
}

/** Dados completos de um morador */
export interface MoradorResponse {
  id: number;
  bloco: string;
  apartamento: string;
  tipoOcupacao: TipoOcupacao;
  imobiliaria?: string;
  nome: string;
  dataNasc?: string;
  foneResidencial?: string;
  foneComercial?: string;
  celular?: string;
  email?: string;
  profissao?: string;
  nomeConjuge?: string;
  dataNascConjuge?: string;
  celularConjuge?: string;
  foneComercialConjuge?: string;
  emailConjuge?: string;
  contatoEmergencia?: string;
  celularEmergencia?: string;
  possuiAnimais: boolean;
  quantidadeAnimais?: number;
  quaisAnimais?: string;
  observacoes?: string;
  ativo: boolean;
  dataCadastro: string;
  criadoEm: string;
  atualizadoEm: string;
  ocupantes: OcupanteDto[];
  veiculos: VeiculoDto[];
}

/** Payload para criar/atualizar morador */
export interface MoradorRequest {
  bloco: string;
  apartamento: string;
  tipoOcupacao: TipoOcupacao;
  imobiliaria?: string;
  nome: string;
  dataNasc?: string;
  foneResidencial?: string;
  foneComercial?: string;
  celular?: string;
  email?: string;
  profissao?: string;
  nomeConjuge?: string;
  dataNascConjuge?: string;
  celularConjuge?: string;
  foneComercialConjuge?: string;
  emailConjuge?: string;
  contatoEmergencia?: string;
  celularEmergencia?: string;
  possuiAnimais: boolean;
  quantidadeAnimais?: number | null;
  quaisAnimais?: string;
  observacoes?: string;
  ocupantes: OcupanteDto[];
  veiculos: VeiculoDto[];
}

/** Resposta paginada da API Spring (Page<T>) */
export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}
