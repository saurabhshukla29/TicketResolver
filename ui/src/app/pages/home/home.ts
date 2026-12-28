import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Sidebar } from '../../layout/sidebar/sidebar';
import { HttpClient } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { Auth } from '../../service/auth/auth';
import { Ticket } from '../tickets/tickets';

interface TicketSummary {
  total: number;
  open: number;
  pending: number;
  resolved: number;
}

@Component({
  imports: [RouterLink, Sidebar, DatePipe],
  selector: 'app-home',
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {
  private http = inject(HttpClient);
  auth = inject(Auth);
  summary = signal<TicketSummary | null>(null);
  tickets = signal<Ticket[]>([]);

  constructor() {
    this.auth.loadCurrentUser().subscribe();
    this.http.get<TicketSummary>('/api/tickets/summary').subscribe({
      next: summary => this.summary.set(summary),
    });
    this.http.get<Ticket[]>('/api/tickets').subscribe({
      next: tickets => this.tickets.set(tickets),
    });
  }
}
