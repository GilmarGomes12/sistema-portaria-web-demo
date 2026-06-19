import { Component, inject, signal } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';
import { MatDividerModule } from '@angular/material/divider';
import { MatTooltipModule } from '@angular/material/tooltip';
import { BreakpointObserver, Breakpoints } from '@angular/cdk/layout';
import { toSignal } from '@angular/core/rxjs-interop';
import { map } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';
import { ThemeService } from '../../core/services/theme.service';
import { PerfilUsuario } from '../../core/models/auth.models';

interface NavItem {
  label: string;
  icon: string;
  path: string;
  roles?: PerfilUsuario[];
}

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatSidenavModule,
    MatToolbarModule,
    MatListModule,
    MatIconModule,
    MatButtonModule,
    MatMenuModule,
    MatDividerModule,
    MatTooltipModule,
  ],
  templateUrl: './shell.component.html',
  styleUrl: './shell.component.scss',
})
export class ShellComponent {
  readonly authService = inject(AuthService);
  readonly themeService = inject(ThemeService);
  private readonly breakpointObserver = inject(BreakpointObserver);

  readonly isMobile = toSignal(
    this.breakpointObserver
      .observe(Breakpoints.Handset)
      .pipe(map((r) => r.matches)),
    { initialValue: false },
  );

  readonly sidenavOpened = signal(true);

  readonly navItems: NavItem[] = [
    { label: 'Dashboard',    icon: 'dashboard',   path: '/dashboard' },
    { label: 'Moradores',    icon: 'people',       path: '/moradores' },
    { label: 'Ex-Moradores', icon: 'person_off',   path: '/ex-moradores', roles: ['ADMIN', 'SINDICO', 'SUBSINDICO'] },
    { label: 'Visitantes',   icon: 'badge',        path: '/visitantes' },
    { label: 'Encomendas', icon: 'inventory_2', path: '/encomendas' },
    { label: 'Ocorrências', icon: 'report_problem', path: '/ocorrencias' },
    { label: 'Prestadores', icon: 'engineering', path: '/prestadores' },
    { label: 'Agendamentos', icon: 'calendar_month', path: '/agendamentos' },
    {
      label: 'Relatórios',
      icon: 'bar_chart',
      path: '/relatorios',
      roles: ['ADMIN', 'SINDICO'],
    },
    {
      label: 'Usuários',
      icon: 'manage_accounts',
      path: '/usuarios',
      roles: ['ADMIN'],
    },
  ];

  get visibleNavItems(): NavItem[] {
    return this.navItems.filter(
      (item) => !item.roles || this.authService.hasRole(...item.roles),
    );
  }

  get nomeUsuario(): string {
    return this.authService.usuarioLogado()?.nome ?? '';
  }

  get perfilUsuario(): string {
    return this.authService.usuarioLogado()?.perfil ?? '';
  }

  toggleSidenav(): void {
    this.sidenavOpened.update((v) => !v);
  }

  logout(): void {
    this.authService.logout();
  }
}
