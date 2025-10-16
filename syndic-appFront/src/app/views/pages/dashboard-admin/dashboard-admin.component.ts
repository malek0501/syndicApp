import { Component, OnInit } from '@angular/core';
import { AuthService, Admin } from '../../../services/auth.service';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse, HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';

// Interface for statistics
interface SimpleStats {
  totalSyndics: number;
  totalResidences: number;
  totalResidents: number;
}

@Component({
  selector: 'app-dashboard-admin',
  templateUrl: './dashboard-admin.component.html',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink
  ],
  styles: [`
    .admin-dashboard-container {
      min-height: 100vh;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      padding: 2rem;
      font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
    }

    /* Enhanced Dashboard Header */
    .dashboard-header {
      margin-bottom: 3rem;
    }

    .header-content {
      display: flex;
      justify-content: space-between;
      align-items: center;
      background: rgba(255, 255, 255, 0.1);
      backdrop-filter: blur(20px);
      border-radius: 20px;
      padding: 2rem;
      border: 1px solid rgba(255, 255, 255, 0.2);
    }

    .header-text {
      color: white;
    }

    .dashboard-title {
      font-size: 3rem;
      font-weight: 800;
      margin-bottom: 0.5rem;
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .title-icon svg {
      width: 3rem;
      height: 3rem;
    }

    .dashboard-subtitle {
      font-size: 1.2rem;
      opacity: 0.9;
      margin-bottom: 0.5rem;
    }

    .dashboard-time {
      font-size: 0.9rem;
      opacity: 0.7;
    }

    .header-actions {
      display: flex;
      flex-direction: column;
      align-items: flex-end;
    }

    .quick-stats {
      display: flex;
      gap: 2rem;
    }

    .quick-stat-item {
      text-align: center;
      color: white;
    }

    .quick-stat-number {
      display: block;
      font-size: 2rem;
      font-weight: 700;
      margin-bottom: 0.25rem;
    }

    .quick-stat-label {
      font-size: 0.9rem;
      opacity: 0.8;
    }

    /* Enhanced Statistics Grid */
    .stats-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
      gap: 2rem;
      margin-bottom: 3rem;
    }

    .stat-card {
      background: rgba(255, 255, 255, 0.95);
      backdrop-filter: blur(20px);
      border-radius: 20px;
      padding: 0;
      box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
      transition: all 0.3s ease;
      overflow: hidden;
      border: 1px solid rgba(255, 255, 255, 0.3);
    }

    .stat-card:hover {
      transform: translateY(-5px);
      box-shadow: 0 20px 40px rgba(0, 0, 0, 0.15);
    }

    .stat-card-primary {
      border-left: 5px solid #667eea;
    }

    .stat-card-secondary {
      border-left: 5px solid #f093fb;
    }

    .stat-card-tertiary {
      border-left: 5px solid #4facfe;
    }

    .stat-card-quaternary {
      border-left: 5px solid #43e97b;
    }

    .stat-content {
      padding: 2rem;
      display: flex;
      align-items: center;
      gap: 1.5rem;
    }

    .stat-icon {
      width: 70px;
      height: 70px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border-radius: 15px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      flex-shrink: 0;
    }

    .stat-icon svg {
      width: 30px;
      height: 30px;
    }

    .stat-info {
      flex: 1;
    }

    .stat-number {
      font-size: 3rem;
      font-weight: 800;
      color: #1a202c;
      margin-bottom: 0.5rem;
    }

    .stat-label {
      font-size: 1rem;
      color: #64748b;
      font-weight: 600;
      margin-bottom: 0.5rem;
    }

    .stat-change {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      font-size: 0.85rem;
    }

    .change-indicator {
      padding: 2px 8px;
      border-radius: 12px;
      font-weight: 600;
      font-size: 0.75rem;
    }

    .change-indicator.positive {
      background: #dcfce7;
      color: #16a34a;
    }

    .change-indicator.negative {
      background: #fef2f2;
      color: #dc2626;
    }

    .change-text {
      color: #64748b;
    }

    /* Enhanced Management Section */
    .management-section {
      background: rgba(255, 255, 255, 0.95);
      backdrop-filter: blur(20px);
      border-radius: 20px;
      padding: 2rem;
      box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
      border: 1px solid rgba(255, 255, 255, 0.3);
    }

    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 2rem;
      padding-bottom: 1rem;
      border-bottom: 2px solid #f1f5f9;
    }

    .section-title {
      font-size: 1.5rem;
      font-weight: 700;
      color: #1a202c;
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .section-title svg {
      width: 24px;
      height: 24px;
    }

    .section-actions {
      display: flex;
      gap: 1rem;
    }

    .btn-action {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      padding: 0.75rem 1.5rem;
      border: 1px solid #e2e8f0;
      background: white;
      border-radius: 10px;
      font-size: 0.9rem;
      cursor: pointer;
      transition: all 0.2s ease;
      font-weight: 500;
    }

    .btn-action:hover {
      background: #f8fafc;
      transform: translateY(-1px);
    }

    .btn-action.btn-primary {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      border: none;
    }

    .btn-action.btn-primary:hover {
      background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
    }

    .btn-action svg {
      width: 16px;
      height: 16px;
    }

    /* Enhanced Search and Filter Bar */
    .search-filter-bar {
      display: flex;
      gap: 2rem;
      margin-bottom: 2rem;
      align-items: center;
    }

    .search-container {
      position: relative;
      flex: 1;
      max-width: 400px;
    }

    .search-input {
      width: 100%;
      padding: 1rem 1rem 1rem 3rem;
      border: 2px solid #e2e8f0;
      border-radius: 12px;
      font-size: 1rem;
      background: white;
      transition: all 0.2s ease;
    }

    .search-input:focus {
      outline: none;
      border-color: #667eea;
      box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
    }

    .search-icon {
      position: absolute;
      left: 1rem;
      top: 50%;
      transform: translateY(-50%);
      width: 20px;
      height: 20px;
      color: #94a3b8;
    }

    .clear-search {
      position: absolute;
      right: 1rem;
      top: 50%;
      transform: translateY(-50%);
      background: none;
      border: none;
      cursor: pointer;
      color: #94a3b8;
      padding: 4px;
      border-radius: 4px;
    }

    .clear-search:hover {
      background: #f1f5f9;
      color: #64748b;
    }

    .clear-search svg {
      width: 16px;
      height: 16px;
    }

    .filter-container {
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .filter-select {
      padding: 0.75rem 1rem;
      border: 1px solid #e2e8f0;
      border-radius: 8px;
      font-size: 0.9rem;
      background: white;
      cursor: pointer;
    }

    .results-count {
      font-size: 0.9rem;
      color: #64748b;
      font-weight: 500;
    }

    /* Enhanced Syndics Grid */
    .syndics-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
      gap: 2rem;
    }

    .syndic-card {
      background: white;
      border-radius: 16px;
      padding: 0;
      border: 1px solid #e2e8f0;
      transition: all 0.3s ease;
      overflow: hidden;
    }

    .syndic-card:hover {
      transform: translateY(-3px);
      box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
      border-color: #667eea;
    }

    .syndic-card-featured {
      border: 2px solid #667eea;
      background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
    }

    .syndic-header {
      padding: 1.5rem;
      display: flex;
      align-items: center;
      gap: 1rem;
    }

    .syndic-avatar {
      position: relative;
      width: 60px;
      height: 60px;
      border-radius: 16px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-weight: 700;
      font-size: 1.25rem;
      flex-shrink: 0;
      overflow: hidden;
    }

    .avatar-text {
      position: relative;
      z-index: 2;
    }

    .avatar-status {
      position: absolute;
      bottom: -2px;
      right: -2px;
      width: 18px;
      height: 18px;
      background: #10b981;
      border: 3px solid white;
      border-radius: 50%;
      z-index: 3;
    }

    .syndic-info {
      flex: 1;
      min-width: 0;
    }

    .syndic-name {
      margin: 0 0 0.5rem 0;
      font-size: 1.1rem;
      font-weight: 700;
      color: #1a202c;
      display: flex;
      align-items: center;
      gap: 0.5rem;
    }

    .syndic-badge {
      background: #667eea;
      color: white;
      font-size: 0.7rem;
      padding: 2px 8px;
      border-radius: 10px;
      font-weight: 600;
    }

    .syndic-email {
      margin: 0 0 0.25rem 0;
      color: #64748b;
      font-size: 0.9rem;
      word-break: break-word;
    }

    .syndic-phone {
      margin: 0;
      color: #64748b;
      font-size: 0.85rem;
      display: flex;
      align-items: center;
      gap: 0.5rem;
    }

    .syndic-phone svg {
      width: 14px;
      height: 14px;
    }

    .syndic-details {
      padding: 0 1.5rem 1rem 1.5rem;
      border-top: 1px solid #f1f5f9;
      margin-top: 1rem;
    }

    .detail-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 0.5rem 0;
      border-bottom: 1px solid #f8fafc;
    }

    .detail-row:last-child {
      border-bottom: none;
    }

    .detail-label {
      font-weight: 600;
      color: #374151;
      font-size: 0.9rem;
      display: flex;
      align-items: center;
      gap: 0.5rem;
    }

    .detail-icon {
      width: 16px;
      height: 16px;
      color: #6366f1;
    }

    .detail-value {
      color: #64748b;
      font-size: 0.9rem;
      text-align: right;
    }

    .detail-value.text-warning {
      color: #f59e0b;
      font-weight: 600;
    }

    .detail-value.text-success {
      color: #10b981;
      font-weight: 600;
    }

    .syndic-actions {
      padding: 1rem 1.5rem;
      display: flex;
      gap: 0.75rem;
      background: #f8fafc;
      border-top: 1px solid #e2e8f0;
    }

    .syndic-actions button {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 0.5rem;
      padding: 0.75rem;
      border-radius: 8px;
      font-size: 0.85rem;
      font-weight: 500;
      cursor: pointer;
      transition: all 0.2s ease;
      border: 1px solid transparent;
    }

    .btn-view {
      background: #f0f9ff;
      color: #0369a1;
      border-color: #e0f2fe;
    }

    .btn-view:hover, .btn-view-active {
      background: #0369a1;
      color: white;
    }

    .btn-details {
      background: #f3e8ff;
      color: #7c3aed;
      border-color: #e9d5ff;
    }

    .btn-details:hover {
      background: #7c3aed;
      color: white;
    }

    .btn-delete {
      background: #fef2f2;
      color: #dc2626;
      border-color: #fecaca;
    }

    .btn-delete:hover {
      background: #dc2626;
      color: white;
    }

    .syndic-actions button svg {
      width: 16px;
      height: 16px;
    }

    /* Modal Styles */
    .modal-overlay {
      position: fixed;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: rgba(0, 0, 0, 0.75);
      display: flex;
      align-items: center;
      justify-content: center;
      z-index: 1000;
      backdrop-filter: blur(4px);
    }

    .modal-content {
      background: white;
      border-radius: 20px;
      width: 90%;
      max-width: 600px;
      max-height: 90vh;
      overflow-y: auto;
      box-shadow: 0 25px 50px rgba(0, 0, 0, 0.25);
    }

    .modal-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 2rem 2rem 1rem 2rem;
      border-bottom: 1px solid #e2e8f0;
    }

    .modal-title {
      display: flex;
      align-items: center;
      gap: 1rem;
      font-size: 1.5rem;
      font-weight: 700;
      color: #1a202c;
      margin: 0;
    }

    .modal-title svg {
      width: 24px;
      height: 24px;
    }

    .modal-close {
      background: #f1f5f9;
      border: none;
      border-radius: 8px;
      padding: 0.5rem;
      cursor: pointer;
      color: #64748b;
      transition: all 0.2s ease;
    }

    .modal-close:hover {
      background: #e2e8f0;
      color: #374151;
    }

    .modal-close svg {
      width: 20px;
      height: 20px;
    }

    .modal-body {
      padding: 2rem;
    }

    .syndic-profile {
      display: flex;
      flex-direction: column;
      gap: 2rem;
    }

    .profile-avatar {
      display: flex;
      align-items: center;
      justify-content: center;
      flex-direction: column;
      gap: 1rem;
    }

    .large-avatar {
      width: 100px;
      height: 100px;
      border-radius: 20px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-weight: 700;
      font-size: 2rem;
    }

    .profile-status {
      display: flex;
      justify-content: center;
    }

    .status-badge {
      background: #dcfce7;
      color: #16a34a;
      padding: 0.5rem 1rem;
      border-radius: 20px;
      font-size: 0.85rem;
      font-weight: 600;
    }

    .profile-info {
      text-align: center;
    }

    .profile-name {
      font-size: 1.75rem;
      font-weight: 800;
      color: #1a202c;
      margin-bottom: 0.5rem;
    }

    .profile-email {
      color: #64748b;
      font-size: 1.1rem;
      margin-bottom: 2rem;
    }

    .info-grid {
      display: grid;
      grid-template-columns: 1fr;
      gap: 1rem;
      margin-bottom: 2rem;
      text-align: left;
    }

    .info-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 1rem;
      background: #f8fafc;
      border-radius: 10px;
    }

    .info-label {
      font-weight: 600;
      color: #374151;
      display: flex;
      align-items: center;
      gap: 0.5rem;
    }

    .info-icon {
      width: 18px;
      height: 18px;
      color: #6366f1;
    }

    .info-value {
      color: #64748b;
      text-align: right;
    }

    .info-value.text-warning {
      color: #f59e0b;
      font-weight: 600;
    }

    .info-value.text-success {
      color: #10b981;
      font-weight: 600;
    }

    .residence-list h4 {
      font-size: 1.1rem;
      font-weight: 700;
      color: #1a202c;
      margin-bottom: 1rem;
      text-align: left;
      display: flex;
      align-items: center;
      gap: 0.5rem;
    }

    .section-icon {
      width: 20px;
      height: 20px;
      color: #6366f1;
    }

    .residence-items {
      display: flex;
      flex-direction: column;
      gap: 1rem;
    }

    .residence-item {
      background: #f8fafc;
      border-radius: 12px;
      padding: 1rem;
      border: 1px solid #e2e8f0;
      transition: all 0.2s ease;
    }

    .residence-item:hover {
      background: #f1f5f9;
      border-color: #cbd5e1;
      transform: translateY(-1px);
    }

    .residence-header {
      display: flex;
      align-items: flex-start;
      gap: 1rem;
    }

    .residence-icon {
      background: #6366f1;
      color: white;
      padding: 0.75rem;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .residence-icon svg {
      width: 20px;
      height: 20px;
    }

    .residence-info {
      flex: 1;
    }

    .residence-name {
      font-weight: 700;
      color: #1e293b;
      font-size: 1rem;
      margin-bottom: 0.25rem;
    }

    .residence-address {
      color: #64748b;
      font-size: 0.9rem;
      margin-bottom: 0.5rem;
    }

    .residence-details {
      display: flex;
      gap: 1rem;
    }

    .detail-badge {
      display: flex;
      align-items: center;
      gap: 0.25rem;
      background: #e0f2fe;
      color: #0369a1;
      padding: 0.25rem 0.75rem;
      border-radius: 20px;
      font-size: 0.8rem;
      font-weight: 600;
    }

    .detail-badge svg {
      width: 14px;
      height: 14px;
    }

    .detail-loading {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      color: #6366f1;
      font-size: 0.9rem;
      padding: 1rem;
      text-align: center;
    }

    .detail-loading svg {
      animation: spin 1s linear infinite;
    }

    .detail-error {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      color: #dc2626;
      font-size: 0.9rem;
      padding: 1rem;
      text-align: center;
    }

    .detail-error svg {
      width: 16px;
      height: 16px;
    }

    .text-muted {
      color: #9ca3af !important;
      font-style: italic;
    }

    .no-properties {
      margin-top: 1rem;
    }

    .empty-properties {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 1rem;
      padding: 2rem;
      color: #6b7280;
      text-align: center;
    }

    .empty-properties svg {
      width: 48px;
      height: 48px;
      opacity: 0.5;
    }

    .empty-properties p {
      margin: 0;
      font-size: 0.9rem;
      color: #0369a1;
    }

    .residence-item svg {
      width: 16px;
      height: 16px;
      flex-shrink: 0;
    }

    .modal-footer {
      padding: 1rem 2rem 2rem 2rem;
      display: flex;
      justify-content: flex-end;
      gap: 1rem;
      border-top: 1px solid #e2e8f0;
    }

    .btn-secondary {
      padding: 0.75rem 1.5rem;
      border: 1px solid #d1d5db;
      background: white;
      border-radius: 8px;
      cursor: pointer;
      font-weight: 500;
      color: #374151;
      transition: all 0.2s ease;
    }

    .btn-secondary:hover {
      background: #f9fafb;
      border-color: #9ca3af;
    }

    .btn-primary {
      padding: 0.75rem 1.5rem;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      border: none;
      border-radius: 8px;
      cursor: pointer;
      font-weight: 500;
      transition: all 0.2s ease;
    }

    .btn-primary:hover {
      background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
    }

    /* Loading and Empty States */
    .loading-spinner {
      text-align: center;
      padding: 3rem;
      color: #64748b;
    }

    .loading-spinner svg {
      width: 50px;
      height: 50px;
      animation: spin 1s linear infinite;
      margin-bottom: 1rem;
    }

    .empty-state {
      text-align: center;
      padding: 4rem 2rem;
      color: #64748b;
    }

    .empty-state svg {
      width: 100px;
      height: 100px;
      margin-bottom: 1.5rem;
      opacity: 0.5;
    }

    .empty-state p {
      font-size: 1.1rem;
      font-weight: 500;
    }

    @keyframes spin {
      from { transform: rotate(0deg); }
      to { transform: rotate(360deg); }
    }

    /* Responsive Design */
    @media (max-width: 1024px) {
      .stats-grid {
        grid-template-columns: repeat(2, 1fr);
      }
      
      .syndics-grid {
        grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
      }
    }

    @media (max-width: 768px) {
      .admin-dashboard-container {
        padding: 1rem;
      }
      
      .header-content {
        flex-direction: column;
        gap: 1.5rem;
        text-align: center;
      }
      
      .dashboard-title {
        font-size: 2rem;
      }
      
      .stats-grid {
        grid-template-columns: 1fr;
      }
      
      .syndics-grid {
        grid-template-columns: 1fr;
      }
      
      .section-header {
        flex-direction: column;
        gap: 1rem;
        align-items: flex-start;
      }
      
      .search-filter-bar {
        flex-direction: column;
        gap: 1rem;
        align-items: stretch;
      }
      
      .filter-container {
        justify-content: space-between;
      }
      
      .syndic-actions {
        flex-direction: column;
        gap: 0.5rem;
      }
      
      .modal-content {
        width: 95%;
        margin: 1rem;
      }
    }
  `]
})
export class DashboardAdminComponent implements OnInit {
  adminInfo: Admin | null = null;
  stats: SimpleStats = { totalSyndics: 0, totalResidences: 0, totalResidents: 0 };
  syndics: any[] = [];
  originalSyndics: any[] = [];
  selectedSyndic: any = null;
  loading = false;
  statsLoading = false;

  constructor(
    private authService: AuthService,
    private http: HttpClient
  ) {}

  ngOnInit() {
    this.loadAdminInfo();
    this.loadStats();
    this.loadSyndics();
  }

  loadAdminInfo() {
    this.authService.getUser().subscribe({
      next: (user) => {
        if (user && 'role' in user && user.role === 'admin') {
          this.adminInfo = user as Admin;
        }
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error loading admin info:', err);
      }
    });
  }

  loadStats() {
    this.statsLoading = true;

    // Use the new admin stats endpoint for better performance
    this.http.get<{totalSyndics: number, totalResidences: number, totalResidents: number}>('http://localhost:8080/api/admin/stats').subscribe({
      next: (stats) => {
        this.stats.totalSyndics = stats.totalSyndics;
        this.stats.totalResidences = stats.totalResidences;  
        this.stats.totalResidents = stats.totalResidents;
        this.statsLoading = false;
      },
      error: (err) => {
        console.error('Error loading admin stats:', err);
        this.statsLoading = false;
        
        // Fallback to individual endpoints if admin stats fails
        this.loadStatsIndividually();
      }
    });
  }

  loadStatsIndividually() {
    let completedRequests = 0;
    const totalRequests = 3;

    const checkComplete = () => {
      completedRequests++;
      if (completedRequests === totalRequests) {
        this.statsLoading = false;
      }
    };

    // Load syndics count
    this.http.get<{count: number}>('http://localhost:8080/api/admin/syndics/count').subscribe({
      next: (response) => {
        this.stats.totalSyndics = response.count;
        checkComplete();
      },
      error: (err) => {
        console.error('Error loading syndics count:', err);
        this.stats.totalSyndics = 0;
        checkComplete();
      }
    });

    // Load residences count
    this.http.get<{count: number}>('http://localhost:8080/api/admin/residences/count').subscribe({
      next: (response) => {
        this.stats.totalResidences = response.count;
        checkComplete();
      },
      error: (err) => {
        console.error('Error loading residences count:', err);
        this.stats.totalResidences = 0;
        checkComplete();
      }
    });

    // Load residents count
    this.http.get<{count: number}>('http://localhost:8080/api/admin/residents/count').subscribe({
      next: (response) => {
        this.stats.totalResidents = response.count;
        checkComplete();
      },
      error: (err) => {
        console.error('Error loading residents count:', err);
        this.stats.totalResidents = 0;
        checkComplete();
      }
    });
  }

  loadSyndics() {
    this.loading = true;
    this.http.get<any[]>('http://localhost:8080/api/syndics').subscribe({
      next: (syndics) => {
        this.syndics = syndics.map(syndic => ({ ...syndic, expanded: false }));
        this.originalSyndics = [...this.syndics];
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading syndics:', err);
        this.loading = false;
      }
    });
  }

  onSearch(event: any) {
    const query = event.target.value.trim().toLowerCase();
    if (query) {
      // Filter locally for better performance
      this.syndics = this.originalSyndics.filter(syndic => 
        syndic.prenom?.toLowerCase().includes(query) ||
        syndic.nom?.toLowerCase().includes(query) ||
        syndic.email?.toLowerCase().includes(query) ||
        syndic.telephone?.includes(query)
      );
    } else {
      this.syndics = [...this.originalSyndics];
    }
  }

  deleteSyndic(syndicId: number) {
    if (confirm('Are you sure you want to delete this syndic? This action cannot be undone.')) {
      this.http.delete(`http://localhost:8080/api/syndics/${syndicId}`).subscribe({
        next: () => {
          // Remove syndic from local array
          this.syndics = this.syndics.filter(syndic => syndic.id !== syndicId);
          // Update statistics
          this.loadStats();
          alert('Syndic deleted successfully.');
        },
        error: (err) => {
          console.error('Error deleting syndic:', err);
          alert('Failed to delete syndic. Please try again.');
        }
      });
    }
  }

  getInitials(firstName: string, lastName: string): string {
    if (!firstName || !lastName) return 'N/A';
    return `${firstName.charAt(0)}${lastName.charAt(0)}`.toUpperCase();
  }

  getCurrentDateTime(): string {
    return new Date().toLocaleString('fr-FR');
  }

  getActiveIncidents(): number {
    // Mock data for now - you can replace with actual API call
    return 3;
  }

  getAvatarColor(index: number): string {
    const colors = [
      'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
      'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
      'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
      'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
      'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
      'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)'
    ];
    return colors[index % colors.length];
  }

  toggleSyndicDetails(syndic: any) {
    syndic.expanded = !syndic.expanded;
    
    // If expanding, load additional details or enhance with mock data
    if (syndic.expanded && !syndic.detailsLoaded) {
      this.loadSyndicDetails(syndic);
    }
  }

  loadSyndicDetails(syndic: any) {
    // Get real details from the API
    if (syndic.id) {
      this.http.get<any>(`http://localhost:8080/api/syndics/${syndic.id}/details`).subscribe({
        next: (details) => {
          console.log('Received syndic details:', details);
          const syndicIndex = this.syndics.findIndex(s => s.id === syndic.id);
          if (syndicIndex !== -1) {
            // Use real data from backend
            this.syndics[syndicIndex] = { 
              ...this.syndics[syndicIndex], 
              ...details, 
              detailsLoaded: true 
            };
          }
        },
        error: (err) => {
          console.error('Error loading syndic details:', err);
          // Mark as loaded even if failed to prevent infinite loading
          const syndicIndex = this.syndics.findIndex(s => s.id === syndic.id);
          if (syndicIndex !== -1) {
            this.syndics[syndicIndex] = { 
              ...this.syndics[syndicIndex], 
              detailsLoaded: true,
              loadError: true
            };
          }
        }
      });
    }
  }



  viewSyndicDetails(syndic: any) {
    // Ensure the syndic has detailed information loaded
    if (!syndic.detailsLoaded) {
      this.loadSyndicDetails(syndic);
    }
    
    // Set as selected after ensuring details are loaded/loading
    this.selectedSyndic = { ...syndic };
  }

  closeModal() {
    this.selectedSyndic = null;
  }

  editSyndic(syndicId: number) {
    // Navigate to edit syndic page or open edit modal
    console.log('Edit syndic:', syndicId);
    // You can implement navigation here
  }

  exportSyndics() {
    // Implement export functionality
    const csvContent = this.syndics.map(syndic => 
      `${syndic.prenom},${syndic.nom},${syndic.email},${syndic.telephone || ''}`
    ).join('\n');
    
    const csvHeader = 'First Name,Last Name,Email,Phone\n';
    const csvData = csvHeader + csvContent;
    
    const blob = new Blob([csvData], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.setAttribute('href', url);
    link.setAttribute('download', `syndics_${new Date().toISOString().split('T')[0]}.csv`);
    link.click();
  }

  refreshSyndics() {
    this.loadSyndics();
    this.loadStats();
  }

  clearSearch(input: HTMLInputElement) {
    input.value = '';
    this.syndics = [...this.originalSyndics];
  }

  onFilterChange(event: any) {
    const filter = event.target.value;
    
    switch (filter) {
      case 'active':
        // Show only active syndics (mock implementation)
        this.syndics = this.originalSyndics.filter(syndic => true); // All are active for now
        break;
      case 'recent':
        // Show recently added syndics
        this.syndics = this.originalSyndics.slice(0, 5);
        break;
      default:
        this.syndics = [...this.originalSyndics];
    }
  }

  formatDate(dateString: string): string {
    if (!dateString) return 'Unknown';
    return new Date(dateString).toLocaleDateString('fr-FR');
  }
}