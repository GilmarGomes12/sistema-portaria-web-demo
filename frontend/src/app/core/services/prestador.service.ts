import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  CategoriaPrestador,
  PerfilPrestadorRequest,
  PerfilPrestadorResponse,
  PrestadorRequest,
  PrestadorResponse,
  PrestadorResumo,
} from '../models/prestador.models';
import { PageResponse } from '../models/morador.models';

@Injectable({ providedIn: 'root' })
export class PrestadorService {
  private readonly http = inject(HttpClient);
  private readonly API_PERFIS     = '/api/v1/perfis-prestador';
  private readonly API_PRESTADORES = '/api/v1/prestadores';

  // ── Perfis ────────────────────────────────────────────────────────────────

  listarPerfis(termo?: string, page = 0, size = 20): Observable<PageResponse<PerfilPrestadorResponse>> {
    let params = new HttpParams().set('page', page).set('size', size).set('sort', 'nomePrestador');
    if (termo?.trim()) params = params.set('termo', termo.trim());
    return this.http.get<PageResponse<PerfilPrestadorResponse>>(this.API_PERFIS, { params });
  }

  criarPerfil(request: PerfilPrestadorRequest): Observable<PerfilPrestadorResponse> {
    return this.http.post<PerfilPrestadorResponse>(this.API_PERFIS, request);
  }

  atualizarPerfil(id: number, request: PerfilPrestadorRequest): Observable<PerfilPrestadorResponse> {
    return this.http.put<PerfilPrestadorResponse>(`${this.API_PERFIS}/${id}`, request);
  }

  desativarPerfil(id: number): Observable<PerfilPrestadorResponse> {
    return this.http.patch<PerfilPrestadorResponse>(`${this.API_PERFIS}/${id}/desativar`, {});
  }

  // ── Registros de Visita ───────────────────────────────────────────────────

  listar(
    termo?: string,
    categoria?: CategoriaPrestador | null,
    inicio?: string | null,
    fim?: string | null,
    page = 0,
    size = 20,
  ): Observable<PageResponse<PrestadorResumo>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', 'dataHoraEntrada,desc');
    if (termo?.trim())  params = params.set('termo', termo.trim());
    if (categoria)      params = params.set('categoria', categoria);
    if (inicio)         params = params.set('inicio', inicio);
    if (fim)            params = params.set('fim', fim);
    return this.http.get<PageResponse<PrestadorResumo>>(this.API_PRESTADORES, { params });
  }

  buscarPorId(id: number): Observable<PrestadorResponse> {
    return this.http.get<PrestadorResponse>(`${this.API_PRESTADORES}/${id}`);
  }

  registrarEntrada(request: PrestadorRequest): Observable<PrestadorResponse> {
    return this.http.post<PrestadorResponse>(this.API_PRESTADORES, request);
  }

  registrarSaida(id: number): Observable<PrestadorResponse> {
    return this.http.patch<PrestadorResponse>(`${this.API_PRESTADORES}/${id}/saida`, {});
  }

  atualizar(id: number, request: PrestadorRequest): Observable<PrestadorResponse> {
    return this.http.put<PrestadorResponse>(`${this.API_PRESTADORES}/${id}`, request);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.API_PRESTADORES}/${id}`);
  }
}
