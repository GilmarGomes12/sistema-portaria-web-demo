import {
  Component,
  computed,
  ElementRef,
  inject,
  OnInit,
  signal,
  ViewChild,
} from '@angular/core';
import {
  FormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { SlicePipe }         from '@angular/common';

import { MatCardModule }        from '@angular/material/card';
import { MatFormFieldModule }   from '@angular/material/form-field';
import { MatInputModule }       from '@angular/material/input';
import { MatButtonModule }      from '@angular/material/button';
import { MatIconModule }        from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule }       from '@angular/material/table';
import { MatTooltipModule }     from '@angular/material/tooltip';
import { MatDividerModule }     from '@angular/material/divider';
import { MatChipsModule }       from '@angular/material/chips';

import { OcorrenciaService }  from '../../core/services/ocorrencia.service';
import { AuthService }        from '../../core/services/auth.service';
import {
  AnexoOcorrencia,
  OcorrenciaResumo,
  OcorrenciaResponse,
} from '../../core/models/ocorrencia.models';

function extrairMensagem(err: HttpErrorResponse, fallback: string): string {
  return err.error?.message ?? err.error?.detail ?? fallback;
}

@Component({
  selector: 'app-ocorrencias',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    SlicePipe,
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
  templateUrl: './ocorrencias.component.html',
  styleUrl: './ocorrencias.component.scss',
})
export class OcorrenciasComponent implements OnInit {
  @ViewChild('fileInput') fileInputRef!: ElementRef<HTMLInputElement>;

  private readonly fb                = inject(FormBuilder);
  private readonly ocorrenciaService = inject(OcorrenciaService);
  readonly authService               = inject(AuthService);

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

  // ── Formulário ────────────────────────────────────────────────────────────

  form = this.fb.group({
    protocolo:       [{ value: this.gerarUUID(), disabled: true }],
    dataHora:        [{ value: '', disabled: true }],
    nomeFuncionario: ['', [Validators.required, Validators.maxLength(150)]],
    descricao:       ['', Validators.required],
  });

  // ── Estado de listagem / seleção ──────────────────────────────────────────

  readonly ocorrencias      = signal<OcorrenciaResumo[]>([]);
  readonly carregando       = signal(false);
  readonly salvando         = signal(false);
  readonly mensagem         = signal<{ tipo: 'sucesso' | 'erro' | 'info'; texto: string } | null>(null);

  readonly protocoloSelecionado = signal<string | null>(null);
  readonly detalhe              = signal<OcorrenciaResponse | null>(null);
  readonly carregandoDetalhe    = signal(false);

  // ── Fotos em staging (antes de salvar) ────────────────────────────────────

  readonly arquivosTemp         = signal<File[]>([]);
  readonly idxArquivoSelecionado = signal(-1);

  // ── Visualizador de imagem ────────────────────────────────────────────────

  readonly imagemVisualizando = signal<AnexoOcorrencia | null>(null);

  // ── Busca ─────────────────────────────────────────────────────────────────

  readonly buscaForm = this.fb.group({ data: [''] });

  // ── Colunas da tabela ─────────────────────────────────────────────────────

  readonly colunas = ['protocolo', 'dataHora', 'nomeFuncionario', 'descricaoInicio'];

  // ── Init ──────────────────────────────────────────────────────────────────

  ngOnInit(): void {
    this.carregarLista();
  }

  // ── Listagem ──────────────────────────────────────────────────────────────

  carregarLista(): void {
    this.carregando.set(true);
    const data = this.buscaForm.get('data')?.value ?? '';
    this.ocorrenciaService.listar(data || undefined).subscribe({
      next:  (lista) => { this.ocorrencias.set(lista); this.carregando.set(false); },
      error: ()      => this.carregando.set(false),
    });
  }

  pesquisar(): void {
    this.carregarLista();
  }

  // ── Registrar ─────────────────────────────────────────────────────────────

  registrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.salvando.set(true);
    this.mensagem.set(null);

    const v = this.form.getRawValue();
    this.ocorrenciaService
      .registrar(
        v.protocolo!,
        v.nomeFuncionario!.trim(),
        v.descricao!.trim(),
        this.arquivosTemp().length ? this.arquivosTemp() : undefined,
      )
      .subscribe({
        next: (res) => {
          this.mensagem.set({ tipo: 'sucesso', texto: `Ocorrência registrada. Protocolo: ${res.protocolo}` });
          this.salvando.set(false);
          this.limpar();
          this.carregarLista();
        },
        error: (err: HttpErrorResponse) => {
          this.mensagem.set({ tipo: 'erro', texto: extrairMensagem(err, 'Erro ao registrar ocorrência.') });
          this.salvando.set(false);
        },
      });
  }

  // ── Fotos temporárias ─────────────────────────────────────────────────────

  abrirSeletorArquivo(): void {
    this.fileInputRef.nativeElement.value = '';
    this.fileInputRef.nativeElement.click();
  }

  onFileSelected(event: Event): void {
    const input   = event.target as HTMLInputElement;
    const files   = Array.from(input.files ?? []);
    const atuais  = this.arquivosTemp();
    const vagas   = 10 - atuais.length;
    if (vagas <= 0) {
      this.mensagem.set({ tipo: 'erro', texto: 'Máximo de 10 fotos por ocorrência.' });
      return;
    }
    const novos = files.slice(0, vagas);
    const recusados = files.length - novos.length;
    this.arquivosTemp.set([...atuais, ...novos]);
    if (recusados > 0) {
      this.mensagem.set({ tipo: 'info', texto: `${recusados} arquivo(s) ignorado(s): limite de 10 fotos atingido.` });
    }
  }

  removerArquivo(): void {
    const idx = this.idxArquivoSelecionado();
    if (idx < 0) return;
    this.arquivosTemp.update((lst) => lst.filter((_, i) => i !== idx));
    this.idxArquivoSelecionado.set(-1);
  }

  visualizarArquivoTemp(): void {
    const idx = this.idxArquivoSelecionado();
    if (idx < 0) return;
    const file = this.arquivosTemp()[idx];
    const url  = URL.createObjectURL(file);
    window.open(url, '_blank', 'noopener,noreferrer');
  }

  selecionarArquivo(idx: number): void {
    this.idxArquivoSelecionado.set(this.idxArquivoSelecionado() === idx ? -1 : idx);
  }

  formatarTamanho(bytes: number): string {
    if (bytes < 1024) return `${bytes} B`;
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  }

  // ── Selecionar linha na tabela ────────────────────────────────────────────

  selecionarLinha(oc: OcorrenciaResumo): void {
    if (this.protocoloSelecionado() === oc.protocolo) {
      this.protocoloSelecionado.set(null);
      this.detalhe.set(null);
      return;
    }
    this.protocoloSelecionado.set(oc.protocolo);
    this.detalhe.set(null);
  }

  // ── Visualizar Detalhes ───────────────────────────────────────────────────

  visualizarDetalhes(): void {
    const protocolo = this.protocoloSelecionado();
    if (!protocolo) return;
    this.carregandoDetalhe.set(true);
    this.ocorrenciaService.buscarPorProtocolo(protocolo).subscribe({
      next:  (res) => { this.detalhe.set(res); this.carregandoDetalhe.set(false); },
      error: ()    => this.carregandoDetalhe.set(false),
    });
  }

  fecharDetalhe(): void {
    this.detalhe.set(null);
    this.imagemVisualizando.set(null);
  }

  // ── Visualizar imagem salva ───────────────────────────────────────────────

  abrirImagem(anexo: AnexoOcorrencia): void {
    this.imagemVisualizando.set(anexo);
  }

  fecharImagem(): void {
    this.imagemVisualizando.set(null);
  }

  imagemDataUrl(anexo: AnexoOcorrencia): string {
    return `data:${anexo.tipoMime};base64,${anexo.imagemBase64}`;
  }

  // ── Excluir ───────────────────────────────────────────────────────────────

  excluir(): void {
    const protocolo = this.protocoloSelecionado();
    if (!protocolo) return;
    if (!confirm('Confirmar exclusão desta ocorrência?')) return;

    this.ocorrenciaService.excluir(protocolo).subscribe({
      next: () => {
        this.mensagem.set({ tipo: 'sucesso', texto: 'Ocorrência excluída.' });
        this.protocoloSelecionado.set(null);
        this.detalhe.set(null);
        this.carregarLista();
      },
      error: (err: HttpErrorResponse) => {
        if (err.status === 403) {
          this.mensagem.set({ tipo: 'erro', texto: 'Apenas Admin e Síndico podem excluir ocorrências.' });
        } else {
          this.mensagem.set({ tipo: 'erro', texto: extrairMensagem(err, 'Erro ao excluir ocorrência.') });
        }
      },
    });
  }

  // ── Limpar / nova ocorrência ──────────────────────────────────────────────

  limpar(): void {
    this.form.reset({
      protocolo:       this.gerarUUID(),
      dataHora:        '',
      nomeFuncionario: '',
      descricao:       '',
    });
    this.arquivosTemp.set([]);
    this.idxArquivoSelecionado.set(-1);
    this.mensagem.set(null);
    this.protocoloSelecionado.set(null);
    this.detalhe.set(null);
    this.imagemVisualizando.set(null);
  }

  // ── Utilitários ───────────────────────────────────────────────────────────

  private gerarUUID(): string {
    return crypto.randomUUID();
  }

  formatarDataHora(iso: string | undefined): string {
    if (!iso) return '';
    try {
      return new Date(iso).toLocaleString('pt-BR', {
        day: '2-digit', month: '2-digit', year: 'numeric',
        hour: '2-digit', minute: '2-digit',
      });
    } catch {
      return iso;
    }
  }

  isSelecionada(oc: OcorrenciaResumo): boolean {
    return this.protocoloSelecionado() === oc.protocolo;
  }
}
