import { Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatTabsModule } from '@angular/material/tabs';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-recuperar-senha',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatTabsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
  ],
  templateUrl: './recuperar-senha.component.html',
  styleUrl: './recuperar-senha.component.scss',
})
export class RecuperarSenhaComponent {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  // ── Aba "Solicitar Recuperação" ──────────────────────────────────────────

  readonly solicitarForm = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
  });

  readonly solicitarLoading = signal(false);
  readonly solicitarMensagem = signal<{ tipo: 'sucesso' | 'erro'; texto: string } | null>(null);

  enviarRecuperacao(): void {
    if (this.solicitarForm.invalid) {
      this.solicitarForm.markAllAsTouched();
      return;
    }
    this.solicitarLoading.set(true);
    this.solicitarMensagem.set(null);

    const { email } = this.solicitarForm.getRawValue();
    this.authService.forgotPassword(email!).subscribe({
      next: (msg) => {
        this.solicitarLoading.set(false);
        this.solicitarMensagem.set({ tipo: 'sucesso', texto: msg });
        this.solicitarForm.reset();
      },
      error: () => {
        this.solicitarLoading.set(false);
        this.solicitarMensagem.set({
          tipo: 'erro',
          texto: 'Erro ao processar a solicitação. Tente novamente.',
        });
      },
    });
  }

  // ── Aba "Redefinir Senha" ────────────────────────────────────────────────

  readonly redefinirForm = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    codigo: ['', [Validators.required]],
    novaSenha: ['', [Validators.required, Validators.minLength(6)]],
    confirmarSenha: ['', [Validators.required]],
  });

  readonly redefinirLoading = signal(false);
  readonly redefinirMensagem = signal<{ tipo: 'sucesso' | 'erro'; texto: string } | null>(null);
  readonly hideSenha = signal(true);
  readonly hideConfirmar = signal(true);

  redefinirSenha(): void {
    if (this.redefinirForm.invalid) {
      this.redefinirForm.markAllAsTouched();
      return;
    }
    const { email, novaSenha, confirmarSenha } = this.redefinirForm.getRawValue();
    if (novaSenha !== confirmarSenha) {
      this.redefinirMensagem.set({ tipo: 'erro', texto: 'As senhas não coincidem.' });
      return;
    }

    this.redefinirLoading.set(true);
    this.redefinirMensagem.set(null);

    const { codigo } = this.redefinirForm.getRawValue();
    this.authService.resetPassword(email!, codigo!, novaSenha!, confirmarSenha!).subscribe({
      next: (msg) => {
        this.redefinirLoading.set(false);
        this.redefinirMensagem.set({ tipo: 'sucesso', texto: msg });
        this.redefinirForm.reset();
        setTimeout(() => this.router.navigate(['/login']), 2000);
      },
      error: (err) => {
        this.redefinirLoading.set(false);
        this.redefinirMensagem.set({
          tipo: 'erro',
          texto: err.error?.message ?? 'Código inválido ou expirado.',
        });
      },
    });
  }
}
