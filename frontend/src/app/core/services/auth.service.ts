import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';

interface Session {
  token: string;
  email: string;
  name: string;
  role: 'ROLE_ADMIN' | 'ROLE_USER';
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private current = signal<Session | null>(null);
  readonly session = this.current.asReadonly();
  isAdmin() {
    return this.current()?.role === 'ROLE_ADMIN';
  }
  async login(email: string, password: string) {
    const data = await firstValueFrom(
      this.http.post<Session>('/api/auth/login', { email: email.trim(), password }),
    );
    if (!data.token || !data.role) throw new Error('Invalid login response.');
    this.current.set(data);
    await this.router.navigateByUrl(this.isAdmin() ? '/admin/dashboard' : '/account', {
      replaceUrl: true,
    });
  }
  logout(expired = false) {
    this.current.set(null);
    void this.router.navigate(['/login'], {
      replaceUrl: true,
      queryParams: expired ? { expired: 1 } : {},
    });
  }
}
