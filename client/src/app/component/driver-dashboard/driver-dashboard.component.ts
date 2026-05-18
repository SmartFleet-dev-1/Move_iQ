import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { DriverPortalService } from '../../services/driver-portal.service';
import { DriverDashboard } from '../../model/driver-dashboard.model';

@Component({
  selector: 'app-driver-dashboard',
  templateUrl: './driver-dashboard.component.html',
  styleUrls: ['./driver-dashboard.component.scss']
})
export class DriverDashboardComponent implements OnInit {

  username: string = '';
  currentDate: string = '';
  currentTime: string = '';
  loading: boolean = true;
  errorMessage: string = '';

  dashboard: DriverDashboard | null = null;

  constructor(
    private authService: AuthService,
    private driverPortalService: DriverPortalService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.username = this.authService.getUsername() || 'Driver';
    this.updateDateTime();
    setInterval(() => this.updateDateTime(), 1000);
    this.loadDashboard();
  }

  updateDateTime(): void {
    const now = new Date();
    this.currentDate = now.toLocaleDateString('en-IN', {
      weekday: 'long', year: 'numeric', month: 'long', day: 'numeric'
    });
    this.currentTime = now.toLocaleTimeString('en-IN', {
      hour: '2-digit', minute: '2-digit', second: '2-digit'
    });
  }

  loadDashboard(): void {
    this.loading = true;
    this.errorMessage = '';

    this.driverPortalService.getMyDashboard().subscribe({
      next: (data) => {
        this.dashboard = data;
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = 'Unable to load dashboard data.';
        console.error('Dashboard error:', err);
      }
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}