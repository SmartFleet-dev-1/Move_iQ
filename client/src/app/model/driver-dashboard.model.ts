export interface DriverDashboard {
  // Profile
  profileLinked: boolean;
  driverId: number;
  driverName: string;
  licenseNumber: string;
  phoneNumber: string;
  experienceYears: number;
  address: string;
  availabilityStatus: string;

  // Vehicle
  vehicleAssigned: boolean;
  vehicleId: number;
  vehicleNumber: string;
  vehicleType: string;
  brand: string;
  model: string;
  manufacturingYear: number;
  fuelType: string;
  mileage: number;
  vehicleStatus: string;

  // Maintenance
  hasMaintenanceRecords: boolean;
  lastServiceDate: string;
  nextServiceDate: string;
  lastServiceType: string;
  totalMaintenanceRecords: number;

  // Insurance
  hasInsurance: boolean;
  insuranceProvider: string;
  policyNumber: string;
  insuranceStartDate: string;
  insuranceEndDate: string;
  coverageType: string;
  premiumAmount: number;
}