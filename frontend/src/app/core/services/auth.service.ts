import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, noop, tap } from 'rxjs';
import {
  CadastroUsuarioRequest,
  LoginRequest,
  LoginResponse,
  PerfilUsuario,
  UsuarioLogado,
  UsuarioResponse,
} from '../models/auth.models';
import { TokenService } from './token.service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly tokenService = inject(TokenService);
  private readonly router = inject(Router);

  private readonly API = '/api/v1/auth';

  readonly usuarioLogado = signal<UsuarioLogado | null>(
    this.tokenService.getUser(),
  );

  // ── Autenticação ────────────────────────────────────────────────────────

  login(request: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.API}/login`, request).pipe(
      tap((response) => {
        this.tokenService.saveTokens(response.accessToken, response.refreshToken);
        const user: UsuarioLogado = { nome: response.nome, perfil: response.perfil };
        this.tokenService.saveUser(user);
        this.usuarioLogado.set(user);
      }),
    );
  }

  logout(): void {
    const refreshToken = this.tokenService.getRefreshToken();
    if (this.tokenService.getAccessToken()) {
      // Envia refresh token para o backend blacklistar ambos os tokens
      this.http.post(`${this.API}/logout`, { refreshToken }).subscribe({ error: noop });
    }
    this.tokenService.clear();
    this.usuarioLogado.set(null);
    this.router.navigate(['/login']);
  }

  refreshToken(): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${this.API}/refresh`, {
        refreshToken: this.tokenService.getRefreshToken(),
      })
      .pipe(
        tap((response) => {
          this.tokenService.saveTokens(response.accessToken, response.refreshToken);
        }),
      );
  }

  isLoggedIn(): boolean {
    return this.tokenService.hasToken() && !this.tokenService.isAccessTokenExpired();
  }

  getPerfil(): PerfilUsuario | null {
    return this.usuarioLogado()?.perfil ?? null;
  }

  hasRole(...roles: PerfilUsuario[]): boolean {
    const perfil = this.getPerfil();
    return perfil ? roles.includes(perfil) : false;
  }

  // ── Recuperação de senha ────────────────────────────────────────────────

  forgotPassword(email: string): Observable<string> {
    return this.http.post(`${this.API}/forgot-password`, { email }, { responseType: 'text' });
  }

  resetPassword(email: string, codigo: string, novaSenha: string, confirmarSenha: string): Observable<string> {
    return this.http.post(`${this.API}/reset-password`, { email, codigo, novaSenha, confirmarSenha }, { responseType: 'text' });
  }

  testarEmail(): Observable<string> {
    return this.http.get(`${this.API}/testar-email`, { responseType: 'text' });
  }

  // ── Gerenciamento de usuários ───────────────────────────────────────────

  cadastrarUsuario(request: CadastroUsuarioRequest): Observable<UsuarioResponse> {
    return this.http.post<UsuarioResponse>(`${this.API}/usuarios`, request);
  }

  listarUsuarios(): Observable<UsuarioResponse[]> {
    return this.http.get<UsuarioResponse[]>(`${this.API}/usuarios`);
  }

  excluirUsuario(id: number): Observable<void> {
    return this.http.delete<void>(`${this.API}/usuarios/${id}`);
  }
}
