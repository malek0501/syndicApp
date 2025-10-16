import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ResidenceService } from '../../../services/residence.service'; // Adjust import path
import { Residence, Resident } from '../../../services/syndic-dashboard.types'; // Adjust import path

@Component({
  selector: 'app-residence-page',
  standalone: true,
  templateUrl: './residence-page.component.html',
  styleUrls: ['./residence-page.component.css'],
  imports: [CommonModule]
})
export class ResidencePageComponent implements OnInit {
  residence: Residence | null = null;
  residents: Resident[] = [];
  error: string | null = null;
  isLoading: boolean = true; // Added for loading state

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private residenceService: ResidenceService
  ) {}

  ngOnInit() {
    const residenceId = this.route.snapshot.paramMap.get('id');
    if (residenceId) {
      this.loadResidence(+residenceId);
      this.loadResidents(+residenceId);
    } else {
      this.error = 'Residence ID not found in route.';
      this.isLoading = false;
    }
    console.log('Initial state - residenceId:', residenceId);
  }

  loadResidence(residenceId: number) {
    this.residenceService.getResidenceById(residenceId).subscribe({
      next: (data) => {
        this.residence = data;
        this.isLoading = false;
        console.log('Residence loaded:', this.residence);
      },
      error: (err: HttpErrorResponse) => {
        this.error = `Error loading residence: ${err.message}`;
        this.isLoading = false;
        console.error('Error loading residence:', err);
      }
    });
  }

  loadResidents(residenceId: number) {
    this.residenceService.getResidentsByResidence(residenceId).subscribe({
      next: (data) => {
        this.residents = data;
        this.isLoading = false;
        console.log('Residents loaded:', this.residents);
      },
      error: (err: HttpErrorResponse) => {
        this.error = `Error loading residents: ${err.message}`;
        this.isLoading = false;
        console.error('Error loading residents:', err);
      }
    });
  }

  viewResidentDetails(residentId: number | undefined) {
    if (residentId === undefined) {
      console.error('Resident ID is undefined');
      return;
    }
    console.log('Navigating to resident:', residentId);
    this.router.navigate([`/resident/${residentId}`]);
  }
}
