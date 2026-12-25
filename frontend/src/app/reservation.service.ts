import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';

export interface Reservation {
  id: number;
  guestName: string;
  guestEmail: string;
  partySize: number;
  reservationDateTime: string;
  status: string;
  table: { id: number; tableNumber: string; capacity: number; location: string } | null;
}

interface Page<T> {
  content: T[];
  totalElements: number;
}

@Injectable({ providedIn: 'root' })
export class ReservationService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/reservations';

  getReservations(): Observable<Reservation[]> {
    return this.http.get<Page<Reservation>>(this.apiUrl)
      .pipe(map(page => page.content));
  }
}
