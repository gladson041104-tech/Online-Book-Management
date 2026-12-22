import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { adminGuard } from './core/guards/admin.guard';
import { LoginComponent } from './pages/login/login';

const layout = () => import('./layout/admin-layout/admin-layout').then((m) => m.AdminLayout);
export const routes: Routes = [
  { path: 'login', component: LoginComponent, title: 'Sign in · LibraryPro' },
  {
    path: 'admin',
    loadComponent: layout,
    canActivate: [authGuard, adminGuard],
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      {
        path: 'dashboard',
        title: 'Dashboard · LibraryPro',
        loadComponent: () => import('./pages/dashboard/dashboard').then((m) => m.Dashboard),
      },
      {
        path: 'books',
        title: 'Books · LibraryPro',
        loadComponent: () => import('./pages/books/books').then((m) => m.Books),
      },
      {
        path: 'members',
        title: 'Members · LibraryPro',
        loadComponent: () => import('./pages/members/members').then((m) => m.Members),
      },
      {
        path: 'categories',
        title: 'Categories · LibraryPro',
        loadComponent: () => import('./pages/categories/categories').then((m) => m.Categories),
      },
      {
        path: 'loans',
        title: 'Loans · LibraryPro',
        loadComponent: () => import('./pages/loans/loans').then((m) => m.Loans),
      },
      {
        path: 'reports',
        title: 'Reports · LibraryPro',
        loadComponent: () => import('./pages/reports/reports').then((m) => m.Reports),
      },
      {
        path: 'settings',
        title: 'Settings · LibraryPro',
        loadComponent: () => import('./pages/settings/settings').then((m) => m.Settings),
      },
    ],
  },
  {
    path: 'account',
    loadComponent: layout,
    canActivate: [authGuard],
    children: [
      {
        path: '',
        title: 'My library · LibraryPro',
        loadComponent: () => import('./pages/account/account').then((m) => m.Account),
      },
    ],
  },
  { path: '**', redirectTo: 'login' },
];
