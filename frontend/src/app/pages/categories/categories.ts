import { Component, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Records } from '../../core/records';
import { Category } from '../../models/book.model';

@Component({ imports: [FormsModule], selector: 'app-categories', templateUrl: './categories.html' })
export class Categories extends Records<Category> {
  api = this.lib.categoryApi;
  noun = 'Category';
  clean() {
    return { name: '', description: '' };
  }
  itemLabel() {
    return this.draft.name || '';
  }
  filtered = computed(() => this.lib.categories().filter((c) => this.match(c.name, c.description)));
  count(c: string) {
    return this.lib.books().filter((b) => b.category?.toLowerCase() === c.toLowerCase()).length;
  }
}
