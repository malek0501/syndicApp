import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ReunionResponseDTO } from './reunion-response.dto'; // Adjust the import path

@Injectable({
  providedIn: 'root'
})
export class ReunionService {
  private apiUrl = environment.apiUrl + '/reunions';

  constructor(private http: HttpClient) {}

  createReunion(formData: FormData): Observable<ReunionResponseDTO> {
    const token = localStorage.getItem('token');
    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`
    });
    return this.http.post<ReunionResponseDTO>(this.apiUrl, formData, { headers });
  }
}
