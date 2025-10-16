import { Injectable } from '@angular/core';
import { CanActivate, Router, ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { AuthService, Admin, Resident, Syndic } from '../services/auth.service';
import { Observable, map, take, catchError } from 'rxjs'; // Added catchError import

@Injectable({
  providedIn: 'root'
})
export class AuthGuard implements CanActivate {
  constructor(private authService: AuthService, private router: Router) {}

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): Observable<boolean> | boolean {
    console.log('AuthGuard: Checking access to:', state.url);
    
    // First check if we have a valid token
    if (!this.authService.isLoggedIn()) {
      console.log('AuthGuard: No valid token, redirecting to login');
      this.router.navigate(['/login']);
      return false;
    }

    return this.authService.getUser().pipe(
      take(1),
      map((user: Admin | Resident | Syndic | null) => {
        console.log('AuthGuard: User data:', user);
        
        if (user && 'role' in user) {
          const userRole = user.role;
          const url = state.url;
          console.log('AuthGuard: User role:', userRole, 'accessing:', url);

          // Role-based access control
          if (url.includes('dashboard-admin') || url.includes('admin-profile')) {
            if (userRole === 'admin') {
              console.log('AuthGuard: Admin access granted');
              return true;
            } else {
              console.log('AuthGuard: Admin access denied for role:', userRole);
              this.router.navigate(['/login']);
              return false;
            }
          } else if (url.includes('dashboard-syndic') || url.includes('syndic-profile')) {
            if (userRole === 'syndic') {
              console.log('AuthGuard: Syndic access granted');
              return true;
            } else {
              console.log('AuthGuard: Syndic access denied for role:', userRole);
              this.router.navigate(['/login']);
              return false;
            }
          } else if (url.includes('dashboard-resident') || url.includes('resident-profile')) {
            if (userRole === 'resident') {
              console.log('AuthGuard: Resident access granted');
              return true;
            } else {
              console.log('AuthGuard: Resident access denied for role:', userRole);
              this.router.navigate(['/login']);
              return false;
            }
          }
          
          // Allow access to generic protected routes
          console.log('AuthGuard: Generic access granted');
          return true;
        }
        
        console.log('AuthGuard: Invalid user data, redirecting to login');
        this.router.navigate(['/login']);
        return false;
      }),
      catchError((error) => {
        console.error('AuthGuard: Error getting user:', error);
        this.router.navigate(['/login']);
        return [false];
      })
    );
  }
}
