import { Component, computed, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Records } from '../../core/records';
import { Book } from '../../models/book.model';

@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-books',
  templateUrl: './books.html',
})
export class Books extends Records<Book> {
  api = this.lib.bookApi;
  noun = 'Book';
  available = signal(false);
  category = signal('');
  clean() {
    return { title: '', isbn: '', author: '', category: '', totalCopies: 1 };
  }
  itemLabel() {
    return this.draft.title || '';
  }
  override payload() {
    const { title, author, category, isbn, totalCopies } = this.draft;
    return { title, author, category, isbn, totalCopies };
  }
  filtered = computed(() =>
    this.lib
      .books()
      .filter(
        (b) =>
          this.match(b.title, b.isbn, b.author, b.category) &&
          (!this.available() || b.availableCopies > 0) &&
          (!this.category() || this.category() === b.category),
      ),
  );
}
