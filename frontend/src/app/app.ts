import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CreateReservationRequest, Reservation, ReservationService, Table } from './reservation.service';

@Component({
  selector: 'app-root',
  imports: [DatePipe, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  private reservationService = inject(ReservationService);
  reservations = signal<Reservation[]>([]);
  tables = signal<Table[]>([]);
  errorMessage = signal('');

  form: CreateReservationRequest = {
    guestName: '',
    guestEmail: '',
    partySize: 2,
    reservationDateTime: '',
    tableId: null
  };

  ngOnInit(): void {
    this.loadReservations();
    this.reservationService.getTables()
      .subscribe(data => this.tables.set(data));
  }

  loadReservations(): void {
    this.reservationService.getReservations()
      .subscribe(data => this.reservations.set(data));
  }

  createReservation(): void {
    this.errorMessage.set('');
    this.reservationService.createReservation(this.form).subscribe({
      next: () => {
        this.form = { guestName: '', guestEmail: '', partySize: 2, reservationDateTime: '', tableId: null };
        this.loadReservations();
      },
      error: (err) => {
        this.errorMessage.set(err.error?.message ?? 'Something went wrong');
      }
    });
  }

  cancelReservation(id: number): void {
    this.reservationService.cancelReservation(id).subscribe({
      next: () => this.loadReservations(),
      error: (err) => {
        this.errorMessage.set(err.error?.message ?? 'Something went wrong');
      }
    });
  }
}
