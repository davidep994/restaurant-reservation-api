import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CreateReservationRequest, Reservation, ReservationService, Stats, Table } from '../reservation.service';

@Component({
  selector: 'app-reservations',
  imports: [DatePipe, FormsModule],
  templateUrl: './reservations.html',
  styleUrl: './reservations.css',
})
export class Reservations implements OnInit {
  private reservationService = inject(ReservationService);
  reservations = signal<Reservation[]>([]);
  tables = signal<Table[]>([]);
  stats = signal<Stats | null>(null);
  errorMessage = signal('');
  successMessage = signal('');
  editingId = signal<number | null>(null);
  editingTable: Table | null = null;
  floorDateTime = '2026-12-31T20:00';
  availableTableIds = signal<Set<number>>(new Set());
  filterDate = '';
  searchName = '';
  availableTablesForForm = signal<Table[]>([]);
  showCancelled = false;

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
    this.reservationService.getReservations(this.filterDate || undefined, this.searchName || undefined)
      .subscribe(data => this.reservations.set(data));
    this.reservationService.getStats(this.filterDate || undefined)
      .subscribe(data => this.stats.set(data));
    this.loadFloorPlan();
  }

  clearFilter(): void {
    this.filterDate = '';
    this.searchName = '';
    this.loadReservations();
  }

  loadAvailableTablesForForm(): void {
    if (!this.form.reservationDateTime) {
      this.availableTablesForForm.set([]);
      return;
    }
    this.reservationService
      .getAvailableTables(this.form.reservationDateTime, this.form.partySize)
      .subscribe(data => {
        if (this.editingTable && !data.some(t => t.id === this.editingTable!.id)) {
          data = [this.editingTable, ...data];
        }
        this.availableTablesForForm.set(data);
      });
  }

  loadFloorPlan(): void {
    this.reservationService.getAvailableTables(this.floorDateTime, 1)
      .subscribe(data => this.availableTableIds.set(new Set(data.map(t => t.id))));
  }

  isAvailable(table: Table): boolean {
    return this.availableTableIds().has(table.id);
  }

  createReservation(): void {
    this.errorMessage.set('');
    this.successMessage.set('');
    const wasEditing = this.editingId() !== null;
    const request$ = this.editingId() === null
      ? this.reservationService.createReservation(this.form)
      : this.reservationService.updateReservation(this.editingId()!, this.form);
    request$.subscribe({
      next: () => {
        this.successMessage.set(wasEditing ? 'Reservation updated' : 'Reservation created');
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
    this.editingTable = reservation.table;
    this.form = {
      guestName: reservation.guestName,
      guestEmail: reservation.guestEmail,
      partySize: reservation.partySize,
      reservationDateTime: reservation.reservationDateTime.slice(0, 16),
      tableId: reservation.table?.id ?? null
    };
    this.loadAvailableTablesForForm();
  }

  cancelEdit(): void {
    this.editingId.set(null);
    this.editingTable = null;
    this.form = { guestName: '', guestEmail: '', partySize: 2, reservationDateTime: '', tableId: null };
    this.availableTablesForForm.set([]);
  }

  cancelReservation(id: number): void {
    if (!confirm('Cancel this reservation?')) {
      return;
    }
    this.reservationService.cancelReservation(id).subscribe({
      next: () => {
        this.successMessage.set('Reservation cancelled');
        this.loadReservations();
      },
      error: (err) => {
        this.errorMessage.set(err.error?.message ?? 'Something went wrong');
      }
    });
  }

  visibleReservations(): Reservation[] {
    return this.showCancelled
      ? this.reservations()
      : this.reservations().filter(r => r.status === 'CONFIRMED' || r.status === 'ARRIVED');
  }

  setStatus(id: number, status: string): void {
    this.reservationService.updateReservationStatus(id, status).subscribe({
      next: () => this.loadReservations(),
      error: (err) => {
        this.errorMessage.set(err.error?.message ?? 'Something went wrong');
      }
    });
  }
}
