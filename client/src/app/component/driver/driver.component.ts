import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { HttpService } from '../../../services/http.service';

@Component({
  selector: 'app-driver',
  templateUrl: './driver.component.html',
  styleUrls: ['./driver.component.scss']
})
export class DriverComponent implements OnInit {

  driverForm!: FormGroup;

  drivers: any[] = [];

  submitted: boolean = false;
  editing: boolean = false;
  editingId: number | null = null;

  successMessage: string = '';
  errorMessage: string = '';

  searchName: string = '';
  filterStatus: string = '';

  // Popup
  showPopup: boolean = false;
  popupUsername: string = '';
  popupPassword: string = '';
  popupEmail: string = '';
  popupError: string = '';
  popupLoading: boolean = false;
  pendingDriverPayload: any = null;

  // Link existing
  unlinkedAccounts: string[] = [];
  selectedExisting: string = '';

  // Toast
  showToast: boolean = false;
  toastMessage: string = '';

  constructor(
    private fb: FormBuilder,
    private httpService: HttpService,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    this.driverForm = this.fb.group({
      driverName: ['', Validators.required],
      licenseNumber: ['', Validators.required],
      phoneNumber: ['', [Validators.required, Validators.pattern('^[0-9]{10}$')]],
      experienceYears: [0, [Validators.required, Validators.min(0)]],
      address: ['', Validators.required],
      availabilityStatus: ['Available', Validators.required]
    });

    this.loadDrivers();
  }

  loadDrivers(): void {
    this.httpService.getAllDrivers().subscribe({
      next: (data: any[]) => {
        this.drivers = data;
      },
      error: (error: any) => {
        this.errorMessage = this.extractErrorMessage(error, 'Failed to load drivers.');
      }
    });
  }

  loadUnlinkedAccounts(): void {
    this.httpService.getUnlinkedDriverAccounts().subscribe({
      next: (data: string[]) => {
        console.log('Unlinked accounts:', data);
        this.unlinkedAccounts = data;
      },
      error: (err: any) => {
        console.error('Failed to load unlinked accounts:', err);
        this.unlinkedAccounts = [];
      }
    });
  }

  saveDriver(): void {
    this.submitted = true;
    this.successMessage = '';
    this.errorMessage = '';

    if (this.driverForm.invalid) {
      this.driverForm.markAllAsTouched();
      return;
    }

    const driverPayload = {
      driverName: this.driverForm.value.driverName,
      licenseNumber: this.driverForm.value.licenseNumber,
      phoneNumber: this.driverForm.value.phoneNumber,
      experienceYears: Number(this.driverForm.value.experienceYears),
      address: this.driverForm.value.address,
      availabilityStatus: this.driverForm.value.availabilityStatus,
      username: null as string | null
    };

    if (this.editing && this.editingId !== null) {
      this.httpService.updateDriver(this.editingId, driverPayload).subscribe({
        next: () => {
          this.successMessage = 'Driver updated successfully!';
          this.resetForm();
          this.loadDrivers();
        },
        error: (error: any) => {
          console.error('Update driver error:', error);
          this.errorMessage = this.extractErrorMessage(error, 'Failed to update driver.');
        }
      });
    } else {
      // ADD flow — show popup
      this.pendingDriverPayload = driverPayload;
      this.popupUsername = '';
      this.popupPassword = '';
      this.popupEmail = '';
      this.popupError = '';
      this.popupLoading = false;
      this.selectedExisting = '';
      this.loadUnlinkedAccounts();
      this.showPopup = true;
    }
  }

  // OPTION 1: Link existing registered driver
  linkExistingAccount(): void {
    if (!this.selectedExisting) {
      this.popupError = 'Please select a driver account.';
      return;
    }

    this.popupLoading = true;
    this.popupError = '';

    this.pendingDriverPayload.username = this.selectedExisting;

    this.httpService.addDriver(this.pendingDriverPayload).subscribe({
      next: () => {
        const name = this.pendingDriverPayload.driverName;
        this.showPopup = false;
        this.popupLoading = false;
        this.triggerToast('✅ ' + name + ' linked to existing account: ' + this.selectedExisting);
        this.resetForm();
        this.loadDrivers();
      },
      error: (error: any) => {
        this.popupLoading = false;
        this.popupError = this.extractErrorMessage(error, 'Failed to add driver.');
      }
    });
  }

  // OPTION 2: Create new account + save driver — FIXED with serverName
  confirmCredentials(): void {
    const uname = this.popupUsername.trim();
    const pass = this.popupPassword.trim();
    const email = this.popupEmail.trim();

    if (!uname || !pass) {
      this.popupError = 'Please fill both username and password.';
      return;
    }

    if (pass.length < 4) {
      this.popupError = 'Password must be at least 4 characters.';
      return;
    }

    if (!email) {
      this.popupError = 'Please enter an email address.';
      return;
    }

    this.popupLoading = true;
    this.popupError = '';

    const userPayload = {
      username: uname,
      password: pass,
      email: email,
      role: 'DRIVER'
    };

    // 🆕 FIXED — using serverName instead of hardcoded path
    this.http.post(`${this.httpService.serverName}/api/auth/register`, userPayload).subscribe({
      next: () => {
        this.pendingDriverPayload.username = uname;

        this.httpService.addDriver(this.pendingDriverPayload).subscribe({
          next: () => {
            const name = this.pendingDriverPayload.driverName;
            this.showPopup = false;
            this.popupLoading = false;
            this.triggerToast('✅ ' + name + ' can now login with his credentials');
            this.resetForm();
            this.loadDrivers();
          },
          error: (error: any) => {
            this.popupLoading = false;
            this.popupError = this.extractErrorMessage(error, 'Failed to add driver.');
          }
        });
      },
      error: (error: any) => {
        this.popupLoading = false;
        this.popupError = this.extractErrorMessage(error, 'Username/email already taken or registration failed.');
      }
    });
  }

  // OPTION 3: Skip
  skipCredentials(): void {
    this.popupLoading = true;

    this.httpService.addDriver(this.pendingDriverPayload).subscribe({
      next: () => {
        this.showPopup = false;
        this.popupLoading = false;
        this.successMessage = 'Driver added successfully (no login account created).';
        this.resetForm();
        this.loadDrivers();
      },
      error: (error: any) => {
        this.showPopup = false;
        this.popupLoading = false;
        this.errorMessage = this.extractErrorMessage(error, 'Failed to add driver.');
      }
    });
  }

  triggerToast(message: string): void {
    this.toastMessage = message;
    this.showToast = true;

    setTimeout(() => {
      this.showToast = false;
      this.toastMessage = '';
    }, 3000);
  }

  editDriver(driver: any): void {
    this.editing = true;
    this.editingId = driver.driverId;
    this.successMessage = '';
    this.errorMessage = '';

    this.driverForm.patchValue({
      driverName: driver.driverName,
      licenseNumber: driver.licenseNumber,
      phoneNumber: driver.phoneNumber,
      experienceYears: driver.experienceYears,
      address: driver.address,
      availabilityStatus: driver.availabilityStatus
    });

    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  deleteDriver(id: number): void {
    if (!id) {
      return;
    }

    const confirmDelete = confirm('Are you sure you want to delete this driver?');

    if (!confirmDelete) {
      return;
    }

    this.successMessage = '';
    this.errorMessage = '';

    this.httpService.deleteDriver(id).subscribe({
      next: () => {
        this.successMessage = 'Driver deleted successfully!';
        this.loadDrivers();
      },
      error: (error: any) => {
        this.errorMessage = this.extractErrorMessage(error, 'Failed to delete driver.');
      }
    });
  }

  searchByName(): void {
    this.successMessage = '';
    this.errorMessage = '';

    if (!this.searchName.trim()) {
      this.loadDrivers();
      return;
    }

    this.httpService.searchDriverByName(this.searchName.trim()).subscribe({
      next: (data: any[]) => {
        this.drivers = data;
      },
      error: (error: any) => {
        this.drivers = [];
        this.errorMessage = this.extractErrorMessage(error, 'No drivers found.');
      }
    });
  }

  filterByAvailability(): void {
    this.successMessage = '';
    this.errorMessage = '';

    if (!this.filterStatus) {
      this.loadDrivers();
      return;
    }

    this.httpService.filterDriverByAvailability(this.filterStatus).subscribe({
      next: (data: any[]) => {
        this.drivers = data;
      },
      error: (error: any) => {
        this.drivers = [];
        this.errorMessage = this.extractErrorMessage(error, 'No drivers found for selected availability.');
      }
    });
  }

  sortByExperience(order: string): void {
    this.successMessage = '';
    this.errorMessage = '';

    this.httpService.sortDriversByExperience(order).subscribe({
      next: (data: any[]) => {
        this.drivers = data;
      },
      error: (error: any) => {
        this.errorMessage = this.extractErrorMessage(error, 'Failed to sort drivers.');
      }
    });
  }

  resetFilters(): void {
    this.searchName = '';
    this.filterStatus = '';
    this.successMessage = '';
    this.errorMessage = '';
    this.loadDrivers();
  }

  resetForm(): void {
    this.driverForm.reset({
      driverName: '',
      licenseNumber: '',
      phoneNumber: '',
      experienceYears: 0,
      address: '',
      availabilityStatus: 'Available'
    });

    this.submitted = false;
    this.editing = false;
    this.editingId = null;
    this.pendingDriverPayload = null;
  }

  cancelEdit(): void {
    this.resetForm();
    this.successMessage = '';
    this.errorMessage = '';
  }

  isInvalid(controlName: string): boolean {
    const control = this.driverForm.get(controlName);

    return !!(
      control &&
      control.invalid &&
      (control.dirty || control.touched || this.submitted)
    );
  }

  private extractErrorMessage(error: any, defaultMessage: string): string {
    console.error('Backend error:', error);

    if (error?.error?.message) {
      return error.error.message;
    }

    if (error?.error?.error) {
      return error.error.error;
    }

    if (typeof error?.error === 'string') {
      return error.error;
    }

    if (error?.message) {
      return error.message;
    }

    return defaultMessage;
  }
}