export interface Book {
  id: number;
  title: string;
  isbn: string;
  author: string;
  category: string;
  totalCopies: number;
  availableCopies: number;
}
export interface Category {
  id: number;
  name: string;
  description: string | null;
}
