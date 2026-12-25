import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ReservationService, Table } from '../reservation.service';

@Component({
  selector: 'app-tables',
  imports: [FormsModule],
  templateUrl: './tables.html',
  styleUrl: './tables.css'
})
export class Tables implements OnInit {
  private reservationService = inject(ReservationService);
  tables = signal<Table[]>([]);
  errorMessage = signal('');
  editingId = signal<number | null>(null);
  tableForm = { tableNumber: '', capacity: 2, location: '' };

  ngOnInit(): void {
    this.loadTables();
  }

  loadTables(): void {
    this.reservationService.getTables()
      .subscribe(data => this.tables.set(data));
  }

  saveTable(): void {
    this.errorMessage.set('');
    const request$ = this.editingId() === null
      ? this.reservationService.createTable(this.tableForm)
      : this.reservationService.updateTable(this.editingId()!, this.tableForm);
    request$.subscribe({
      next: () => {
        this.cancelEdit();
        this.loadTables();
      },
      error: (err) => {
        this.errorMessage.set(err.error?.message ?? 'Something went wrong');
      }
    });
  }

  startEdit(table: Table): void {
    this.editingId.set(table.id);
    this.tableForm = {
      tableNumber: table.tableNumber,
      capacity: table.capacity,
      location: table.location
    };
  }

  cancelEdit(): void {
    this.editingId.set(null);
    this.tableForm = { tableNumber: '', capacity: 2, location: '' };
  }

  deleteTable(id: number): void {
    this.errorMessage.set('');
    this.reservationService.deleteTable(id).subscribe({
      next: () => this.loadTables(),
      error: (err) => {
        this.errorMessage.set(err.error?.message ?? 'Something went wrong');
      }
    });
  }
}
