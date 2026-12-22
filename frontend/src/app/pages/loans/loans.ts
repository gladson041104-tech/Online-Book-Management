import { Component, computed, signal, ElementRef, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Listing } from '../../core/records';
import { Loan, status } from '../../models/loan.model';
import { explain } from '../../core/services/resource';

@Component({
  selector: 'app-loans',
  templateUrl: './loans.html',
  imports: [FormsModule, CurrencyPipe, DatePipe, RouterLink],
})
export class Loans extends Listing<Loan> {
  status = status;
  filters = ['All', 'Active', 'Overdue', 'Returned', 'Unpaid'];
  filter = signal('All');
  borrower = signal(0);
  constructor() {
    super();
    this.route.queryParamMap.pipe(takeUntilDestroyed()).subscribe((params) => {
      const target = params.get('filter') || 'All';
      this.filter.set(this.filters.includes(target) ? target : 'All');
      this.borrower.set(Number(params.get('member')) || 0);
      this.search('');
    });
  }
  filtered = computed(() =>
    this.lib
      .loans()
      .filter(
        (l) =>
          (!this.borrower() || l.memberId === this.borrower()) &&
          this.match(l.memberName, l.bookTitle, l.id) &&
          (this.filter() === 'All' ||
            this.filter() === status(l) ||
            (this.filter() === 'Active' && l.status === 'ISSUED') ||
            (this.filter() === 'Unpaid' && l.status === 'RETURNED' && l.fine > 0 && !l.finePaid)),
      ),
  );
  choices = computed(() => this.lib.books().filter((b) => b.availableCopies > 0));
  dialog = viewChild.required<ElementRef<HTMLDialogElement>>('prompt');
  busy = signal(false);
  error = signal('');
  action = signal<'Issue book' | 'Return book' | 'Record payment'>('Issue book');
  selected = signal<Loan | null>(null);
  bookId = 0;
  memberId = 0;
  ngAfterViewInit() {
    if (this.route.snapshot.queryParamMap.has('issue'))
      queueMicrotask(() => this.issue(Number(this.route.snapshot.queryParamMap.get('book'))));
  }
  issue(bookId = 0) {
    this.bookId = bookId;
    this.memberId = this.borrower();
    this.open('Issue book');
  }
  open(action: 'Issue book' | 'Return book' | 'Record payment', loan: Loan | null = null) {
    this.action.set(action);
    this.selected.set(loan);
    this.error.set('');
    this.dialog().nativeElement.showModal();
  }
  async save() {
    if (this.busy()) return;
    this.busy.set(true);
    this.error.set('');
    try {
      const api = this.lib.loanApi;
      let msg: string;
      if (this.action() === 'Issue book') {
        const loan = await api.issue(this.bookId, this.memberId);
        msg = 'Book issued. Due ' + loan.dueDate;
        this.borrower.set(0);
        this.filter.set('All');
        this.search('');
      } else if (this.action() === 'Return book') {
        const loan = await api.returnBook(this.selected()!.id);
        msg = loan.fine > 0 ? 'Returned · Fine due ₹' + loan.fine : 'Book returned';
      } else {
        await api.paid(this.selected()!.id);
        msg = 'Fine marked as paid';
      }
      this.dialog().nativeElement.close();
      this.lib.success(msg);
    } catch (e) {
      this.error.set(explain(e));
    } finally {
      this.busy.set(false);
    }
  }
}
