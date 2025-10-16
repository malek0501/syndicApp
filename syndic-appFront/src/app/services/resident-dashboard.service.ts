import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable, throwError, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { Reunion, Notification, Resolution, Page, VoteResult, VoteResponseDTO, VoteRequestDTO, InvitationResponse } from './resident-dashboard.types';

// Define response DTO interfaces (adjust based on actual backend DTOs)
interface AgendaItemResponse {
  idAgendaItem: number;
  description: string;
  proposedByResident: boolean;
  idResident: number;
}



@Injectable({
  providedIn: 'root'
})
export class ResidentDashboardService {
  private apiUrl = environment.apiUrl;

  constructor(private http: HttpClient) {}

  getReunionsByResidentId(residentId: number): Observable<Reunion[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<Reunion[]>(`${this.apiUrl}/reunions/resident/${residentId}`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error loading reunions:', err);
        return throwError(() => new Error('Failed to load reunions'));
      })
    );
  }

  getNotificationsByResidentId(residentId: number): Observable<Notification[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<Notification[]>(`${this.apiUrl}/reunions/notifications/resident/${residentId}`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error loading notifications:', err);
        return throwError(() => new Error('Failed to load notifications'));
      })
    );
  }

  getResolutionsByResidentId(residentId: number, page: number, size: number): Observable<Page<Resolution>> {
    const headers = this.getAuthHeaders();
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    return this.http.get<Page<Resolution>>(`${this.apiUrl}/reunions/resolutions/resident/${residentId}`, { headers, params }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error loading resolutions:', err);
        return throwError(() => new Error('Failed to load resolutions'));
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

  getResolutionById(resolutionId: number): Observable<Resolution> {
    const headers = this.getAuthHeaders();
    return this.http.get<Resolution>(`${this.apiUrl}/reunions/resolutions/${resolutionId}`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error loading resolution by ID:', err);
        return throwError(() => new Error('Resolution by ID not supported directly. Use reunion data.'));
      })
    );
  }

  getVoteResultsByResolution(resolutionId: number): Observable<VoteResult> {
    const headers = this.getAuthHeaders();
    return this.http.get<VoteResult>(`${this.apiUrl}/reunions/resolutions/${resolutionId}/vote-results`, { headers }).pipe(
      map(results => {
        console.log('Raw vote results:', results);
        return Object.fromEntries(Object.entries(results || {}).map(([k, v]) => [k, Number(v)]));
      }),
      catchError((err: HttpErrorResponse) => {
        console.error('Error loading vote results:', err);
        return throwError(() => new Error('Failed to load vote results'));
      })
    );
  }

  castVote(voteData: VoteRequestDTO): Observable<VoteResponseDTO> {
    const headers = this.getAuthHeaders();
    console.log('castVote URL:', `${this.apiUrl}/reunions/votes`, 'Headers:', headers, 'Body:', voteData);
    return this.http.post<VoteResponseDTO>(`${this.apiUrl}/reunions/votes`, voteData, { headers });
  }

  getUserVote(residentId: number, resolutionId: number): Observable<{ choix: string } | null> {
    const headers = this.getAuthHeaders();
    return this.http.get<{ choix: string } | null>(`${this.apiUrl}/reunions/votes/${residentId}/${resolutionId}`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error checking user vote:', err);
        return of(null);
      })
    );
  }

  getAllVotesByResolution(resolutionId: number): Observable<{ residentName: string, choix: string }[]> {
    const url = `${this.apiUrl}/reunions/votes/all/${resolutionId}`;
    return this.http.get<{ residentName: string, choix: string }[]>(url).pipe(
      catchError((error: HttpErrorResponse) => {
        console.error('Error fetching all votes:', error);
        return throwError(() => new Error(`Failed to fetch votes: ${error.message}`));
      })
    );
  }

  createResolution(reunionId: number, resolutionData: { titre: string; description: string; idResident: number }): Observable<any> {
    const headers = this.getAuthHeaders();
    return this.http.post(`${this.apiUrl}/reunions/${reunionId}/resolutions`, resolutionData, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error creating resolution:', err);
        return throwError(() => new Error('Failed to create resolution'));
      })
    );
  }

  addAgendaItem(reunionId: number, agendaItemData: { description: string; proposedByResident: boolean; idResident?: number }): Observable<any> {
    const headers = this.getAuthHeaders();
    return this.http.post(`${this.apiUrl}/reunions/${reunionId}/agenda-items`, agendaItemData, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error adding agenda item:', err);
        return throwError(() => new Error('Failed to add agenda item'));
      })
    );
  }

  uploadDocument(reunionId: number, formData: FormData): Observable<any> {
    const headers = this.getAuthHeaders();
    return this.http.post(`${this.apiUrl}/documents/upload/${reunionId}`, formData, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error uploading document:', err);
        return throwError(() => new Error('Failed to upload document: ' + err.message));
      })
    );
  }

  downloadDocument(fileName: string): Observable<Blob> {
    const headers = this.getAuthHeaders();
    return this.http.get(`${this.apiUrl}/documents/download/${fileName}`, { headers, responseType: 'blob' }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error downloading document:', err);
        return throwError(() => new Error('Failed to download document'));
      })
    );
  }

  // PDF Generation Services
  downloadMeetingMinutesPdf(reunionId: number): Observable<Blob> {
    const headers = this.getAuthHeaders();
    return this.http.get(`${this.apiUrl}/reunions/${reunionId}/minutes/pdf`, { 
      headers, 
      responseType: 'blob' 
    }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error downloading meeting minutes PDF:', err);
        return throwError(() => new Error('Failed to download meeting minutes PDF'));
      })
    );
  }

  getAgendaItemsByResidentId(residentId: number): Observable<AgendaItemResponse[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<AgendaItemResponse[]>(`${this.apiUrl}/residents/${residentId}/agenda-items`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error loading agenda items:', err);
        return throwError(() => new Error('Failed to load agenda items'));
      })
    );
  }

  getVotesByResidentId(residentId: number): Observable<VoteResponseDTO[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<VoteResponseDTO[]>(`${this.apiUrl}/residents/${residentId}/votes`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error loading votes:', err);
        return throwError(() => new Error('Failed to load votes'));
      })
    );
  }

  // Invitation management methods
  getPendingInvitations(residentId: number): Observable<Reunion[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<Reunion[]>(`${this.apiUrl}/reunions/invitations/resident/${residentId}`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error loading pending invitations:', err);
        return throwError(() => new Error('Failed to load pending invitations'));
      })
    );
  }

  getConfirmedReunions(residentId: number): Observable<Reunion[]> {
    const headers = this.getAuthHeaders();
    return this.http.get<Reunion[]>(`${this.apiUrl}/reunions/confirmed/resident/${residentId}`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error loading confirmed reunions:', err);
        return throwError(() => new Error('Failed to load confirmed reunions'));
      })
    );
  }

  acceptInvitation(reunionId: number, residentId: number): Observable<{message: string, status: string}> {
    const headers = this.getAuthHeaders();
    return this.http.put<{message: string, status: string}>(`${this.apiUrl}/reunions/invitations/${reunionId}/accept/${residentId}`, {}, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error accepting invitation:', err);
        return throwError(() => new Error('Failed to accept invitation'));
      })
    );
  }

  declineInvitation(reunionId: number, residentId: number): Observable<{message: string, status: string}> {
    const headers = this.getAuthHeaders();
    return this.http.delete<{message: string, status: string}>(`${this.apiUrl}/reunions/invitations/${reunionId}/decline/${residentId}`, { headers }).pipe(
      catchError((err: HttpErrorResponse) => {
        console.error('Error declining invitation:', err);
        return throwError(() => new Error('Failed to decline invitation'));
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
