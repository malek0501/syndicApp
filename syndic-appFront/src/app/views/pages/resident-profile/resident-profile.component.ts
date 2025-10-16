import { Component, OnInit } from '@angular/core';
import { AuthService, Resident } from '../../../services/auth.service';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-resident-profile',
  templateUrl: './resident-profile.component.html',
  styleUrls: ['./resident-profile.component.css'],
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    ReactiveFormsModule
  ]
})
export class ResidentProfileComponent implements OnInit {
  residentInfo: Resident | null = null;
  profileForm: FormGroup;
  generalError: string | null = null;
  successMessage: string | null = null;

  constructor(private authService: AuthService, private fb: FormBuilder) {
    this.profileForm = this.fb.group({
      nom: ['', Validators.required],
      prenom: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      telephone: [''],
      appartement: [''],
      oldPassword: ['', Validators.required], // New field for old password
      motDePasse: [''] // Optional new password
    });
  }

  ngOnInit() {
    this.loadResidentInfo();
  }

  loadResidentInfo() {
    this.authService.getUser().subscribe({
      next: (user) => {
        console.log('Resident data in profile:', user);
        if (user && 'role' in user && user.role === 'resident') {
          this.residentInfo = user as Resident;
          this.profileForm.patchValue({
            nom: user.nom,
            prenom: user.prenom,
            email: user.email,
            telephone: user.telephone || '',
            appartement: (user as Resident).appartement || ''
          });
        } else {
          this.generalError = 'Invalid user role for resident profile.';
        }
      },
      error: (err: HttpErrorResponse) => {
        this.generalError = `Failed to load resident info: ${err.message}`;
        console.error('Error loading resident info:', err);
      }
    });
  }

  onSave() {
    console.log('onSave called');
    console.log('Form valid:', this.profileForm.valid);
    console.log('Form value:', this.profileForm.value);
    console.log('Resident info:', this.residentInfo);
    if (this.profileForm.valid && this.residentInfo) {
      const updates: { [key: string]: string } = {};
      const formValue = this.profileForm.value;

      if (formValue.nom) updates['nom'] = formValue.nom; // Always send nom
      if (formValue.prenom && formValue.prenom !== this.residentInfo.prenom) updates['prenom'] = formValue.prenom;
      if (formValue.email && formValue.email !== this.residentInfo.email) updates['email'] = formValue.email;
      if (formValue.telephone && formValue.telephone !== this.residentInfo.telephone) updates['telephone'] = formValue.telephone;
      if (formValue.appartement && formValue.appartement !== this.residentInfo.appartement) updates['appartement'] = formValue.appartement;
      if (formValue.motDePasse) updates['motDePasse'] = formValue.motDePasse;
      updates['oldPassword'] = formValue.oldPassword; // Include old password

      console.log('Sending updates:', updates);
      this.authService.updateUser(updates).subscribe({
        next: (updatedUser) => {
          console.log('Update successful:', updatedUser);
          this.residentInfo = updatedUser as Resident;
          this.successMessage = 'Profile updated successfully!';
          console.log('Success message set:', this.successMessage);
          setTimeout(() => (this.successMessage = null), 3000);
        },
        error: (err: HttpErrorResponse) => {
          console.log('Update error - Status:', err.status, 'Message:', err.error?.error || err.message);
          this.generalError = `Failed to update profile: ${err.error?.error || err.message}`;
          console.error('Error updating profile:', err);
        }
      });
    }
  }
}
