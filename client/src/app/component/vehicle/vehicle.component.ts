import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { HttpService } from '../../../services/http.service';


@Component({
  selector: 'app-vehicle',
  templateUrl: './vehicle.component.html',
  styleUrls: ['./vehicle.component.scss']
})
export class VehicleComponent implements OnInit {

  vehicleForm!: FormGroup;

  vehicles: any[] = [];
  drivers: any[] = [];

  submitted: boolean = false;
  editing: boolean = false;
  editingId: number | null = null;
  editingDriverId: number | null = null;

  successMessage: string = '';
  errorMessage: string = '';

  searchVehicleNumber: string = '';
  searchBrand: string = '';
  filterStatus: string = '';

  constructor(
    private fb: FormBuilder,
    private httpService: HttpService
  ) {}

  ngOnInit(): void {
    this.vehicleForm = this.fb.group({
      vehicleNumber: ['', Validators.required],
      vehicleType: ['', Validators.required],
      brand: ['', Validators.required],
      model: ['', Validators.required],
      manufacturingYear: ['', [Validators.required, Validators.min(1900), Validators.max(2100)]],
      fuelType: ['', Validators.required],
      mileage: [0, [Validators.required, Validators.min(0)]],
      status: ['Active', Validators.required],
      driverId: ['']
    });

    this.loadVehicles();
    this.loadDrivers();
  }

  loadVehicles(): void {
    this.httpService.getAllVehicles().subscribe({
      next: (data: any[]) => {
        this.vehicles = data;
      },
      error: (error: any) => {
        this.errorMessage = this.extractErrorMessage(error, 'Failed to load vehicles.');
      }
    });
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

  saveVehicle(): void {
    this.submitted = true;
    this.successMessage = '';
    this.errorMessage = '';

    if (this.vehicleForm.invalid) {
      this.vehicleForm.markAllAsTouched();
      return;
    }

    const driverIdValue = this.vehicleForm.value.driverId;

    const vehiclePayload: any = {
      vehicleNumber: this.vehicleForm.value.vehicleNumber,
      vehicleType: this.vehicleForm.value.vehicleType,
      brand: this.vehicleForm.value.brand,
      model: this.vehicleForm.value.model,
      manufacturingYear: Number(this.vehicleForm.value.manufacturingYear),
      fuelType: this.vehicleForm.value.fuelType,
      mileage: Number(this.vehicleForm.value.mileage),
      status: this.vehicleForm.value.status
    };

    console.log('Vehicle payload:', vehiclePayload);
    console.log('Driver ID to assign:', driverIdValue);

    if (this.editing && this.editingId !== null) {

      // ── UPDATE VEHICLE ──
      this.httpService.updateVehicle(this.editingId, vehiclePayload).subscribe({
        next: () => {

          if (driverIdValue) {
            this.httpService.assignDriver(this.editingId!, Number(driverIdValue)).subscribe({
              next: () => {
                this.successMessage = 'Vehicle updated & driver assigned!';
                this.resetForm();
                this.loadVehicles();
                this.loadDrivers();
              },
              error: (err: any) => {
                console.error('Assign driver error:', err);
                this.successMessage = 'Vehicle updated but driver assignment failed.';
                this.resetForm();
                this.loadVehicles();
                this.loadDrivers();
              }
            });
          } else {
            this.successMessage = 'Vehicle updated successfully!';
            this.resetForm();
            this.loadVehicles();
            this.loadDrivers();
          }
        },
        error: (error: any) => {
          this.errorMessage = this.extractErrorMessage(error, 'Failed to update vehicle.');
        }
      });

    } else {

      // ── ADD NEW VEHICLE ──
      this.httpService.addVehicle(vehiclePayload).subscribe({
        next: (savedVehicle: any) => {

          if (driverIdValue && savedVehicle?.vehicleId) {
            this.httpService.assignDriver(savedVehicle.vehicleId, Number(driverIdValue)).subscribe({
              next: () => {
                this.successMessage = 'Vehicle added & driver assigned!';
                this.resetForm();
                this.loadVehicles();
                this.loadDrivers();
              },
              error: (err: any) => {
                console.error('Assign driver error:', err);
                this.successMessage = 'Vehicle added but driver assignment failed.';
                this.resetForm();
                this.loadVehicles();
                this.loadDrivers();
              }
            });
          } else {
            this.successMessage = 'Vehicle added successfully!';
            this.resetForm();
            this.loadVehicles();
            this.loadDrivers();
          }
        },
        error: (error: any) => {
          this.errorMessage = this.extractErrorMessage(error, 'Failed to add vehicle.');
        }
      });
    }
  }

  editVehicle(vehicle: any): void {
    this.editing = true;
    this.editingId = vehicle.vehicleId;
    this.editingDriverId = vehicle.driverId ? vehicle.driverId : null;
    this.successMessage = '';
    this.errorMessage = '';

    this.vehicleForm.patchValue({
      vehicleNumber: vehicle.vehicleNumber,
      vehicleType: vehicle.vehicleType,
      brand: vehicle.brand,
      model: vehicle.model,
      manufacturingYear: vehicle.manufacturingYear,
      fuelType: vehicle.fuelType,
      mileage: vehicle.mileage,
      status: vehicle.status,
      driverId: vehicle.driverId ? vehicle.driverId : ''
    });

    window.scrollTo({
      top: 0,
      behavior: 'smooth'
    });
  }

  deleteVehicle(id: number): void {
    if (!id) {
      return;
    }

    const confirmDelete = confirm('Are you sure you want to delete this vehicle?');

    if (!confirmDelete) {
      return;
    }

    this.successMessage = '';
    this.errorMessage = '';

    this.httpService.deleteVehicle(id).subscribe({
      next: () => {
        this.successMessage = 'Vehicle deleted successfully!';
        this.loadVehicles();
        this.loadDrivers();
      },
      error: (error: any) => {
        this.errorMessage = this.extractErrorMessage(error, 'Failed to delete vehicle.');
      }
    });
  }

  searchByVehicleNumber(): void {
    this.successMessage = '';
    this.errorMessage = '';

    if (!this.searchVehicleNumber.trim()) {
      this.loadVehicles();
      return;
    }

    this.httpService.searchVehicleByNumber(this.searchVehicleNumber.trim()).subscribe({
      next: (data: any) => {
        this.vehicles = data ? [data] : [];
      },
      error: (error: any) => {
        this.vehicles = [];
        this.errorMessage = this.extractErrorMessage(error, 'No vehicle found with this number.');
      }
    });
  }

  searchByBrand(): void {
    this.successMessage = '';
    this.errorMessage = '';

    if (!this.searchBrand.trim()) {
      this.loadVehicles();
      return;
    }

    this.httpService.searchVehicleByBrand(this.searchBrand.trim()).subscribe({
      next: (data: any[]) => {
        this.vehicles = data;
      },
      error: (error: any) => {
        this.vehicles = [];
        this.errorMessage = this.extractErrorMessage(error, 'No vehicles found for this brand.');
      }
    });
  }

  filterByStatus(): void {
    this.successMessage = '';
    this.errorMessage = '';

    if (!this.filterStatus) {
      this.loadVehicles();
      return;
    }

    this.httpService.filterVehicleByStatus(this.filterStatus).subscribe({
      next: (data: any[]) => {
        this.vehicles = data;
      },
      error: (error: any) => {
        this.vehicles = [];
        this.errorMessage = this.extractErrorMessage(error, 'No vehicles found for selected status.');
      }
    });
  }

  sortByYear(order: string): void {
    this.successMessage = '';
    this.errorMessage = '';

    this.httpService.sortVehiclesByYear(order).subscribe({
      next: (data: any[]) => {
        this.vehicles = data;
      },
      error: (error: any) => {
        this.errorMessage = this.extractErrorMessage(error, 'Failed to sort vehicles by year.');
      }
    });
  }

  sortByMileage(order: string): void {
    this.successMessage = '';
    this.errorMessage = '';

    this.httpService.sortVehiclesByMileage(order).subscribe({
      next: (data: any[]) => {
        this.vehicles = data;
      },
      error: (error: any) => {
        this.errorMessage = this.extractErrorMessage(error, 'Failed to sort vehicles by mileage.');
      }
    });
  }

  resetFilters(): void {
    this.searchVehicleNumber = '';
    this.searchBrand = '';
    this.filterStatus = '';
    this.successMessage = '';
    this.errorMessage = '';
    this.loadVehicles();
  }

  resetForm(): void {
    this.vehicleForm.reset({
      vehicleNumber: '',
      vehicleType: '',
      brand: '',
      model: '',
      manufacturingYear: '',
      fuelType: '',
      mileage: 0,
      status: 'Active',
      driverId: ''
    });

    this.submitted = false;
    this.editing = false;
    this.editingId = null;
    this.editingDriverId = null;
  }

  cancelEdit(): void {
    this.resetForm();
    this.successMessage = '';
    this.errorMessage = '';
  }

  isInvalid(controlName: string): boolean {
    const control = this.vehicleForm.get(controlName);

    return !!(
      control &&
      control.invalid &&
      (control.dirty || control.touched || this.submitted)
    );
  }

  getDriverName(vehicle: any): string {
    if (!vehicle || !vehicle.driverName) {
      return 'Not Assigned';
    }
    return vehicle.driverName;
  }

  getAvailableDrivers(): any[] {
    return this.drivers.filter(driver => driver.availabilityStatus === 'Available');
  }

  private extractErrorMessage(error: any, defaultMessage: string): string {
    console.error('Vehicle API error:', error);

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