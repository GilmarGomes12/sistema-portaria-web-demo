import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  AgendamentoRequest,
  AgendamentoResponse,
  AgendamentoResumo,
  DocumentoAgendamentoResponse,
  TipoDocumentoAgendamento,
  PageResponse,
} from '../models/agendamento.models';

@Injectable({ providedIn: 'root' })
export class AgendamentoService {
  private readonly http = inject(HttpClient);
  private readonly API = '/api/v1/agendamentos';
  private readonly DOC_API = '/api/v1/documentos-agendamento';

  listar(
    termo?: string,
    data?: string,
    page = 0,
    size = 20,
  ): Observable<PageResponse<AgendamentoResumo>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', 'dataReserva,desc');
    if (termo?.trim()) params = params.set('termo', termo.trim());
    if (data) params = params.set('data', data);
    return this.http.get<PageResponse<AgendamentoResumo>>(this.API, { params });
  }

  buscarPorId(id: number): Observable<AgendamentoResponse> {
    return this.http.get<AgendamentoResponse>(`${this.API}/${id}`);
  }

  registrar(request: AgendamentoRequest): Observable<AgendamentoResponse> {
    return this.http.post<AgendamentoResponse>(this.API, request);
  }

  atualizar(id: number, request: AgendamentoRequest): Observable<AgendamentoResponse> {
    return this.http.put<AgendamentoResponse>(`${this.API}/${id}`, request);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.API}/${id}`);
  }

  notificarTermo(id: number): Observable<{ url: string }> {
    return this.http.get<{ url: string }>(`${this.API}/${id}/notificar/termo`);
  }

  notificarLista(id: number): Observable<{ url: string }> {
    return this.http.get<{ url: string }>(`${this.API}/${id}/notificar/lista`);
  }

  notificarRegulamento(id: number): Observable<{ url: string }> {
    return this.http.get<{ url: string }>(`${this.API}/${id}/notificar/regulamento`);
  }

  getDocumentoAtivo(tipo: TipoDocumentoAgendamento): Observable<DocumentoAgendamentoResponse> {
    const params = new HttpParams().set('tipo', tipo);
    return this.http.get<DocumentoAgendamentoResponse>(this.DOC_API, { params });
  }

  uploadDocumento(tipo: TipoDocumentoAgendamento, arquivo: File): Observable<DocumentoAgendamentoResponse> {
    const formData = new FormData();
    formData.append('tipo', tipo);
    formData.append('arquivo', arquivo);
    return this.http.post<DocumentoAgendamentoResponse>(this.DOC_API, formData);
  }
}
