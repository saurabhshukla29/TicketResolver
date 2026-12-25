import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { Tickets } from './pages/tickets/tickets';
import { TicketCreate } from './pages/ticket-create/ticket-create';
import { Dashboard } from './pages/dashboard/dashboard';
import { Login } from './pages/login/login';

export const routes: Routes = [
  { path: '', component: Home },
  { path: 'tickets', component: Tickets },
  { path: 'tickets/new', component: TicketCreate },
  { path: 'dashboard', component: Dashboard },
  { path: 'login', component: Login },
  { path: '**', redirectTo: '' },
];
