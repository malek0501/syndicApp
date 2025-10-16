import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';

export interface IncidentRequest {
  titre: string;
  description: string;
  photoUrl?: string;
}

export interface IncidentResponse {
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

export interface IncidentStatusUpdate {
  etat: 'EN_ATTENTE' | 'EN_COURS' | 'RESOLU';
}

@Injectable({
  providedIn: 'root'
})
export class IncidentService {
  private apiUrl = 'http://localhost:8080/api/incidents';

  constructor(private http: HttpClient) {}

  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token');
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }

  // Resident methods
  createIncident(incident: IncidentRequest): Observable<IncidentResponse> {
    const headers = this.getAuthHeaders();
    return this.http.post<IncidentResponse>(`${this.apiUrl}/resident/create`, incident, { headers })
      .pipe(
        catchError(this.handleError)
      );
  }

  getMyIncidents(): Observable<IncidentResponse[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<IncidentResponse[]>(`${this.apiUrl}/resident/my-incidents`, { headers })
      .pipe(
        catchError(this.handleError)
      );
  }

  updateIncident(incidentId: number, incident: IncidentRequest): Observable<IncidentResponse> {
    const headers = this.getAuthHeaders();
    return this.http.put<IncidentResponse>(`${this.apiUrl}/resident/${incidentId}`, incident, { headers })
      .pipe(
        catchError(this.handleError)
      );
  }

  deleteIncident(incidentId: number): Observable<any> {
    const headers = this.getAuthHeaders();
    return this.http.delete(`${this.apiUrl}/resident/${incidentId}`, { headers })
      .pipe(
        catchError(this.handleError)
      );
  }

  // Syndic methods
  getAllIncidentsForSyndic(): Observable<IncidentResponse[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<IncidentResponse[]>(`${this.apiUrl}/syndic/all`, { headers })
      .pipe(
        catchError(this.handleError)
      );
  }

  getIncidentsByResidence(residenceId: number): Observable<IncidentResponse[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<IncidentResponse[]>(`${this.apiUrl}/syndic/residence/${residenceId}`, { headers })
      .pipe(
        catchError(this.handleError)
      );
  }

  updateIncidentStatus(incidentId: number, status: IncidentStatusUpdate): Observable<IncidentResponse> {
    const headers = this.getAuthHeaders();
    return this.http.put<IncidentResponse>(`${this.apiUrl}/syndic/${incidentId}/status`, status, { headers })
      .pipe(
        catchError(this.handleError)
      );
  }

  countIncidentsByStatus(status: string): Observable<{ count: number }> {
    const headers = this.getAuthHeaders();
    return this.http.get<{ count: number }>(`${this.apiUrl}/syndic/count/${status}`, { headers })
      .pipe(
        catchError(this.handleError)
      );
  }

  // Image upload method
  uploadImage(file: File): Observable<{imageUrl: string, filename: string}> {
    const formData = new FormData();
    formData.append('file', file);
    
    const token = localStorage.getItem('token');
    const headers = new HttpHeaders({
      'Authorization': `Bearer ${token}`
      // Don't set Content-Type for FormData - browser sets it automatically
    });

    return this.http.post<{imageUrl: string, filename: string}>(`${this.apiUrl}/upload-image`, formData, { headers })
      .pipe(
        catchError(this.handleError)
      );
  }

  // Common methods
  getIncidentById(incidentId: number): Observable<IncidentResponse> {
    const headers = this.getAuthHeaders();
    return this.http.get<IncidentResponse>(`${this.apiUrl}/${incidentId}`, { headers })
      .pipe(
        catchError(this.handleError)
      );
  }

  getIncidentsByStatus(status: string): Observable<IncidentResponse[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<IncidentResponse[]>(`${this.apiUrl}/status/${status}`, { headers })
      .pipe(
        catchError(this.handleError)
      );
  }

  getStatusDisplayName(status: string): string {
    switch (status) {
      case 'EN_ATTENTE':
        return 'En attente';
      case 'EN_COURS':
        return 'En cours';
      case 'RESOLU':
        return 'Résolu';
      default:
        return status;
    }
  }

  getStatusColor(status: string): string {
    switch (status) {
      case 'EN_ATTENTE':
        return '#f59e0b'; // amber
      case 'EN_COURS':
        return '#3b82f6'; // blue
      case 'RESOLU':
        return '#10b981'; // green
      default:
        return '#6b7280'; // gray
    }
  }

  private handleError(error: HttpErrorResponse) {
    let errorMessage = 'Une erreur est survenue';
    
    if (error.error instanceof ErrorEvent) {
      errorMessage = `Erreur: ${error.error.message}`;
    } else {
      if (error.error?.error) {
        errorMessage = error.error.error;
      } else if (error.error?.message) {
        errorMessage = error.error.message;
      } else if (error.message) {
        errorMessage = error.message;
      }
    }
    
    return throwError(() => new Error(errorMessage));
  }
}