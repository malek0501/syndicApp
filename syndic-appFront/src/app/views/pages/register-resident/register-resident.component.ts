// src/app/register-resident/register-resident.component.ts
import { Component, OnInit } from '@angular/core';

import { FormBuilder, FormGroup, Validators, ValidatorFn, AbstractControl, ReactiveFormsModule } from '@angular/forms'; // Correct import
import { AuthService } from '../../../services/auth.service';
import { Router } from '@angular/router';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { catchError, Observable, throwError } from 'rxjs';

interface Residence {
  id: number;
  name: string;
}

interface ServerError {
  [key: string]: string;
}

const residenceNameExistsValidator = (residences: Residence[]): ValidatorFn => {
  return (control: AbstractControl) => {
    const name = control.value;
    if (!name) return { required: true };
    const exists = residences.some(residence => residence.name.toLowerCase() === name.toLowerCase());
    return exists ? null : { invalidResidenceName: true };
  };
};

@Component({
  selector: 'app-register-resident',
  templateUrl: './register-resident.component.html',
  styleUrls: ['./register-resident.component.css'],
  standalone: true,
  imports: [
    ReactiveFormsModule,
    CommonModule,
    RouterModule
  ]
})
export class RegisterResidentComponent implements OnInit {
  registerForm: FormGroup;
  residences: Residence[] = [];
  serverErrors: ServerError = {};
  successMessage: string | null = null;
  generalError: string | null = null;


  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private router: Router,
    private http: HttpClient
  ) {
    this.registerForm = this.fb.group(
      {
        firstName: ['', Validators.required],
        lastName: ['', Validators.required],
        email: ['', [Validators.required, Validators.email]],
        password: ['', [Validators.required, Validators.minLength(6)]],
        repeatPassword: ['', Validators.required],
        telephone: ['', Validators.required],
        appartement: ['', Validators.required],
        residenceName: ['', [Validators.required, residenceNameExistsValidator([])]]
      },
      { validators: this.passwordMatchValidator }
    );
  }

  ngOnInit() {
    this.authService.getResidences().subscribe({
      next: (data) => {
        this.residences = data.map(res => ({ id: res.idResidence, name: res.nom }));
        this.registerForm.get('residenceName')?.setValidators([Validators.required, residenceNameExistsValidator(this.residences)]);
        this.registerForm.get('residenceName')?.updateValueAndValidity();
      },
      error: (err: HttpErrorResponse) => {
        this.generalError = 'Failed to load residences. Please try again later.';
        console.error('❌ Error loading residences:', err);
      }
    });
  }

  passwordMatchValidator(formGroup: FormGroup) {
    const password = formGroup.get('password')?.value;
    const repeatPassword = formGroup.get('repeatPassword')?.value;
    return password === repeatPassword ? null : { mismatch: true };
  }

  public isSubmitting = false;

  onRegister() {
    console.log('onRegister triggered');
    
    // Prevent double submission
    if (this.isSubmitting) {
      console.log('Already submitting, ignoring duplicate call');
      return;
    }

    console.log('onRegister called with form value:', this.registerForm.value);
    if (!this.registerForm.valid) {
      console.log('Form is invalid:', this.registerForm.errors);
      this.registerForm.markAllAsTouched();
      return;
    }

    this.isSubmitting = true;
    this.serverErrors = {};
    this.generalError = null;
    this.successMessage = null;

    const { firstName, lastName, email, password, appartement, telephone, residenceName } = this.registerForm.value;

    const userData = {
      email,
      motDePasse: password,
      nom: lastName,
      prenom: firstName,
      telephone,
      appartement,
      residenceName
    };

    const endpoint = '/register/resident';
    console.log('Sending request to:', `${this.authService['apiUrl']}${endpoint}`, 'with data:', userData);

    this.authService.register(userData, endpoint).subscribe({
      next: (response: any) => {
        this.isSubmitting = false;
        console.log('Registration success - Full response:', response);
        if (response.status === 'success') {
          this.successMessage = 'Registration successful!';
          setTimeout(() => {
            this.router.navigate(['/login']);
          }, 2000);
        }
      },
      error: (err: HttpErrorResponse) => {
        this.isSubmitting = false;
        console.error('Registration error - Status:', err.status, 'Status Text:', err.statusText, 'Error:', err.error);
        if (err.status === 0) {
          this.generalError = 'Cannot connect to the server. Please check if the backend is running.';
        } else {
          this.generalError = `Registration failed! Status: ${err.status}, Message: ${JSON.stringify(err.error) || 'Unknown error'}`;
        }
      }
    });
  }

  onButtonClick() {
    console.log('Button clicked');
    // Only call onRegister if not already submitting
    if (!this.isSubmitting) {
      this.onRegister();
    }
  }

  getResidenceById(id: number): Observable<Residence> {
    return this.http.get<Residence>(`http://localhost:8080/api/residences/${id}`).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('❌ Error fetching residence:', err);
        this.generalError = 'Failed to fetch residence details.';
        return throwError(() => new Error('Residence not found'));
      })
    );
  }
}
