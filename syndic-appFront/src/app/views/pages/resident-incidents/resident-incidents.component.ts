import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { IncidentService, IncidentRequest, IncidentResponse } from '../../../services/incident.service';

@Component({
  selector: 'app-resident-incidents',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './resident-incidents.component.html',
  styleUrls: ['./resident-incidents.component.scss']
})
export class ResidentIncidentsComponent implements OnInit {
  incidents: IncidentResponse[] = [];
  loading = false;
  error = '';
  successMessage = '';
  showCreateForm = false;
  editingIncident: IncidentResponse | null = null;
  uploadingImage = false;
  selectedFile: File | null = null;
  imagePreview: string | null = null;

  newIncident: IncidentRequest = {
    titre: '',
    description: '',
    photoUrl: ''
  };

  constructor(private incidentService: IncidentService) {}

  ngOnInit() {
    this.loadIncidents();
  }

  loadIncidents() {
    this.loading = true;
    this.incidentService.getMyIncidents().subscribe({
      next: (incidents) => {
        this.incidents = incidents;
        this.loading = false;
      },
      error: (error) => {
        this.error = error.message;
        this.loading = false;
      }
    });
  }

  showCreateIncidentForm() {
    this.showCreateForm = true;
    this.editingIncident = null;
    this.resetForm();
  }

  showEditIncidentForm(incident: IncidentResponse) {
    if (incident.etat !== 'EN_ATTENTE') {
      this.error = 'Seuls les incidents en attente peuvent être modifiés';
      return;
    }
    
    this.editingIncident = incident;
    this.showCreateForm = true;
    this.newIncident = {
      titre: incident.titre,
      description: incident.description,
      photoUrl: incident.photoUrl || ''
    };
  }

  cancelForm() {
    this.showCreateForm = false;
    this.editingIncident = null;
    this.resetForm();
    this.clearMessages();
  }

  resetForm() {
    this.newIncident = {
      titre: '',
      description: '',
      photoUrl: ''
    };
    this.selectedFile = null;
    this.imagePreview = null;
    this.uploadingImage = false;
  }

  createIncident() {
    // Validation
    if (!this.newIncident.titre.trim() || !this.newIncident.description.trim()) {
      this.error = 'Le titre et la description sont obligatoires';
      return;
    }

    if (this.newIncident.description.trim().length < 10) {
      this.error = 'La description doit contenir au moins 10 caractères';
      return;
    }

    if (this.newIncident.description.trim().length > 1000) {
      this.error = 'La description ne doit pas dépasser 1000 caractères';
      return;
    }

    this.loading = true;
    this.clearMessages();

    // If there's a selected file, upload it first
    if (this.selectedFile) {
      this.uploadImage().then(() => {
        this.saveIncident();
      }).catch((error) => {
        this.error = error.message || 'Erreur lors du téléchargement de l\'image';
        this.loading = false;
      });
    } else {
      this.saveIncident();
    }
  }

  private saveIncident() {
    if (this.editingIncident) {
      // Update existing incident
      this.incidentService.updateIncident(this.editingIncident.idIncident, this.newIncident).subscribe({
        next: () => {
          this.successMessage = 'Incident modifié avec succès';
          this.cancelForm();
          this.loadIncidents();
        },
        error: (error) => {
          this.error = error.message;
          this.loading = false;
        }
      });
    } else {
      // Create new incident
      this.incidentService.createIncident(this.newIncident).subscribe({
        next: () => {
          this.successMessage = 'Incident créé avec succès';
          this.cancelForm();
          this.loadIncidents();
        },
        error: (error) => {
          this.error = error.message;
          this.loading = false;
        }
      });
    }
  }

  private uploadImage(): Promise<void> {
    return new Promise((resolve, reject) => {
      if (!this.selectedFile) {
        resolve();
        return;
      }

      this.uploadingImage = true;
      this.incidentService.uploadImage(this.selectedFile).subscribe({
        next: (response) => {
          this.newIncident.photoUrl = response.filename;
          this.uploadingImage = false;
          resolve();
        },
        error: (error) => {
          this.uploadingImage = false;
          reject(error);
        }
      });
    });
  }

  deleteIncident(incident: IncidentResponse) {
    if (incident.etat !== 'EN_ATTENTE') {
      this.error = 'Seuls les incidents en attente peuvent être supprimés';
      return;
    }

    if (!confirm('Êtes-vous sûr de vouloir supprimer cet incident ?')) {
      return;
    }

    this.loading = true;
    this.clearMessages();

    this.incidentService.deleteIncident(incident.idIncident).subscribe({
      next: () => {
        this.successMessage = 'Incident supprimé avec succès';
        this.loadIncidents();
      },
      error: (error) => {
        this.error = error.message;
        this.loading = false;
      }
    });
  }

  getStatusDisplayName(status: string): string {
    return this.incidentService.getStatusDisplayName(status);
  }

  getStatusColor(status: string): string {
    return this.incidentService.getStatusColor(status);
  }

  canEditOrDelete(incident: IncidentResponse): boolean {
    return incident.etat === 'EN_ATTENTE';
  }

  clearMessages() {
    this.error = '';
    this.successMessage = '';
  }

  onFileSelected(event: any) {
    const file = event.target.files[0];
    if (file) {
      // Validate file type
      const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif'];
      if (!allowedTypes.includes(file.type)) {
        this.error = 'Seuls les fichiers JPEG, PNG et GIF sont autorisés';
        return;
      }

      // Validate file size (5MB max)
      const maxSize = 5 * 1024 * 1024; // 5MB in bytes
      if (file.size > maxSize) {
        this.error = 'La taille de l\'image ne doit pas dépasser 5MB';
        return;
      }

      this.selectedFile = file;
      this.clearMessages();

      // Create preview
      const reader = new FileReader();
      reader.onload = (e: any) => {
        this.imagePreview = e.target.result;
      };
      reader.readAsDataURL(file);
    }
  }

  removeImage() {
    this.selectedFile = null;
    this.imagePreview = null;
    this.newIncident.photoUrl = '';
  }

  getImageUrl(photoUrl: string | undefined): string {
    if (!photoUrl) return '';
    // If it's already a full URL, return as is
    if (photoUrl.startsWith('http://') || photoUrl.startsWith('https://')) {
      return photoUrl;
    }
    // If it starts with /api, return as is (relative URL)
    if (photoUrl.startsWith('/api')) {
      return photoUrl;
    }
    // Otherwise, construct the relative URL
    return `/api/incidents/images/${photoUrl}`;
  }
}