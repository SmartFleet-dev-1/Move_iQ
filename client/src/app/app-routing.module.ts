import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';

import { LoginComponent } from './auth/login/login.component';
import { RegisterComponent } from './auth/register/register.component';

import { WelcomeComponent } from './component/welcome/welcome.component';   // ✅ ADD THIS

import { DashboardComponent } from './component/dashboard/dashboard.component';
import { DriverDashboardComponent } from './component/driver-dashboard/driver-dashboard.component';

import { VehicleComponent } from './component/vehicle/vehicle.component';
import { DriverComponent } from './component/driver/driver.component';
import { MaintenanceComponent } from './component/maintenance/maintenance.component';
import { InsuranceComponent } from './component/insurance/insurance.component';

import { AuthGuard } from './auth.guard';
import { RoleGuard } from './guards/role.guard';

const routes: Routes = [

  // ✅ CHANGE THIS (IMPORTANT)
  // OLD: redirectTo '/login'
  { path: '', component: WelcomeComponent },

  // ✅ Public routes
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },

  // ✅ Admin routes
  {
    path: 'dashboard',
    component: DashboardComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { role: 'ADMIN' }
  },
  {
    path: 'vehicles',
    component: VehicleComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { role: 'ADMIN' }
  },
  {
    path: 'drivers',
    component: DriverComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { role: 'ADMIN' }
  },
  {
    path: 'maintenance',
    component: MaintenanceComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { role: 'ADMIN' }
  },
  {
    path: 'insurance',
    component: InsuranceComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { role: 'ADMIN' }
  },

  // ✅ Driver route
  {
    path: 'driver-dashboard',
    component: DriverDashboardComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { role: 'DRIVER' }
  },

  // ✅ fallback (important)
  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {}