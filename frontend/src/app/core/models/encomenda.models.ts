export type TipoEncomenda = 'PACOTE' | 'CARTA' | 'OBJETO_GRANDE';

export const TIPO_ENCOMENDA_LABELS: Record<TipoEncomenda, string> = {
  PACOTE:        'Pacote',
  CARTA:         'Carta / Documento',
  OBJETO_GRANDE: 'Objeto Grande',
};

/** Resumo para a tabela de listagem */
export interface EncomendaResumo {
  id: number;
  protocolo: string;
  dataHoraRecebimento: string;   // ISO OffsetDateTime
  nomeDestinatario: string;
  bloco: string;
  apartamento: string;
  tipoEncomenda: TipoEncomenda;
  codigoRastreio?: string;
  empresaEntrega?: string;
  nomeEntregador?: string;
  rgEntregador?: string;
  nomePorteiro: string;
  quemRetirou?: string;
  dataHoraRetirada?: string;
  observacoes?: string;
  telefone?: string;
  pendente: boolean;
}

/** Dados completos de uma encomenda */
export interface EncomendaResponse {
  id: number;
  protocolo: string;
  dataHoraRecebimento: string;
  nomeDestinatario: string;
  bloco: string;
  apartamento: string;
  telefone?: string;
  tipoEncomenda: TipoEncomenda;
  codigoRastreio?: string;
  empresaEntrega?: string;
  nomeEntregador?: string;
  rgEntregador?: string;
  nomePorteiro: string;
  observacoes?: string;
  quemRetirou?: string;
  dataHoraRetirada?: string;
  moradorId?: number;
  nomeMorador?: string;
  pendente: boolean;
}

/** Payload para criar ou atualizar uma encomenda */
export interface EncomendaRequest {
  nomeDestinatario: string;
  bloco: string;
  apartamento: string;
  telefone?: string;
  tipoEncomenda?: TipoEncomenda;
  codigoRastreio?: string;
  empresaEntrega?: string;
  nomeEntregador?: string;
  rgEntregador?: string;
  nomePorteiro: string;
  observacoes?: string;
  moradorId?: number;
}

/** Payload para registrar retirada */
export interface RegistrarRetiradaRequest {
  quemRetirou: string;
}

/** Resposta do endpoint de notificação WhatsApp */
export interface NotificarWhatsAppResponse {
  url: string;
}
