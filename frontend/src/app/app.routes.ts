import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { adminGuard } from './core/guards/admin.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login/login.component').then(
        (m) => m.LoginComponent,
      ),
  },
  {
    path: 'recuperar-senha',
    loadComponent: () =>
      import('./features/auth/recuperar-senha/recuperar-senha.component').then(
        (m) => m.RecuperarSenhaComponent,
      ),
  },
  {
    path: '',
    loadComponent: () =>
      import('./layout/shell/shell.component').then((m) => m.ShellComponent),
    canActivate: [authGuard],
    children: [
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./features/dashboard/dashboard.component').then(
            (m) => m.DashboardComponent,
          ),
      },
      {
        path: 'moradores',
        loadComponent: () =>
          import('./features/moradores/moradores.component').then(
            (m) => m.MoradoresComponent,
          ),
      },
      {
        path: 'ex-moradores',
        loadComponent: () =>
          import('./features/ex-moradores/ex-moradores.component').then(
            (m) => m.ExMoradoresComponent,
          ),
      },
      {
        path: 'visitantes',
        loadComponent: () =>
          import('./features/visitantes/visitantes.component').then(
            (m) => m.VisitantesComponent,
          ),
      },
      {
        path: 'encomendas',
        loadComponent: () =>
          import('./features/encomendas/encomendas.component').then(
            (m) => m.EncomendasComponent,
          ),
      },
      {
        path: 'ocorrencias',
        loadComponent: () =>
          import('./features/ocorrencias/ocorrencias.component').then(
            (m) => m.OcorrenciasComponent,
          ),
      },
      {
        path: 'prestadores',
        loadComponent: () =>
          import('./features/prestadores/prestadores.component').then(
            (m) => m.PrestadoresComponent,
          ),
      },
      {
        path: 'agendamentos',
        loadComponent: () =>
          import('./features/agendamentos/agendamentos.component').then(
            (m) => m.AgendamentosComponent,
          ),
      },
      {
        path: 'usuarios',
        loadComponent: () =>
          import('./features/auth/gerenciar-usuarios/gerenciar-usuarios.component').then(
            (m) => m.GerenciarUsuariosComponent,
          ),
        canActivate: [adminGuard],
      },
    ],
  },
  { path: '**', redirectTo: 'dashboard' },
];
