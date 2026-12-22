import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { explain } from '../../core/services/resource';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-login',
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class LoginComponent {
  private auth = inject(AuthService);
  private fb = inject(FormBuilder).nonNullable;
  loginForm = this.fb.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });
  showPassword = false;
  loading = signal(false);
  error = signal('');
  expired = inject(ActivatedRoute).snapshot.queryParamMap.has('expired');
  async onLogin() {
    if (this.loading()) return;
    this.expired = false;
    this.error.set('');
    this.loginForm.markAllAsTouched();
    if (this.loginForm.invalid) return;
    this.loading.set(true);
    const { email, password } = this.loginForm.getRawValue();
    try {
      await this.auth.login(email, password);
    } catch (e) {
      this.error.set(explain(e));
    } finally {
      this.loading.set(false);
    }
  }
}
