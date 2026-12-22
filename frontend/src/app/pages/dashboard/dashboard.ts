import { Component, computed, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { Library } from '../../core/services/library';

@Component({
  imports: [RouterLink, DatePipe],
  selector: 'app-dashboard',
  templateUrl: './dashboard.html',
})
export class Dashboard {
  lib = inject(Library);
  today = new Date();
  months = computed(() => {
    const date = this.today;
    const data = Array.from({ length: 6 }, (_, i) => {
      const month = new Date(date.getFullYear(), date.getMonth() - 5 + i, 1);
      const key = month.getFullYear() + '-' + String(month.getMonth() + 1).padStart(2, '0');
      const loans = this.lib.loans();
      return {
        month: month.toLocaleString('en', { month: 'short' }),
        issues: loans.filter((x) => x.issueDate.startsWith(key)).length,
        returns: loans.filter((x) => x.returnDate?.startsWith(key)).length,
      };
    });
    const max = Math.max(1, ...data.flatMap((x) => [x.issues, x.returns]));
    return data.map((x) => ({
      ...x,
      issuesPct: (100 * x.issues) / max,
      returnsPct: (100 * x.returns) / max,
    }));
  });
  groups = computed(() => {
    const counts = new Map<string, number>();
    for (const book of this.lib.books()) {
      const name = book.category || 'Uncategorised';
      counts.set(name, (counts.get(name) ?? 0) + 1);
    }
    return Array.from(counts, ([name, count]) => ({
      name,
      count,
      percent: (count * 100) / this.lib.books().length,
    }))
      .sort((a, b) => b.count - a.count)
      .slice(0, 5);
  });
}
