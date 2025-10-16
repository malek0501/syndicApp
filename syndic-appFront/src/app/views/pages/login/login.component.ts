import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService, Syndic, Resident } from '../../../services/auth.service';
import { HttpErrorResponse } from '@angular/common/http';
import { switchMap } from 'rxjs/operators';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css'],
  standalone: true,
  imports: [
    ReactiveFormsModule,
    CommonModule,
    RouterModule
  ]
})
export class LoginComponent {
  loginForm: FormGroup;
  successMessage: string = '';
  generalError: string = '';
  isLoading: boolean = false;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  ) {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      motDePasse: ['', Validators.required]
    });
  }

  onLogin() {
    if (this.loginForm.valid) {
      this.isLoading = true;
      this.generalError = '';
      this.successMessage = '';
      
      const credentials = {
        email: this.loginForm.get('email')!.value,
        motDePasse: this.loginForm.get('motDePasse')!.value
      };
      this.authService.login(credentials).subscribe({
        next: (loginResponse) => {
          console.log('Login response received:', loginResponse);
          // Wait a bit for the user to be loaded, then navigate
          setTimeout(() => {
            this.authService.getUser().subscribe({
              next: (user) => {
                this.isLoading = false;
                console.log('User data after login:', user);
                
                if (user && 'role' in user) {
                  this.successMessage = 'Login successful!';
                  
                  // Navigate based on role
                  if (user.role === 'admin') {
                    console.log('Navigating to admin dashboard...');
                    this.router.navigate(['/dashboard-admin']).then((success) => {
                      console.log('Navigation to admin dashboard result:', success);
                      if (!success) {
                        console.error('Navigation failed!');
                        // Force reload if navigation fails
                        window.location.href = '/dashboard-admin';
                      }
                    });
                  } else if (user.role === 'syndic') {
                    console.log('Navigating to syndic dashboard...');
                    this.router.navigate(['/dashboard-syndic']).then((success) => {
                      console.log('Navigation to syndic dashboard result:', success);
                      if (!success) {
                        window.location.href = '/dashboard-syndic';
                      }
                    });
                  } else if (user.role === 'resident') {
                    // Check if resident is approved
                    if (user && 'approved' in user && !user.approved) {
                      this.generalError = 'Votre compte de résident doit être approuvé par un syndic avant de pouvoir vous connecter.';
                      this.authService.logout();
                      return;
                    }
                    console.log('Navigating to resident dashboard...');
                    this.router.navigate(['/dashboard-resident']).then((success) => {
                      console.log('Navigation to resident dashboard result:', success);
                      if (!success) {
                        window.location.href = '/dashboard-resident';
                      }
                    });
                  } else {
                    this.generalError = 'Rôle inconnu: ' + user.role;
                    console.error('Unknown role:', user.role);
                  }
                } else {
                  this.generalError = 'Utilisateur non trouvé ou invalide.';
                  console.error('Invalid user data:', user);
                }
              },
              error: (userErr) => {
                this.isLoading = false;
                console.error('Error fetching user after login:', userErr);
                this.generalError = 'Erreur lors de la récupération des informations utilisateur.';
              }
            });
          }, 500); // Wait 500ms for user data to be properly loaded
        },
        error: (err: HttpErrorResponse) => {
          this.isLoading = false;
          console.error('Login error:', err);
          
          if (err.error && typeof err.error === 'object' && 'message' in err.error) {
            this.generalError = err.error.message;
          } else if (err.error && typeof err.error === 'string') {
            this.generalError = err.error;
          } else if (err.status === 401) {
            this.generalError = 'Email ou mot de passe incorrect.';
          } else if (err.status === 0) {
            this.generalError = 'Impossible de se connecter au serveur. Vérifiez votre connexion.';
          } else {
            this.generalError = 'Erreur de connexion. Veuillez réessayer.';
          }
        }
      });
    }
  }
}
