import { Component, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { Listing } from '../../core/records';
import { Loan, status } from '../../models/loan.model';

export function csvCell(value: unknown) {
  let s = String(value ?? '');
  if (/^[\s]*[=+\-@\t\r]/.test(s)) s = "'" + s;
  return '"' + s.replaceAll('"', '""') + '"';
}

@Component({
  selector: 'app-reports',
  imports: [FormsModule, CurrencyPipe, DatePipe],
  templateUrl: './reports.html',
})
export class Reports extends Listing<Loan> {
  from = signal('');
  to = signal('');
  group = signal('All');
  groups = ['All', 'On loan', 'Overdue', 'Returned', 'Unpaid fines', 'Paid fines'];
  invalid = computed(() => !!this.to() && this.from() > this.to());
  status = status;
  filtered = computed(() =>
    this.lib
      .loans()
      .filter(
        (l) =>
          (!this.from() || l.issueDate >= this.from()) &&
          (!this.to() || l.issueDate <= this.to()) &&
          (this.group() === 'All' ||
            status(l) === this.group() ||
            (this.group() === 'Paid fines' && l.finePaid) ||
            (this.group() === 'Unpaid fines' && l.returnDate && l.fine > 0 && !l.finePaid)),
      ),
  );
  totals = computed(() => {
    const rows = this.filtered();
    return {
      loans: rows.length,
      returned: rows.filter((x) => x.returnDate).length,
      due: rows.filter((x) => x.returnDate && !x.finePaid).reduce((a, l) => a + l.fine, 0),
      paid: rows.filter((x) => x.finePaid).reduce((a, l) => a + l.fine, 0),
    };
  });
  download() {
    const rows = [
      [
        'Loan ID',
        'Book',
        'Member',
        'Issued',
        'Due',
        'Returned',
        'Status',
        'Late days',
        'Fine INR',
        'Fine status',
      ],
      ...this.filtered().map((l) => [
        l.id,
        l.bookTitle,
        l.memberName,
        l.issueDate,
        l.dueDate,
        l.returnDate,
        status(l),
        l.overdueDays,
        l.fine,
        l.finePaid ? 'Paid' : l.fine ? (l.returnDate ? 'Due' : 'Accruing') : 'None',
      ]),
    ];
    const csv = rows.map((r) => r.map(csvCell).join(',')).join('\r\n');
    const a = document.createElement('a');
    a.href = URL.createObjectURL(new Blob(['\uFEFF', csv], { type: 'text/csv;charset=utf-8' }));
    a.download = 'LibraryPro-Loans.csv';
    a.click();
    setTimeout(() => URL.revokeObjectURL(a.href), 1000);
  }
}
