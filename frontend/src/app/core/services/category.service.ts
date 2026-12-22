import { Injectable } from '@angular/core';
import { Category } from '../../models/book.model';
import { Resource } from './resource';
@Injectable({ providedIn: 'root' })
export class CategoryService extends Resource<Category> {
  constructor() {
    super('/api/categories');
  }
}
