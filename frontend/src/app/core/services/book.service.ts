import { Injectable } from '@angular/core';
import { Book } from '../../models/book.model';
import { Resource } from './resource';
@Injectable({ providedIn: 'root' })
export class BookService extends Resource<Book> {
  constructor() {
    super('/api/books');
  }
}
