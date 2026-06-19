import { Component, inject, signal, OnInit, computed } from '@angular/core';
import {
  FormBuilder,
  Validators,
  ReactiveFormsModule,
  FormArray,
  FormGroup,
} from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';

import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatDividerModule } from '@angular/material/divider';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule, DateAdapter, NativeDateAdapter, MAT_DATE_LOCALE } from '@angular/material/core';
import { Platform } from '@angular/cdk/platform';
import { RouterLink } from '@angular/router';

import { MoradorService } from '../../core/services/morador.service';
import { AuthService } from '../../core/services/auth.service';
import { MoradorResumo, MoradorResponse, OcupanteDto, VeiculoDto } from '../../core/models/morador.models';

function extrairMensagemErro(err: HttpErrorResponse, fallback: string): string {
  return err.error?.message ?? err.error?.detail ?? fallback;
}

/** Adapter que ensina o Angular Material a interpretar datas no formato DD/MM/AAAA */
class BRDateAdapter extends NativeDateAdapter {
  override parse(value: string): Date | null {
    if (!value || typeof value !== 'string') return null;
    const match = value.match(/^(\d{1,2})\/(\d{1,2})\/(\d{4})$/);
    if (match) {
      const d = new Date(+match[3], +match[2] - 1, +match[1]);
      return isNaN(d.getTime()) ? null : d;
    }
    return null;
  }
}

@Component({
  selector: 'app-moradores',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatCheckboxModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatProgressBarModule,
    MatDividerModule,
    MatTableModule,
    MatTooltipModule,
    MatDatepickerModule,
    MatNativeDateModule,
  ],
  templateUrl: './moradores.component.html',
  styleUrl: './moradores.component.scss',
  providers: [
    { provide: MAT_DATE_LOCALE, useValue: 'pt-BR' },
    { provide: DateAdapter, useClass: BRDateAdapter, deps: [MAT_DATE_LOCALE, Platform] },
  ],
})
export class MoradoresComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly moradorService = inject(MoradorService);
  readonly authService = inject(AuthService);

  // ── Permissões ─────────────────────────────────────────────────────────

  readonly podeEditar = computed(() =>
    this.authService.hasRole('ADMIN', 'SINDICO', 'SUBSINDICO'),
  );
  readonly podeExcluir = computed(() =>
    this.authService.hasRole('ADMIN', 'SINDICO'),
  );

  // ── Estado do formulário ────────────────────────────────────────────────

  readonly modoEdicao = signal(false);
  readonly moradorEditandoId = signal<number | null>(null);
  readonly salvando = signal(false);
  readonly mensagem = signal<{ tipo: 'sucesso' | 'erro'; texto: string } | null>(null);

  // ── Formulário ───────────────────────────────────────────────────────────

  readonly form = this.fb.group({
    // Unidade
    bloco:        ['', [Validators.required, Validators.maxLength(10)]],
    apartamento:  ['', [Validators.required, Validators.maxLength(10)]],
    tipoOcupacao: ['PROPRIETARIO', [Validators.required]],
    imobiliaria:  ['', Validators.maxLength(150)],

    // Proprietário/Locatário
    nome:             ['', [Validators.required, Validators.maxLength(150)]],
    dataNasc:         [null as Date | null],
    foneResidencial:  ['', Validators.maxLength(20)],
    foneComercial:    ['', Validators.maxLength(20)],
    celular:          ['', Validators.maxLength(20)],
    email:            ['', [Validators.email, Validators.maxLength(255)]],
    profissao:        ['', Validators.maxLength(100)],

    // Cônjuge
    nomeConjuge:           ['', Validators.maxLength(150)],
    dataNascConjuge:       [null as Date | null],
    celularConjuge:        ['', Validators.maxLength(20)],
    foneComercialConjuge:  ['', Validators.maxLength(20)],
    emailConjuge:          ['', [Validators.email, Validators.maxLength(255)]],

    // Contato de emergência
    contatoEmergencia: ['', Validators.maxLength(150)],
    celularEmergencia: ['', Validators.maxLength(20)],

    // Animais
    possuiAnimais:     [false],
    quantidadeAnimais: [null as number | null, [Validators.min(0), Validators.max(99)]],
    quaisAnimais:      ['', Validators.maxLength(255)],

    // Observações
    observacoes: ['', Validators.maxLength(2000)],

    // Ocupantes e veículos como FormArrays
    ocupantes: this.fb.array([]),
    veiculos:  this.fb.array([]),
  });

  get ocupantesArray(): FormArray { return this.form.get('ocupantes') as FormArray; }
  get veiculosArray():  FormArray { return this.form.get('veiculos')  as FormArray; }

  novoOcupante(): FormGroup {
    return this.fb.group({
      nome:       ['', [Validators.required, Validators.maxLength(150)]],
      parentesco: ['', Validators.maxLength(50)],
      dataNasc:   [null as Date | null],
      celular:    ['', Validators.maxLength(20)],
    });
  }

  novoVeiculo(): FormGroup {
    return this.fb.group({
      marca:  ['', Validators.maxLength(50)],
      modelo: ['', Validators.maxLength(50)],
      cor:    ['', Validators.maxLength(30)],
      placa:  ['', Validators.maxLength(10)],
    });
  }

  adicionarOcupante()            { this.ocupantesArray.push(this.novoOcupante()); }
  removerOcupante(index: number) { this.ocupantesArray.removeAt(index); }

  adicionarVeiculo()            { this.veiculosArray.push(this.novoVeiculo()); }
  removerVeiculo(index: number) { this.veiculosArray.removeAt(index); }

  // ── Listagem e busca ─────────────────────────────────────────────────────

  readonly moradores       = signal<MoradorResumo[]>([]);
  readonly carregando      = signal(false);
  readonly termoBusca      = signal('');
  readonly totalElementos  = signal(0);
  readonly colunas         = ['bloco', 'apartamento', 'nome', 'tipoOcupacao', 'acoes'];

  readonly buscaForm = this.fb.group({ termo: [''] });

  ngOnInit(): void {
    this.carregarLista();
    this.buscaForm.get('termo')!.valueChanges.pipe(
      debounceTime(400),
      distinctUntilChanged(),
    ).subscribe(v => {
      this.termoBusca.set(v ?? '');
      this.carregarLista();
    });
  }

  carregarLista(): void {
    this.carregando.set(true);
    this.moradorService.listar(this.termoBusca()).subscribe({
      next: (page) => {
        this.moradores.set(page.content);
        this.totalElementos.set(page.totalElements);
        this.carregando.set(false);
      },
      error: () => this.carregando.set(false),
    });
  }

  // ── CRUD ──────────────────────────────────────────────────────────────────

  salvar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.salvando.set(true);
    this.mensagem.set(null);

    const raw = this.form.getRawValue();
    const request = {
      bloco:        raw.bloco!,
      apartamento:  raw.apartamento!,
      tipoOcupacao: raw.tipoOcupacao as 'PROPRIETARIO' | 'LOCATARIO',
      imobiliaria:  raw.imobiliaria || undefined,
      nome:         raw.nome!,
      dataNasc:     raw.dataNasc ? this.toIsoDate(raw.dataNasc) : undefined,
      foneResidencial: raw.foneResidencial || undefined,
      foneComercial:   raw.foneComercial   || undefined,
      celular:         raw.celular         || undefined,
      email:           raw.email           || undefined,
      profissao:       raw.profissao       || undefined,
      nomeConjuge:           raw.nomeConjuge          || undefined,
      dataNascConjuge:       raw.dataNascConjuge ? this.toIsoDate(raw.dataNascConjuge) : undefined,
      celularConjuge:        raw.celularConjuge        || undefined,
      foneComercialConjuge:  raw.foneComercialConjuge  || undefined,
      emailConjuge:          raw.emailConjuge          || undefined,
      contatoEmergencia:     raw.contatoEmergencia     || undefined,
      celularEmergencia:     raw.celularEmergencia     || undefined,
      possuiAnimais:         !!raw.possuiAnimais,
      quantidadeAnimais:     raw.quantidadeAnimais ?? undefined,
      quaisAnimais:          raw.quaisAnimais          || undefined,
      observacoes:           raw.observacoes           || undefined,
      ocupantes: (raw.ocupantes as OcupanteDto[]).map(o => ({
        ...o,
        dataNasc: o.dataNasc ? this.toIsoDate(o.dataNasc as unknown as Date) : undefined,
      })),
      veiculos: raw.veiculos as VeiculoDto[],
    };

    const obs = this.moradorEditandoId()
      ? this.moradorService.atualizar(this.moradorEditandoId()!, request)
      : this.moradorService.criar(request);

    obs.subscribe({
      next: () => {
        this.salvando.set(false);
        this.mensagem.set({ tipo: 'sucesso', texto: this.moradorEditandoId() ? 'Morador atualizado com sucesso!' : 'Morador cadastrado com sucesso!' });
        this.limpar();
        this.carregarLista();
      },
      error: (err: HttpErrorResponse) => {
        this.salvando.set(false);
        this.mensagem.set({ tipo: 'erro', texto: extrairMensagemErro(err, 'Erro ao salvar morador.') });
      },
    });
  }

  editar(id: number): void {
    this.moradorService.buscarPorId(id).subscribe({
      next: (m) => this.preencherFormulario(m),
      error: () => this.mensagem.set({ tipo: 'erro', texto: 'Erro ao carregar dados do morador.' }),
    });
  }

  excluir(id: number): void {
    if (!confirm('Deseja desativar este morador?')) return;
    this.moradorService.excluir(id).subscribe({
      next: () => {
        this.mensagem.set({ tipo: 'sucesso', texto: 'Morador desativado.' });
        this.carregarLista();
        if (this.moradorEditandoId() === id) this.limpar();
      },
      error: (err: HttpErrorResponse) => {
        this.mensagem.set({ tipo: 'erro', texto: extrairMensagemErro(err, 'Erro ao excluir morador.') });
      },
    });
  }

  limpar(): void {
    this.form.reset({ tipoOcupacao: 'PROPRIETARIO', possuiAnimais: false });
    this.ocupantesArray.clear();
    this.veiculosArray.clear();
    this.modoEdicao.set(false);
    this.moradorEditandoId.set(null);
    this.mensagem.set(null);
  }

  // ── Helpers ───────────────────────────────────────────────────────────────

  tipoLabel(tipo: string): string {
    return tipo === 'PROPRIETARIO' ? 'Proprietário' : 'Locatário';
  }

  private preencherFormulario(m: MoradorResponse): void {
    this.modoEdicao.set(true);
    this.moradorEditandoId.set(m.id);

    this.form.patchValue({
      bloco: m.bloco, apartamento: m.apartamento,
      tipoOcupacao: m.tipoOcupacao, imobiliaria: m.imobiliaria,
      nome: m.nome, dataNasc: m.dataNasc ? new Date(m.dataNasc) : null,
      foneResidencial: m.foneResidencial, foneComercial: m.foneComercial,
      celular: m.celular, email: m.email, profissao: m.profissao,
      nomeConjuge: m.nomeConjuge,
      dataNascConjuge: m.dataNascConjuge ? new Date(m.dataNascConjuge) : null,
      celularConjuge: m.celularConjuge, foneComercialConjuge: m.foneComercialConjuge,
      emailConjuge: m.emailConjuge, contatoEmergencia: m.contatoEmergencia,
      celularEmergencia: m.celularEmergencia, possuiAnimais: m.possuiAnimais,
      quantidadeAnimais: m.quantidadeAnimais, quaisAnimais: m.quaisAnimais,
      observacoes: m.observacoes,
    });

    this.ocupantesArray.clear();
    m.ocupantes.forEach(o => {
      const g = this.novoOcupante();
      g.patchValue({ ...o, dataNasc: o.dataNasc ? new Date(o.dataNasc) : null });
      this.ocupantesArray.push(g);
    });

    this.veiculosArray.clear();
    m.veiculos.forEach(v => {
      const g = this.novoVeiculo();
      g.patchValue(v);
      this.veiculosArray.push(g);
    });

    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  private toIsoDate(d: Date): string {
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }

  // ── Impressão ─────────────────────────────────────────────────────────────

  imprimir(id: number): void {
    this.moradorService.buscarPorId(id).subscribe({
      next: (m) => this.abrirJanelaImpressao(m),
      error: () => this.mensagem.set({ tipo: 'erro', texto: 'Erro ao carregar dados para impressão.' }),
    });
  }

  private formatarData(iso?: string): string {
    if (!iso) return '—';
    const [a, me, d] = iso.split('-');
    return `${d}/${me}/${a}`;
  }

  private campo(label: string, valor?: string | number | null): string {
    return valor ? `<div class="campo"><span class="label">${label}:</span> ${valor}</div>` : '';
  }

  private abrirJanelaImpressao(m: MoradorResponse): void {
    const tipo = m.tipoOcupacao === 'PROPRIETARIO' ? 'Proprietário' : 'Locatário';

    const ocupantesHtml = m.ocupantes.length
      ? `<table class="t">
          <thead><tr><th>Nome</th><th>Parentesco</th><th>Nascimento</th><th>Celular</th></tr></thead>
          <tbody>${m.ocupantes.map(o =>
            `<tr><td>${o.nome}</td><td>${o.parentesco ?? '—'}</td><td>${this.formatarData(o.dataNasc)}</td><td>${o.celular ?? '—'}</td></tr>`
          ).join('')}</tbody>
        </table>`
      : '<p class="vazio">Nenhum ocupante cadastrado.</p>';

    const veiculosHtml = m.veiculos.length
      ? `<table class="t">
          <thead><tr><th>Marca</th><th>Modelo</th><th>Cor</th><th>Placa</th></tr></thead>
          <tbody>${m.veiculos.map(v =>
            `<tr><td>${v.marca ?? '—'}</td><td>${v.modelo ?? '—'}</td><td>${v.cor ?? '—'}</td><td>${v.placa ?? '—'}</td></tr>`
          ).join('')}</tbody>
        </table>`
      : '<p class="vazio">Nenhum veículo cadastrado.</p>';

    const html = `<!DOCTYPE html>
<html lang="pt-BR">
<head>
  <meta charset="UTF-8">
  <title>Ficha — Apto ${m.apartamento} Bloco ${m.bloco}</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body { font-family: Arial, sans-serif; font-size: 11pt; color: #111; padding: 20mm 15mm; }
    h1 { font-size: 15pt; text-align: center; margin-bottom: 4px; }
    .subtitulo { text-align: center; font-size: 10pt; color: #555; margin-bottom: 16px; }
    hr { border: none; border-top: 1px solid #aaa; margin: 10px 0; }
    h2 { font-size: 11pt; font-weight: bold; background: #eee; padding: 3px 6px;
         margin: 12px 0 6px; border-left: 3px solid #1976d2; }
    .grid { display: grid; grid-template-columns: 1fr 1fr; gap: 2px 16px; }
    .campo { font-size: 10.5pt; padding: 1px 0; }
    .label { font-weight: bold; color: #333; }
    .vazio { font-size: 10pt; color: #888; font-style: italic; }
    table.t { width: 100%; border-collapse: collapse; font-size: 10pt; margin-top: 4px; }
    table.t th { background: #ddd; padding: 3px 6px; text-align: left; border: 1px solid #bbb; }
    table.t td { padding: 3px 6px; border: 1px solid #ccc; }
    .rodape { margin-top: 24px; font-size: 9pt; color: #888; text-align: right; }
    @media print { body { padding: 10mm 12mm; } }
  </style>
</head>
<body>
  <h1>Ficha de Registro de Morador</h1>
  <p class="subtitulo">Gerada em ${new Date().toLocaleDateString('pt-BR', { day: '2-digit', month: '2-digit', year: 'numeric', hour: '2-digit', minute: '2-digit' })}</p>
  <hr>

  <h2>Identificação da Unidade</h2>
  <div class="grid">
    ${this.campo('Bloco', m.bloco)}
    ${this.campo('Apartamento', m.apartamento)}
    ${this.campo('Tipo de Ocupação', tipo)}
    ${this.campo('Imobiliária', m.imobiliaria)}
  </div>

  <h2>Dados do ${tipo}</h2>
  <div class="grid">
    ${this.campo('Nome Completo', m.nome)}
    ${this.campo('Data de Nascimento', this.formatarData(m.dataNasc))}
    ${this.campo('Fone Residencial', m.foneResidencial)}
    ${this.campo('Fone Comercial', m.foneComercial)}
    ${this.campo('Celular', m.celular)}
    ${this.campo('E-mail', m.email)}
    ${this.campo('Profissão', m.profissao)}
  </div>

  ${ (m.nomeConjuge) ? `
  <h2>Cônjuge</h2>
  <div class="grid">
    ${this.campo('Nome', m.nomeConjuge)}
    ${this.campo('Data de Nascimento', this.formatarData(m.dataNascConjuge))}
    ${this.campo('Celular', m.celularConjuge)}
    ${this.campo('Fone Comercial', m.foneComercialConjuge)}
    ${this.campo('E-mail', m.emailConjuge)}
  </div>` : '' }

  ${ (m.contatoEmergencia) ? `
  <h2>Contato de Emergência</h2>
  <div class="grid">
    ${this.campo('Nome', m.contatoEmergencia)}
    ${this.campo('Celular', m.celularEmergencia)}
  </div>` : '' }

  <h2>Demais Ocupantes</h2>
  ${ocupantesHtml}

  <h2>Veículos</h2>
  ${veiculosHtml}

  ${ m.possuiAnimais ? `
  <h2>Animais de Estimação</h2>
  <div class="grid">
    ${this.campo('Quantidade', m.quantidadeAnimais)}
    ${this.campo('Quais', m.quaisAnimais)}
  </div>` : '' }

  ${ m.observacoes ? `
  <h2>Observações</h2>
  <p style="font-size:10.5pt;margin-top:4px">${m.observacoes}</p>` : '' }

  <p class="rodape">Cadastrado em: ${this.formatarData(m.criadoEm?.split('T')[0])} &nbsp;|&nbsp; Atualizado em: ${this.formatarData(m.atualizadoEm?.split('T')[0])}</p>
</body>
</html>`;

    const janela = window.open('', '_blank', 'width=800,height=700');
    if (!janela) return;
    janela.document.write(html);
    janela.document.close();
    janela.focus();
    janela.print();
  }
}
