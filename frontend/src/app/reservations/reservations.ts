import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  CreateReservationRequest,
  Reservation,
  ReservationService,
  Stats,
  Table
} from '../reservation.service';

type TableState = 'occupied' | 'soon' | 'available';

@Component({
  selector: 'app-reservations',
  imports: [DatePipe, FormsModule],
  templateUrl: './reservations.html',
  styleUrl: './reservations.css',
})
export class Reservations implements OnInit {
  private reservationService = inject(ReservationService);

  reservations = signal<Reservation[]>([]);
  floorReservations = signal<Reservation[]>([]);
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
    this.reservationService.getTables()
      .subscribe(data => this.tables.set(data));
    this.loadReservations();
  }

  loadReservations(): void {
    this.reservationService
      .getReservations(this.filterDate || undefined, this.searchName || undefined)
      .subscribe(data => this.reservations.set(data));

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

    if (this.floorDateTime !== this.form.reservationDateTime) {
      this.floorDateTime = this.form.reservationDateTime;
      this.loadFloorPlan();
    }

    this.reservationService
      .getAvailableTables(this.form.reservationDateTime, this.form.partySize)
      .subscribe(data => {
        if (this.editingTable && !data.some(t => t.id === this.editingTable!.id)) {
          data = [this.editingTable, ...data];
        }

        if (
          this.form.tableId !== null &&
          !data.some(t => t.id === this.form.tableId)
        ) {
          this.form.tableId = null;
        }

        this.availableTablesForForm.set(data);
      });
  }

  loadFloorPlan(): void {
    if (!this.floorDateTime) {
      return;
    }

    this.reservationService.getAvailableTables(this.floorDateTime, 1)
      .subscribe(data => {
        this.availableTableIds.set(new Set(data.map(t => t.id)));
      });

    const floorDate = this.floorDateTime.slice(0, 10);
    this.reservationService.getReservations(floorDate)
      .subscribe(data => this.floorReservations.set(data));

    this.reservationService.getStats(this.filterDate || floorDate)
      .subscribe(data => this.stats.set(data));
  }

  isAvailable(table: Table): boolean {
    return this.availableTableIds().has(table.id);
  }

  private floorTime(): number {
    return new Date(this.floorDateTime).getTime();
  }

  private activeFloorReservations(table: Table): Reservation[] {
    return this.floorReservations()
      .filter(reservation =>
        reservation.table?.id === table.id &&
        (reservation.status === 'CONFIRMED' || reservation.status === 'ARRIVED')
      )
      .sort((a, b) =>
        new Date(a.reservationDateTime).getTime() -
        new Date(b.reservationDateTime).getTime()
      );
  }

  private overlappingReservation(table: Table): Reservation | undefined {
    const floorTime = this.floorTime();
    const twoHours = 2 * 60 * 60 * 1000;

    return this.activeFloorReservations(table).find(reservation => {
      const start = new Date(reservation.reservationDateTime).getTime();
      return start <= floorTime && floorTime < start + twoHours;
    });
  }

  private nextReservation(table: Table): Reservation | undefined {
    const floorTime = this.floorTime();
    const oneHour = 60 * 60 * 1000;

    return this.activeFloorReservations(table).find(reservation => {
      const start = new Date(reservation.reservationDateTime).getTime();
      return start > floorTime && start <= floorTime + oneHour;
    });
  }

  tableState(table: Table): TableState {
    if (this.overlappingReservation(table)) {
      return 'occupied';
    }
    if (this.nextReservation(table)) {
      return 'soon';
    }
    return 'available';
  }

  isTooSmall(table: Table): boolean {
    return table.capacity < this.form.partySize;
  }

  canSelectTable(table: Table): boolean {
    return !this.isTooSmall(table) &&
      (this.isAvailable(table) || this.editingTable?.id === table.id);
  }

  isSelected(table: Table): boolean {
    return this.form.tableId === table.id &&
      this.form.reservationDateTime === this.floorDateTime;
  }

  selectTable(table: Table): void {
    if (!this.canSelectTable(table)) {
      return;
    }

    this.errorMessage.set('');
    this.form.reservationDateTime = this.floorDateTime;
    this.form.tableId = table.id;
    this.successMessage.set(
      `Table ${table.tableNumber} selected — complete the booking below`
    );
    this.loadAvailableTablesForForm();
  }

  isRoundTable(table: Table): boolean {
    return table.location === 'BAR' || table.capacity <= 2;
  }

  isWideTable(table: Table): boolean {
    return table.capacity >= 6;
  }

  tableStatusLabel(table: Table): string {
    if (this.isTooSmall(table)) {
      return 'Too small';
    }

    const overlapping = this.overlappingReservation(table);
    if (overlapping) {
      return overlapping.status === 'ARRIVED' ? 'Seated' : 'Booked';
    }

    if (this.nextReservation(table)) {
      return 'Arriving soon';
    }

    return 'Free';
  }

  tableDetail(table: Table): string {
    const reservation =
      this.overlappingReservation(table) ?? this.nextReservation(table);

    if (!reservation) {
      return table.location;
    }

    const guests = reservation.partySize === 1
      ? '1 guest'
      : `${reservation.partySize} guests`;
    const time = reservation.reservationDateTime.slice(11, 16);

    return `${guests} · ${time}`;
  }

  selectedTableLabel(): string {
    const table = this.tables().find(t => t.id === this.form.tableId);
    return table
      ? `${table.tableNumber} · ${table.capacity} seats · ${table.location}`
      : 'No table selected';
  }

  statusLabel(status: string): string {
    const labels: Record<string, string> = {
      CONFIRMED: 'Confirmed',
      ARRIVED: 'Arrived',
      COMPLETED: 'Completed',
      CANCELLED: 'Cancelled',
      NO_SHOW: 'No-show'
    };
    return labels[status] ?? status;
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
        this.successMessage.set(
          wasEditing ? 'Reservation updated' : 'Reservation created'
        );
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
    this.form = {
      guestName: '',
      guestEmail: '',
      partySize: 2,
      reservationDateTime: '',
      tableId: null
    };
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
      : this.reservations().filter(
        r => r.status === 'CONFIRMED' || r.status === 'ARRIVED'
      );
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
