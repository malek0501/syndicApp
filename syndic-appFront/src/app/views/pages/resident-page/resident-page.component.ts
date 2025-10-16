import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ResidenceService } from '../../../services/residence.service';
import { Resident } from '../../../services/syndic-dashboard.types';
import { ResidentDashboardService } from '../../../services/resident-dashboard.service';
import { VoteResponseDTO } from '../../../services/resident-dashboard.types';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-resident-page',
  standalone: true,
  templateUrl: './resident-page.component.html',
  styleUrls: ['./resident-page.component.css'],
  imports: [CommonModule, FormsModule]
})
export class ResidentPageComponent implements OnInit {
  resident: Resident | null = null;
  error: string | null = null;
  isLoading: boolean = true;

  // New properties for lists
  agendaItems: any[] = [];
  votes: VoteResponseDTO[] = [];
  searchTerm: string = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private residenceService: ResidenceService,
    private residentDashboardService: ResidentDashboardService
  ) {}

  ngOnInit() {
    const residentId = this.route.snapshot.paramMap.get('id');
    if (residentId) {
      this.loadResident(+residentId);
      this.loadResidentData(+residentId);
    } else {
      this.error = 'Resident ID not found in route.';
      this.isLoading = false;
    }
    console.log('Initial state - residentId:', residentId);
  }

  loadResident(residentId: number) {
    this.isLoading = true;
    this.residenceService.getResidentById(residentId).subscribe({
      next: (data) => {
        this.resident = data;
        this.isLoading = false;
        console.log('Resident loaded:', this.resident);
      },
      error: (err: HttpErrorResponse) => {
        this.error = `Error loading resident: ${err.message}`;
        this.isLoading = false;
        console.error('Error loading resident:', err);
      }
    });
  }

  loadResidentData(residentId: number) {
    this.isLoading = true;
    this.residentDashboardService.getAgendaItemsByResidentId(residentId).subscribe({
      next: (data) => {
        this.agendaItems = data;
        this.isLoading = false;
        console.log('Agenda items loaded:', data);
      },
      error: (err: HttpErrorResponse) => {
        this.error = `Error loading agenda items: ${err.message}`;
        this.isLoading = false;
        console.error('Error loading agenda items:', err);
      }
    });

    this.residentDashboardService.getVotesByResidentId(residentId).subscribe({
      next: (data) => {
        this.votes = data;
        this.isLoading = false;
        console.log('Votes loaded:', data);
      },
      error: (err: HttpErrorResponse) => {
        this.error = `Error loading votes: ${err.message}`;
        this.isLoading = false;
        console.error('Error loading votes:', err);
      }
    });
  }

  // Filter items based on search term
  getFilteredItems(items: any[], type: string): any[] {
    return items.filter(item =>
      item.description?.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
      item.choix?.toLowerCase().includes(this.searchTerm.toLowerCase())
    );
  }
}
