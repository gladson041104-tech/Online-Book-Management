import { inject } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';

export abstract class Resource<T> {
  protected http = inject(HttpClient);
  constructor(protected path: string) {}
  list() {
    return firstValueFrom(this.http.get<T[]>(this.path));
  }
  save(record: object, id?: number) {
    return firstValueFrom(
      id ? this.http.put<T>(this.path + '/' + id, record) : this.http.post<T>(this.path, record),
    );
  }
  remove(id: number) {
    return firstValueFrom(this.http.delete(this.path + '/' + id, { responseType: 'text' }));
  }
}

export function explain(e: unknown) {
  if (e instanceof HttpErrorResponse) {
    if (e.status === 0 || e.status === 502 || e.status === 504)
      return 'Cannot reach the library server. Check that Spring Boot is running on port 8080.';
    if (e.status === 401) return 'Check your email and password.';
    if (e.status === 403) return 'Your account does not have access to this action.';
    if (e.error?.message) return e.error.message as string;
  }
  return 'The request could not be completed. Please try again.';
}
