import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { BehaviorSubject, Observable, of, throwError } from 'rxjs';
import { tap, catchError } from 'rxjs/operators';
import { Router } from '@angular/router';
import { environment } from '../../environments/environment';

export interface Residence {
  id: number;
  name: string;
}

export interface Syndic {
  id?: number;
  email: string;
  motDePasse?: string;
  nom: string;
  prenom: string;
  telephone?: string;
  role?: string;
}

export interface Resident {
  id?: number;
  email: string;
  motDePasse?: string;
  nom: string;
  prenom: string;
  appartement?: string;
  telephone?: string;
  residenceName?: string;
  approved?: boolean;
  role?: 'resident';
}

export interface Admin {
  id?: number;
  prenom: string;
  nom: string;
  email: string;
  telephone: string;
  role: 'admin';
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = environment.apiUrl + '/auth';
  private residencesUrl = environment.apiUrl + '/residences';
  private userSubject = new BehaviorSubject<Syndic | Resident | Admin | null>(null);
  user$ = this.userSubject.asObservable();

  constructor(private http: HttpClient, private router: Router) {
    // Initial check moved to APP_INITIALIZER
  }

  private checkTokenExpiration(token: string): boolean {
    try {
      if (!token || token === 'null' || token === 'undefined') {
        console.log('AuthService: Invalid token format');
        return false;
      }
      
      const parts = token.split('.');
      if (parts.length !== 3) {
        console.log('AuthService: Token does not have 3 parts');
        return false;
      }
      
      const payload = JSON.parse(atob(parts[1]));
      const exp = payload.exp * 1000;
      const now = Date.now();
      const isValid = exp > now;
      
      console.log('AuthService: Token expiration check:', {
        exp: new Date(exp),
        now: new Date(now),
        isValid: isValid,
        timeLeft: isValid ? Math.round((exp - now) / 1000 / 60) + ' minutes' : 'expired'
      });
      
      return isValid;
    } catch (e) {
      console.error('AuthService: Error checking token expiration:', e);
      return false;
    }
  }

  loadUser(token: string | null): Observable<Syndic | Resident | Admin | null> {
    console.log('AuthService: loadUser called with token:', token ? 'present' : 'null');
    
    if (!token || !this.checkTokenExpiration(token)) {
      console.log('AuthService: Token invalid or expired, logging out');
      this.logout();
      return of(null);
    }

    const headers = new HttpHeaders({ Authorization: `Bearer ${token}` });
    console.log('AuthService: Making request to /me endpoint');
    
    return this.http.get<Syndic | Resident | Admin>(`${this.apiUrl}/me`, { headers }).pipe(
      tap((user: any) => {
        console.log('AuthService: Raw user data from /me:', user);
        
        if (user && 'role' in user) {
          console.log('AuthService: User has valid role:', user.role);
          
          if (user.role === 'resident' && user.residence && user.residence.nom) {
            user.residenceName = user.residence.nom;
          }
          
          this.userSubject.next(user);
          console.log('AuthService: User data set in subject');
        } else {
          console.error('AuthService: User data invalid or missing role');
          this.logout();
        }
      }),
      catchError((err) => {
        console.error('AuthService: Error loading user:', err.status, err.message);
        this.logout();
        return of(null);
      })
    );
  }

  getUser(): Observable<Syndic | Resident | Admin | null> {
    const token = this.getToken();
    if (token && !this.userSubject.value) {
      return this.loadUser(token);
    }
    return this.user$;
  }

  register(userData: any, endpoint: string): Observable<any> {
    return this.http.post(`${this.apiUrl}${endpoint}`, userData).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Registration error response:', err);
        return throwError(() => new Error(err.error?.error || err.error?.message || 'Registration failed'));
      })
    );
  }

  login(credentials: { email: string; motDePasse: string }): Observable<any> {
    console.log('Sending login request with:', credentials);
    return this.http.post<{ token: string }>(`${this.apiUrl}/login`, credentials).pipe(
      catchError((err) => {
        console.error('Login error response:', err);
        return throwError(() => new Error(err.error?.message || 'Login failed'));
      }),
      tap((res) => {
        console.log('Login response:', res);
        if (res.token && this.checkTokenExpiration(res.token)) {
          localStorage.setItem('token', res.token);
          console.log('Token saved to localStorage:', res.token);
          
          // Load user data immediately after successful login
          this.loadUser(res.token).subscribe({
            next: (user) => {
              console.log('User loaded after login:', user);
            },
            error: (err) => {
              console.error('Error loading user after login:', err);
            }
          });
        } else {
          throw new Error('Token invalid or expired');
        }
      })
    );
  }

  updateUser(updates: { [key: string]: string }): Observable<Syndic | Resident | Admin> {
    const token = this.getToken();
    if (!token) {
      return throwError(() => new Error('No token available'));
    }

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json'
    });

    console.log('Sending PUT request to:', `${this.apiUrl}/me`);
    console.log('Request body:', updates);

    return this.http.put<Syndic | Resident | Admin>(`${this.apiUrl}/me`, updates, { headers }).pipe(
      tap((updatedUser: Syndic | Resident | Admin) => {
        console.log('User updated successfully:', updatedUser);
        this.userSubject.next(updatedUser);
      }),
      catchError((err: HttpErrorResponse) => {
        console.error('Error updating user - Status:', err.status, 'Message:', err.error?.error || err.message);
        return throwError(() => new Error(err.error?.error || err.message || 'Failed to update user'));
      })
    );
  }

  getResidences(): Observable<any[]> {
    return this.http.get<any[]>(this.residencesUrl).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('❌ Error loading residences:', err);
        return throwError(() => new Error('Failed to load residences'));
      })
    );
  }

  getResidencesBySyndic(): Observable<any[]> {
    const token = this.getToken();
    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
    const syndicId = this.userSubject.value?.id;
    if (!syndicId) {
      console.error('No syndic ID available');
      return throwError(() => new Error('Syndic ID not available'));
    }
    return this.http.get<any[]>(`${this.residencesUrl}/syndic/${syndicId}`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('❌ Error loading residences by syndic:', err);
        return throwError(() => new Error('Failed to load residences by syndic'));
      })
    );
  }
  getResidentsByResidenceId(residenceId: number): Observable<any[]> {
  const token = this.getToken();
  const headers = new HttpHeaders({ Authorization: `Bearer ${token}` });
  return this.http.get<any[]>(`${this.residencesUrl}/${residenceId}/residents`, { headers }).pipe(
    catchError((err) => {
      console.error('Error loading residents:', err);
      return throwError(() => new Error('Failed to load residents'));
    })
  );
}

  getPendingResidents(): Observable<Resident[]> {
    const token = this.getToken();
    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json'
    });

    return this.http.get<Resident[]>(`${this.apiUrl}/pending-residents`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error fetching pending residents:', err);
        return throwError(() => new Error(err.error?.error || 'Failed to fetch pending residents'));
      })
    );
  }

  approveResident(residentId: number): Observable<void> {
    const token = this.getToken();
    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json'
    });

    return this.http.put<void>(`${this.apiUrl}/approve-resident/${residentId}`, {}, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error approving resident:', err);
        return throwError(() => new Error(err.error?.error || 'Failed to approve resident'));
      })
    );
  }

  logout(): void {
    console.log('AuthService: Logging out user, current URL:', this.router.url);
    localStorage.removeItem('token');
    this.userSubject.next(null);
    
    // Only navigate if not already on login page
    if (this.router.url !== '/login') {
      console.log('AuthService: Redirecting to login page');
      this.router.navigate(['/login']);
    }
  }

  isLoggedIn(): boolean {
    const token = this.getToken();
    return !!token && this.checkTokenExpiration(token);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  getUserRole(): string | null {
    const currentUser = this.userSubject.value;
    if (currentUser && 'role' in currentUser) {
      return currentUser.role || null;
    }
    return null;
  }

  getCurrentUserSync(): Syndic | Resident | Admin | null {
    return this.userSubject.value;
  }

  // Placeholder for token refresh (implement if supported)
  refreshToken(): string | null {
    // Implement token refresh logic here (e.g., call /refresh endpoint)
    // Return new token or null if refresh fails
    return null; // Placeholder
  }
}
