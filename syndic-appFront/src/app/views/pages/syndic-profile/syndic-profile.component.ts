import { Component, OnInit } from '@angular/core';
import {
  ButtonDirective,
  CardBodyComponent,
  CardComponent,
  ColComponent,
  ContainerComponent,
  RowComponent,
  AlertComponent,
  InputGroupComponent,
  InputGroupTextDirective,
  FormControlDirective
} from '@coreui/angular';
import { AuthService, Syndic } from '../../../services/auth.service';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-syndic-profile',
  templateUrl: './syndic-profile.component.html',
  styleUrls: ['./syndic-profile.component.css'],
  standalone: true,
  imports: [
    ContainerComponent,
    RowComponent,
    ColComponent,
    CardComponent,
    CardBodyComponent,
    ButtonDirective,
    CommonModule,
    RouterModule,
    AlertComponent,
    InputGroupComponent,
    InputGroupTextDirective,
    FormControlDirective,
    ReactiveFormsModule
  ]
})
export class SyndicProfileComponent implements OnInit {
  syndicInfo: Syndic | null = null;
  profileForm: FormGroup;
  generalError: string | null = null;
  successMessage: string | null = null;

  constructor(private authService: AuthService, private fb: FormBuilder) {
    this.profileForm = this.fb.group({
      nom: ['', Validators.required],
      prenom: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      telephone: [''],
      oldPassword: ['', Validators.required], // New field for old password
      motDePasse: [''] // Optional new password
    });
  }

  ngOnInit() {
    this.loadSyndicInfo();
  }

  loadSyndicInfo() {
    this.authService.getUser().subscribe({
      next: (user) => {
        console.log('Syndic data in profile:', user);
        if (user && 'role' in user && user.role === 'syndic') {
          this.syndicInfo = user as Syndic;
          this.profileForm.patchValue({
            nom: user.nom,
            prenom: user.prenom,
            email: user.email,
            telephone: user.telephone || ''
          });
        } else {
          this.generalError = 'Invalid user role for syndic profile.';
        }
      },
      error: (err: HttpErrorResponse) => {
        this.generalError = `Failed to load syndic info: ${err.message}`;
        console.error('Error loading syndic info:', err);
      }
    });
  }

  onSave() {
    console.log('onSave called');
    console.log('Form valid:', this.profileForm.valid);
    console.log('Form value:', this.profileForm.value);
    console.log('Syndic info:', this.syndicInfo);
    if (this.profileForm.valid && this.syndicInfo) {
      const updates: { [key: string]: string } = {};
      const formValue = this.profileForm.value;

      if (formValue.nom) updates['nom'] = formValue.nom; // Always send nom
      if (formValue.prenom && formValue.prenom !== this.syndicInfo.prenom) updates['prenom'] = formValue.prenom;
      if (formValue.email && formValue.email !== this.syndicInfo.email) updates['email'] = formValue.email;
      if (formValue.telephone && formValue.telephone !== this.syndicInfo.telephone) updates['telephone'] = formValue.telephone;
      if (formValue.motDePasse) updates['motDePasse'] = formValue.motDePasse;
      updates['oldPassword'] = formValue.oldPassword; // Include old password

      console.log('Sending updates:', updates);
      this.authService.updateUser(updates).subscribe({
        next: (updatedUser) => {
          console.log('Update successful:', updatedUser);
          this.syndicInfo = updatedUser as Syndic;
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
