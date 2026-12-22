import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { DashboardData, Settings } from '../../models/dashboard.model';

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private http = inject(HttpClient);
  summary() {
    return firstValueFrom(this.http.get<DashboardData>('/api/dashboard'));
  }
  policy() {
    return firstValueFrom(this.http.get<Settings>('/api/settings'));
  }
  update(settings: Settings) {
    return firstValueFrom(this.http.put<Settings>('/api/settings', settings));
  }
}
