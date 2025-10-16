import { Component, OnInit } from '@angular/core';
import { IconDirective, IconSetService } from '@coreui/icons-angular';
import {
  ButtonDirective,
  CardBodyComponent,
  CardComponent,
  ColComponent,
  ContainerComponent,
  FormControlDirective,
  InputGroupComponent,
  InputGroupTextDirective,
  RowComponent,
  AlertComponent,
  FormModule
} from '@coreui/angular';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { AuthService } from '../../../services/auth.service';
import { Router } from '@angular/router';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { catchError, Observable, throwError } from 'rxjs';
import { cilUser, cilLockLocked } from '@coreui/icons';

interface ServerError {
  [key: string]: string;
}

@Component({
  selector: 'app-register-syndic',
  templateUrl: './register-syndic.component.html',
  styleUrls: ['./register-syndic.component.css'],
  standalone: true,
  imports: [
    ContainerComponent,
    RowComponent,
    ColComponent,
    CardComponent,
    CardBodyComponent,
    InputGroupComponent,
    InputGroupTextDirective,
    IconDirective,
    FormControlDirective,
    ButtonDirective,
    ReactiveFormsModule,
    CommonModule,
    RouterModule,
    AlertComponent,
    FormModule
  ]
})
export class RegisterSyndicComponent implements OnInit {
  registerForm: FormGroup;
  serverErrors: ServerError = {};
  successMessage: string | null = null;
  generalError: string | null = null;
  isSubmitting = false;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router,
    private http: HttpClient,
    public iconSet: IconSetService
  ) {
    // Register required icons
    this.iconSet.icons = {
      cilUser,
      cilLockLocked
    };

    this.registerForm = this.fb.group(
      {
        firstName: ['', Validators.required],
        lastName: ['', Validators.required],
        email: ['', [Validators.required, Validators.email]],
        password: ['', [Validators.required, Validators.minLength(6)]],
        repeatPassword: ['', Validators.required],
        telephone: ['', Validators.required]
      },
      { validators: this.passwordMatchValidator }
    );
  }

  ngOnInit() {
    // No residences needed for syndic
  }

  passwordMatchValidator(formGroup: FormGroup) {
    const password = formGroup.get('password')?.value;
    const repeatPassword = formGroup.get('repeatPassword')?.value;
    return password === repeatPassword ? null : { mismatch: true };
  }

  onRegister() {
    console.log('onRegister triggered');
    console.log('onRegister called with form value:', this.registerForm.value);
    if (!this.registerForm.valid) {
      console.log('Form is invalid:', this.registerForm.errors);
      this.registerForm.markAllAsTouched();
      this.generalError = 'Please fix the errors in the form before submitting.';
      return;
    }

    this.isSubmitting = true;
    this.serverErrors = {};
    this.generalError = null;
    this.successMessage = null;

    const { firstName, lastName, email, password, telephone } = this.registerForm.value;

    const userData = {
      email,
      motDePasse: password,
      nom: lastName,
      prenom: firstName,
      telephone
    };

    const endpoint = '/register/syndic';
    console.log('Sending request to:', `${this.authService['apiUrl']}${endpoint}`, 'with data:', userData);

    this.authService.register(userData, endpoint).subscribe({
      next: (response: any) => {
        console.log('Registration response - Full response:', response);
        this.isSubmitting = false;
        if (response.message && response.message.includes('succès')) {
          this.successMessage = 'Syndic created successfully! You can create another or return to the admin dashboard.';
          // Reset form for another registration
          this.registerForm.reset();
        } else {
          this.generalError = response.message || 'Registration failed. Please try again or contact support.';
        }
      },
      error: (err: HttpErrorResponse) => {
        console.error('Registration error - Status:', err.status, 'Status Text:', err.statusText, 'Error:', err.error);
        this.isSubmitting = false;
        if (err.status === 0) {
          this.generalError = 'Cannot connect to the server. Please check if the backend is running.';
        } else {
          this.generalError = `Registration failed! Status: ${err.status}, Message: ${
            err.error?.message || JSON.stringify(err.error) || 'Unknown error'
          }`;
          if (typeof err.error === 'object' && err.error !== null && 'message' in err.error) {
            this.generalError = err.error.message;
          }
        }
      }
    });
  }

  onButtonClick() {
    console.log('Button clicked');
    this.onRegister();
  }

  getResidenceById(id: number): Observable<any> {
    return this.http.get<any>(`http://localhost:8080/api/residences/${id}`).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('❌ Error fetching residence:', err);
        this.generalError = 'Failed to fetch residence details.';
        return throwError(() => new Error('Residence not found'));
      })
    );
  }
}
