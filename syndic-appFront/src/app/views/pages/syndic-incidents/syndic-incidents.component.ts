import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { IncidentService, IncidentResponse } from '../../../services/incident.service';

@Component({
  selector: 'app-syndic-incidents',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './syndic-incidents.component.html',
  styleUrls: ['./syndic-incidents.component.scss']
})
export class SyndicIncidentsComponent implements OnInit {
  incidents: IncidentResponse[] = [];
  filteredIncidents: IncidentResponse[] = [];
  loading = false;
  error = '';
  successMessage = '';
  selectedStatusFilter = 'ALL';
  searchText = '';
  updatingStatus: number | null = null;

  constructor(private incidentService: IncidentService) {}

  ngOnInit() {
    this.loadIncidents();
  }

  loadIncidents() {
    this.loading = true;
    this.clearMessages();
    
    this.incidentService.getAllIncidentsForSyndic().subscribe({
      next: (incidents) => {
        this.incidents = incidents;
        this.applyFilters();
        this.loading = false;
      },
      error: (error) => {
        this.error = error.message || 'Erreur lors du chargement des incidents';
        this.loading = false;
      }
    });
  }

  applyFilters() {
    let filtered = [...this.incidents];

    // Filter by status
    if (this.selectedStatusFilter !== 'ALL') {
      filtered = filtered.filter(incident => incident.etat === this.selectedStatusFilter);
    }

    // Filter by search text
    if (this.searchText.trim()) {
      const searchLower = this.searchText.toLowerCase().trim();
      filtered = filtered.filter(incident =>
        incident.titre.toLowerCase().includes(searchLower) ||
        incident.description.toLowerCase().includes(searchLower) ||
        incident.residentNom.toLowerCase().includes(searchLower) ||
        incident.residentPrenom.toLowerCase().includes(searchLower) ||
        incident.residentAppartement.toLowerCase().includes(searchLower)
      );
    }

    this.filteredIncidents = filtered;
  }

  getIncidentCountByStatus(status: string): number {
    return this.incidents.filter(incident => incident.etat === status).length;
  }

  updateStatus(incident: IncidentResponse, newStatus: string) {
    if (newStatus === incident.etat) {
      return;
    }

    if (!confirm(`Êtes-vous sûr de vouloir changer le statut de cet incident en "${this.getStatusDisplayName(newStatus)}" ?`)) {
      return;
    }

    this.updatingStatus = incident.idIncident;
    this.clearMessages();

    this.incidentService.updateIncidentStatus(incident.idIncident, { etat: newStatus as 'EN_ATTENTE' | 'EN_COURS' | 'RESOLU' }).subscribe({
      next: (updatedIncident) => {
        // Update the incident in the incidents array
        const index = this.incidents.findIndex(i => i.idIncident === incident.idIncident);
        if (index !== -1) {
          this.incidents[index] = updatedIncident;
        }
        
        // Update the incident in the filteredIncidents array
        const filteredIndex = this.filteredIncidents.findIndex(i => i.idIncident === incident.idIncident);
        if (filteredIndex !== -1) {
          this.filteredIncidents[filteredIndex] = updatedIncident;
        }
        
        // Update the reference to the incident object
        Object.assign(incident, updatedIncident);
        
        this.successMessage = 'Statut de l\'incident mis à jour avec succès';
        this.updatingStatus = null;
        
        // Clear success message after 3 seconds
        setTimeout(() => {
          this.successMessage = '';
        }, 3000);
      },
      error: (error) => {
        this.error = error.message || 'Erreur lors de la mise à jour du statut';
        this.updatingStatus = null;
      }
    });
  }

  getNextStatusOptions(currentStatus: string): string[] {
    switch (currentStatus) {
      case 'EN_ATTENTE':
        return ['EN_COURS', 'RESOLU'];
      case 'EN_COURS':
        return ['RESOLU'];
      case 'RESOLU':
        return [];
      default:
        return [];
    }
  }

  canUpdateStatus(incident: IncidentResponse): boolean {
    return incident.etat !== 'RESOLU';
  }

  getStatusDisplayName(status: string): string {
    return this.incidentService.getStatusDisplayName(status);
  }

  getStatusColor(status: string): string {
    return this.incidentService.getStatusColor(status);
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

  clearMessages() {
    this.error = '';
    this.successMessage = '';
  }
}
