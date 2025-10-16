import { Component, OnInit } from '@angular/core';
import { SyndicDashboardService } from '../../../services/syndic-dashboard.service';
import { Syndic, Resident } from '../../../services/syndic-dashboard.types';
import { AuthService } from '../../../services/auth.service';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { Router } from '@angular/router';
import { Reunion, Participant } from '../../../services/resident-dashboard.types';
import { Residence } from '../../../services/syndic-dashboard.types';
import { IncidentService, IncidentResponse } from '../../../services/incident.service';

@Component({
  selector: 'app-dashboard-syndic',
  templateUrl: './dashboard-syndic.component.html',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    DatePipe
  ],
  styleUrls: ['./dashboard-syndic.component.css'] // Updated to reference the new CSS file
})
export class DashboardSyndicComponent implements OnInit {
  syndicInfo: Syndic | null = null;
  residents: Resident[] = [];
  filteredResidents: Resident[] = [];
  filterText: string = '';
  residences: Residence[] = [];
  reunions: Reunion[] = [];
  incidents: IncidentResponse[] = [];
  incidentStats = {
    total: 0,
    pending: 0,
    inProgress: 0,
    resolved: 0
  };
  generalError: string | null = null;

  constructor(
    private syndicDashboardService: SyndicDashboardService,
    private authService: AuthService,
    private router: Router,
    private incidentService: IncidentService
  ) {}

  ngOnInit() {
    this.loadSyndicInfo();
  }

  loadSyndicInfo() {
    this.syndicDashboardService.getCurrentUser().subscribe({
      next: (user) => {
        console.log('User object:', user);
        if (user && 'role' in user && user.role?.toUpperCase() === 'SYNDIC') {
          this.syndicInfo = user as Syndic;
          console.log('Syndic loaded:', this.syndicInfo);
          this.loadResidences();
          this.loadUnapprovedResidents();
          this.loadReunions();
          this.loadIncidents();
        } else {
          this.generalError = 'User is not authorized as a syndic. Redirecting to login...';
          console.warn('User is not a syndic:', user);
          setTimeout(() => this.router.navigate(['/login']), 2000);
        }
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error loading syndic info:', err);
        this.generalError = 'Failed to load user data. Please try again.';
        this.syndicInfo = null;
      }
    });
  }

  loadUnapprovedResidents() {
    if (this.syndicInfo) {
      this.syndicDashboardService.getPendingResidents().subscribe({
        next: (residents) => {
          this.residents = residents;
          this.filterResidents();
          console.log('Pending residents:', residents);
        },
        error: (err: HttpErrorResponse) => {
          console.error('Error loading unapproved residents:', err);
        }
      });
    } else {
      console.warn('Syndic info not loaded yet for residents');
    }
  }

  loadResidences() {
    if (this.syndicInfo?.id) {
      this.authService.getResidencesBySyndic().subscribe({
        next: (data) => {
          this.residences = data;
          console.log('Residences loaded:', data);
          this.generalError = null;
        },
        error: (err: HttpErrorResponse) => {
          this.generalError = 'Failed to load residences. Please try again.';
          console.error('Error loading residences:', err);
        }
      });
    } else {
      console.warn('Syndic ID not available for residences');
      this.generalError = 'Syndic ID not available to load residences.';
    }
  }

  loadReunions() {
    this.syndicDashboardService.getReunionsBySyndic().subscribe({
      next: (data) => {
        this.reunions = data;
        console.log('Reunions loaded for syndic:', data);
        if (this.reunions.length === 0) {
          console.log('No reunions found for this syndic - this is normal if no meetings have been created for managed residences');
        }
        this.generalError = null;
      },
      error: (err: HttpErrorResponse) => {
        this.generalError = 'Failed to load reunions. Please try again.';
        console.error('Error loading reunions for syndic:', err);
      }
    });
  }

  filterResidents() {
    const text = this.filterText.toLowerCase();
    this.filteredResidents = this.residents.filter(resident =>
      `${resident.prenom} ${resident.nom}`.toLowerCase().includes(text)
    );
  }

  approveResident(residentId: number | undefined) {
    if (residentId === undefined) {
      console.error('Resident ID is undefined');
      return;
    }
    this.syndicDashboardService.approveResident(residentId).subscribe({
      next: () => {
        console.log('Resident approved:', residentId);
        this.residents = this.residents.filter(r => r.id !== residentId);
        this.filterResidents();
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error approving resident:', err);
        this.generalError = 'Failed to approve resident. Please try again.';
      }
    });
  }

  deleteResident(residentId: number | undefined) {
    console.log('deleteResident called with ID:', residentId);
    
    if (residentId === undefined) {
      console.error('Resident ID is undefined');
      return;
    }
    
    if (confirm('Are you sure you want to delete this resident? This action cannot be undone.')) {
      console.log('User confirmed deletion, calling service...');
      this.syndicDashboardService.deleteResident(residentId).subscribe({
        next: (response) => {
          console.log('Resident deleted successfully:', response);
          this.residents = this.residents.filter(r => r.id !== residentId);
          this.filterResidents();
        },
        error: (err: HttpErrorResponse) => {
          console.error('Error deleting resident:', err);
          console.error('Error status:', err.status);
          console.error('Error message:', err.message);
          this.generalError = `Failed to delete resident: ${err.error?.error || err.message || 'Unknown error'}`;
        }
      });
    } else {
      console.log('User cancelled deletion');
    }
  }

  viewReunionDetails(reunionId: number | undefined) {
    if (reunionId === undefined) {
      console.error('Reunion ID is undefined');
      return;
    }
    console.log('Navigating to reunion:', reunionId);
    this.router.navigate([`/reunion/${reunionId}`]);
  }

  viewResidenceDetails(residenceId: number | undefined) {
    if (residenceId === undefined) {
      console.error('Residence ID is undefined');
      return;
    }
    console.log('Navigating to residence:', residenceId);
    this.router.navigate([`/residence/${residenceId}`]);
  }

  loadIncidents() {
    if (this.syndicInfo?.id) {
      this.incidentService.getAllIncidentsForSyndic().subscribe({
        next: (incidents) => {
          this.incidents = incidents;
          this.calculateIncidentStats();
          console.log('Incidents loaded for syndic dashboard:', incidents);
        },
        error: (err: HttpErrorResponse) => {
          console.error('Error loading incidents:', err);
          this.generalError = 'Failed to load incidents. Please try again.';
        }
      });
    }
  }

  calculateIncidentStats() {
    this.incidentStats.total = this.incidents.length;
    this.incidentStats.pending = this.incidents.filter(i => i.etat === 'EN_ATTENTE').length;
    this.incidentStats.inProgress = this.incidents.filter(i => i.etat === 'EN_COURS').length;
    this.incidentStats.resolved = this.incidents.filter(i => i.etat === 'RESOLU').length;
  }

  getStatusDisplayName(status: string): string {
    return this.incidentService.getStatusDisplayName(status);
  }

  getStatusColor(status: string): string {
    return this.incidentService.getStatusColor(status);
  }

  navigateToIncidentManagement() {
    this.router.navigate(['/syndic-incidents']);
  }

  navigateToProfile() {
    this.router.navigate(['/syndic-profile']);
  }

  getMeetingStatusClass(status: string | undefined): string {
    if (!status) return 'draft';
    
    const normalizedStatus = status.toLowerCase();
    switch (normalizedStatus) {
      case 'scheduled':
      case 'planned':
        return 'scheduled';
      case 'completed':
      case 'finished':
        return 'completed';
      default:
        return 'draft';
    }
  }
}
