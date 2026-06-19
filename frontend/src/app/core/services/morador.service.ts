import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  MoradorRequest,
  MoradorResponse,
  MoradorResumo,
  ExMoradorResumo,
  PageResponse,
} from '../models/morador.models';

@Injectable({ providedIn: 'root' })
export class MoradorService {
  private readonly http = inject(HttpClient);
  private readonly API = '/api/v1/moradores';

  listar(termo?: string, page = 0, size = 20): Observable<PageResponse<MoradorResumo>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', 'bloco,apartamento,nome');
    if (termo?.trim()) {
      params = params.set('termo', termo.trim());
    }
    return this.http.get<PageResponse<MoradorResumo>>(this.API, { params });
  }

  buscarPorId(id: number): Observable<MoradorResponse> {
    return this.http.get<MoradorResponse>(`${this.API}/${id}`);
  }

  criar(request: MoradorRequest): Observable<MoradorResponse> {
    return this.http.post<MoradorResponse>(this.API, request);
  }

  atualizar(id: number, request: MoradorRequest): Observable<MoradorResponse> {
    return this.http.put<MoradorResponse>(`${this.API}/${id}`, request);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.API}/${id}`);
  }

  listarExMoradores(termo?: string, page = 0, size = 20): Observable<PageResponse<ExMoradorResumo>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', 'bloco,apartamento,nome');
    if (termo?.trim()) {
      params = params.set('termo', termo.trim());
    }
    return this.http.get<PageResponse<MoradorResumo>>(`${this.API}/ex-moradores`, { params });
  }

  reativar(id: number): Observable<MoradorResponse> {
    return this.http.patch<MoradorResponse>(`${this.API}/${id}/reativar`, {});
  }

  /** Busca o morador ativo de uma unidade específica. Retorna 404 se não encontrado. */
  buscarPorUnidade(bloco: string, apartamento: string): Observable<MoradorResponse> {
    const params = new HttpParams().set('bloco', bloco).set('apartamento', apartamento);
    return this.http.get<MoradorResponse>(`${this.API}/unidade`, { params });
  }
}
