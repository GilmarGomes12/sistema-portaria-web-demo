import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { OcorrenciaResumo, OcorrenciaResponse } from '../models/ocorrencia.models';

@Injectable({ providedIn: 'root' })
export class OcorrenciaService {
  private readonly http = inject(HttpClient);
  private readonly API  = '/api/v1/ocorrencias';

  listar(data?: string): Observable<OcorrenciaResumo[]> {
    const params: Record<string, string> = {};
    if (data?.trim()) params['data'] = data.trim();
    return this.http.get<OcorrenciaResumo[]>(this.API, { params });
  }

  buscarPorProtocolo(protocolo: string): Observable<OcorrenciaResponse> {
    return this.http.get<OcorrenciaResponse>(`${this.API}/${protocolo}`);
  }

  registrar(
    protocolo: string,
    nomeFuncionario: string,
    descricao: string,
    fotos?: File[],
  ): Observable<OcorrenciaResponse> {
    const formData = new FormData();
    const dados    = JSON.stringify({ protocolo, nomeFuncionario, descricao });
    formData.append('dados', new Blob([dados], { type: 'application/json' }));
    fotos?.forEach((f) => formData.append('fotos', f, f.name));
    return this.http.post<OcorrenciaResponse>(this.API, formData);
  }

  excluir(protocolo: string): Observable<void> {
    return this.http.delete<void>(`${this.API}/${protocolo}`);
  }
}
