import {
  Component,
  inject,
  signal,
  OnInit,
  computed,
} from '@angular/core';
import {
  FormBuilder,
  Validators,
  ReactiveFormsModule,
} from '@angular/forms';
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
import { MatDividerModule } from '@angular/material/divider';
import { MatChipsModule } from '@angular/material/chips';

import { VisitanteService } from '../../core/services/visitante.service';
import { AuthService } from '../../core/services/auth.service';
import { VisitaResumo, VisitaRequest } from '../../core/models/visitante.models';

function extrairMensagemErro(err: HttpErrorResponse, fallback: string): string {
  return err.error?.message ?? err.error?.detail ?? fallback;
}

@Component({
  selector: 'app-visitantes',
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
    MatDividerModule,
    MatChipsModule,
  ],
  templateUrl: './visitantes.component.html',
  styleUrl: './visitantes.component.scss',
})
export class VisitantesComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly visitanteService = inject(VisitanteService);
  readonly authService = inject(AuthService);

  // ── Permissões ────────────────────────────────────────────────────────────

  readonly podeRegistrar = computed(() =>
    this.authService.hasRole('ADMIN', 'SINDICO', 'SUBSINDICO', 'PORTEIRO', 'ZELADOR'),
  );

  /**
   * Exclusão permitida apenas para ADMIN, SINDICO, PORTEIRO e ZELADOR.
   * SUBSINDICO (nível 3) não possui esta permissão conforme regra de negócio.
   */
  readonly podeExcluir = computed(() =>
    this.authService.hasRole('ADMIN', 'SINDICO', 'PORTEIRO', 'ZELADOR'),
  );

  // ── Estado ────────────────────────────────────────────────────────────────

  readonly modoEdicao      = signal(false);
  readonly visitaEditandoId = signal<number | null>(null);
  readonly salvando        = signal(false);
  readonly mensagem        = signal<{ tipo: 'sucesso' | 'erro'; texto: string } | null>(null);

  // ── Formulário principal ──────────────────────────────────────────────────

  readonly form = this.fb.group({
    codigo:        ['', Validators.maxLength(50)],
    nomeVisitante: ['', [Validators.required, Validators.maxLength(150)]],
    bloco:         ['', [Validators.required, Validators.maxLength(10)]],
    apartamento:   ['', [Validators.required, Validators.maxLength(10)]],
    dataVisita:    [''],
    horaEntrada:   [''],
    quemAutorizou: ['', [Validators.required, Validators.maxLength(150)]],
    observacoes:   [''],
  });

  // ── Listagem ──────────────────────────────────────────────────────────────

  readonly visitas         = signal<VisitaResumo[]>([]);
  readonly carregando      = signal(false);
  readonly totalElementos  = signal(0);
  readonly visitaSelecionada = signal<VisitaResumo | null>(null);

  readonly colunas = [
    'codigo',
    'nomeVisitante',
    'bloco',
    'apartamento',
    'dataVisita',
    'horaEntrada',
    'horaSaida',
    'quemAutorizou',
    'acoes',
  ];

  // ── Busca ─────────────────────────────────────────────────────────────────

  readonly buscaForm = this.fb.group({ termo: [''] });

  ngOnInit(): void {
    this.carregarLista();
    this.buscaForm
      .get('termo')!
      .valueChanges.pipe(debounceTime(400), distinctUntilChanged())
      .subscribe(() => this.carregarLista());
  }

  carregarLista(): void {
    this.carregando.set(true);
    const termo = this.buscaForm.get('termo')?.value ?? '';
    this.visitanteService.listarVisitas(termo).subscribe({
      next: (page) => {
        this.visitas.set(page.content);
        this.totalElementos.set(page.totalElements);
        this.carregando.set(false);
      },
      error: () => this.carregando.set(false),
    });
  }

  // ── Selecionar visita na tabela ───────────────────────────────────────────

  selecionarVisita(visita: VisitaResumo): void {
    this.visitaSelecionada.set(visita);
    this.visitaEditandoId.set(visita.id);
    this.modoEdicao.set(true);
    this.form.patchValue({
      codigo:        visita.codigo,
      nomeVisitante: visita.nomeVisitante,
      bloco:         visita.bloco,
      apartamento:   visita.apartamento,
      dataVisita:    visita.dataVisita,
      horaEntrada:   visita.horaEntrada?.substring(0, 5) ?? '',
      quemAutorizou: visita.quemAutorizou,
      observacoes:   visita.observacoes ?? '',
    });
    this.form.get('codigo')?.disable();
    this.mensagem.set(null);
  }

  // ── Registrar entrada ─────────────────────────────────────────────────────

  registrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.salvando.set(true);
    this.mensagem.set(null);

    const v = this.form.getRawValue();
    const request: VisitaRequest = {
      codigo:        v.codigo?.trim() || undefined,
      nomeVisitante: v.nomeVisitante!.trim(),
      bloco:         v.bloco!.trim(),
      apartamento:   v.apartamento!.trim(),
      dataVisita:    v.dataVisita || undefined,
      horaEntrada:   v.horaEntrada ? `${v.horaEntrada}:00` : undefined,
      quemAutorizou: v.quemAutorizou!.trim(),
      observacoes:   v.observacoes?.trim() || undefined,
    };

    if (this.modoEdicao() && this.visitaEditandoId() !== null) {
      this.visitanteService.atualizar(this.visitaEditandoId()!, request).subscribe({
        next: () => {
          this.mensagem.set({ tipo: 'sucesso', texto: 'Visita atualizada com sucesso.' });
          this.salvando.set(false);
          this.novaVisita();
          this.carregarLista();
        },
        error: (err: HttpErrorResponse) => {
          this.mensagem.set({ tipo: 'erro', texto: extrairMensagemErro(err, 'Erro ao atualizar visita.') });
          this.salvando.set(false);
        },
      });
    } else {
      this.visitanteService.registrarEntrada(request).subscribe({
        next: (res) => {
          this.mensagem.set({ tipo: 'sucesso', texto: `Visita registrada. Código: ${res.codigo}` });
          this.salvando.set(false);
          this.novaVisita();
          this.carregarLista();
        },
        error: (err: HttpErrorResponse) => {
          this.mensagem.set({ tipo: 'erro', texto: extrairMensagemErro(err, 'Erro ao registrar visita.') });
          this.salvando.set(false);
        },
      });
    }
  }

  // ── Registrar saída ───────────────────────────────────────────────────────

  registrarSaida(): void {
    const id = this.visitaEditandoId();
    if (!id) return;
    this.salvando.set(true);
    this.visitanteService.registrarSaida(id).subscribe({
      next: () => {
        this.mensagem.set({ tipo: 'sucesso', texto: 'Saída registrada com sucesso.' });
        this.salvando.set(false);
        this.novaVisita();
        this.carregarLista();
      },
      error: (err: HttpErrorResponse) => {
        this.mensagem.set({ tipo: 'erro', texto: extrairMensagemErro(err, 'Erro ao registrar saída.') });
        this.salvando.set(false);
      },
    });
  }

  // ── Excluir ───────────────────────────────────────────────────────────────

  excluir(): void {
    const id = this.visitaEditandoId();
    if (!id) return;
    if (!confirm('Confirmar exclusão desta visita?')) return;

    this.visitanteService.excluir(id).subscribe({
      next: () => {
        this.mensagem.set({ tipo: 'sucesso', texto: 'Visita excluída.' });
        this.novaVisita();
        this.carregarLista();
      },
      error: (err: HttpErrorResponse) => {
        this.mensagem.set({ tipo: 'erro', texto: extrairMensagemErro(err, 'Erro ao excluir visita.') });
      },
    });
  }

  // ── Nova visita (limpar) ──────────────────────────────────────────────────

  novaVisita(): void {
    this.form.reset();
    this.form.get('codigo')?.enable();
    this.modoEdicao.set(false);
    this.visitaEditandoId.set(null);
    this.visitaSelecionada.set(null);
    this.mensagem.set(null);
  }

  // ── Utilitários de exibição ───────────────────────────────────────────────

  formatarData(iso: string): string {
    if (!iso) return '';
    const [y, m, d] = iso.split('-');
    return `${d}/${m}/${y}`;
  }

  formatarHora(hora: string | undefined): string {
    if (!hora) return '';
    return hora.substring(0, 5);
  }
}
