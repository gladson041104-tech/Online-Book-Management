import { Component, inject, output } from '@angular/core';
import { Library } from '../../core/services/library';
import { RouterLink } from '@angular/router';

@Component({ selector: 'app-navbar', imports: [RouterLink], templateUrl: './navbar.html' })
export class Navbar {
  lib = inject(Library);
  menu = output<void>();
}
