import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { AuthService } from '../../../services/auth.service';
import { HttpErrorResponse } from '@angular/common/http';
import { Router, RouterModule } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { ResidenceService } from '../../../services/residence.service';

@Component({
  selector: 'app-residence',
  templateUrl: './create-residence.component.html',
  styleUrls: ['./create-residence.component.css'],
  standalone: true,
  imports: [
    ReactiveFormsModule,
    CommonModule,
    RouterModule
  ]
})
export class ResidenceComponent implements OnInit {
  residenceForm: FormGroup;
  successMessage: string | null = null;
  generalError: string | null = null;
  syndicId: number | null | undefined = undefined;
  isSubmitting = false;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private residenceService: ResidenceService,
    private router: Router
  ) {
    this.residenceForm = this.fb.group({
      nom: ['', Validators.required],
      adresse: ['', Validators.required],
      ville: ['', Validators.required],
      nbAppartements: ['', [Validators.required, Validators.min(1)]]
    });
  }

  ngOnInit() {
    this.authService.getUser().subscribe(user => {
      if (user && 'id' in user && user.role === 'syndic') {
        if (user.id !== undefined) {
          this.syndicId = user.id;
          console.log('Set syndicId to:', this.syndicId);
        } else {
          this.generalError = 'Syndic ID is undefined. Please ensure user data is correct.';
          console.error('user.id is undefined');
        }
      } else {
        this.generalError = 'Only syndics can create residences. Redirecting...';
        setTimeout(() => this.router.navigate(['/dashboard']), 2000);
      }
    }, error => {
      this.generalError = 'Failed to load user data. Please try again.';
      console.error('Error loading user:', error);
    });
  }

  onSubmit() {
    console.log('onSubmit triggered');
    console.log('onSubmit called with form value:', this.residenceForm.value);
    if (!this.residenceForm.valid) {
      console.log('Form is invalid:', this.residenceForm.errors);
      this.residenceForm.markAllAsTouched();
      this.generalError = 'Please fix the errors in the form before submitting.';
      return;
    }

    if (this.syndicId === undefined || this.syndicId === null) {
      this.generalError = 'Syndic ID is missing. Please ensure you are logged in as a syndic.';
      console.error('syndicId is null or undefined');
      return;
    }

    this.isSubmitting = true;
    this.generalError = null;
    this.successMessage = null;

    const { nom, adresse, ville, nbAppartements } = this.residenceForm.value;

    const residenceData = {
      nom,
      adresse,
      ville,
      nbAppartements
    };

    console.log('Sending request to:', `${this.residenceService['apiUrl']}/residences`, 'with data:', residenceData);

    this.residenceService.createResidence(residenceData).subscribe({
      next: (response: any) => {
        console.log('Registration response - Full response:', response);
        this.isSubmitting = false;
        if (response.message && response.message.includes('success')) { // Changed to 'success' to match backend
          this.successMessage = '✅ Residence created successfully! You can create another or return to the admin dashboard.';
          this.residenceForm.reset(); // Reset form after success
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
    this.onSubmit();
  }
}
