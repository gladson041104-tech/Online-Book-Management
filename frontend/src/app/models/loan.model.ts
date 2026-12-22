export interface Loan {
  id: number;
  bookId: number;
  bookTitle: string;
  memberId: number;
  memberName: string;
  issueDate: string;
  dueDate: string;
  returnDate: string | null;
  status: 'ISSUED' | 'RETURNED';
  overdueDays: number;
  fine: number;
  finePaid: boolean;
}
export function status(l: Loan) {
  return l.status === 'RETURNED' ? 'Returned' : l.overdueDays > 0 ? 'Overdue' : 'On loan';
}
