import { Component, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Library } from '../../core/services/library';
import { Sidebar } from '../sidebar/sidebar';
import { Navbar } from '../navbar/navbar';

@Component({
  selector: 'app-admin-layout',
  imports: [RouterOutlet, Sidebar, Navbar],
  providers: [Library],
  templateUrl: './admin-layout.html',
})
export class AdminLayout {
  lib = inject(Library);
  open = signal(false);
  constructor() {
    void this.lib.reload();
  }
}
