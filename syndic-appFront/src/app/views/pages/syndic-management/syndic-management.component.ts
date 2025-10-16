import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';
import { ToastComponent, ToastMessage } from '../../../components/toast/toast.component';

interface SyndicAccount {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  telephone: string;
  role: string;
}

@Component({
  selector: 'app-syndic-management',
  standalone: true,
  imports: [CommonModule, FormsModule, ToastComponent],
  template: `
    <div class="container-fluid px-4 py-3">
      <!-- Header Section -->
      <div class="row mb-4">
        <div class="col-12">
          <div class="page-header">
            <div class="d-flex justify-content-between align-items-center">
              <div>
                <h2 class="page-title mb-1">
                  <i class="cil-people me-2"></i>
                  Gestion des Syndics
                </h2>
                <p class="page-subtitle text-muted mb-0">
                  Administrez les comptes syndic de votre plateforme
                </p>
              </div>
              <div class="header-actions">
                <button class="btn btn-outline-secondary" (click)="loadSyndics()">
                  <i class="cil-reload me-1"></i>
                  Actualiser
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Main Content Card -->
      <div class="row">
        <div class="col-12">
          <div class="card modern-card">
            <div class="card-body p-0">
              <!-- Search and Filter Section -->
              <div class="search-section p-4 bg-light">
                <div class="row align-items-center">
                  <div class="col-md-8">
                    <div class="search-wrapper">
                      <div class="input-group input-group-lg">
                        <span class="input-group-text bg-white border-end-0">
                          <i class="cil-search text-muted"></i>
                        </span>
                        <input
                          type="text"
                          class="form-control border-start-0 ps-0"
                          placeholder="Rechercher un syndic par nom ou prénom..."
                          [(ngModel)]="searchTerm"
                          (keyup.enter)="searchSyndics()"
                          (input)="onSearchInput()"
                        />
                        <button
                          class="btn btn-primary"
                          type="button"
                          (click)="searchSyndics()"
                        >
                          Rechercher
                        </button>
                      </div>
                    </div>
                  </div>
                  <div class="col-md-4">
                    <div class="d-flex justify-content-end align-items-center">
                      <button
                        class="btn btn-outline-secondary me-3"
                        (click)="clearSearch()"
                        [disabled]="!searchTerm"
                      >
                        <i class="cil-x me-1"></i>
                        Effacer
                      </button>
                      <div class="results-counter">
                        <span class="badge bg-primary badge-lg">
                          <i class="cil-list me-1"></i>
                          {{ syndics.length }} résultat{{ syndics.length !== 1 ? 's' : '' }}
                        </span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Loading state -->
              <div *ngIf="loading" class="loading-section">
                <div class="d-flex justify-content-center align-items-center py-5">
                  <div class="loading-spinner">
                    <div class="spinner-border text-primary me-3" role="status">
                      <span class="visually-hidden">Chargement...</span>
                    </div>
                    <span class="loading-text">Chargement des syndics...</span>
                  </div>
                </div>
              </div>

              <!-- Syndics Grid -->
              <div *ngIf="!loading && syndics.length > 0" class="syndics-grid p-4">
                <div class="row g-4">
                  <div class="col-xl-4 col-lg-6 col-md-6" *ngFor="let syndic of syndics; trackBy: trackBySyndicId">
                    <div class="syndic-card">
                      <div class="syndic-card-header">
                        <div class="d-flex justify-content-between align-items-start">
                          <div class="syndic-avatar">
                            <i class="cil-user"></i>
                          </div>
                          <div class="syndic-id">
                            #{{ syndic.id }}
                          </div>
                        </div>
                      </div>
                      <div class="syndic-card-body">
                        <h5 class="syndic-name">{{ syndic.prenom }} {{ syndic.nom }}</h5>
                        <div class="syndic-info">
                          <div class="info-item">
                            <i class="cil-envelope-open me-2"></i>
                            <span class="info-value">{{ syndic.email }}</span>
                          </div>
                          <div class="info-item">
                            <i class="cil-phone me-2"></i>
                            <span class="info-value">{{ syndic.telephone }}</span>
                          </div>
                        </div>
                      </div>
                      <div class="syndic-card-actions">
                        <button
                          class="btn btn-outline-primary btn-sm"
                          (click)="viewSyndic(syndic)"
                          title="Voir les détails"
                        >
                          <i class="cil-info me-1"></i>
                          Détails
                        </button>
                        <button
                          class="btn btn-outline-danger btn-sm"
                          (click)="deleteSyndic(syndic)"
                          title="Supprimer le compte"
                        >
                          <i class="cil-trash me-1"></i>
                          Supprimer
                        </button>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Empty state -->
              <div *ngIf="!loading && syndics.length === 0" class="empty-state">
                <div class="text-center py-5">
                  <div class="empty-icon mb-3">
                    <i class="cil-people"></i>
                  </div>
                  <h5 class="empty-title">Aucun syndic trouvé</h5>
                  <p class="empty-subtitle text-muted">
                    <span *ngIf="!searchTerm">Il n'y a actuellement aucun syndic enregistré.</span>
                    <span *ngIf="searchTerm">Aucun résultat pour "{{ searchTerm }}". Essayez avec d'autres mots-clés.</span>
                  </p>
                  <button *ngIf="searchTerm" class="btn btn-outline-primary" (click)="clearSearch()">
                    <i class="cil-reload me-1"></i>
                    Voir tous les syndics
                  </button>
                </div>
              </div>

            </div>
          </div>
        </div>
      </div>

    </div>

    <!-- Toast Notifications -->
    <app-toast
      *ngIf="toastMessage"
      [toast]="toastMessage"
      [show]="showToast"
      (onClose)="closeToast()"
    ></app-toast>

    <!-- Modal de confirmation de suppression -->
    <div 
      class="modal fade" 
      id="deleteConfirmModal" 
      tabindex="-1"
      [class.show]="showDeleteModal"
      [style.display]="showDeleteModal ? 'block' : 'none'"
    >
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content modern-modal">
          <div class="modal-header border-0 pb-0">
            <div class="w-100 text-center">
              <div class="modal-icon-danger mb-3">
                <i class="cil-warning"></i>
              </div>
              <h4 class="modal-title fw-bold">Confirmer la suppression</h4>
            </div>
          </div>
          <div class="modal-body text-center px-4">
            <p class="mb-3">Êtes-vous sûr de vouloir supprimer définitivement le compte syndic de :</p>
            <div class="syndic-to-delete-info">
              <div class="syndic-avatar-small mb-2">
                <i class="cil-user"></i>
              </div>
              <h5 class="mb-1">{{ syndicToDelete?.prenom }} {{ syndicToDelete?.nom }}</h5>
              <small class="text-muted">{{ syndicToDelete?.email }}</small>
            </div>
            <div class="alert alert-warning mt-4 mx-3">
              <div class="d-flex align-items-center justify-content-center">
                <i class="cil-exclamation-triangle me-2"></i>
                <small><strong>Attention :</strong> Cette action est irréversible !</small>
              </div>
            </div>
          </div>
          <div class="modal-footer border-0 pt-0">
            <div class="d-flex gap-3 w-100">
              <button type="button" class="btn btn-light flex-fill" (click)="cancelDelete()">
                <i class="cil-x me-1"></i>
                Annuler
              </button>
              <button type="button" class="btn btn-danger flex-fill" (click)="confirmDelete()">
                <i class="cil-trash me-1"></i>
                Supprimer définitivement
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Modal overlay -->
    <div 
      *ngIf="showDeleteModal" 
      class="modal-backdrop fade show"
      (click)="cancelDelete()"
    ></div>
  `,
  styles: [`
    /* Page Layout */
    .page-header {
      background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
      border-radius: 16px;
      padding: 2rem;
      margin-bottom: 1rem;
    }
    
    .page-title {
      font-size: 2rem;
      font-weight: 700;
      color: #2d3436;
    }
    
    .page-subtitle {
      font-size: 1.1rem;
    }
    
    /* Modern Card */
    .modern-card {
      border: none;
      border-radius: 20px;
      box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
      overflow: hidden;
    }
    
    /* Search Section */
    .search-section {
      border-bottom: 1px solid #dee2e6;
    }
    
    .search-wrapper .input-group {
      border-radius: 12px;
      overflow: hidden;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
    }
    
    .search-wrapper .form-control {
      border: 1px solid #e9ecef;
      font-size: 1.1rem;
      padding: 0.75rem 1rem;
    }
    
    .search-wrapper .form-control:focus {
      box-shadow: 0 0 0 0.2rem rgba(0, 123, 255, 0.15);
      border-color: #007bff;
    }
    
    .search-wrapper .input-group-text {
      border: 1px solid #e9ecef;
    }
    
    .badge-lg {
      font-size: 0.9rem;
      padding: 0.5rem 1rem;
    }
    
    /* Syndic Cards Grid */
    .syndics-grid {
      background: #fafbfc;
    }
    
    .syndic-card {
      background: white;
      border-radius: 16px;
      border: 1px solid #e9ecef;
      overflow: hidden;
      transition: all 0.3s ease;
      height: 100%;
    }
    
    .syndic-card:hover {
      transform: translateY(-4px);
      box-shadow: 0 15px 35px rgba(0, 0, 0, 0.1);
      border-color: #007bff;
    }
    
    .syndic-card-header {
      padding: 1.5rem 1.5rem 0;
    }
    
    .syndic-avatar {
      width: 50px;
      height: 50px;
      border-radius: 12px;
      background: linear-gradient(135deg, #007bff, #0056b3);
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-size: 1.5rem;
    }
    
    .syndic-id {
      background: #e9ecef;
      color: #6c757d;
      padding: 0.25rem 0.75rem;
      border-radius: 20px;
      font-size: 0.8rem;
      font-weight: 600;
    }
    
    .syndic-card-body {
      padding: 1rem 1.5rem;
    }
    
    .syndic-name {
      font-size: 1.25rem;
      font-weight: 600;
      color: #2d3436;
      margin-bottom: 1rem;
    }
    
    .syndic-info {
      display: flex;
      flex-direction: column;
      gap: 0.5rem;
    }
    
    .info-item {
      display: flex;
      align-items: center;
      font-size: 0.9rem;
      color: #6c757d;
    }
    
    .info-item i {
      width: 16px;
      color: #007bff;
    }
    
    .info-value {
      font-weight: 500;
    }
    
    .syndic-card-actions {
      padding: 0 1.5rem 1.5rem;
      display: flex;
      gap: 0.5rem;
    }
    
    .syndic-card-actions .btn {
      flex: 1;
      border-radius: 8px;
      font-weight: 500;
    }
    
    /* Loading State */
    .loading-section {
      background: #fafbfc;
    }
    
    .loading-spinner {
      display: flex;
      align-items: center;
    }
    
    .loading-text {
      font-size: 1.1rem;
      color: #6c757d;
      font-weight: 500;
    }
    
    /* Empty State */
    .empty-state {
      background: #fafbfc;
    }
    
    .empty-icon {
      width: 80px;
      height: 80px;
      border-radius: 50%;
      background: #e9ecef;
      display: flex;
      align-items: center;
      justify-content: center;
      margin: 0 auto;
      font-size: 2.5rem;
      color: #6c757d;
    }
    
    .empty-title {
      font-weight: 600;
      color: #2d3436;
    }
    
    .empty-subtitle {
      font-size: 1.1rem;
    }
    
    /* Modal Styles */
    .modern-modal {
      border: none;
      border-radius: 20px;
      box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
    }
    
    .modal-icon-danger {
      width: 80px;
      height: 80px;
      border-radius: 50%;
      background: linear-gradient(135deg, #dc3545, #b02a37);
      display: flex;
      align-items: center;
      justify-content: center;
      margin: 0 auto;
      color: white;
      font-size: 2rem;
    }
    
    .syndic-to-delete-info {
      background: #f8f9fa;
      border-radius: 12px;
      padding: 1.5rem;
      margin: 1rem 0;
    }
    
    .syndic-avatar-small {
      width: 40px;
      height: 40px;
      border-radius: 8px;
      background: linear-gradient(135deg, #6c757d, #495057);
      display: flex;
      align-items: center;
      justify-content: center;
      margin: 0 auto;
      color: white;
      font-size: 1.2rem;
    }
    
    /* Alerts */
    .alert-modern {
      border: none;
      border-radius: 12px;
      padding: 1rem 1.5rem;
      box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
    }
    
    .alert-modern.alert-danger {
      background: linear-gradient(135deg, #f8d7da, #f5c6cb);
      color: #721c24;
    }
    
    .alert-modern.alert-success {
      background: linear-gradient(135deg, #d4edda, #c3e6cb);
      color: #155724;
    }
    
    /* Responsive */
    @media (max-width: 768px) {
      .page-header {
        padding: 1.5rem;
      }
      
      .page-title {
        font-size: 1.5rem;
      }
      
      .search-section {
        padding: 1.5rem !important;
      }
      
      .syndics-grid {
        padding: 1.5rem !important;
      }
      
      .col-xl-4.col-lg-6.col-md-6 {
        margin-bottom: 1rem;
      }
    }
    
    /* Button Improvements */
    .btn {
      border-radius: 8px;
      font-weight: 500;
      transition: all 0.2s ease;
    }
    
    .btn:hover {
      transform: translateY(-1px);
    }
    
    .header-actions .btn {
      border-radius: 10px;
      padding: 0.5rem 1rem;
    }
  `]
})
export class SyndicManagementComponent implements OnInit {
  syndics: SyndicAccount[] = [];
  loading = false;
  searchTerm = '';
  error = '';
  successMessage = '';
  showDeleteModal = false;
  syndicToDelete: SyndicAccount | null = null;
  
  // Toast notifications
  toastMessage: ToastMessage | null = null;
  showToast = false;

  constructor(private http: HttpClient) {}

  ngOnInit() {
    this.loadSyndics();
  }

  loadSyndics() {
    this.loading = true;
    this.error = '';
    
    const apiUrl = environment.apiUrl;
    this.http.get<SyndicAccount[]>(`${apiUrl}/syndics`)
      .subscribe({
        next: (data) => {
          this.syndics = data;
          this.loading = false;
        },
        error: (error) => {
          console.error('Erreur lors du chargement des syndics:', error);
          this.showToastMessage('error', 'Erreur', 'Impossible de charger la liste des syndics');
          this.loading = false;
        }
      });
  }

  searchSyndics() {
    if (!this.searchTerm.trim()) {
      this.loadSyndics();
      return;
    }

    this.loading = true;
    this.error = '';
    
    const apiUrl = environment.apiUrl;
    this.http.get<SyndicAccount[]>(`${apiUrl}/syndics/search`, {
      params: { name: this.searchTerm.trim() }
    }).subscribe({
      next: (data) => {
        this.syndics = data;
        this.loading = false;
      },
      error: (error) => {
        console.error('Erreur lors de la recherche:', error);
        this.showToastMessage('error', 'Erreur de recherche', 'Impossible d\'effectuer la recherche');
        this.loading = false;
      }
    });
  }

  clearSearch() {
    this.searchTerm = '';
    this.loadSyndics();
  }

  viewSyndic(syndic: SyndicAccount) {
    // Pour l'instant, on affiche juste une alerte avec les infos
    alert(`Détails du syndic:\n\nNom: ${syndic.nom}\nPrénom: ${syndic.prenom}\nEmail: ${syndic.email}\nTéléphone: ${syndic.telephone}`);
  }

  deleteSyndic(syndic: SyndicAccount) {
    this.syndicToDelete = syndic;
    this.showDeleteModal = true;
  }

  cancelDelete() {
    this.showDeleteModal = false;
    this.syndicToDelete = null;
  }

  confirmDelete() {
    if (!this.syndicToDelete) return;

    const apiUrl = environment.apiUrl;
    this.http.delete(`${apiUrl}/syndics/${this.syndicToDelete.id}`)
      .subscribe({
        next: () => {
          const syndicName = `${this.syndicToDelete!.prenom} ${this.syndicToDelete!.nom}`;
          this.showToastMessage('success', 'Suppression réussie', `Le compte de ${syndicName} a été supprimé définitivement`);
          this.showDeleteModal = false;
          this.syndicToDelete = null;
          this.loadSyndics(); // Recharger la liste
        },
        error: (error) => {
          console.error('Erreur lors de la suppression:', error);
          this.showToastMessage('error', 'Erreur de suppression', 'Impossible de supprimer ce syndic');
          this.showDeleteModal = false;
          this.syndicToDelete = null;
        }
      });
  }

  trackBySyndicId(index: number, syndic: SyndicAccount): number {
    return syndic.id;
  }

  onSearchInput() {
    // Recherche automatique après 500ms d'inactivité
    clearTimeout(this.searchTimeout);
    this.searchTimeout = setTimeout(() => {
      if (this.searchTerm.trim().length >= 2 || this.searchTerm.trim().length === 0) {
        this.searchSyndics();
      }
    }, 500);
  }

  private searchTimeout: any;

  showToastMessage(type: 'success' | 'error' | 'warning' | 'info', title: string, message: string) {
    this.toastMessage = {
      type,
      title,
      message,
      duration: 5000
    };
    this.showToast = true;
  }

  closeToast() {
    this.showToast = false;
    this.toastMessage = null;
  }
}