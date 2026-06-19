import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  PerfilVisitanteRequest,
  PerfilVisitanteResponse,
  VisitaRequest,
  VisitaResponse,
  VisitaResumo,
} from '../models/visitante.models';
import { PageResponse } from '../models/morador.models';

@Injectable({ providedIn: 'root' })
export class VisitanteService {
  private readonly http = inject(HttpClient);
  private readonly API_PERFIS = '/api/v1/perfis-visitante';
  private readonly API_VISITAS = '/api/v1/visitas';

  // ── Perfis ────────────────────────────────────────────────────────────────

  listarPerfis(termo?: string, page = 0, size = 20): Observable<PageResponse<PerfilVisitanteResponse>> {
    let params = new HttpParams().set('page', page).set('size', size).set('sort', 'nome');
    if (termo?.trim()) params = params.set('termo', termo.trim());
    return this.http.get<PageResponse<PerfilVisitanteResponse>>(this.API_PERFIS, { params });
  }

  criarPerfil(request: PerfilVisitanteRequest): Observable<PerfilVisitanteResponse> {
    return this.http.post<PerfilVisitanteResponse>(this.API_PERFIS, request);
  }

  atualizarPerfil(id: number, request: PerfilVisitanteRequest): Observable<PerfilVisitanteResponse> {
    return this.http.put<PerfilVisitanteResponse>(`${this.API_PERFIS}/${id}`, request);
  }

  // ── Visitas ───────────────────────────────────────────────────────────────

  listarVisitas(termo?: string, page = 0, size = 20): Observable<PageResponse<VisitaResumo>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', 'dataVisita,horaEntrada,desc');
    if (termo?.trim()) params = params.set('termo', termo.trim());
    return this.http.get<PageResponse<VisitaResumo>>(this.API_VISITAS, { params });
  }

  buscarPorId(id: number): Observable<VisitaResponse> {
    return this.http.get<VisitaResponse>(`${this.API_VISITAS}/${id}`);
  }

  buscarPorCodigo(codigo: string): Observable<VisitaResponse> {
    return this.http.get<VisitaResponse>(`${this.API_VISITAS}/codigo/${encodeURIComponent(codigo)}`);
  }

  registrarEntrada(request: VisitaRequest): Observable<VisitaResponse> {
    return this.http.post<VisitaResponse>(this.API_VISITAS, request);
  }

  registrarSaida(id: number): Observable<VisitaResponse> {
    return this.http.patch<VisitaResponse>(`${this.API_VISITAS}/${id}/saida`, {});
  }

  atualizar(id: number, request: VisitaRequest): Observable<VisitaResponse> {
    return this.http.put<VisitaResponse>(`${this.API_VISITAS}/${id}`, request);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.API_VISITAS}/${id}`);
  }
}
