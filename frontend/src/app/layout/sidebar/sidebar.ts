import { Component, inject, output } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { Library } from '../../core/services/library';

@Component({
  selector: 'app-sidebar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './sidebar.html',
})
export class Sidebar {
  lib = inject(Library);
  close = output<void>();
  links = [
    ['dashboard', 'grid-1x2', 'Dashboard'],
    ['books', 'book', 'Books'],
    ['members', 'people', 'Members'],
    ['loans', 'arrow-left-right', 'Loans'],
    ['categories', 'collection', 'Categories'],
    ['reports', 'bar-chart', 'Reports'],
    ['settings', 'sliders', 'Settings'],
  ];
}
