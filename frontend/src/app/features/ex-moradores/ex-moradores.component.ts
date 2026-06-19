import { Component, inject, signal, computed, OnInit } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';

import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatDialogModule } from '@angular/material/dialog';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';

import { MoradorService } from '../../core/services/morador.service';
import { AuthService } from '../../core/services/auth.service';
import { ExMoradorResumo } from '../../core/models/morador.models';

@Component({
  selector: 'app-ex-moradores',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    MatTableModule,
    MatTooltipModule,
    MatPaginatorModule,
    MatDialogModule,
    MatSnackBarModule,
  ],
  templateUrl: './ex-moradores.component.html',
  styleUrl: './ex-moradores.component.scss',
})
export class ExMoradoresComponent implements OnInit {
  private readonly moradorService = inject(MoradorService);
  readonly authService = inject(AuthService);
  private readonly snackBar = inject(MatSnackBar);

  // ── Permissões ───────────────────────────────────────────────────────────
  readonly podeReativar = computed(() =>
    this.authService.hasRole('ADMIN', 'SINDICO'),
  );

  // ── Estado ───────────────────────────────────────────────────────────────
  readonly exMoradores = signal<ExMoradorResumo[]>([]);
  readonly carregando = signal(false);
  readonly reativando = signal<number | null>(null);
  readonly mensagem = signal<{ tipo: 'sucesso' | 'erro'; texto: string } | null>(null);

  readonly totalItens = signal(0);
  readonly pageSize = signal(20);
  readonly pageIndex = signal(0);

  readonly termoBusca = new FormControl('');

  readonly colunas = ['nome', 'bloco', 'apartamento', 'tipoOcupacao', 'dataSaida', 'motivoSaida', 'acoes'];

  ngOnInit(): void {
    this.carregar();

    this.termoBusca.valueChanges
      .pipe(debounceTime(400), distinctUntilChanged())
      .subscribe(() => {
        this.pageIndex.set(0);
        this.carregar();
      });
  }

  carregar(): void {
    this.carregando.set(true);
    this.mensagem.set(null);

    this.moradorService
      .listarExMoradores(this.termoBusca.value ?? '', this.pageIndex(), this.pageSize())
      .subscribe({
        next: (page) => {
          this.exMoradores.set(page.content);
          this.totalItens.set(page.totalElements);
          this.carregando.set(false);
        },
        error: () => {
          this.mensagem.set({ tipo: 'erro', texto: 'Erro ao carregar ex-moradores.' });
          this.carregando.set(false);
        },
      });
  }

  onPage(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.carregar();
  }

  reativar(exMorador: ExMoradorResumo): void {
    if (!confirm(`Reativar o morador "${exMorador.nome}" (${exMorador.bloco}/${exMorador.apartamento})?`)) {
      return;
    }

    this.reativando.set(exMorador.id);
    this.mensagem.set(null);

    this.moradorService.reativar(exMorador.id).subscribe({
      next: () => {
        this.reativando.set(null);
        this.snackBar.open(
          `Morador "${exMorador.nome}" reativado com sucesso.`,
          'Fechar',
          { duration: 4000, panelClass: 'snack-sucesso' },
        );
        this.carregar();
      },
      error: (err: HttpErrorResponse) => {
        this.reativando.set(null);
        const texto = err.error?.message ?? err.error?.detail ?? 'Erro ao reativar morador.';
        this.mensagem.set({ tipo: 'erro', texto });
      },
    });
  }

  formatarTipoOcupacao(tipo: string): string {
    return tipo === 'PROPRIETARIO' ? 'Proprietário' : 'Locatário';
  }

  formatarData(data?: string): string {
    if (!data) return '—';
    const [ano, mes, dia] = data.split('-');
    return `${dia}/${mes}/${ano}`;
  }

  formatarDataHora(data?: string): string {
    if (!data) return '—';
    const d = new Date(data);
    return d.toLocaleDateString('pt-BR') + ' ' + d.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' });
  }
}
