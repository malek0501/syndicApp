import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { IncidentService } from '../../../services/incident.service';
import { AuthService } from '../../../services/auth.service';

export interface Incident {
  idIncident: number;
  titre: string;
  description: string;
  etat: 'EN_ATTENTE' | 'EN_COURS' | 'RESOLU';
  dateSignalement: string;
  photoUrl?: string;
  residentId: number;
  residentNom: string;
  residentPrenom: string;
  residentEmail: string;
  residentAppartement: string;
  residenceId: number;
  residenceNom: string;
}

export interface CreateIncidentRequest {
  titre: string;
  description: string;
  photo?: File;
}

@Component({
  selector: 'app-syndic-incidents',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './syndic-incidents.component.html',
  styleUrls: ['./syndic-incidents.component.scss']
})
export class SyndicIncidentsComponent implements OnInit {
  incidents: Incident[] = [];
  filteredIncidents: Incident[] = [];
  loading = false;
  error: string | null = null;
  successMessage: string | null = null;
  
  // Filters
  selectedStatus: string = 'all';
  searchTerm = '';
  sortBy: 'date' | 'status' | 'title' = 'date';
  sortOrder: 'asc' | 'desc' = 'desc';
  
  // Statistics
  stats = {
    total: 0,
    enAttente: 0,
    enCours: 0,
    resolu: 0
  };

  // Status update
  showStatusModal = false;
  selectedIncident: Incident | null = null;
  statusUpdateComment = '';
  updatingStatus = false;

  constructor(
    private incidentService: IncidentService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.loadIncidents();
  }

  loadIncidents(): void {
    this.loading = true;
    this.error = null;

    this.incidentService.getAllIncidentsForSyndic().subscribe({
      next: (incidents) => {
        this.incidents = incidents;
        this.applyFilters();
        this.calculateStats();
        this.loading = false;
      },
      error: (error) => {
        console.error('Erreur lors du chargement des incidents:', error);
        this.error = 'Erreur lors du chargement des incidents';
        this.loading = false;
      }
    });
  }

  applyFilters(): void {
    let filtered = [...this.incidents];

    // Filter by status
    if (this.selectedStatus !== 'all') {
      filtered = filtered.filter(incident => incident.etat === this.selectedStatus);
    }

    // Filter by search term
    if (this.searchTerm.trim()) {
      const term = this.searchTerm.toLowerCase();
      filtered = filtered.filter(incident =>
        incident.titre.toLowerCase().includes(term) ||
        incident.description.toLowerCase().includes(term)
      );
    }

    // Sort incidents
    filtered.sort((a, b) => {
      let comparison = 0;
      
      switch (this.sortBy) {
        case 'date':
          comparison = new Date(a.dateSignalement).getTime() - new Date(b.dateSignalement).getTime();
          break;
        case 'title':
          comparison = a.titre.localeCompare(b.titre);
          break;
        case 'status':
          const statusOrder = { 'EN_ATTENTE': 0, 'EN_COURS': 1, 'RESOLU': 2 };
          comparison = statusOrder[a.etat] - statusOrder[b.etat];
          break;
      }
      
      return this.sortOrder === 'desc' ? -comparison : comparison;
    });

    this.filteredIncidents = filtered;
  }

  calculateStats(): void {
    this.stats.total = this.incidents.length;
    this.stats.enAttente = this.incidents.filter(i => i.etat === 'EN_ATTENTE').length;
    this.stats.enCours = this.incidents.filter(i => i.etat === 'EN_COURS').length;
    this.stats.resolu = this.incidents.filter(i => i.etat === 'RESOLU').length;
  }

  onStatusFilterChange(): void {
    this.applyFilters();
  }

  onSearchTermChange(): void {
    this.applyFilters();
  }

  onSortChange(): void {
    this.applyFilters();
  }

  toggleSortOrder(): void {
    this.sortOrder = this.sortOrder === 'asc' ? 'desc' : 'asc';
    this.applyFilters();
  }

  showUpdateStatusModal(incident: Incident): void {
    this.selectedIncident = incident;
    this.statusUpdateComment = '';
    this.showStatusModal = true;
  }

  closeStatusModal(): void {
    this.showStatusModal = false;
    this.selectedIncident = null;
    this.statusUpdateComment = '';
  }

  updateIncidentStatus(newStatus: 'EN_ATTENTE' | 'EN_COURS' | 'RESOLU'): void {
    if (!this.selectedIncident) return;

    this.updatingStatus = true;
    this.error = null;

    const updateRequest = {
      etat: newStatus,
      commentaire: this.statusUpdateComment.trim() || undefined
    };

    this.incidentService.updateIncidentStatus(this.selectedIncident.idIncident, updateRequest).subscribe({
      next: () => {
        this.successMessage = `Statut de l'incident mis à jour avec succès`;
        this.loadIncidents();
        this.closeStatusModal();
        this.updatingStatus = false;
        
        // Clear success message after 3 seconds
        setTimeout(() => {
          this.successMessage = null;
        }, 3000);
      },
      error: (error) => {
        console.error('Erreur lors de la mise à jour du statut:', error);
        this.error = 'Erreur lors de la mise à jour du statut';
        this.updatingStatus = false;
      }
    });
  }

  getStatusDisplayName(status: string): string {
    return this.incidentService.getStatusDisplayName(status);
  }

  getStatusColor(status: string): string {
    return this.incidentService.getStatusColor(status);
  }

  getStatusIcon(status: string): string {
    switch (status) {
      case 'EN_ATTENTE':
        return 'clock';
      case 'EN_COURS':
        return 'play-circle';
      case 'RESOLU':
        return 'check-circle';
      default:
        return 'help-circle';
    }
  }

  canUpdateStatus(incident: Incident): boolean {
    return incident.etat !== 'RESOLU';
  }

  getNextStatusOptions(currentStatus: string): Array<{value: string, label: string}> {
    switch (currentStatus) {
      case 'EN_ATTENTE':
        return [
          { value: 'EN_COURS', label: 'Marquer en cours' },
          { value: 'RESOLU', label: 'Marquer comme résolu' }
        ];
      case 'EN_COURS':
        return [
          { value: 'EN_ATTENTE', label: 'Remettre en attente' },
          { value: 'RESOLU', label: 'Marquer comme résolu' }
        ];
      case 'RESOLU':
        return [];
      default:
        return [];
    }
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return new Intl.DateTimeFormat('fr-FR', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    }).format(date);
  }

  getImageUrl(photoUrl: string | undefined): string {
    if (!photoUrl) return '';
    // If it's already a full URL, return as is
    if (photoUrl.startsWith('http://') || photoUrl.startsWith('https://')) {
      return photoUrl;
    }
    // Otherwise, construct the URL using the backend base URL
    return `http://localhost:8080/api/incidents/images/${photoUrl}`;
  }

  openImageModal(photoUrl: string): void {
    if (photoUrl) {
      window.open(this.getImageUrl(photoUrl), '_blank');
    }
  }

  refreshIncidents(): void {
    this.loadIncidents();
  }

  exportIncidents(): void {
    // Implementation for exporting incidents to CSV/PDF
    const csvData = this.incidents.map(incident => ({
      'ID': incident.idIncident,
      'Titre': incident.titre,
      'Description': incident.description,
      'Statut': this.getStatusDisplayName(incident.etat),
      'Date de signalement': this.formatDate(incident.dateSignalement),
      'Résident ID': incident.residentId
    }));

    const csvContent = this.convertToCSV(csvData);
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    link.setAttribute('href', url);
    link.setAttribute('download', `incidents_${new Date().toISOString().split('T')[0]}.csv`);
    link.style.visibility = 'hidden';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  }

  private convertToCSV(data: any[]): string {
    if (!data.length) return '';
    
    const headers = Object.keys(data[0]);
    const csvRows = [
      headers.join(','),
      ...data.map(row => headers.map(header => `"${row[header] || ''}"`).join(','))
    ];
    
    return csvRows.join('\n');
  }

  trackByIncidentId(index: number, incident: Incident): number {
    return incident.idIncident || index;
  }

  updateIncidentStatusFromOption(option: {value: string, label: string}): void {
    const status = option.value;
    if (status === 'EN_ATTENTE' || status === 'EN_COURS' || status === 'RESOLU') {
      this.updateIncidentStatus(status);
    }
  }
}