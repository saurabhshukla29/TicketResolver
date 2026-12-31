import { Routes } from '@angular/router';
import { Home } from './pages/home/home';
import { Tickets } from './pages/tickets/tickets';
import { TicketCreate } from './pages/ticket-create/ticket-create';
import { Dashboard } from './pages/dashboard/dashboard';
import { Login } from './pages/login/login';
import { Signup } from './pages/signup/signup';
import { TicketChat } from './pages/ticket-chat/ticket-chat';
import { authGuard } from './service/auth/auth';

export const routes: Routes = [
  { path: '', component: Home, canActivate: [authGuard]  },
  { path: 'tickets', component: Tickets, canActivate: [authGuard] },
  { path: 'tickets/new', component: TicketCreate, canActivate: [authGuard] },
  { path: 'tickets/:id/chat', component: TicketChat, canActivate: [authGuard] },
  { path: 'dashboard', component: Dashboard, canActivate: [authGuard] },
  { path: 'login', component: Login },
  { path: 'signup', component: Signup },
  { path: '**', redirectTo: '' },
];
