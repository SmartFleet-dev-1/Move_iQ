import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../environments/environment';
import { CaptchaResponse } from '../app/model/captcha-response';
import { LoginRequest } from '../app/model/loginrequest';
import { LoginResponse } from '../app/model/login-response';
import { User } from '../app/model/user';



@Injectable({ providedIn: 'root' })
export class AuthService {
  public serverName = environment.apiUrl;

  constructor(private http: HttpClient) {}

  // ═══════════════════════════════════
  //  API CALLS
  // ═══════════════════════════════════

  getCaptcha(): Observable<CaptchaResponse> {
    return this.http.get<CaptchaResponse>(
      `${this.serverName}/api/auth/captcha`
    );
  }

  login(loginRequest: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(
      `${this.serverName}/api/auth/login`,
      loginRequest
    ).pipe(
      tap((response: LoginResponse) => {
        this.clearStorage();
        this.saveLoginData(response);
      })
    );
  }

  register(user: any): Observable<any> {
    return this.http.post<any>(
      `${this.serverName}/api/auth/register`,
      user
    );
  }

  getCurrentUser(): Observable<User> {
    return this.http.get<User>(
      `${this.serverName}/api/auth/user`,
      { headers: this.getAuthHeaders() }
    );
  }

  getLoggedInUser(): Observable<User> {
    return this.getCurrentUser();
  }

  getCompanies(): Observable<string[]> {
    return this.http.get<string[]>(
      `${this.serverName}/api/auth/companies`
    );
  }

  // ═══════════════════════════════════
  //  🆕 PAYMENT APIs
  // ═══════════════════════════════════

  createPaymentOrder(plan: string): Observable<any> {
    return this.http.post<any>(
      `${this.serverName}/api/payment/create-order`,
      { plan }
    );
  }

  verifyPayment(orderId: string, paymentId: string): Observable<any> {
    return this.http.post<any>(
      `${this.serverName}/api/payment/verify`,
      { orderId, paymentId }
    );
  }

  // ═══════════════════════════════════
  //  SAVE LOGIN DATA
  // ═══════════════════════════════════

  saveLoginData(response: any): void {
    if (response) {
      const token = response.token || response.jwtToken;
      if (token) this.setToken(token);
      if (response.role) this.setRole(response.role);
      if (response.userId !== undefined && response.userId !== null) this.setUserId(response.userId);
      if (response.username) this.setUsername(response.username);
      if (response.companyName) this.setCompanyName(response.companyName);
    }
  }

  // ═══════════════════════════════════
  //  TOKEN
  // ═══════════════════════════════════

  setToken(token: string): void { localStorage.setItem('token', token); }
  saveToken(token: string): void { this.setToken(token); }
  getToken(): string | null { return localStorage.getItem('token'); }

  // ═══════════════════════════════════
  //  ROLE
  // ═══════════════════════════════════

  setRole(role: string): void { localStorage.setItem('role', role); }
  saveRole(role: string): void { this.setRole(role); }
  getRole(): string | null { return localStorage.getItem('role'); }

  // ═══════════════════════════════════
  //  USER ID
  // ═══════════════════════════════════

  setUserId(userId: number): void { localStorage.setItem('userId', userId.toString()); }
  getUserId(): number | null {
    const userId = localStorage.getItem('userId');
    return userId ? Number(userId) : null;
  }

  // ═══════════════════════════════════
  //  USERNAME
  // ═══════════════════════════════════

  setUsername(username: string): void { localStorage.setItem('username', username); }
  getUsername(): string | null { return localStorage.getItem('username'); }

  // ═══════════════════════════════════
  //  COMPANY NAME
  // ═══════════════════════════════════

  setCompanyName(companyName: string): void { localStorage.setItem('companyName', companyName); }
  getCompanyName(): string | null { return localStorage.getItem('companyName'); }

  // ═══════════════════════════════════
  //  ROLE CHECKS
  // ═══════════════════════════════════

  isLoggedIn(): boolean { return !!this.getToken(); }
  isAdmin(): boolean { return this.getRole() === 'ADMIN'; }
  isDriver(): boolean { return this.getRole() === 'DRIVER'; }

  // ═══════════════════════════════════
  //  LOGOUT
  // ═══════════════════════════════════

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('userId');
    localStorage.removeItem('username');
    localStorage.removeItem('companyName');
  }

  clearStorage(): void { this.logout(); }

  // ═══════════════════════════════════
  //  AUTH HEADERS
  // ═══════════════════════════════════

  getAuthHeaders(): HttpHeaders {
    const token = this.getToken();
    if (token) {
      return new HttpHeaders({ Authorization: `Bearer ${token}` });
    }
    return new HttpHeaders();
  }
}