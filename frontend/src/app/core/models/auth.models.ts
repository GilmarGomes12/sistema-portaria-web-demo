export type PerfilUsuario = 'ADMIN' | 'SINDICO' | 'SUBSINDICO' | 'PORTEIRO' | 'ZELADOR';

export interface LoginRequest {
  email: string;
  senha: string;
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  nome: string;
  perfil: PerfilUsuario;
}

export interface RefreshRequest {
  refreshToken: string;
}

export interface UsuarioLogado {
  nome: string;
  perfil: PerfilUsuario;
}

export interface CadastroUsuarioRequest {
  nome: string;
  email: string;
  senha: string;
  perfil: PerfilUsuario;
}

export interface UsuarioResponse {
  id: number;
  nome: string;
  email: string;
  perfil: PerfilUsuario;
  ativo: boolean;
  criadoEm: string;
}
