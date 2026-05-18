import { Component, OnInit } from '@angular/core';
import { AbstractControl, FormBuilder, FormGroup, ValidationErrors, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../services/auth.service';


@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.scss']
})
export class RegisterComponent implements OnInit {

  registerForm: FormGroup;
  submitted: boolean = false;
  successMessage: string = '';
  errorMessage: string = '';
  launching: boolean = false;

  companies: string[] = [];

  // 🆕 Password toggle
  passwordFieldType: string = 'password';

  // 🆕 Payment
  showPaymentModal: boolean = false;
  paymentLoading: boolean = false;
  paymentSuccess: boolean = false;
  paymentMethod: string = 'card';
  orderId: string = '';
  paymentProcessing: boolean = false;

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private authService: AuthService
  ) {
    this.registerForm = this.fb.group({
      username: ['', [Validators.required, Validators.pattern('^[a-z]\\w{5,19}$')]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.required, Validators.pattern('^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[$@$!%*?&])[A-Za-z\\d$@$!%*?&].{8,}$')]],
      retypePassword: ['', Validators.required],
      contactNumber: ['', [Validators.pattern('^[0-9]{10}$')]],
      role: ['', Validators.required],
      companyName: ['']
    }, {
      validators: this.matchPassword
    });
  }

  ngOnInit(): void {
    this.loadCompanies();

    this.registerForm.get('role')?.valueChanges.subscribe(role => {
      const companyControl = this.registerForm.get('companyName');

      if (role === 'ADMIN' || role === 'DRIVER') {
        companyControl?.setValidators([Validators.required]);
      } else {
        companyControl?.clearValidators();
      }

      companyControl?.updateValueAndValidity();
    });
  }

  loadCompanies(): void {
    this.authService.getCompanies().subscribe({
      next: (data: string[]) => { this.companies = data; },
      error: () => { this.companies = []; }
    });
  }

  // 🆕 Password match validator
  matchPassword(control: AbstractControl): ValidationErrors | null {
    const password = control.get('password');
    const retype = control.get('retypePassword');
    if (password?.value === retype?.value) {
      return null;
    }
    return { notMatch: true };
  }

  // 🆕 Password visibility toggle
  togglePasswordVisibility(): void {
    this.passwordFieldType = this.passwordFieldType === 'password' ? 'text' : 'password';
  }

  // ═══════════════════════════════════
  //  PAYMENT METHODS
  // ═══════════════════════════════════

  openPaymentModal(): void {
    this.paymentLoading = true;
    this.paymentSuccess = false;
    this.paymentProcessing = false;

    this.authService.createPaymentOrder('SmartFleet Pro').subscribe({
      next: (res: any) => {
        this.orderId = res.orderId;
        this.paymentLoading = false;
        this.showPaymentModal = true;
      },
      error: () => {
        this.paymentLoading = false;
        this.errorMessage = 'Failed to create payment order.';
      }
    });
  }

  processPayment(): void {
    this.paymentProcessing = true;

    // Simulate 2 second payment processing
    setTimeout(() => {
      const paymentId = 'pay_' + Math.random().toString(36).substring(2, 14);

      this.authService.verifyPayment(this.orderId, paymentId).subscribe({
        next: () => {
          this.paymentProcessing = false;
          this.paymentSuccess = true;

          setTimeout(() => {
            this.showPaymentModal = false;
            this.completeRegistration();
          }, 1500);
        },
        error: () => {
          this.paymentProcessing = false;
          this.errorMessage = 'Payment verification failed.';
        }
      });
    }, 2000);
  }

  closePaymentModal(): void {
    if (!this.paymentProcessing) {
      this.showPaymentModal = false;
    }
  }

  // ═══════════════════════════════════
  //  REGISTER
  // ═══════════════════════════════════

  register(): void {
    this.submitted = true;
    this.successMessage = '';
    this.errorMessage = '';

    if (this.registerForm.invalid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    const role = this.registerForm.value.role;

    // Admin → payment modal first
    if (role === 'ADMIN') {
      this.openPaymentModal();
      return;
    }

    // Driver → register directly
    this.completeRegistration();
  }

  completeRegistration(): void {
    const payload = {
      username: this.registerForm.value.username,
      email: this.registerForm.value.email,
      password: this.registerForm.value.password,
      contactNumber: this.registerForm.value.contactNumber
        ? Number(this.registerForm.value.contactNumber)
        : null,
      role: this.registerForm.value.role,
      companyName: this.registerForm.value.companyName
    };

    this.authService.register(payload).subscribe({
      next: () => {
        this.successMessage = 'Access granted. Redirecting to login...';
        this.launching = true;

        setTimeout(() => {
          this.router.navigate(['/login']);
        }, 2200);
      },
      error: (error) => {
        if (error.error && typeof error.error === 'string') {
          this.errorMessage = error.error;
        } else if (error.error?.message) {
          this.errorMessage = error.error.message;
        } else {
          this.errorMessage = 'Registration failed. Please try again.';
        }
      }
    });
  }

  goToLogin(): void {
    this.router.navigate(['/login']);
  }

  isInvalid(controlName: string): boolean {
    const control = this.registerForm.get(controlName);
    return !!(
      control &&
      control.invalid &&
      (control.dirty || control.touched || this.submitted)
    );
  }

  get selectedRole(): string {
    return this.registerForm.get('role')?.value || '';
  }
}