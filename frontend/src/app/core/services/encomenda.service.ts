import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  EncomendaRequest,
  EncomendaResponse,
  EncomendaResumo,
  NotificarWhatsAppResponse,
  RegistrarRetiradaRequest,
} from '../models/encomenda.models';
import { PageResponse } from '../models/morador.models';

@Injectable({ providedIn: 'root' })
export class EncomendaService {
  private readonly http = inject(HttpClient);
  private readonly API = '/api/v1/encomendas';

  listar(
    termo?: string,
    pendentes = true,
    page = 0,
    size = 20,
  ): Observable<PageResponse<EncomendaResumo>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('pendentes', pendentes)
      .set('sort', 'dataHoraRecebimento,desc');
    if (termo?.trim()) params = params.set('termo', termo.trim());
    return this.http.get<PageResponse<EncomendaResumo>>(this.API, { params });
  }

  buscarPorId(id: number): Observable<EncomendaResponse> {
    return this.http.get<EncomendaResponse>(`${this.API}/${id}`);
  }

  registrar(request: EncomendaRequest): Observable<EncomendaResponse> {
    return this.http.post<EncomendaResponse>(this.API, request);
  }

  atualizar(id: number, request: EncomendaRequest): Observable<EncomendaResponse> {
    return this.http.put<EncomendaResponse>(`${this.API}/${id}`, request);
  }

  registrarRetirada(id: number, request: RegistrarRetiradaRequest): Observable<EncomendaResponse> {
    return this.http.patch<EncomendaResponse>(`${this.API}/${id}/retirada`, request);
  }

  notificarWhatsApp(id: number): Observable<NotificarWhatsAppResponse> {
    return this.http.patch<NotificarWhatsAppResponse>(`${this.API}/${id}/notificar`, {});
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.API}/${id}`);
  }
}
