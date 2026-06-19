import { Component, inject, OnInit } from '@angular/core';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { AuthService } from '../../core/services/auth.service';
import { LprSocketService } from '../../core/services/lpr-socket.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [MatCardModule, MatIconModule, MatSnackBarModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class DashboardComponent implements OnInit {
  private readonly authService = inject(AuthService);
  private readonly lprSocketService = inject(LprSocketService);
  private readonly snackBar = inject(MatSnackBar);

  readonly nome = this.authService.usuarioLogado()?.nome ?? 'Usuário';

  readonly cards = [
    { title: 'Moradores', icon: 'people', color: '#1976d2', subtitle: 'Em desenvolvimento — Fase 2' },
    { title: 'Visitantes', icon: 'badge', color: '#388e3c', subtitle: 'Em desenvolvimento — Fase 3' },
    { title: 'Encomendas', icon: 'inventory_2', color: '#f57c00', subtitle: 'Em desenvolvimento — Fase 3' },
    { title: 'Ocorrências', icon: 'report_problem', color: '#d32f2f', subtitle: 'Em desenvolvimento — Fase 4' },
    { title: 'Prestadores', icon: 'engineering', color: '#7b1fa2', subtitle: 'Em desenvolvimento — Fase 5' },
    { title: 'Agendamentos', icon: 'calendar_month', color: '#0097a7', subtitle: 'Em desenvolvimento — Fase 5' },
  ];

  ngOnInit() {
    this.lprSocketService.connect();
    this.lprSocketService.getAlerts().subscribe(alerta => {
      if (alerta) {
        const mensagem = alerta.autorizado 
          ? `VEÍCULO AUTORIZADO: ${alerta.placa} - ${alerta.proprietario} (${alerta.unidade})`
          : `ALERTA: ${alerta.mensagem} (Placa: ${alerta.placa})`;

        this.snackBar.open(mensagem, 'Fechar', {
          duration: 10000,
          panelClass: alerta.autorizado ? ['snackbar-success'] : ['snackbar-error'],
          horizontalPosition: 'right',
          verticalPosition: 'top'
        });
      }
    });
  }
}

