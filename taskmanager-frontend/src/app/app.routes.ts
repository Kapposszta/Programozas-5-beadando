import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'assignments' },

  { path: 'login', loadComponent: () => import('./pages/login/login').then(m => m.Login) },

  {
    path: 'assignments',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/assignments/assignments').then(m => m.Assignments),
  },

  {
    path: 'assignments/:id',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./pages/assignment-detail/assignment-detail').then(m => m.AssignmentDetail),
  },

  {
    path: '**',
    redirectTo: 'assignments',
  },
];
