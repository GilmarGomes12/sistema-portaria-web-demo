import {
  Component,
  computed,
  inject,
  OnInit,
  signal,
} from '@angular/core';
import {
  FormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';

import { MatCardModule }        from '@angular/material/card';
import { MatFormFieldModule }   from '@angular/material/form-field';
import { MatInputModule }       from '@angular/material/input';
import { MatSelectModule }      from '@angular/material/select';
import { MatButtonModule }      from '@angular/material/button';
import { MatIconModule }        from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule }       from '@angular/material/table';
import { MatTooltipModule }     from '@angular/material/tooltip';
import { MatDividerModule }     from '@angular/material/divider';

import { AgendamentoService }   from '../../core/services/agendamento.service';
import { AuthService }          from '../../core/services/auth.service';
import {
  AgendamentoResumo,
  AgendamentoResponse,
  AgendamentoRequest,
  PeriodoReserva,
  PERIODO_LABELS,
  LOCAIS_RESERVA,
} from '../../core/models/agendamento.models';

function extrairMensagem(err: HttpErrorResponse, fallback: string): string {
  return err.error?.message ?? err.error?.detail ?? fallback;
}

@Component({
  selector: 'app-agendamentos',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    MatTableModule,
    MatTooltipModule,
    MatDividerModule,
  ],
  templateUrl: './agendamentos.component.html',
  styleUrl:    './agendamentos.component.scss',
})
export class AgendamentosComponent implements OnInit {
  private readonly fb                 = inject(FormBuilder);
  private readonly agendamentoService = inject(AgendamentoService);
  readonly authService                = inject(AuthService);

  // ── Permissões ────────────────────────────────────────────────────────────

  readonly podeRegistrar = computed(() =>
    this.authService.hasRole('ADMIN', 'SINDICO', 'SUBSINDICO', 'PORTEIRO', 'ZELADOR'),
  );

  readonly podeExcluir = computed(() =>
    this.authService.hasRole('ADMIN', 'SINDICO'),
  );

  readonly podeRelatorio = computed(() =>
    this.authService.hasRole('ADMIN', 'SINDICO'),
  );

  // ── Constantes de exibição ────────────────────────────────────────────────

  readonly periodoLabels = PERIODO_LABELS;
  readonly locaisReserva = LOCAIS_RESERVA;
  readonly periodos: PeriodoReserva[] = ['MANHA', 'TARDE', 'NOITE'];

  // ── Formulário principal ──────────────────────────────────────────────────

  readonly form = this.fb.group({
    codigo:          [{ value: '', disabled: true }],
    nomeMorador:     ['', [Validators.required, Validators.maxLength(150)]],
    bloco:           ['', [Validators.required, Validators.maxLength(10)]],
    apartamento:     ['', [Validators.required, Validators.maxLength(10)]],
    dataCadastro:    [{ value: this.dataAtual(), disabled: true }],
    dataReserva:     ['', Validators.required],
    localReserva:    ['', Validators.required],
    periodo:         [null as PeriodoReserva | null, Validators.required],
    telefoneContato: ['', Validators.maxLength(20)],
    emailContato:    ['', [Validators.email, Validators.maxLength(255)]],
    observacoes:     [''],
  });

  // ── Estado ────────────────────────────────────────────────────────────────

  readonly editandoId        = signal<number | null>(null);
  readonly salvando          = signal(false);
  readonly mensagem          = signal<{ tipo: 'sucesso' | 'erro' | 'info'; texto: string } | null>(null);
  readonly linkWhatsApp      = signal<string | null>(null);
  readonly statusWhatsApp    = signal<string>('');

  // ── Listagem ──────────────────────────────────────────────────────────────

  readonly agendamentos      = signal<AgendamentoResumo[]>([]);
  readonly carregando        = signal(false);
  readonly totalElementos    = signal(0);
  readonly selecionado       = signal<AgendamentoResumo | null>(null);
  readonly detalhe           = signal<AgendamentoResponse | null>(null);
  readonly carregandoDetalhe = signal(false);

  readonly colunas = [
    'codigo', 'nomeMorador', 'bloco', 'apartamento',
    'criadoEm', 'dataReserva', 'localReserva', 'periodo',
  ];

  // ── Busca ─────────────────────────────────────────────────────────────────

  readonly buscaForm = this.fb.group({
    termo: [''],
    data:  [''],
  });

  // ── Lifecycle ─────────────────────────────────────────────────────────────

  ngOnInit(): void {
    this.carregarLista();
    this.buscaForm.valueChanges
      .pipe(debounceTime(400), distinctUntilChanged())
      .subscribe(() => this.carregarLista());
  }

  // ── Listagem ──────────────────────────────────────────────────────────────

  carregarLista(): void {
    this.carregando.set(true);
    const { termo, data } = this.buscaForm.value;
    this.agendamentoService
      .listar(termo ?? undefined, data ?? undefined)
      .subscribe({
        next: (page) => {
          this.agendamentos.set(page.content);
          this.totalElementos.set(page.totalElements);
          this.carregando.set(false);
        },
        error: () => this.carregando.set(false),
      });
  }

  // ── Selecionar linha ──────────────────────────────────────────────────────

  selecionarLinha(ag: AgendamentoResumo): void {
    if (this.selecionado()?.id === ag.id) {
      this.selecionado.set(null);
      this.detalhe.set(null);
      return;
    }
    this.selecionado.set(ag);
    this.linkWhatsApp.set(null);
    this.statusWhatsApp.set('');
    this.carregandoDetalhe.set(true);
    this.agendamentoService.buscarPorId(ag.id).subscribe({
      next: (resp) => {
        this.detalhe.set(resp);
        this.carregandoDetalhe.set(false);
      },
      error: () => this.carregandoDetalhe.set(false),
    });
  }

  // ── Novo / Limpar ──────────────────────────────────────────────────────────

  novo(): void {
    this.editandoId.set(null);
    this.selecionado.set(null);
    this.detalhe.set(null);
    this.mensagem.set(null);
    this.linkWhatsApp.set(null);
    this.statusWhatsApp.set('');
    this.form.reset({ dataCadastro: this.dataAtual() });
    this.form.get('codigo')?.setValue(this.gerarCodigoPlaceholder());
  }

  // ── Visualizar ────────────────────────────────────────────────────────────

  visualizar(): void {
    const sel = this.selecionado();
    if (!sel) return;
    const det = this.detalhe();
    if (!det) return;
    this.editandoId.set(det.id);
    this.mensagem.set(null);
    this.form.patchValue({
      codigo:          det.codigo,
      nomeMorador:     det.nomeMorador,
      bloco:           det.bloco,
      apartamento:     det.apartamento,
      dataCadastro:    this.formatarData(det.criadoEm),
      dataReserva:     det.dataReserva,
      localReserva:    det.localReserva,
      periodo:         det.periodo,
      telefoneContato: det.telefoneContato ?? '',
      emailContato:    det.emailContato ?? '',
      observacoes:     det.observacoes ?? '',
    });
  }

  // ── Salvar ────────────────────────────────────────────────────────────────

  salvar(): void {
    if (this.form.invalid || this.salvando()) return;
    this.salvando.set(true);
    this.mensagem.set(null);

    const raw = this.form.getRawValue();
    const request: AgendamentoRequest = {
      nomeMorador:     raw.nomeMorador!,
      bloco:           raw.bloco!,
      apartamento:     raw.apartamento!,
      dataReserva:     raw.dataReserva!,
      localReserva:    raw.localReserva!,
      periodo:         raw.periodo! as PeriodoReserva,
      telefoneContato: raw.telefoneContato || undefined,
      emailContato:    raw.emailContato    || undefined,
      observacoes:     raw.observacoes     || undefined,
    };

    const editando = this.editandoId();
    const op$ = editando
      ? this.agendamentoService.atualizar(editando, request)
      : this.agendamentoService.registrar(request);

    op$.subscribe({
      next: (resp) => {
        this.salvando.set(false);
        this.mensagem.set({ tipo: 'sucesso', texto: `Agendamento ${editando ? 'atualizado' : 'registrado'} com sucesso! Código: ${resp.codigo}` });
        this.editandoId.set(resp.id);
        this.form.get('codigo')?.setValue(resp.codigo);
        this.carregarLista();
      },
      error: (err: HttpErrorResponse) => {
        this.salvando.set(false);
        this.mensagem.set({ tipo: 'erro', texto: extrairMensagem(err, 'Erro ao salvar agendamento.') });
      },
    });
  }

  // ── Excluir ───────────────────────────────────────────────────────────────

  excluir(): void {
    const id = this.editandoId() ?? this.selecionado()?.id;
    if (!id) return;
    if (!confirm('Confirma a exclusão deste agendamento?')) return;
    this.agendamentoService.excluir(id).subscribe({
      next: () => {
        this.mensagem.set({ tipo: 'sucesso', texto: 'Agendamento excluído com sucesso.' });
        this.novo();
        this.carregarLista();
      },
      error: (err: HttpErrorResponse) => {
        this.mensagem.set({ tipo: 'erro', texto: extrairMensagem(err, 'Erro ao excluir agendamento.') });
      },
    });
  }

  // ── WhatsApp ──────────────────────────────────────────────────────────────

  enviarTermo(): void {
    const id = this.editandoId() ?? this.selecionado()?.id;
    if (!id) return;
    this.agendamentoService.notificarTermo(id).subscribe({
      next: ({ url }) => {
        window.open(url, '_blank');
        this.statusWhatsApp.set('Termo de Responsabilidade enviado via WhatsApp.');
      },
      error: (err: HttpErrorResponse) => {
        this.statusWhatsApp.set(extrairMensagem(err, 'Erro ao gerar link do Termo.'));
      },
    });
  }

  solicitarLista(): void {
    const id = this.editandoId() ?? this.selecionado()?.id;
    if (!id) return;
    this.agendamentoService.notificarLista(id).subscribe({
      next: ({ url }) => {
        window.open(url, '_blank');
        this.statusWhatsApp.set('Solicitação de lista de convidados enviada via WhatsApp.');
      },
      error: (err: HttpErrorResponse) => {
        this.statusWhatsApp.set(extrairMensagem(err, 'Erro ao gerar link da lista.'));
      },
    });
  }

  enviarRegulamento(): void {
    const id = this.editandoId() ?? this.selecionado()?.id;
    if (!id) return;
    this.agendamentoService.notificarRegulamento(id).subscribe({
      next: ({ url }) => {
        window.open(url, '_blank');
        this.statusWhatsApp.set('Regulamento enviado via WhatsApp.');
      },
      error: (err: HttpErrorResponse) => {
        this.statusWhatsApp.set(extrairMensagem(err, 'Erro ao gerar link do Regulamento.'));
      },
    });
  }

  // ── Computados ────────────────────────────────────────────────────────────

  readonly temSelecionado = computed(() => this.selecionado() !== null);
  readonly temTelefone    = computed(() => {
    const det = this.detalhe();
    return !!(det?.telefoneContato) || !!(this.form.get('telefoneContato')?.value);
  });
  readonly podeSalvar     = computed(() => this.podeRegistrar() && !this.salvando());

  // ── Helpers ───────────────────────────────────────────────────────────────

  private dataAtual(): string {
    return new Date().toLocaleDateString('pt-BR');
  }

  private gerarCodigoPlaceholder(): string {
    return Math.random().toString(36).substring(2, 10).toUpperCase();
  }

  formatarData(iso: string): string {
    if (!iso) return '';
    return new Date(iso).toLocaleDateString('pt-BR');
  }

  formatarDataReserva(iso: string): string {
    if (!iso) return '';
    const [year, month, day] = iso.split('-');
    return `${day}/${month}/${year}`;
  }

  periodoLabel(p: PeriodoReserva): string {
    return PERIODO_LABELS[p] ?? p;
  }
}
