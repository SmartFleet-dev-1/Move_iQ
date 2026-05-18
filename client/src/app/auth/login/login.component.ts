import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { AuthService } from '../../services/auth.service';
import { LoginRequest } from '../../model/loginrequest';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent implements OnInit {

  loginForm!: FormGroup;

  submitted = false;
  loading = false;
  captchaLoading = false;

  errorMessage = '';
  successMessage = '';

  captchaId = '';
  captchaQuestion = '';

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loginForm = this.fb.group({
      username: ['', Validators.required],
      password: ['', Validators.required],
      captchaAnswer: ['', Validators.required]
    });

    this.loadCaptcha();
  }

  // ═══════════════════════════════════
  //  LOAD CAPTCHA
  // ═══════════════════════════════════

  loadCaptcha(): void {
    this.captchaLoading = true;
    this.captchaId = '';
    this.captchaQuestion = '';

    if (this.loginForm) {
      this.loginForm.patchValue({
        captchaAnswer: ''
      });
    }

    this.authService.getCaptcha().subscribe({
      next: (response) => {
        this.captchaLoading = false;
        this.captchaId = response.captchaId || '';
        this.captchaQuestion = response.question || '';
      },
      error: (error) => {
        this.captchaLoading = false;
        console.log('Captcha error:', error);
        this.errorMessage = 'Unable to load captcha. Please refresh.';
      }
    });
  }

  // ═══════════════════════════════════
  //  LOGIN — with role-based redirect
  // ═══════════════════════════════════

  login(): void {
    this.submitted = true;
    this.errorMessage = '';
    this.successMessage = '';

    // Validate form
    if (this.loginForm.invalid) {
      this.errorMessage = 'Please enter username, password and captcha.';
      return;
    }

    // Check captcha loaded
    if (!this.captchaId) {
      this.errorMessage = 'Captcha is not loaded. Please refresh captcha.';
      return;
    }

    // Build request
    const request: LoginRequest = {
      username: this.loginForm.value.username,
      password: this.loginForm.value.password,
      captchaId: this.captchaId,
      captchaAnswer: this.loginForm.value.captchaAnswer
    };

    this.loading = true;

    this.authService.login(request).subscribe({

      // ✅ SUCCESS — redirect based on role
      next: () => {
        this.loading = false;
        this.successMessage = 'Login successful.';

        // Get role from localStorage (saved by auth.service)
        const role = this.authService.getRole();

        setTimeout(() => {
          if (role === 'DRIVER') {
            // Driver → Driver Dashboard
            this.router.navigate(['/driver-dashboard']);
          } else {
            // Admin (or any other) → Admin Dashboard
            this.router.navigate(['/dashboard']);
          }
        }, 500);
      },

      // ❌ ERROR — handle all cases
      error: (error) => {
        this.loading = false;

        const backendMessage =
          error?.error?.message ||
          error?.message ||
          '';

        if (error.status === 0) {
          this.errorMessage = 'Backend server is not reachable.';
        } else if (error.status === 400) {
          this.errorMessage = backendMessage || 'Invalid captcha. Please try again.';
          this.loadCaptcha();
        } else if (error.status === 401) {
          this.errorMessage = backendMessage || 'Invalid username or password.';
          this.loadCaptcha();
        } else if (error.status === 403) {
          this.errorMessage = backendMessage || 'Access denied or email not verified.';
          this.loadCaptcha();
        } else if (error.status === 423) {
          this.errorMessage = backendMessage || 'Account is locked. Please try again later.';
          this.loadCaptcha();
        } else {
          this.errorMessage = backendMessage || 'Login failed. Please try again.';
          this.loadCaptcha();
        }
      }
    });
  }
}