import { Component, inject, signal, OnInit } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule, AbstractControl } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatDividerModule } from '@angular/material/divider';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { PerfilUsuario, UsuarioResponse } from '../../../core/models/auth.models';

@Component({
  selector: 'app-gerenciar-usuarios',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatDividerModule,
    MatProgressBarModule,
  ],
  templateUrl: './gerenciar-usuarios.component.html',
  styleUrl: './gerenciar-usuarios.component.scss',
})
export class GerenciarUsuariosComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);

  readonly perfis: { valor: PerfilUsuario; label: string }[] = [
    { valor: 'ADMIN', label: 'Administrador' },
    { valor: 'SINDICO', label: 'Síndico' },
    { valor: 'SUBSINDICO', label: 'Subsíndico' },
    { valor: 'PORTEIRO', label: 'Porteiro' },
    { valor: 'ZELADOR', label: 'Zelador' },
  ];

  // ── Formulário de cadastro ────────────────────────────────────────────────

  readonly cadastroForm = this.fb.group(
    {
      nome: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(150)]],
      email: ['', [Validators.required, Validators.email]],
      senha: ['', [Validators.required, Validators.minLength(6)]],
      confirmarSenha: ['', [Validators.required]],
      perfil: [null as PerfilUsuario | null, [Validators.required]],
    },
    { validators: senhasIguaisValidator },
  );

  readonly salvandoUsuario = signal(false);
  readonly cadastroMensagem = signal<{ tipo: 'sucesso' | 'erro'; texto: string } | null>(null);
  readonly hideSenha = signal(true);
  readonly hideConfirmar = signal(true);

  salvarUsuario(): void {
    if (this.cadastroForm.invalid) {
      this.cadastroForm.markAllAsTouched();
      return;
    }
    this.salvandoUsuario.set(true);
    this.cadastroMensagem.set(null);

    const { nome, email, senha, perfil } = this.cadastroForm.getRawValue();
    this.authService.cadastrarUsuario({ nome: nome!, email: email!, senha: senha!, perfil: perfil! }).subscribe({
      next: () => {
        this.salvandoUsuario.set(false);
        this.cadastroMensagem.set({ tipo: 'sucesso', texto: 'Usuário cadastrado com sucesso!' });
        this.cadastroForm.reset();
        this.carregarUsuarios();
      },
      error: (err: HttpErrorResponse) => {
        this.salvandoUsuario.set(false);
        this.cadastroMensagem.set({ tipo: 'erro', texto: extrairMensagemErro(err, 'Erro ao cadastrar usuário.') });
      },
    });
  }

  // ── Lista e exclusão de usuários ─────────────────────────────────────────

  readonly usuarios = signal<UsuarioResponse[]>([]);
  readonly carregandoUsuarios = signal(false);
  readonly usuarioSelecionadoId = signal<number | null>(null);
  readonly excluindoUsuario = signal(false);
  readonly exclusaoMensagem = signal<{ tipo: 'sucesso' | 'erro'; texto: string } | null>(null);

  ngOnInit(): void {
    this.carregarUsuarios();
  }

  carregarUsuarios(): void {
    this.carregandoUsuarios.set(true);
    this.authService.listarUsuarios().subscribe({
      next: (lista) => {
        this.usuarios.set(lista);
        this.carregandoUsuarios.set(false);
        if (this.usuarioSelecionadoId() && !lista.find((u) => u.id === this.usuarioSelecionadoId())) {
          this.usuarioSelecionadoId.set(null);
        }
      },
      error: () => {
        this.carregandoUsuarios.set(false);
      },
    });
  }

  excluirUsuario(): void {
    const id = this.usuarioSelecionadoId();
    if (!id) return;
    this.excluindoUsuario.set(true);
    this.exclusaoMensagem.set(null);

    this.authService.excluirUsuario(id).subscribe({
      next: () => {
        this.excluindoUsuario.set(false);
        this.exclusaoMensagem.set({ tipo: 'sucesso', texto: 'Usuário excluído com sucesso.' });
        this.usuarioSelecionadoId.set(null);
        this.carregarUsuarios();
      },
      error: (err: HttpErrorResponse) => {
        this.excluindoUsuario.set(false);
        this.exclusaoMensagem.set({ tipo: 'erro', texto: extrairMensagemErro(err, 'Erro ao excluir usuário.') });
      },
    });
  }

  perfilLabel(perfil: PerfilUsuario): string {
    return this.perfis.find((p) => p.valor === perfil)?.label ?? perfil;
  }
}

function senhasIguaisValidator(group: AbstractControl) {
  const senha = group.get('senha')?.value;
  const confirmar = group.get('confirmarSenha')?.value;
  return senha && confirmar && senha !== confirmar ? { senhasDiferentes: true } : null;
}

function extrairMensagemErro(err: HttpErrorResponse, fallback: string): string {
  if (err.status === 0) return 'Sem conexão com o servidor. Verifique se o backend está rodando.';
  if (err.status === 403) return 'Acesso negado. Você não tem permissão para esta ação.';
  if (err.status === 401) return 'Sessão expirada. Faça login novamente.';
  const body = err.error;
  if (!body) return fallback;
  // Erros de validação (422): Spring retorna {title, errors: {campo: msg}}
  if (err.status === 422 && body.errors) {
    const msgs = Object.values(body.errors as Record<string, string>).join('; ');
    return `Dados inválidos: ${msgs}`;
  }
  // ProblemDetail padrão: usa detail, depois title
  return body.detail ?? body.title ?? fallback;
}
