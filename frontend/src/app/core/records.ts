import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Directive, ElementRef, inject, signal, computed, viewChild } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Library } from './services/library';
import { explain, Resource } from './services/resource';

@Directive()
export abstract class Listing<T> {
  lib = inject(Library);
  route = inject(ActivatedRoute);
  query = signal('');
  constructor() {
    this.route.queryParamMap
      .pipe(takeUntilDestroyed())
      .subscribe((params) => this.search(params.get('q') || ''));
  }
  private current = signal(1);
  abstract filtered: () => T[];
  pages = computed(() => Math.max(1, Math.ceil(this.filtered().length / 10)));
  page = computed(() => Math.min(this.current(), this.pages()));
  visible = computed(() => this.filtered().slice((this.page() - 1) * 10, this.page() * 10));
  move(by: number) {
    this.current.set(this.page() + by);
  }
  search(q: string) {
    this.query.set(q);
    this.current.set(1);
  }
  match(...fields: unknown[]) {
    return fields.join(' ').toLowerCase().includes(this.query().trim().toLowerCase());
  }
}

@Directive()
export abstract class Records<T extends { id: number }> extends Listing<T> {
  abstract api: Resource<T>;
  abstract noun: string;
  abstract clean(): Partial<T>;
  abstract itemLabel(): string;
  editor = viewChild.required<ElementRef<HTMLDialogElement>>('editor');
  mode = signal<'add' | 'edit' | 'delete'>('add');
  busy = signal(false);
  error = signal('');
  draft: Partial<T> = {};
  ngAfterViewInit() {
    if (this.route.snapshot.queryParamMap.has('new')) queueMicrotask(() => this.open());
  }
  open(value?: T, del = false) {
    this.error.set('');
    this.mode.set(del ? 'delete' : value ? 'edit' : 'add');
    this.draft = value ? { ...value } : this.clean();
    this.editor().nativeElement.showModal();
  }
  payload(): object {
    const { id, ...data } = this.draft;
    return data;
  }
  async save() {
    if (this.busy()) return;
    this.error.set('');
    this.busy.set(true);
    try {
      if (this.mode() === 'delete') await this.api.remove(this.draft.id!);
      else await this.api.save(this.payload(), this.draft.id);
      this.editor().nativeElement.close();
      if (this.mode() === 'add') this.search('');
      this.lib.success(
        this.noun + { add: ' added', edit: ' updated', delete: ' deleted' }[this.mode()],
      );
    } catch (e) {
      this.error.set(explain(e));
    } finally {
      this.busy.set(false);
    }
  }
}
