import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Reservation, ReservationService } from './reservation.service';

@Component({
  selector: 'app-root',
  imports: [DatePipe],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  private reservationService = inject(ReservationService);
  reservations = signal<Reservation[]>([]);

  ngOnInit(): void {
    this.reservationService.getReservations()
      .subscribe(data => this.reservations.set(data));
  }
}
