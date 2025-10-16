import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ResidentDashboardService } from '../../../services/resident-dashboard.service';
import { Reunion, Participant, Document, AgendaItem, Resolution } from '../../../services/resident-dashboard.types';
import { FormsModule } from '@angular/forms';
import { AuthService, Resident } from '../../../services/auth.service';

// Define an interface for agenda item data with optional idResident
interface AgendaItemData {
  description: string;
  proposedByResident: boolean;
  idResident?: number;
}

@Component({
  selector: 'app-reunion-page',
  standalone: true,
  templateUrl: './reunion-page.component.html',
  styleUrls: ['./reunion-page.component.css'],
  imports: [CommonModule, FormsModule]
})
export class ReunionPageComponent implements OnInit {
  reunion: Reunion | null = null;
  error: string | null = null;
  isLoading: boolean = true;

  // Form toggle flags
  showResolutionForm: boolean = false;
  showAgendaItemForm: boolean = false;
  showDocumentForm: boolean = false;

  // Form data models
  newResolution = { titre: '', description: '', voteDeadline: '' };
  newAgendaItem = { description: '' };
  selectedFile: File | null = null;
  newDocumentType: string = '';

  // Authentication
  userId: number | null = null;
  userRole: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private residentDashboardService: ResidentDashboardService,
    private authService: AuthService
  ) {}

  ngOnInit() {
    const reunionId = this.route.snapshot.paramMap.get('id');
    if (reunionId) {
      this.loadReunion(+reunionId);
      this.loadUserInfo();
    } else {
      this.error = 'Reunion ID not found in route.';
      this.isLoading = false;
    }
    console.log('Initial state - reunionId:', reunionId);
  }

  reloadData() {
    const reunionId = this.route.snapshot.paramMap.get('id');
    if (reunionId) {
      this.reunion = null;
      this.error = null;
      this.isLoading = true;
      this.loadReunion(+reunionId);
      this.loadUserInfo();
    }
  }

  loadReunion(reunionId: number) {
    this.residentDashboardService.getReunionById(reunionId).subscribe({
      next: (data) => {
        this.reunion = data;
        this.isLoading = false;
        console.log('Reunion loaded:', this.reunion);
      },
      error: (err: HttpErrorResponse) => {
        this.error = `Error loading reunion: ${err.message}`;
        this.isLoading = false;
        console.error('Error loading reunion:', err);
      }
    });
  }

  loadUserInfo() {
    this.authService.getUser().subscribe({
      next: (user) => {
        console.log('User data from AuthService:', user);
        if (user && 'id' in user && 'role' in user && user.id !== undefined && user.role !== undefined) {
          this.userId = user.id;
          this.userRole = user.role;
          console.log('Set userId to:', this.userId, 'Role:', this.userRole);
          if (this.reunion?.idReunion) {
            this.loadReunion(this.reunion.idReunion);
          }
        } else {
          this.userId = null;
          this.userRole = null;
          this.error = 'User ID or role is undefined. Please log in.';
          this.isLoading = false;
          console.error('User ID or role is undefined:', user);
        }
      },
      error: (err) => {
        this.userId = null;
        this.userRole = null;
        this.error = 'Failed to load user data. Please try again.';
        this.isLoading = false;
        console.error('Error loading user from AuthService:', err);
      }
    });
  }

  viewResolutionDetails(resolutionId: number) {
    if (this.reunion?.idReunion) {
      this.router.navigate([`/resolution/${resolutionId}`], { queryParams: { reunionId: this.reunion.idReunion } });
    } else {
      console.error('reunionId is not available');
    }
  }

  viewParticipantDetails(participantId: number | undefined) {
    if (participantId === undefined) {
      console.error('Participant ID is undefined');
      return;
    }
    this.router.navigate([`/participant/${participantId}`]); // Adjust route as needed
  }

  toggleResolutionForm() {
    if (!this.userId || !this.userRole) {
      this.error = 'Please log in to create a resolution.';
      return;
    }
    this.showResolutionForm = !this.showResolutionForm;
    if (this.showResolutionForm) {
      this.newResolution = { titre: '', description: '', voteDeadline: '' };
    }
  }

  toggleAgendaItemForm() {
    if (!this.userId || !this.userRole) {
      this.error = 'Please log in to add an agenda item.';
      return;
    }
    this.showAgendaItemForm = !this.showAgendaItemForm;
    if (this.showAgendaItemForm) {
      this.newAgendaItem = { description: '' };
    }
  }

  toggleDocumentForm() {
    if (!this.userId || !this.userRole) {
      this.error = 'Please log in to add a document.';
      return;
    }
    this.showDocumentForm = !this.showDocumentForm;
    if (this.showDocumentForm) {
      this.selectedFile = null;
      this.newDocumentType = '';
    }
  }

  submitResolution() {
    if (!this.userId || !this.userRole) {
      this.error = 'Please log in to submit a resolution.';
      return;
    }
    if (!this.newResolution.titre || !this.newResolution.description) {
      this.error = 'Please fill in both title and description for the resolution.';
      return;
    }
    if (!this.reunion?.idReunion) {
      this.error = 'Reunion ID is not available.';
      return;
    }

    const resolutionData = {
      titre: this.newResolution.titre,
      description: this.newResolution.description,
      voteDeadline: this.newResolution.voteDeadline ? new Date(this.newResolution.voteDeadline).toISOString() : undefined,
      idResident: this.userId!,
    };

    if (!this.userId) {
      this.error = 'User ID is required for submission.';
      return;
    }

    this.residentDashboardService.createResolution(this.reunion.idReunion, resolutionData).subscribe({
      next: () => {
        this.error = '✅ Resolution created successfully!';
        this.loadReunion(this.reunion!.idReunion);
        this.toggleResolutionForm();
      },
      error: (err: HttpErrorResponse) => {
        this.error = `Error creating resolution: ${err.message}`;
        console.error('Error creating resolution:', err);
      }
    });
  }

  submitAgendaItem() {
    if (!this.userId || !this.userRole) {
      this.error = 'Please log in to submit an agenda item.';
      return;
    }
    if (!this.newAgendaItem.description) {
      this.error = 'Please fill in the description for the agenda item.';
      return;
    }
    if (!this.reunion?.idReunion) {
      this.error = 'Reunion ID is not available.';
      return;
    }

    // Use the defined interface for agendaItemData
    const agendaItemData: AgendaItemData = {
      description: this.newAgendaItem.description,
      proposedByResident: this.userRole === 'resident',
    };

    // Add idResident only if the user is a resident
    if (this.userRole === 'resident' && this.userId !== null) {
      agendaItemData.idResident = this.userId;
    }

    this.residentDashboardService.addAgendaItem(this.reunion.idReunion, agendaItemData).subscribe({
      next: () => {
        this.error = '✅ Agenda item added successfully!';
        this.loadReunion(this.reunion!.idReunion);
        this.toggleAgendaItemForm();
      },
      error: (err: HttpErrorResponse) => {
        this.error = `Error adding agenda item: ${err.message}`;
        console.error('Error adding agenda item:', err);
      }
    });
  }

  submitDocument() {
    if (!this.userId || !this.userRole) {
      this.error = 'Please log in to submit a document.';
      return;
    }
    if (!this.selectedFile) {
      this.error = 'Please select a file to upload.';
      return;
    }
    if (!this.reunion?.idReunion) {
      this.error = 'Reunion ID is not available.';
      return;
    }

    const formData = new FormData();
    formData.append('file', this.selectedFile);
    formData.append('type', this.newDocumentType || 'DOCUMENT');
    formData.append('createdById', this.userId!.toString());
    formData.append('idReunion', this.reunion.idReunion.toString());

    console.log('Submitting document with FormData entries:');
    formData.forEach((value, key) => {
      console.log(`${key}:`, value instanceof File ? value.name : value);
    });

    this.residentDashboardService.uploadDocument(this.reunion.idReunion, formData).subscribe({
      next: (response) => {
        this.error = '✅ Document uploaded successfully!';
        this.loadReunion(this.reunion!.idReunion);
        this.toggleDocumentForm();
        this.selectedFile = null;
        const fileInput = document.getElementById('fileInput') as HTMLInputElement;
        if (fileInput) {
          fileInput.value = '';
        }
      },
      error: (err: HttpErrorResponse) => {
        this.error = `Error uploading document: ${err.message}`;
        console.error('Error uploading document:', err);
      }
    });
  }

  downloadDocument(fileName: string) {
    this.residentDashboardService.downloadDocument(fileName).subscribe({
      next: (blob: Blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = fileName;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        window.URL.revokeObjectURL(url);
      },
      error: (err: HttpErrorResponse) => {
        this.error = `Failed to download document: ${err.message}`;
        console.error('Error downloading document:', err);
      }
    });
  }

  // PDF Generation Methods
  downloadMeetingMinutesPdf() {
    if (!this.reunion?.idReunion) {
      this.error = 'Reunion ID is not available for PDF generation.';
      return;
    }

    console.log('Downloading meeting minutes PDF for reunion:', this.reunion.idReunion);
    
    this.residentDashboardService.downloadMeetingMinutesPdf(this.reunion.idReunion).subscribe({
      next: (blob: Blob) => {
        console.log('PDF blob received, size:', blob.size);
        
        // Create download link
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `meeting_minutes_${this.reunion!.idReunion}_${new Date().toISOString().split('T')[0]}.pdf`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        window.URL.revokeObjectURL(url);
        
        this.error = '✅ Meeting minutes PDF downloaded successfully!';
        console.log('PDF download completed successfully');
      },
      error: (err: HttpErrorResponse) => {
        this.error = `Failed to download meeting minutes PDF: ${err.message}`;
        console.error('Error downloading meeting minutes PDF:', err);
      }
    });
  }
}
