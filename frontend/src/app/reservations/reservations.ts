import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CreateReservationRequest, Reservation, ReservationService, Table } from '../reservation.service';

@Component({
  selector: 'app-reservations',
  imports: [DatePipe, FormsModule],
  templateUrl: './reservations.html',
  styleUrl: './reservations.css'
})
export class Reservations implements OnInit {
  private reservationService = inject(ReservationService);
  reservations = signal<Reservation[]>([]);
  tables = signal<Table[]>([]);
  errorMessage = signal('');
  editingId = signal<number | null>(null);
  floorDateTime = '2026-12-31T20:00';
  availableTableIds = signal<Set<number>>(new Set());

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
    this.loadFloorPlan();
  }

  loadReservations(): void {
    this.reservationService.getReservations()
      .subscribe(data => this.reservations.set(data));
    this.loadFloorPlan();
  }

  createReservation(): void {
    this.errorMessage.set('');
    const request$ = this.editingId() === null
      ? this.reservationService.createReservation(this.form)
      : this.reservationService.updateReservation(this.editingId()!, this.form);
    request$.subscribe({
      next: () => {
        this.cancelEdit();
        this.loadReservations();
      },
      error: (err) => {
        this.errorMessage.set(err.error?.message ?? 'Something went wrong');
      }
    });
  }

  startEdit(reservation: Reservation): void {
    this.editingId.set(reservation.id);
    this.form = {
      guestName: reservation.guestName,
      guestEmail: reservation.guestEmail,
      partySize: reservation.partySize,
      reservationDateTime: reservation.reservationDateTime.slice(0, 16),
      tableId: reservation.table?.id ?? null
    };
  }

  cancelEdit(): void {
    this.editingId.set(null);
    this.form = { guestName: '', guestEmail: '', partySize: 2, reservationDateTime: '', tableId: null };
  }

  cancelReservation(id: number): void {
    this.reservationService.cancelReservation(id).subscribe({
      next: () => this.loadReservations(),
      error: (err) => {
        this.errorMessage.set(err.error?.message ?? 'Something went wrong');
      }
    });
  }

  loadFloorPlan(): void {
    this.reservationService.getAvailableTables(this.floorDateTime, 1)
      .subscribe(data => this.availableTableIds.set(new Set(data.map(t => t.id))));
  }

  isAvailable(table: Table): boolean {
    return this.availableTableIds().has(table.id);
  }
}
