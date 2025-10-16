import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ResidentDashboardService } from '../../../services/resident-dashboard.service';
import { Resolution, VoteRequestDTO, VoteResponseDTO } from '../../../services/resident-dashboard.types';
import { FormsModule } from '@angular/forms';
import { AuthService, Resident } from '../../../services/auth.service';

@Component({
  selector: 'app-resolution-page',
  standalone: true,
  templateUrl: './resolution-page.component.html',
  styleUrls: ['./resolution-page.component.css'],
  imports: [CommonModule, FormsModule] // Confirmed CommonModule is imported
})
export class ResolutionPageComponent implements OnInit {
  resolution: Resolution | null = null;
  voteResults: { [key: string]: number } | null = null;
  allVotes: { residentName: string, choix: string }[] = [];
  error: string | null = null;
  reunionId: number | null = null;
  userVote: string = '';
  hasVoted: boolean = false;
  showVoteResults: boolean = false;
  residentId: number | null | undefined = undefined;
  userRole: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private residentDashboardService: ResidentDashboardService,
    private router: Router,
    private authService: AuthService
  ) {}

  ngOnInit() {
    const resolutionId = +this.route.snapshot.paramMap.get('id')!;
    this.reunionId = +this.route.snapshot.queryParamMap.get('reunionId')! || null;
    if (resolutionId) {
      this.loadResolution(resolutionId);
      this.loadUserInfo();
    } else {
      this.error = 'Resolution ID not found in route.';
    }
    console.log('Initial state - resolutionId:', resolutionId, 'reunionId:', this.reunionId, 'userVote:', this.userVote);
  }

  loadResolution(resolutionId: number) {
    this.residentDashboardService.getResolutionById(resolutionId).subscribe({
      next: (data) => {
        this.resolution = data;
        this.reunionId = data.reunionId || this.reunionId;
        console.log('Resolution loaded:', this.resolution);
        this.loadVoteResults(resolutionId);
        if (this.userRole === 'syndic') {
          this.loadAllVotes(resolutionId);
        }
      },
      error: (err: HttpErrorResponse) => {
        this.error = `Error loading resolution: ${err.message}`;
        console.error('Error loading resolution:', err);
        if (this.reunionId) {
          this.loadResolutionFromReunion(resolutionId);
        }
      }
    });
  }

  loadResolutionFromReunion(resolutionId: number) {
    if (!this.reunionId) {
      this.error = 'Reunion ID is required to load the resolution.';
      return;
    }

    this.residentDashboardService.getReunionById(this.reunionId).subscribe({
      next: (reunion) => {
        this.resolution = reunion.resolutions?.find(r => r.idResolution === resolutionId) || null;
        if (!this.resolution) {
          this.error = `Resolution with ID ${resolutionId} not found in reunion ${this.reunionId}.`;
        } else {
          console.log('Resolution from reunion:', this.resolution);
          this.loadVoteResults(resolutionId);
          if (this.userRole === 'syndic') {
            this.loadAllVotes(resolutionId);
          }
        }
      },
      error: (err: HttpErrorResponse) => {
        this.error = `Error loading reunion: ${err.message}`;
        console.error('Error loading reunion:', err);
      }
    });
  }

  loadVoteResults(resolutionId: number) {
    this.residentDashboardService.getVoteResultsByResolution(resolutionId).subscribe({
      next: (data) => {
        console.log('Vote results received:', data);
        this.voteResults = data;
      },
      error: (err: HttpErrorResponse) => {
        console.error('Error loading vote results:', err);
        this.voteResults = null;
      }
    });
  }

  loadAllVotes(resolutionId: number) {
    this.residentDashboardService.getAllVotesByResolution(resolutionId).subscribe({
      next: (votes) => {
        this.allVotes = votes;
        console.log('All votes loaded:', votes);
      },
      error: (err: HttpErrorResponse) => {
        this.error = `Error loading all votes: ${err.message}`;
        console.error('Error loading all votes:', err);
        this.allVotes = [];
      }
    });
  }

  loadUserInfo() {
    this.authService.getUser().subscribe({
      next: (user) => {
        console.log('User data from AuthService:', user);
        if (user && 'id' in user && 'role' in user && user.id !== undefined && user.role !== undefined) {
          this.residentId = user.id;
          this.userRole = user.role;
          console.log('Set residentId to:', this.residentId, 'Role:', this.userRole);
          const resolutionId = +this.route.snapshot.paramMap.get('id')!;
          if (resolutionId) {
            this.checkUserVote(resolutionId);
          }
        } else {
          this.residentId = null;
          this.userRole = null;
          this.error = 'User ID or role is undefined. Please log in.';
          console.error('User ID or role is undefined:', user);
        }
      },
      error: (err) => {
        this.residentId = null;
        this.userRole = null;
        this.error = 'Failed to load user data. Please try again.';
        console.error('Error loading user from AuthService:', err);
      }
    });
  }

  checkUserVote(resolutionId: number) {
    if (this.residentId !== undefined && this.residentId !== null && this.userRole === 'resident') {
      this.residentDashboardService.getUserVote(this.residentId, resolutionId).subscribe({
        next: (vote) => {
          this.hasVoted = !!vote;
          this.userVote = vote?.choix || '';
        },
        error: (err: HttpErrorResponse) => {
          console.error('Error checking user vote:', err);
          this.hasVoted = false;
          this.userVote = '';
        }
      });
    } else {
      this.hasVoted = false;
      this.userVote = '';
      console.warn('checkUserVote skipped: residentId is null/undefined or user is not resident');
    }
  }

  getCurrentResidentId(): number | null {
    console.log('getCurrentResidentId - Using residentId:', this.residentId);
    return this.residentId === undefined ? null : this.residentId;
  }

  onSubmit() {
    console.log('onSubmit triggered');
    console.log('onSubmit called with userVote:', this.userVote);
    if (!this.userVote) {
      console.log('Vote is invalid: No selection made');
      this.error = 'Please select a vote option before submitting.';
      return;
    }

    const residentId = this.getCurrentResidentId();
    const resolutionId = this.resolution?.idResolution;

    if (!residentId) {
      this.error = 'Resident ID is missing. Please ensure you are logged in.';
      console.error('residentId is null or undefined');
      return;
    }
    if (!resolutionId) {
      this.error = 'Resolution ID is missing. Please reload the page.';
      console.error('resolutionId is null or undefined');
      return;
    }

    this.error = null;

    const voteData: VoteRequestDTO = {
      idResident: residentId,
      idResolution: resolutionId,
      choix: this.userVote
    };

    console.log('Sending request to: http://localhost:8080/api/reunions/votes with data:', voteData);

    this.residentDashboardService.castVote(voteData).subscribe({
      next: (response: VoteResponseDTO) => {
        console.log('Vote submission response - Full response:', response);
        if (response && response.choix) {
          this.error = '✅ Vote submitted successfully!';
          this.hasVoted = true;
          this.userVote = response.choix;
        } else {
          this.error = 'Vote submission failed. Please try again or contact support.';
        }
      },
      error: (err: HttpErrorResponse) => {
        console.error('Vote submission error - Status:', err.status, 'Status Text:', err.statusText, 'Error:', err.error);
        if (err.status === 0) {
          this.error = 'Cannot connect to the server. Please check if the backend is running.';
        } else {
          this.error = `Vote submission failed! Status: ${err.status}, Message: ${
            err.error?.message || JSON.stringify(err.error) || 'Unknown error'
          }`;
          if (typeof err.error === 'object' && err.error !== null && 'message' in err.error) {
            this.error = err.error.message;
          }
        }
      }
    });
  }

  onButtonClick() {
    console.log('Button clicked');
    this.onSubmit();
  }

  isSubmitDisabled(): boolean {
    console.log('isSubmitDisabled - userVote:', this.userVote);
    return !this.userVote;
  }

  toggleVoteResults() {
    this.showVoteResults = !this.showVoteResults;
  }

  getVoteResultEntries(): { choice: string, count: number }[] {
    return this.voteResults ? Object.entries(this.voteResults).map(([choice, count]) => ({ choice, count })) : [];
  }

  getTotalVotes(): number {
    return this.voteResults ? Object.values(this.voteResults).reduce((sum, count) => sum + count, 0) : 0;
  }

  getStatusClass(): string {
    if (!this.resolution?.outcome) return 'pending';
    return this.resolution.outcome.toLowerCase();
  }

  getVoteChoiceClass(choice: string): string {
    if (!choice) return 'abstention';
    return choice.toLowerCase();
  }

  getPercentage(count: number): number {
    const total = this.getTotalVotes();
    return total > 0 ? (count / total) * 100 : 0;
  }

  getProgressClass(choice: string): string {
    if (!choice) return 'abstention';
    return choice.toLowerCase();
  }
}
