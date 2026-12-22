import { Book } from './book.model';
import { Member } from './member.model';
export interface DashboardData {
  totalBooks: number;
  totalMembers: number;
  issuedBooks: number;
  overdueBooks: number;
  recentBooks: Book[];
  recentMembers: Member[];
}
export interface Settings {
  name: string;
  contactEmail: string;
  loanDays: number;
  dailyFine: number;
}
