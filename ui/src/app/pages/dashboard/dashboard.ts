import { Component, inject, signal } from '@angular/core';
import { Sidebar } from '../../layout/sidebar/sidebar';
import { HttpClient } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { Ticket } from '../tickets/tickets';

interface TicketSummary {
  total: number;
  open: number;
  pending: number;
  resolved: number;
}

@Component({
  imports: [Sidebar, DatePipe],
  selector: 'app-dashboard',
  styleUrl: './dashboard.css',
  templateUrl: './dashboard.html',
})
export class Dashboard {
  private http = inject(HttpClient);
  summary = signal<TicketSummary | null>(null);
  tickets = signal<Ticket[]>([]);

  constructor() {
    this.http.get<TicketSummary>('/api/tickets/summary').subscribe({
      next: summary => this.summary.set(summary),
    });
    this.http.get<Ticket[]>('/api/tickets').subscribe({
      next: tickets => this.tickets.set(tickets.slice(0, 5)),
    });
  }
}
