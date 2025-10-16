import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, switchMap } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { Residence } from './syndic-dashboard.types';
import { Reunion } from './resident-dashboard.types';
import { Syndic } from './auth.service'; // Ensure this is defined

@Injectable({
  providedIn: 'root'
})
export class SyndicDashboardService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  getCurrentUser(): Observable<Syndic> {
    const headers = this.getAuthHeaders();
    return this.http.get<Syndic>(`${this.apiUrl}/auth/me`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error loading current user:', err);
        return throwError(() => new Error('Failed to load current user'));
      })
    );
  }

  getResidencesBySyndic(syndicId: number): Observable<Residence[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<Residence[]>(`${this.apiUrl}/residences/syndic/${syndicId}`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error loading residences:', err);
        return throwError(() => new Error('Failed to load residences'));
      })
    );
  }

  getReunionsBySyndic(): Observable<Reunion[]> {
    const headers = this.getAuthHeaders();
    // Get the current user first to get their syndic ID
    return this.getCurrentUser().pipe(
      switchMap((user: any) => {
        if (user && user.id) {
          return this.http.get<Reunion[]>(`${this.apiUrl}/reunions/syndic/${user.id}`, { headers });
        } else {
          throw new Error('Syndic ID not found');
        }
      }),
      catchError((err: HttpErrorResponse) => {
        console.error('Error loading reunions for syndic:', err);
        return throwError(() => new Error('Failed to load reunions for syndic'));
      })
    );
  }

  getReunionById(reunionId: number): Observable<Reunion> {
    const headers = this.getAuthHeaders();
    return this.http.get<Reunion>(`${this.apiUrl}/reunions/${reunionId}`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error loading reunion:', err);
        return throwError(() => new Error('Failed to load reunion'));
      })
    );
  }

  getPendingResidents(): Observable<any[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<any[]>(`${this.apiUrl}/auth/pending-residents`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error loading pending residents:', err);
        return throwError(() => new Error('Failed to load pending residents'));
      })
    );
  }

  approveResident(residentId: number): Observable<any> {
    const headers = this.getAuthHeaders();
    return this.http.put(`${this.apiUrl}/auth/approve-resident/${residentId}`, {}, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error approving resident:', err);
        return throwError(() => new Error('Failed to approve resident'));
      })
    );
  }

  deleteResident(residentId: number): Observable<any> {
    console.log('Service: deleteResident called for ID:', residentId);
    const headers = this.getAuthHeaders();
    console.log('Service: Auth headers:', headers);
    const url = `${this.apiUrl}/auth/delete-resident/${residentId}`;
    console.log('Service: Making DELETE request to:', url);
    
    return this.http.delete(url, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Service: Error deleting resident:', err);
        console.error('Service: Error status:', err.status);
        console.error('Service: Error body:', err.error);
        return throwError(() => err);
      })
    );
  }

  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token');
    let headers = new HttpHeaders();
    if (token) {
      headers = headers.set('Authorization', `Bearer ${token}`);
    }
    return headers;
  }
}
