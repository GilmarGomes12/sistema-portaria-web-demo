export type OcorrenciaStatus = 'ATIVO' | 'ENCERRADO';

export interface AnexoOcorrencia {
  id: number;
  nomeArquivo: string;
  tipoMime: string;
  tamanhoBytes: number;
  dataUpload: string;
  descricaoAnexo?: string;
  ordemExibicao: number;
  imagemBase64: string;
}

export interface OcorrenciaResumo {
  protocolo: string;
  dataHora: string;
  nomeFuncionario: string;
  descricaoInicio: string;
  totalAnexos: number;
  status: OcorrenciaStatus;
}

export interface OcorrenciaResponse {
  protocolo: string;
  dataHora: string;
  nomeFuncionario: string;
  descricao: string;
  status: OcorrenciaStatus;
  criadoEm: string;
  anexos: AnexoOcorrencia[];
}
