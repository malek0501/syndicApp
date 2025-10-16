import { Component, OnInit } from '@angular/core';
import { IconDirective } from '@coreui/icons-angular';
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
  FormCheckComponent,
  FormCheckLabelDirective,
  AlertComponent
} from '@coreui/angular';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { AuthService } from '../../../services/auth.service';
import { Router } from '@angular/router';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { catchError, Observable, throwError } from 'rxjs'; // Ensure proper imports

interface Residence {
  id: number;
  name: string;
}

interface ServerError {
  [key: string]: string;
}

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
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
    FormCheckComponent,
    FormCheckLabelDirective,
    CommonModule,
    RouterModule,
    AlertComponent
  ]
})
export class RegisterComponent implements OnInit {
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
        userType: ['', Validators.required],
        firstName: ['', Validators.required],
        lastName: ['', Validators.required],
        email: ['', [Validators.required, Validators.email]],
        password: ['', [Validators.required, Validators.minLength(6)]],
        repeatPassword: ['', Validators.required],
        telephone: ['', Validators.required],
        appartement: [''],
        residenceId: ['']
      },
      { validators: this.passwordMatchValidator }
    );

    this.registerForm.get('userType')?.valueChanges.subscribe((value) => {
      if (value === 'resident') {
        this.registerForm.get('appartement')?.setValidators([Validators.required]);
        this.registerForm.get('residenceId')?.setValidators([Validators.required]);
      } else {
        this.registerForm.get('appartement')?.clearValidators();
        this.registerForm.get('residenceId')?.clearValidators();
      }
      this.registerForm.get('appartement')?.updateValueAndValidity();
      this.registerForm.get('residenceId')?.updateValueAndValidity();
    });
  }

  ngOnInit() {
    this.http.get<Residence[]>('http://localhost:8080/api/residences').subscribe({
      next: (data) => (this.residences = data),
      error: (err) => {
        console.error('❌ Error loading residences:', err);
        this.generalError = 'Failed to load residences. Please try again later.';
      }
    });
  }

  passwordMatchValidator(formGroup: FormGroup) {
    const password = formGroup.get('password')?.value;
    const repeatPassword = formGroup.get('repeatPassword')?.value;
    return password === repeatPassword ? null : { mismatch: true };
  }

  onRegister() {
    console.log('onRegister called');
    if (!this.registerForm.valid) {
      this.registerForm.markAllAsTouched();
      return;
    }

    this.serverErrors = {};
    this.generalError = null;
    this.successMessage = null;

    const { userType, firstName, lastName, email, password, appartement, telephone, residenceId } = this.registerForm.value;

    const userData: any = {
      email,
      motDePasse: password,
      nom: lastName,
      prenom: firstName,
      telephone
    };

    if (userType === 'resident') {
      userData.appartement = appartement;
      userData.residenceId = residenceId;
    }

    const endpoint = userType === 'resident' ? '/register/resident' : '/register/syndic';

    this.authService.register(userData, endpoint).subscribe({
      next: (response) => {
        console.log('Registration success:', response);
        this.successMessage = 'Registration successful!';
      },
      error: (err: HttpErrorResponse) => {
        console.error('Registration error:', err);
        if (err.status === 0) {
          this.generalError = 'Cannot connect to the server. Please check if the backend is running.';
        } else {
          this.generalError = err.error?.error || err.error?.message || 'Registration failed!';
        }
      }
    });
  }

  // Corrected method
  getResidenceById(id: number): Observable<Residence> {
    return this.http.get<Residence>(`http://localhost:8080/api/residences/${id}`).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('❌ Error fetching residence:', err);
        this.generalError = 'Failed to fetch residence details.';
        return throwError(() => new Error('Residence not found')); // Properly typed throwError
      })
    );
  }
}
