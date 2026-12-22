import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Library } from '../../core/services/library';
import { explain } from '../../core/services/resource';

@Component({ selector: 'app-settings', imports: [FormsModule], templateUrl: './settings.html' })
export class Settings {
  lib = inject(Library);
  draft = { ...this.lib.settings() };
  busy = signal(false);
  error = signal('');
  resetDraft() {
    this.draft = { ...this.lib.settings() };
    this.error.set('');
  }
  async save() {
    if (this.busy()) return;
    this.busy.set(true);
    this.error.set('');
    try {
      const saved = await this.lib.dashboardApi.update(this.draft);
      this.lib.settings.set(saved);
      this.draft = { ...saved };
      this.lib.success('Settings saved');
    } catch (e) {
      this.error.set(explain(e));
    } finally {
      this.busy.set(false);
    }
  }
}
