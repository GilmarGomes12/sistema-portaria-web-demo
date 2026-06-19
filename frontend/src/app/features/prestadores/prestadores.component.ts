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
import { MatChipsModule }       from '@angular/material/chips';

import { PrestadorService }     from '../../core/services/prestador.service';
import { AuthService }          from '../../core/services/auth.service';
import {
  CategoriaPrestador,
  CATEGORIA_LABELS,
  LocalServico,
  PrestadorResumo,
  PrestadorResponse,
  PrestadorRequest,
} from '../../core/models/prestador.models';

function extrairMensagem(err: HttpErrorResponse, fallback: string): string {
  return err.error?.message ?? err.error?.detail ?? fallback;
}

type FiltroPeriodo = 'hoje' | 'ontem' | '7dias' | '30dias' | null;

@Component({
  selector: 'app-prestadores',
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
    MatChipsModule,
  ],
  templateUrl: './prestadores.component.html',
  styleUrl:    './prestadores.component.scss',
})
export class PrestadoresComponent implements OnInit {
  private readonly fb              = inject(FormBuilder);
  private readonly prestadorService = inject(PrestadorService);
  readonly authService              = inject(AuthService);

  // ── Permissões ────────────────────────────────────────────────────────────

  readonly podeRegistrar = computed(() =>
    this.authService.hasRole('ADMIN', 'SINDICO', 'SUBSINDICO', 'PORTEIRO', 'ZELADOR'),
  );

  readonly podeExcluir = computed(() =>
    this.authService.hasRole('ADMIN', 'SINDICO', 'PORTEIRO', 'ZELADOR'),
  );

  readonly podeRelatorio = computed(() =>
    this.authService.hasRole('ADMIN', 'SINDICO'),
  );

  // ── Constantes de exibição ────────────────────────────────────────────────

  readonly categoriaLabels   = CATEGORIA_LABELS;
  readonly categorias: CategoriaPrestador[] = [
    'FUNCIONARIO_FIXO', 'FUNCIONARIO_EVENTUAL', 'PRESTADOR_CONDOMINIO',
    'PRESTADOR_MANUTENCAO', 'PRESTADOR_ENTREGA', 'OUTROS',
  ];

  // ── Formulário ────────────────────────────────────────────────────────────

  readonly localOptions: { value: LocalServico; label: string }[] = [
    { value: 'CONDOMINIO',  label: 'Condomínio' },
    { value: 'APARTAMENTO', label: 'Apartamento' },
  ];

  readonly form = this.fb.group({
    nomePrestador: ['', [Validators.required, Validators.maxLength(150)]],
    nomeEmpresa:   ['', Validators.maxLength(150)],
    rg:            ['', [Validators.required, Validators.maxLength(30)]],
    telefone:      ['', [Validators.required, Validators.maxLength(20)]],
    tipoServico:   ['', Validators.maxLength(200)],
    localServico:  ['CONDOMINIO' as LocalServico, Validators.required],
    bloco:         ['', Validators.maxLength(10)],
    apartamento:   ['', Validators.maxLength(10)],
    dataHoraEntrada: [{ value: this.formatarDataHoraAtual(), disabled: true }],
    dataHoraSaida:   [''],
    quemAutorizou:   ['', [Validators.required, Validators.maxLength(150)]],
    observacoes:     [''],
  });

  readonly mostrarBloco = computed(() =>
    this.localServico() === 'APARTAMENTO',
  );

  private readonly localServico = signal<LocalServico>('CONDOMINIO');

  // ── Estado ────────────────────────────────────────────────────────────────

  readonly editandoId        = signal<number | null>(null);
  readonly salvando          = signal(false);
  readonly mensagem          = signal<{ tipo: 'sucesso' | 'erro' | 'info'; texto: string } | null>(null);

  // ── Listagem ──────────────────────────────────────────────────────────────

  readonly prestadores       = signal<PrestadorResumo[]>([]);
  readonly carregando        = signal(false);
  readonly totalElementos    = signal(0);
  readonly selecionado       = signal<PrestadorResumo | null>(null);
  readonly detalhe           = signal<PrestadorResponse | null>(null);
  readonly carregandoDetalhe = signal(false);

  readonly colunas = [
    'id', 'nomeEmpresa', 'nomePrestador', 'rg', 'telefone',
    'servico', 'localServico', 'bloco', 'apartamento',
    'dataHoraEntrada', 'dataHoraSaida', 'quemAutorizou',
  ];

  // ── Busca e Filtros ───────────────────────────────────────────────────────

  readonly buscaForm = this.fb.group({
    termo:     [''],
    categoria: [null as CategoriaPrestador | null],
  });

  readonly filtroPeriodo    = signal<FiltroPeriodo>(null);
  private periodoInicio: string | null = null;
  private periodoFim:    string | null = null;

  ngOnInit(): void {
    this.carregarLista();

    this.buscaForm.valueChanges
      .pipe(debounceTime(400), distinctUntilChanged())
      .subscribe(() => this.carregarLista());

    this.form.get('localServico')!.valueChanges.subscribe((val) => {
      this.localServico.set((val as LocalServico) ?? 'CONDOMINIO');
      if (val !== 'APARTAMENTO') {
        this.form.patchValue({ bloco: '', apartamento: '' }, { emitEvent: false });
      }
    });
  }

  carregarLista(): void {
    this.carregando.set(true);
    const { termo, categoria } = this.buscaForm.value;
    this.prestadorService
      .listar(
        termo ?? undefined,
        categoria ?? null,
        this.periodoInicio,
        this.periodoFim,
      )
      .subscribe({
        next: (page) => {
          this.prestadores.set(page.content);
          this.totalElementos.set(page.totalElements);
          this.carregando.set(false);
        },
        error: () => this.carregando.set(false),
      });
  }

  // ── Filtros de período ────────────────────────────────────────────────────

  aplicarFiltro(periodo: FiltroPeriodo): void {
    if (this.filtroPeriodo() === periodo) {
      // toggle off
      this.filtroPeriodo.set(null);
      this.periodoInicio = null;
      this.periodoFim    = null;
    } else {
      this.filtroPeriodo.set(periodo);
      const agora  = new Date();
      const fim    = new Date(agora);
      const inicio = new Date(agora);

      switch (periodo) {
        case 'hoje':
          inicio.setHours(0, 0, 0, 0);
          fim.setHours(23, 59, 59, 999);
          break;
        case 'ontem':
          inicio.setDate(inicio.getDate() - 1);
          inicio.setHours(0, 0, 0, 0);
          fim.setDate(fim.getDate() - 1);
          fim.setHours(23, 59, 59, 999);
          break;
        case '7dias':
          inicio.setDate(inicio.getDate() - 6);
          inicio.setHours(0, 0, 0, 0);
          fim.setHours(23, 59, 59, 999);
          break;
        case '30dias':
          inicio.setDate(inicio.getDate() - 29);
          inicio.setHours(0, 0, 0, 0);
          fim.setHours(23, 59, 59, 999);
          break;
      }

      this.periodoInicio = inicio.toISOString();
      this.periodoFim    = fim.toISOString();
    }
    this.carregarLista();
  }

  limparFiltros(): void {
    this.filtroPeriodo.set(null);
    this.periodoInicio = null;
    this.periodoFim    = null;
    this.buscaForm.reset({ termo: '', categoria: null });
    this.carregarLista();
  }

  // ── Seleção na tabela ─────────────────────────────────────────────────────

  selecionarLinha(row: PrestadorResumo): void {
    if (this.selecionado()?.id === row.id) return;
    this.selecionado.set(row);
    this.detalhe.set(null);
    this.editandoId.set(null);
    this.preencherFormulario(row);
  }

  isSelecionada(row: PrestadorResumo): boolean {
    return this.selecionado()?.id === row.id;
  }

  // ── Ações do formulário ───────────────────────────────────────────────────

  registrar(): void {
    if (this.form.invalid || !this.podeRegistrar()) return;
    this.salvando.set(true);
    this.mensagem.set(null);

    const req = this.construirRequest();

    const operacao$ = this.editandoId() !== null
      ? this.prestadorService.atualizar(this.editandoId()!, req)
      : this.prestadorService.registrarEntrada(req);

    operacao$.subscribe({
      next: () => {
        this.mensagem.set({ tipo: 'sucesso', texto: this.editandoId() !== null
          ? 'Registro atualizado com sucesso.'
          : 'Prestador registrado com sucesso.' });
        this.limpar();
        this.carregarLista();
      },
      error: (err: HttpErrorResponse) => {
        this.mensagem.set({ tipo: 'erro', texto: extrairMensagem(err, 'Erro ao registrar prestador.') });
        this.salvando.set(false);
      },
    });
  }

  visualizarDetalhes(): void {
    const sel = this.selecionado();
    if (!sel) return;
    this.carregandoDetalhe.set(true);
    this.prestadorService.buscarPorId(sel.id).subscribe({
      next: (resp) => {
        this.detalhe.set(resp);
        this.carregandoDetalhe.set(false);
      },
      error: () => this.carregandoDetalhe.set(false),
    });
  }

  registrarSaida(): void {
    const sel = this.selecionado();
    if (!sel || sel.dataHoraSaida) return;
    this.prestadorService.registrarSaida(sel.id).subscribe({
      next: () => {
        this.mensagem.set({ tipo: 'sucesso', texto: 'Saída registrada com sucesso.' });
        this.carregarLista();
        this.detalhe.set(null);
        this.selecionado.set(null);
      },
      error: (err: HttpErrorResponse) =>
        this.mensagem.set({ tipo: 'erro', texto: extrairMensagem(err, 'Erro ao registrar saída.') }),
    });
  }

  excluir(): void {
    const sel = this.selecionado();
    if (!sel || !this.podeExcluir()) return;
    this.prestadorService.excluir(sel.id).subscribe({
      next: () => {
        this.mensagem.set({ tipo: 'sucesso', texto: 'Registro excluído.' });
        this.limpar();
        this.carregarLista();
      },
      error: (err: HttpErrorResponse) =>
        this.mensagem.set({ tipo: 'erro', texto: extrairMensagem(err, 'Erro ao excluir registro.') }),
    });
  }

  limpar(): void {
    this.editandoId.set(null);
    this.selecionado.set(null);
    this.detalhe.set(null);
    this.salvando.set(false);
    this.form.reset({
      localServico:    'CONDOMINIO',
      dataHoraEntrada: this.formatarDataHoraAtual(),
    });
    this.localServico.set('CONDOMINIO');
  }

  fecharDetalhe(): void {
    this.detalhe.set(null);
  }

  // ── Helpers ───────────────────────────────────────────────────────────────

  private preencherFormulario(row: PrestadorResumo): void {
    this.editandoId.set(row.id);
    this.localServico.set(row.localServico ?? 'CONDOMINIO');
    this.form.patchValue({
      nomePrestador:   row.nomePrestador,
      nomeEmpresa:     row.nomeEmpresa ?? '',
      rg:              row.rg,
      telefone:        row.telefone,
      tipoServico:     row.servico ?? '',
      localServico:    row.localServico,
      bloco:           row.bloco ?? '',
      apartamento:     row.apartamento ?? '',
      dataHoraEntrada: this.formatarParaExibicao(row.dataHoraEntrada),
      dataHoraSaida:   row.dataHoraSaida ? this.formatarParaExibicao(row.dataHoraSaida) : '',
      quemAutorizou:   row.quemAutorizou,
      observacoes:     '',
    });
  }

  private construirRequest(): PrestadorRequest {
    const v = this.form.getRawValue();
    return {
      nomePrestador:   v.nomePrestador ?? '',
      nomeEmpresa:     v.nomeEmpresa   || undefined,
      rg:              v.rg            ?? '',
      telefone:        v.telefone      ?? '',
      servico:         v.tipoServico   || undefined,
      localServico:    (v.localServico as LocalServico) ?? 'CONDOMINIO',
      bloco:           v.bloco         || undefined,
      apartamento:     v.apartamento   || undefined,
      quemAutorizou:   v.quemAutorizou ?? '',
      observacoes:     v.observacoes   || undefined,
    };
  }

  formatarDataHora(iso: string): string {
    if (!iso) return '';
    const d = new Date(iso);
    return d.toLocaleString('pt-BR', { dateStyle: 'dd/MM/yyyy' as never, timeStyle: 'HH:mm' as never });
  }

  formatarCategoria(cat?: CategoriaPrestador | null): string {
    return cat ? (CATEGORIA_LABELS[cat] ?? cat) : '—';
  }

  formatarLocal(row: PrestadorResumo): string {
    if (row.localServico === 'APARTAMENTO') {
      return `Apto ${row.bloco ?? ''}/${row.apartamento ?? ''}`;
    }
    return 'Condomínio';
  }

  private formatarDataHoraAtual(): string {
    const now = new Date();
    return now.toLocaleString('pt-BR');
  }

  private formatarParaExibicao(iso: string): string {
    if (!iso) return '';
    return new Date(iso).toLocaleString('pt-BR');
  }
}
