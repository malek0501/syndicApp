import { Component, OnInit, HostListener } from '@angular/core';
import { Subject, debounceTime } from 'rxjs';
import { AuthService, Resident } from '../../../services/auth.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms'; // Required for ngModel
import { HttpErrorResponse } from '@angular/common/http';
import { ResidentDashboardService } from '../../../services/resident-dashboard.service';
import { Reunion, Notification, Resolution, Page, Invitation, InvitationResponse } from '../../../services/resident-dashboard.types';
import { RouterModule, Router } from '@angular/router'; // Import Router

@Component({
  selector: 'app-dashboard-resident',
  standalone: true,
  templateUrl: './dashboard-resident.component.html', // Relative path
  styleUrls: ['./dashboard-resident.component.css'],
  imports: [CommonModule, FormsModule, RouterModule] // Add RouterModule here
})
export class DashboardResidentComponent implements OnInit {
  residentInfo: Resident | null = null;
  reunions: Reunion[] = [];
  pendingInvitations: Invitation[] = [];
  notifications: Notification[] = [];
  resolutions: Resolution[] = [];
  filteredResolutions: Resolution[] = [];
  searchTerm: string = '';
  isLoading: boolean = false;
  currentPage: number = 0;
  pageSize: number = 10;
  totalPages: number = 0;
  processingInvitation: { [key: number]: boolean } = {};
  private searchSubject = new Subject<string>(); // Remains private

  constructor(
    private authService: AuthService,
    private residentDashboardService: ResidentDashboardService,
    private router: Router
  ) {}

  ngOnInit() {
    this.loadResidentInfo();
    this.setupSearchDebounce();
  }

  private setupSearchDebounce() {
    this.searchSubject.pipe(debounceTime(300)).subscribe(term => {
      this.searchTerm = term;
      this.filterResolutions();
    });
  }

  // Public method to handle ngModelChange event
  onSearchTermChange(event: Event) {
    const term = (event.target as HTMLInputElement).value;
    this.searchSubject.next(term);
  }

  loadResidentInfo() {
    this.authService.getUser().subscribe({
      next: (user) => {
        if (user && 'role' in user && user.role === 'resident') {
          this.residentInfo = user as Resident;
          if (this.residentInfo?.id) {
            this.loadPendingInvitations(this.residentInfo.id);
            this.loadConfirmedReunions(this.residentInfo.id);
            this.loadNotifications(this.residentInfo.id);
            this.loadResolutions(this.residentInfo.id);
          }
        }
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error loading resident info:', err);
      }
    });
  }

  loadPendingInvitations(residentId: number) {
    console.log('Loading pending invitations for resident:', residentId);
    this.residentDashboardService.getPendingInvitations(residentId).subscribe({
      next: (data: Reunion[]) => {
        console.log('Raw invitation data received:', data);
        this.pendingInvitations = data.map(reunion => ({
          idReunion: reunion.idReunion,
          titre: reunion.titre,
          date: reunion.date,
          location: reunion.location,
          ordreDuJour: reunion.ordreDuJour,
          status: 'PENDING' as const
        }));
        console.log('Processed pending invitations:', this.pendingInvitations);
        console.log('Pending invitations count:', this.pendingInvitations.length);
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error loading pending invitations:', err);
        console.error('Error details:', err.message, err.status);
      }
    });
  }

  loadConfirmedReunions(residentId: number) {
    this.residentDashboardService.getConfirmedReunions(residentId).subscribe({
      next: (data) => {
        this.reunions = data;
        console.log('Loaded confirmed reunions:', this.reunions);
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error loading confirmed reunions:', err);
      }
    });
  }

  loadNotifications(residentId: number) {
    this.residentDashboardService.getNotificationsByResidentId(residentId).subscribe({
      next: (data) => {
        this.notifications = data;
        console.log('Loaded notifications:', this.notifications);
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error loading notifications:', err);
      }
    });
  }

  loadResolutions(residentId: number, page: number = 0) {
    if (this.isLoading || (page >= this.totalPages && this.totalPages > 0)) return;

    this.isLoading = true;
    this.residentDashboardService.getResolutionsByResidentId(residentId, page, this.pageSize).subscribe({
      next: (pageData: Page<Resolution>) => {
        this.resolutions = [...this.resolutions, ...pageData.content];
        this.filterResolutions();
        this.totalPages = pageData.totalPages;
        this.currentPage = page;
        this.isLoading = false;
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error loading resolutions:', err);
        this.isLoading = false;
      }
    });
  }

  filterResolutions() {
    this.filteredResolutions = this.resolutions.filter(res =>
      res.titre.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
      (res.description && res.description.toLowerCase().includes(this.searchTerm.toLowerCase()))
    );
  }

  @HostListener('window:scroll')
  onScroll() {
    const resolutionSection = document.querySelector('section.mt-4:last-of-type .list-group') as HTMLElement;
    if (resolutionSection && !this.isLoading && this.currentPage < this.totalPages - 1) {
      const { scrollTop, scrollHeight, clientHeight } = resolutionSection;
      if (scrollTop + clientHeight >= scrollHeight - 20) {
        this.loadResolutions(this.residentInfo?.id || 0, this.currentPage + 1);
      }
    }
  }

  acceptInvitation(reunionId: number) {
    if (!this.residentInfo?.id) return;
    
    this.processingInvitation[reunionId] = true;
    this.residentDashboardService.acceptInvitation(reunionId, this.residentInfo.id).subscribe({
      next: (response) => {
        console.log('Invitation accepted:', response);
        // Remove from pending invitations
        this.pendingInvitations = this.pendingInvitations.filter(inv => inv.idReunion !== reunionId);
        // Reload confirmed reunions to include the newly accepted one
        if (this.residentInfo?.id) {
          this.loadConfirmedReunions(this.residentInfo.id);
        }
        this.processingInvitation[reunionId] = false;
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error accepting invitation:', err);
        this.processingInvitation[reunionId] = false;
      }
    });
  }

  declineInvitation(reunionId: number) {
    if (!this.residentInfo?.id) return;
    
    this.processingInvitation[reunionId] = true;
    this.residentDashboardService.declineInvitation(reunionId, this.residentInfo.id).subscribe({
      next: (response) => {
        console.log('Invitation declined:', response);
        // Remove from pending invitations
        this.pendingInvitations = this.pendingInvitations.filter(inv => inv.idReunion !== reunionId);
        this.processingInvitation[reunionId] = false;
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error declining invitation:', err);
        this.processingInvitation[reunionId] = false;
      }
    });
  }

  navigateToProfile() {
    this.router.navigate(['/resident-profile']);
  }
}
