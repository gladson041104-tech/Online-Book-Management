import { Injectable, inject, signal, computed } from '@angular/core';
import { AuthService } from './auth.service';
import { BookService } from './book.service';
import { CategoryService } from './category.service';
import { MemberService } from './member.service';
import { LoanService } from './loan.service';
import { DashboardService } from './dashboard.service';
import { explain } from './resource';
import { Book, Category } from '../../models/book.model';
import { Member } from '../../models/member.model';
import { Loan } from '../../models/loan.model';
import { Settings, DashboardData } from '../../models/dashboard.model';

@Injectable()
export class Library {
  auth = inject(AuthService);
  bookApi = inject(BookService);
  categoryApi = inject(CategoryService);
  memberApi = inject(MemberService);
  loanApi = inject(LoanService);
  dashboardApi = inject(DashboardService);
  books = signal<Book[]>([]);
  members = signal<Member[]>([]);
  categories = signal<Category[]>([]);
  loans = signal<Loan[]>([]);
  settings = signal<Settings>({ name: 'LibraryPro', contactEmail: '', loanDays: 14, dailyFine: 0 });
  summary = signal<DashboardData>({
    totalBooks: 0,
    totalMembers: 0,
    issuedBooks: 0,
    overdueBooks: 0,
    recentBooks: [],
    recentMembers: [],
  });
  loading = signal(false);
  ready = signal(false);
  problem = signal('');
  notice = signal('');
  private timer?: ReturnType<typeof setTimeout>;
  private revision = 0;
  active = computed(() => this.loans().filter((l) => l.status === 'ISSUED'));
  overdue = computed(() => this.active().filter((l) => l.overdueDays > 0));
  available = computed(() => this.books().reduce((a, b) => a + b.availableCopies, 0));
  categoryNames = computed(() =>
    Array.from(
      new Set(
        [...this.categories().map((c) => c.name), ...this.books().map((b) => b.category)].filter(
          Boolean,
        ),
      ),
    ).sort(),
  );
  async reload() {
    const seq = ++this.revision;
    this.loading.set(true);
    this.problem.set('');
    try {
      const admin = this.auth.isAdmin();
      const [books, policy, loans, members, categories, summary] = await Promise.all([
        this.bookApi.list(),
        this.dashboardApi.policy(),
        admin ? this.loanApi.all() : this.loanApi.mine(),
        admin ? this.memberApi.list() : [],
        admin ? this.categoryApi.list() : [],
        admin ? this.dashboardApi.summary() : null,
      ]);
      if (seq !== this.revision) return;
      this.books.set(books.sort((a, b) => b.id - a.id));
      this.loans.set(loans.sort((a, b) => b.id - a.id));
      this.members.set(members);
      this.categories.set(categories.sort((a, b) => a.name.localeCompare(b.name)));
      this.settings.set(policy);
      if (summary) this.summary.set(summary);
      this.ready.set(true);
    } catch (e) {
      if (seq === this.revision) this.problem.set(explain(e));
    } finally {
      if (seq === this.revision) this.loading.set(false);
    }
  }
  success(message: string) {
    this.notice.set(message);
    clearTimeout(this.timer);
    this.timer = setTimeout(() => this.notice.set(''), 3200);
    void this.reload();
  }
}
