import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';
import { DriverDashboard } from '../model/driver-dashboard.model';

@Injectable({ providedIn: 'root' })
export class DriverPortalService {

  private baseUrl = environment.apiUrl;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  getMyDashboard(): Observable<DriverDashboard> {
    return this.http.get<DriverDashboard>(
      `${this.baseUrl}/api/driver/my-dashboard`,
      { headers: this.authService.getAuthHeaders() }
    );
  }
}