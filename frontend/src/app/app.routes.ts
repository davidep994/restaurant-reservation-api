import { Routes } from '@angular/router';
import { Reservations } from './reservations/reservations';
import { Tables } from './tables/tables';

export const routes: Routes = [
  { path: '', component: Reservations },
  { path: 'tables', component: Tables }
];
