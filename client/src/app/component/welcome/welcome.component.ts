import { Component, OnInit, OnDestroy } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-welcome',
  templateUrl: './welcome.component.html',
  styleUrls: ['./welcome.component.scss']
})
export class WelcomeComponent implements OnInit, OnDestroy {

  currentStat: number = 0;
  statsInterval: any;

  stats = [
    { value: 0, target: 14302, label: 'Fleets Managed', suffix: '+' },
    { value: 0, target: 32, label: 'Cities Covered', suffix: '+' },
    { value: 0, target: 99, label: 'Uptime', suffix: '.98%' },
    { value: 0, target: 50000, label: 'Vehicles Tracked', suffix: '+' }
  ];

  constructor(
    private router: Router,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    // If already logged in, redirect
    if (this.authService.isLoggedIn()) {
      const role = this.authService.getRole();
      if (role === 'DRIVER') {
        this.router.navigate(['/driver-dashboard']);
      } else {
        this.router.navigate(['/dashboard']);
      }
      return;
    }

    this.animateStats();
  }

  ngOnDestroy(): void {
    if (this.statsInterval) {
      clearInterval(this.statsInterval);
    }
  }

  animateStats(): void {
    const duration = 2000;
    const steps = 60;
    const interval = duration / steps;
    let step = 0;

    this.statsInterval = setInterval(() => {
      step++;
      const progress = step / steps;
      const ease = 1 - Math.pow(1 - progress, 3);

      this.stats.forEach(stat => {
        stat.value = Math.floor(stat.target * ease);
      });

      if (step >= steps) {
        clearInterval(this.statsInterval);
        this.stats.forEach(stat => {
          stat.value = stat.target;
        });
      }
    }, interval);
  }

  goToLogin(): void {
    this.router.navigate(['/login']);
  }

  goToRegister(): void {
    this.router.navigate(['/register']);
  }
}