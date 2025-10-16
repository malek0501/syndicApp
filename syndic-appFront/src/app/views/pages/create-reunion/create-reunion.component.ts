import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { AuthService, Syndic } from '../../../services/auth.service';
import { ReunionService } from '../../../services/reunion.service';
import { Router, RouterModule } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-create-reunion',
  templateUrl: './create-reunion.component.html',
  styleUrls: ['./create-reunion.component.css'],
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule]
})
export class CreateReunionComponent implements OnInit {
  reunionForm: FormGroup;
  residences: any[] = [];
  residents: any[] = [];
  successMessage: string | null = null;
  generalError: string | null = null;
  loading: boolean = false;
  isSubmitting: boolean = false;
  syndicId: number | null | undefined = undefined;

  constructor(
    private fb: FormBuilder,
    private authService: AuthService,
    private reunionService: ReunionService,
    private router: Router
  ) {
    this.reunionForm = this.fb.group({
      titre: ['', [Validators.required, Validators.maxLength(100)]],
      date: ['', [Validators.required]],
      ordreDuJour: ['', [Validators.required, Validators.maxLength(500)]],
      allowResidentAgenda: [false],
      minutes: [''],
      location: ['', [Validators.required]],
      idResidence: ['', [Validators.required]],
      createdById: [null], // Hidden field for syndicId
      participantIds: [[]]
    });
  }

  ngOnInit() {
    this.authService.getUser().subscribe({
      next: (user) => {
        if (user && 'id' in user && user.role === 'syndic') {
          this.syndicId = user.id;
          this.reunionForm.get('createdById')?.setValue(this.syndicId);
          console.log('Set syndicId to:', this.syndicId);
          this.loadResidences();
        } else if (user && 'role' in user) {
          // User is authenticated but not a syndic - redirect to their appropriate dashboard
          this.generalError = 'Only syndics can create reunions. Redirecting to your dashboard...';
          const targetRoute = user.role === 'admin' ? '/dashboard-admin' : 
                            user.role === 'resident' ? '/dashboard-resident' : '/login';
          setTimeout(() => this.router.navigate([targetRoute]), 2000);
        } else {
          this.generalError = 'Authentication required. Redirecting to login...';
          setTimeout(() => this.router.navigate(['/login']), 2000);
        }
      },
      error: (err) => {
        this.generalError = 'Failed to load user data. Please try again.';
        console.error('Error loading user:', err);
      }
    });
  }

  loadResidences() {
    this.authService.getResidencesBySyndic().subscribe({
      next: (data) => {
        this.residences = data;
        console.log('Loaded residences:', this.residences);
      },
      error: (err: HttpErrorResponse) => {
        this.generalError = 'Failed to load residences. Please try again.';
        console.error('Error loading residences:', err);
      }
    });
  }

  onResidenceChange() {
    const idResidence = this.reunionForm.get('idResidence')?.value;
    if (idResidence) {
      this.authService.getResidentsByResidenceId(idResidence).subscribe({
        next: (residentsData: any[]) => {
          this.residents = residentsData;
          const participantIds = this.residents.map(resident => resident.id);
          this.reunionForm.get('participantIds')?.setValue(participantIds);
          console.log('Selected residents:', this.residents);
          console.log('Participant IDs:', participantIds);
        },
        error: (err: HttpErrorResponse) => {
          this.generalError = 'Failed to load residents. Please try again.';
          console.error('Error loading residents:', err);
        }
      });
    } else {
      this.residents = [];
      this.reunionForm.get('participantIds')?.setValue([]);
    }
  }

  onSubmit() {
    if (this.reunionForm.invalid || this.syndicId === null || this.syndicId === undefined) {
      console.log('Form is invalid or syndicId is not set:', this.reunionForm.errors, this.syndicId);
      this.reunionForm.markAllAsTouched();
      this.generalError = this.syndicId === null || this.syndicId === undefined
        ? 'Syndic ID is not available. Please reload the page and try again.'
        : 'Please fix the errors in the form before submitting.';
      return;
    }

    this.loading = true;
    this.isSubmitting = true;
    this.generalError = null;
    this.successMessage = null;

    const formData = new FormData();
    formData.append('titre', this.reunionForm.get('titre')?.value);
    formData.append('date', this.reunionForm.get('date')?.value);
    formData.append('ordreDuJour', this.reunionForm.get('ordreDuJour')?.value);
    formData.append('allowResidentAgenda', this.reunionForm.get('allowResidentAgenda')?.value.toString());
    formData.append('minutes', this.reunionForm.get('minutes')?.value || '');
    formData.append('location', this.reunionForm.get('location')?.value);
    formData.append('idResidence', this.reunionForm.get('idResidence')?.value);
    formData.append('participantIds', JSON.stringify(this.reunionForm.get('participantIds')?.value));
    formData.append('createdById', this.syndicId!.toString());

    // Log FormData content
    console.log('FormData entries:');
    formData.forEach((value, key) => {
      console.log(`${key}:`, value);
    });

    this.reunionService.createReunion(formData).subscribe({
      next: (response) => {
        console.log('Reunion created:', response);
        this.loading = false;
        this.isSubmitting = false;
        this.successMessage = '✅ Reunion created successfully! Redirecting to dashboard...';
        setTimeout(() => this.router.navigate(['/dashboard-syndic']), 2000);
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error creating reunion - Status:', err.status, 'Status Text:', err.statusText, 'Error:', err.error);
        this.loading = false;
        this.isSubmitting = false;
        if (err.status === 0) {
          this.generalError = 'Cannot connect to the server. Please check if the backend is running.';
        } else {
          this.generalError = `Reunion creation failed! Status: ${err.status}, Message: ${
            err.error?.message || JSON.stringify(err.error) || 'Unknown error'
          }`;
          if (typeof err.error === 'object' && err.error !== null && 'message' in err.error) {
            this.generalError = err.error.message;
          }
        }
      }
    }).add(() => {
      this.loading = false;
    });
  }
}
