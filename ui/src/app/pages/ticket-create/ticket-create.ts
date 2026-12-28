import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Sidebar } from '../../layout/sidebar/sidebar';
import { Router, RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink, Sidebar],
  selector: 'app-ticket-create',
  styleUrl: './ticket-create.css',
  templateUrl: './ticket-create.html',
})
export class TicketCreate {
  private http = inject(HttpClient);
  private router = inject(Router);
  categories = signal<string[]>([]);
  priorities = signal<string[]>([]);
  priorityLabels: Record<string, string> = {
    LOW: 'Low',
    MEDIUM: 'Medium',
    HIGH: 'High'
  };
  categoryLabels: Record<string, string> = {
    BOOKING: 'Booking',
    PNR_STATUS: 'PNR status',
    CANCELLATION: 'Cancellation',
    REFUND: 'Refund',
    PAYMENT: 'Payment',
    ACCOUNT: 'Account',
    TRAIN_SERVICE: 'Train service',
    OTHER: 'Other',
  };

  constructor() {
    this.http.get<string[]>('/api/tickets/categories').subscribe({
      next: categories => this.categories.set(categories),
    });
    this.http.get<string[]>('/api/tickets/priorities').subscribe({
      next: priorities => this.priorities.set(priorities),
    });
  }

  submitTicket(event: Event, title: string, category: string, priority: string, description: string) {
    event.preventDefault();
    this.http.post('/api/tickets', { title, category, priority, description })
      .subscribe({
      next: () => this.router.navigateByUrl('/tickets'),
      error: () => alert('Could not create ticket'),
    });
  }
}
