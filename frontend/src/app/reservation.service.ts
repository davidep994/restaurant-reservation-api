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

export interface Stats {
  reservations: number;
  covers: number;
  arrived: number;
  completed: number;
  cancelled: number;
  noShow: number;
}

interface Page<T> {
  content: T[];
  totalElements: number;
}

@Injectable({ providedIn: 'root' })
export class ReservationService {
  private http = inject(HttpClient);
  private apiUrl = window.location.hostname === "localhost"
    ? "http://localhost:8080/api"
    : window.location.hostname.endsWith(".davidepinna.dev") ||
    window.location.hostname.endsWith(".workers.dev")
      ? "/api"
      : "https://restaurant-reservation-api-x36b.onrender.com/api";

  private authHeaders(): HttpHeaders {
    let password = localStorage.getItem('adminPassword');
    if (!password) {
      password = prompt('Admin password') ?? '';
      localStorage.setItem('adminPassword', password);
    }
    return new HttpHeaders({
      Authorization: 'Basic ' + btoa(`admin:${password}`)
    });
  }

  getReservations(date?: string, name?: string): Observable<Reservation[]> {
    let url = `${this.apiUrl}/reservations`;
    const params: string[] = [];
    if (date) params.push(`date=${date}`);
    if (name) params.push(`name=${encodeURIComponent(name)}`);
    if (params.length) url += `?${params.join('&')}`;
    return this.http.get<Page<Reservation>>(url)
      .pipe(map(page => page.content));
  }

  getTables(): Observable<Table[]> {
    return this.http.get<Table[]>(`${this.apiUrl}/tables`);
  }

  createReservation(request: CreateReservationRequest): Observable<Reservation> {
    return this.http.post<Reservation>(`${this.apiUrl}/reservations`, request, {
      headers: this.authHeaders()
    });
  }

  cancelReservation(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/reservations/${id}`, {
      headers: this.authHeaders()
    });
  }

  createTable(table: { tableNumber: string; capacity: number; location: string }): Observable<Table> {
    return this.http.post<Table>(`${this.apiUrl}/tables`, table, {
      headers: this.authHeaders()
    });
  }

  updateReservation(id: number, request: CreateReservationRequest): Observable<Reservation> {
    return this.http.put<Reservation>(`${this.apiUrl}/reservations/${id}`, request, {
      headers: this.authHeaders()
    });
  }

  updateTable(id: number, table: { tableNumber: string; capacity: number; location: string }): Observable<Table> {
    return this.http.put<Table>(`${this.apiUrl}/tables/${id}`, table, {
      headers: this.authHeaders()
    });
  }

  deleteTable(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/tables/${id}`, {
      headers: this.authHeaders()
    });
  }

  getAvailableTables(dateTime: string, partySize: number): Observable<Table[]> {
    return this.http.get<Table[]>(
      `${this.apiUrl}/tables/available?dateTime=${dateTime}&partySize=${partySize}`
    );
  }

  updateReservationStatus(id: number, status: string): Observable<Reservation> {
    return this.http.patch<Reservation>(
      `${this.apiUrl}/reservations/${id}/status?status=${status}`, null,
      { headers: this.authHeaders() }
    );
  }

  getStats(date?: string): Observable<Stats> {
    const url = date
      ? `${this.apiUrl}/reservations/stats?date=${date}`
      : `${this.apiUrl}/reservations/stats`;
    return this.http.get<Stats>(url);
  }
}
