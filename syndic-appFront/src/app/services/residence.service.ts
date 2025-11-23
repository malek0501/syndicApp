// src/app/services/residence.service.ts
import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { Residence, Resident } from '../services/syndic-dashboard.types'; // Adjust import path
import { environment } from '../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class ResidenceService {
  private apiUrl = `${environment.apiUrl}`;

  constructor(private http: HttpClient) {}

  // Create a new residence
  createResidence(residenceData: Partial<Residence>): Observable<Residence> {
    return this.http.post<Residence>(`${this.apiUrl}/residences`, residenceData)
      .pipe(
        catchError((err: HttpErrorResponse) => {
          console.error('Residence creation error:', err);
          return throwError(() => new Error(err.error?.message || 'Failed to create residence'));
        })
      );
  }

  // Get residence by ID
  getResidenceById(id: number): Observable<Residence> {
    return this.http.get<Residence>(`${this.apiUrl}/residences/${id}`)
      .pipe(
        catchError((err: HttpErrorResponse) => {
          console.error('Error fetching residence:', err);
          return throwError(() => new Error(err.error?.message || 'Failed to fetch residence'));
        })
      );
  }

  // Get residents by residence ID
  getResidentsByResidence(id: number): Observable<Resident[]> {
    return this.http.get<Resident[]>(`${this.apiUrl}/residences/${id}/residents`)
      .pipe(
        catchError((err: HttpErrorResponse) => {
          console.error('Error fetching residents:', err);
          return throwError(() => new Error(err.error?.message || 'Failed to fetch residents'));
        })
      );
  }

  // Update residence
  updateResidence(id: number, residenceData: Partial<Residence>): Observable<Residence> {
    return this.http.put<Residence>(`${this.apiUrl}/residences/${id}`, residenceData)
      .pipe(
        catchError((err: HttpErrorResponse) => {
          console.error('Residence update error:', err);
          return throwError(() => new Error(err.error?.message || 'Failed to update residence'));
        })
      );
  }

  // Delete residence
  deleteResidence(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/residences/${id}`)
      .pipe(
        catchError((err: HttpErrorResponse) => {
          console.error('Residence deletion error:', err);
          return throwError(() => new Error(err.error?.message || 'Failed to delete residence'));
        })
      );
  }

  getResidentById(id: number): Observable<Resident> {
    return this.http.get<Resident>(`${this.apiUrl}/residents/${id}`)
      .pipe(
        catchError((err: HttpErrorResponse) => {
          console.error('Error fetching resident:', err);
          return throwError(() => new Error(err.error?.message || 'Failed to fetch resident'));
        })
      );
  }
}

