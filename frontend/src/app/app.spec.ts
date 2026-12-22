import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { provideHttpClient, withInterceptors, HttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { AuthService } from './core/services/auth.service';
import { authInterceptor } from './core/interceptors/auth.interceptor';
import { authGuard } from './core/guards/auth.guard';
import { adminGuard } from './core/guards/admin.guard';
import { App } from './app';
import { csvCell } from './pages/reports/reports';
import { status, Loan } from './models/loan.model';

describe('LibraryPro', () => {
  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [App],
      providers: [
        provideRouter([
          { path: 'account', component: App },
          { path: 'login', component: App },
        ]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
  });
  it('redirects anonymous users to login', () => {
    const result = TestBed.runInInjectionContext(() => authGuard({} as never, {} as never));
    expect(String(result)).toBe('/login');
  });
  it('limits member access and sends the token only to the library API', async () => {
    const http = TestBed.inject(HttpTestingController);
    const auth = TestBed.inject(AuthService);
    const client = TestBed.inject(HttpClient);
    const login = auth.login('test@example.test', 'test input');
    const req = http.expectOne('/api/auth/login');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush({ token: 'sample', role: 'ROLE_USER', name: 'Test', email: 'test@example.test' });
    await login;
    expect(TestBed.inject(Router).url).toBe('/account');
    const result = TestBed.runInInjectionContext(() => adminGuard({} as never, {} as never));
    expect(String(result)).toBe('/account');
    client.get('/api/books').subscribe();
    const books = http.expectOne('/api/books');
    expect(books.request.headers.get('Authorization')).toBe('Bearer sample');
    books.flush([]);
    client.get('https://example.test').subscribe();
    const other = http.expectOne('https://example.test');
    expect(other.request.headers.has('Authorization')).toBe(false);
    other.flush({});
    http.verify();
  });
  it('distinguishes late returns from current overdue loans', () => {
    expect(status({ overdueDays: 3, status: 'ISSUED' } as Loan)).toBe('Overdue');
    expect(status({ overdueDays: 3, status: 'RETURNED' } as Loan)).toBe('Returned');
  });
  it('escapes CSV text and formula prefixes', () => {
    expect(csvCell('a,"b"')).toBe('"a,""b"""');
    expect(csvCell('=2+3')).toBe('"\'=2+3"');
  });
});
