import { Component, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { Listing } from '../../core/records';
import { Book } from '../../models/book.model';
import { status } from '../../models/loan.model';

@Component({ templateUrl: './account.html', imports: [FormsModule, CurrencyPipe, DatePipe] })
export class Account extends Listing<Book> {
  status = status;
  filtered = computed(() =>
    this.lib.books().filter((b) => this.match(b.title, b.author, b.isbn, b.category)),
  );
}
