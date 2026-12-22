import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { Loan } from '../../models/loan.model';

@Injectable({ providedIn: 'root' })
export class LoanService {
  private http = inject(HttpClient);
  all() {
    return firstValueFrom(this.http.get<Loan[]>('/api/loans'));
  }
  mine() {
    return firstValueFrom(this.http.get<Loan[]>('/api/me/loans'));
  }
  issue(bookId: number, memberId: number) {
    return firstValueFrom(this.http.post<Loan>('/api/loans/issue', { bookId, memberId }));
  }
  returnBook(id: number) {
    return firstValueFrom(this.http.put<Loan>('/api/loans/return/' + id, {}));
  }
  paid(id: number) {
    return firstValueFrom(this.http.put<Loan>('/api/loans/' + id + '/fine-paid', {}));
  }
}
