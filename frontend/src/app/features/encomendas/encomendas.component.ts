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

import { MatCardModule }         from '@angular/material/card';
import { MatFormFieldModule }    from '@angular/material/form-field';
import { MatInputModule }        from '@angular/material/input';
import { MatSelectModule }       from '@angular/material/select';
import { MatButtonModule }       from '@angular/material/button';
import { MatIconModule }         from '@angular/material/icon';
import { MatProgressBarModule }  from '@angular/material/progress-bar';
import { MatTableModule }        from '@angular/material/table';
import { MatTooltipModule }      from '@angular/material/tooltip';
import { MatDividerModule }      from '@angular/material/divider';
import { MatChipsModule }        from '@angular/material/chips';

import { EncomendaService }  from '../../core/services/encomenda.service';
import { MoradorService }    from '../../core/services/morador.service';
import { AuthService }       from '../../core/services/auth.service';
import {
  EncomendaResumo,
  EncomendaRequest,
  TipoEncomenda,
  TIPO_ENCOMENDA_LABELS,
} from '../../core/models/encomenda.models';

function extrairMensagem(err: HttpErrorResponse, fallback: string): string {
  return err.error?.message ?? err.error?.detail ?? fallback;
}

@Component({
  selector: 'app-encomendas',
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
  templateUrl: './encomendas.component.html',
  styleUrl: './encomendas.component.scss',
})
export class EncomendasComponent implements OnInit {
  private readonly fb              = inject(FormBuilder);
  private readonly encomendaService = inject(EncomendaService);
  private readonly moradorService  = inject(MoradorService);
  readonly authService             = inject(AuthService);

  // ── Permissões ────────────────────────────────────────────────────────────

  readonly podeRegistrar = computed(() =>
    this.authService.hasRole('ADMIN', 'SINDICO', 'SUBSINDICO', 'PORTEIRO', 'ZELADOR'),
  );

  /** Botão Excluir visível para esses perfis (execução bloqueada no backend para porteiro/zelador). */
  readonly podeVerBotaoExcluir = computed(() =>
    this.authService.hasRole('ADMIN', 'SINDICO', 'PORTEIRO', 'ZELADOR'),
  );

  /** Relatório PDF restrito a admin e síndico. */
  readonly podeRelatorio = computed(() =>
    this.authService.hasRole('ADMIN', 'SINDICO'),
  );

  // ── Estado ────────────────────────────────────────────────────────────────

  readonly modoEdicao           = signal(false);
  readonly encomendaEditandoId  = signal<number | null>(null);
  readonly encomendaSelecionada = signal<EncomendaResumo | null>(null);
  readonly salvando             = signal(false);
  readonly mensagem             = signal<{ tipo: 'sucesso' | 'erro' | 'info'; texto: string } | null>(null);

  // Retirada inline
  readonly modoRetirada      = signal(false);
  readonly nomeRetirada      = signal('');
  readonly salvandoRetirada  = signal(false);

  // Morador resolvido via auto-lookup
  readonly moradorIdResolvido = signal<number | null>(null);

  // ── Formulário principal ──────────────────────────────────────────────────

  readonly form = this.fb.group({
    protocolo:           [{ value: '', disabled: true }],
    dataHoraRecebimento: [{ value: '', disabled: true }],
    nomeDestinatario:    ['', [Validators.required, Validators.maxLength(150)]],
    bloco:               ['', [Validators.required, Validators.maxLength(10)]],
    apartamento:         ['', [Validators.required, Validators.maxLength(10)]],
    tipoEncomenda:       ['PACOTE'],
    codigoRastreio:      ['', Validators.maxLength(100)],
    empresaEntrega:      ['', Validators.maxLength(100)],
    nomeEntregador:      ['', Validators.maxLength(150)],
    rgEntregador:        ['', Validators.maxLength(15)],
    nomePorteiro:        ['', [Validators.required, Validators.maxLength(150)]],
    telefone:            ['', Validators.maxLength(20)],
    quemRetirou:         [{ value: '', disabled: true }],
    dataHoraRetirada:    [{ value: '', disabled: true }],
    observacoes:         [''],
  });

  // ── Listagem ──────────────────────────────────────────────────────────────

  readonly encomendas      = signal<EncomendaResumo[]>([]);
  readonly carregando      = signal(false);
  readonly totalElementos  = signal(0);
  readonly somenteGPendentes = signal(true);

  readonly colunas = [
    'protocolo', 'dataHoraRecebimento', 'nomeDestinatario',
    'bloco', 'apartamento', 'tipoEncomenda',
    'codigoRastreio', 'empresaEntrega', 'nomeEntregador',
    'rgEntregador', 'nomePorteiro', 'quemRetirou',
    'dataHoraRetirada', 'observacoes', 'telefone',
  ];

  // ── Busca ─────────────────────────────────────────────────────────────────

  readonly buscaForm = this.fb.group({ termo: [''] });

  // ── Labels ────────────────────────────────────────────────────────────────

  readonly tiposEncomenda: { value: TipoEncomenda; label: string }[] = [
    { value: 'PACOTE',        label: 'Pacote' },
    { value: 'CARTA',         label: 'Carta / Documento' },
    { value: 'OBJETO_GRANDE', label: 'Objeto Grande' },
  ];

  readonly tipoLabels = TIPO_ENCOMENDA_LABELS;

  // ── Init ──────────────────────────────────────────────────────────────────

  ngOnInit(): void {
    this.carregarLista();
    this.buscaForm
      .get('termo')!
      .valueChanges.pipe(debounceTime(450), distinctUntilChanged())
      .subscribe(() => this.carregarLista());

    // Auto-preenchimento de telefone ao informar bloco e apartamento
    this.form.get('bloco')!.valueChanges.pipe(debounceTime(600)).subscribe(() => this.buscarMorador());
    this.form.get('apartamento')!.valueChanges.pipe(debounceTime(600)).subscribe(() => this.buscarMorador());
  }

  // ── Carregar lista ────────────────────────────────────────────────────────

  carregarLista(): void {
    this.carregando.set(true);
    const termo = this.buscaForm.get('termo')?.value ?? '';
    this.encomendaService.listar(termo, this.somenteGPendentes()).subscribe({
      next: (page) => {
        this.encomendas.set(page.content);
        this.totalElementos.set(page.totalElements);
        this.carregando.set(false);
      },
      error: () => this.carregando.set(false),
    });
  }

  // ── Selecionar encomenda na tabela ────────────────────────────────────────

  selecionarEncomenda(enc: EncomendaResumo): void {
    this.encomendaSelecionada.set(enc);
    this.encomendaEditandoId.set(enc.id);
    this.modoEdicao.set(true);
    this.modoRetirada.set(false);
    this.nomeRetirada.set('');
    this.mensagem.set(null);

    this.form.patchValue({
      protocolo:           enc.protocolo,
      dataHoraRecebimento: this.formatarDataHora(enc.dataHoraRecebimento),
      nomeDestinatario:    enc.nomeDestinatario,
      bloco:               enc.bloco,
      apartamento:         enc.apartamento,
      tipoEncomenda:       enc.tipoEncomenda ?? 'PACOTE',
      codigoRastreio:      enc.codigoRastreio ?? '',
      empresaEntrega:      enc.empresaEntrega ?? '',
      nomeEntregador:      enc.nomeEntregador ?? '',
      rgEntregador:        enc.rgEntregador ?? '',
      nomePorteiro:        enc.nomePorteiro,
      telefone:            enc.telefone ?? '',
      quemRetirou:         enc.quemRetirou ?? '',
      dataHoraRetirada:    enc.dataHoraRetirada ? this.formatarDataHora(enc.dataHoraRetirada) : '',
      observacoes:         enc.observacoes ?? '',
    });

    // Rola suavemente para o formulário
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  // ── Auto-lookup morador ───────────────────────────────────────────────────

  private buscarMorador(): void {
    const bloco       = this.form.get('bloco')?.value?.trim();
    const apartamento = this.form.get('apartamento')?.value?.trim();
    if (!bloco || !apartamento) return;

    this.moradorService.buscarPorUnidade(bloco, apartamento).subscribe({
      next: (morador) => {
        this.moradorIdResolvido.set(morador.id);
        // Preenche telefone apenas se o campo estiver vazio
        const telefoneAtual = this.form.get('telefone')?.value;
        if (!telefoneAtual) {
          const fone = morador.celular || morador.foneResidencial || '';
          this.form.get('telefone')?.setValue(fone, { emitEvent: false });
        }
      },
      error: () => {
        this.moradorIdResolvido.set(null);
      },
    });
  }

  // ── Registrar / salvar ────────────────────────────────────────────────────

  registrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.salvando.set(true);
    this.mensagem.set(null);

    const v = this.form.getRawValue();
    const request: EncomendaRequest = {
      nomeDestinatario: v.nomeDestinatario!.trim(),
      bloco:            v.bloco!.trim(),
      apartamento:      v.apartamento!.trim(),
      telefone:         v.telefone?.trim()       || undefined,
      tipoEncomenda:    (v.tipoEncomenda as TipoEncomenda) || 'PACOTE',
      codigoRastreio:   v.codigoRastreio?.trim() || undefined,
      empresaEntrega:   v.empresaEntrega?.trim()  || undefined,
      nomeEntregador:   v.nomeEntregador?.trim()  || undefined,
      rgEntregador:     v.rgEntregador?.trim()    || undefined,
      nomePorteiro:     v.nomePorteiro!.trim(),
      observacoes:      v.observacoes?.trim()     || undefined,
      moradorId:        this.moradorIdResolvido() ?? undefined,
    };

    if (this.modoEdicao() && this.encomendaEditandoId() !== null) {
      this.encomendaService.atualizar(this.encomendaEditandoId()!, request).subscribe({
        next: () => {
          this.mensagem.set({ tipo: 'sucesso', texto: 'Encomenda atualizada com sucesso.' });
          this.salvando.set(false);
          this.novaEncomenda();
          this.carregarLista();
        },
        error: (err: HttpErrorResponse) => {
          this.mensagem.set({ tipo: 'erro', texto: extrairMensagem(err, 'Erro ao atualizar encomenda.') });
          this.salvando.set(false);
        },
      });
    } else {
      this.encomendaService.registrar(request).subscribe({
        next: (res) => {
          this.mensagem.set({ tipo: 'sucesso', texto: `Encomenda registrada. Protocolo: ${res.protocolo}` });
          this.salvando.set(false);
          this.novaEncomenda();
          this.carregarLista();
        },
        error: (err: HttpErrorResponse) => {
          this.mensagem.set({ tipo: 'erro', texto: extrairMensagem(err, 'Erro ao registrar encomenda.') });
          this.salvando.set(false);
        },
      });
    }
  }

  // ── Retirada ──────────────────────────────────────────────────────────────

  abrirRetirada(): void {
    this.modoRetirada.set(true);
    this.nomeRetirada.set('');
  }

  cancelarRetirada(): void {
    this.modoRetirada.set(false);
    this.nomeRetirada.set('');
  }

  confirmarRetirada(): void {
    const nome = this.nomeRetirada().trim();
    if (!nome) {
      this.mensagem.set({ tipo: 'erro', texto: 'Informe o nome de quem está retirando.' });
      return;
    }
    const id = this.encomendaEditandoId();
    if (!id) return;

    this.salvandoRetirada.set(true);
    this.encomendaService.registrarRetirada(id, { quemRetirou: nome }).subscribe({
      next: () => {
        this.mensagem.set({ tipo: 'sucesso', texto: `Retirada registrada por: ${nome}` });
        this.salvandoRetirada.set(false);
        this.modoRetirada.set(false);
        this.novaEncomenda();
        this.carregarLista();
      },
      error: (err: HttpErrorResponse) => {
        this.mensagem.set({ tipo: 'erro', texto: extrairMensagem(err, 'Erro ao registrar retirada.') });
        this.salvandoRetirada.set(false);
      },
    });
  }

  // ── WhatsApp ──────────────────────────────────────────────────────────────

  notificarWhatsApp(): void {
    const id = this.encomendaEditandoId();
    if (!id) return;

    this.encomendaService.notificarWhatsApp(id).subscribe({
      next: (res) => {
        window.open(res.url, '_blank', 'noopener,noreferrer');
        this.mensagem.set({ tipo: 'sucesso', texto: 'Link WhatsApp aberto! Notificação registrada.' });
        this.carregarLista();
      },
      error: (err: HttpErrorResponse) => {
        this.mensagem.set({ tipo: 'erro', texto: extrairMensagem(err, 'Erro ao gerar link WhatsApp.') });
      },
    });
  }

  // ── Excluir ───────────────────────────────────────────────────────────────

  excluir(): void {
    const id = this.encomendaEditandoId();
    if (!id) return;
    if (!confirm('Confirmar exclusão desta encomenda?')) return;

    this.encomendaService.excluir(id).subscribe({
      next: () => {
        this.mensagem.set({ tipo: 'sucesso', texto: 'Encomenda excluída.' });
        this.novaEncomenda();
        this.carregarLista();
      },
      error: (err: HttpErrorResponse) => {
        // 403: porteiro/zelador não pode excluir — backend retorna FORBIDDEN
        if (err.status === 403) {
          this.mensagem.set({ tipo: 'erro', texto: 'Apenas Admin e Síndico podem excluir encomendas.' });
        } else {
          this.mensagem.set({ tipo: 'erro', texto: extrairMensagem(err, 'Erro ao excluir encomenda.') });
        }
      },
    });
  }

  // ── Limpar / nova encomenda ───────────────────────────────────────────────

  novaEncomenda(): void {
    this.form.reset({
      protocolo:           '',
      dataHoraRecebimento: '',
      tipoEncomenda:       'PACOTE',
    });
    this.modoEdicao.set(false);
    this.encomendaEditandoId.set(null);
    this.encomendaSelecionada.set(null);
    this.modoRetirada.set(false);
    this.nomeRetirada.set('');
    this.moradorIdResolvido.set(null);
    this.mensagem.set(null);
  }

  // ── Alternar filtro pendentes ─────────────────────────────────────────────

  alternarPendentes(): void {
    this.somenteGPendentes.update((v) => !v);
    this.carregarLista();
  }

  // ── Utilitários ───────────────────────────────────────────────────────────

  formatarDataHora(iso: string | undefined): string {
    if (!iso) return '';
    try {
      const d = new Date(iso);
      return d.toLocaleString('pt-BR', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' });
    } catch {
      return iso;
    }
  }

  tipoLabel(tipo: TipoEncomenda | undefined): string {
    return tipo ? (TIPO_ENCOMENDA_LABELS[tipo] ?? tipo) : '';
  }

  isSelecionada(enc: EncomendaResumo): boolean {
    return this.encomendaEditandoId() === enc.id;
  }
}
