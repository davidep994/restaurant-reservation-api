import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, map } from 'rxjs';

export interface Table {
  id: number;
  tableNumber: string;
  capacity: number;
  location: string;
}

export interface Reservation {
  id: number;
  guestName: string;
  guestEmail: string;
  partySize: number;
  reservationDateTime: string;
  status: string;
  table: Table | null;
}

export interface CreateReservationRequest {
  guestName: string;
  guestEmail: string;
  partySize: number;
  reservationDateTime: string;
  tableId: number | null;
}

interface Page<T> {
  content: T[];
  totalElements: number;
}

@Injectable({ providedIn: 'root' })
export class ReservationService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api';

  // Local development only: in production the credentials
  // would come from a real login flow.
  private authHeaders = new HttpHeaders({
    Authorization: 'Basic ' + btoa('admin:admin123')
  });

  getReservations(): Observable<Reservation[]> {
    return this.http.get<Page<Reservation>>(`${this.apiUrl}/reservations`)
      .pipe(map(page => page.content));
  }

  getTables(): Observable<Table[]> {
    return this.http.get<Table[]>(`${this.apiUrl}/tables`);
  }

  createReservation(request: CreateReservationRequest): Observable<Reservation> {
    return this.http.post<Reservation>(`${this.apiUrl}/reservations`, request, {
      headers: this.authHeaders
    });
  }

  cancelReservation(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/reservations/${id}`, {
      headers: this.authHeaders
    });
  }
}
