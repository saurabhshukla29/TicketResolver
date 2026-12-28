import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Sidebar } from '../../layout/sidebar/sidebar';
import { HttpClient } from '@angular/common/http';
import { DatePipe } from '@angular/common';

export interface Ticket {
  ticketId: number;
  title: string;
  description: string;
  category: string;
  priority: string;
  status: string;
  crDate: string;
  lastModDate: string;
}

@Component({
  imports: [RouterLink, Sidebar, DatePipe],
  selector: 'app-tickets',
  styleUrl: './tickets.css',
  templateUrl: './tickets.html',
})
export class Tickets {
  tickets = signal<Ticket[]>([]);
  selectedStatus = signal('ALL');

  constructor() {
    inject(HttpClient).get<Ticket[]>('/api/tickets').subscribe({
      next: list => this.tickets.set(list),
      error: error => console.error('Failed to fetch tickets', error),
    });
  }

  count(status: string) {
    return status === 'ALL'
      ? this.tickets().length
      : this.tickets().filter(ticket => ticket.status === status).length;
  }

  filteredTickets() {
    return this.selectedStatus() === 'ALL'
      ? this.tickets()
      : this.tickets().filter(ticket => ticket.status === this.selectedStatus());
  }
}
