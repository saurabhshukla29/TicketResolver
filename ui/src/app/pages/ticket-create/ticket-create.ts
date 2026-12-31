import { Component, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Sidebar } from '../../layout/sidebar/sidebar';
import { RouterLink } from '@angular/router';
import { catchError, filter, switchMap, take, timeout, timer } from 'rxjs';
import { of } from 'rxjs';

interface CreatedTicket {
  ticketId: number;
}

interface TicketMessage {
  sender: string;
  text: string;
}

@Component({
  imports: [RouterLink, Sidebar],
  selector: 'app-ticket-create',
  styleUrl: './ticket-create.css',
  templateUrl: './ticket-create.html',
})
export class TicketCreate {
  private http = inject(HttpClient);
  categories = signal<string[]>([]);
  priorities = signal<string[]>([]);
  submitting = signal(false);
  aiStatus = signal<'IDLE' | 'ANALYZING' | 'ANSWERED' | 'TIMEOUT' | 'ERROR'>('IDLE');
  aiReply = signal('');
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
    this.submitting.set(true);
    this.aiStatus.set('IDLE');
    this.aiReply.set('');
    this.http.post<CreatedTicket>('/api/tickets', { title, category, priority, description })
      .subscribe({
      next: ticket => {
        this.submitting.set(false);
        this.aiStatus.set('ANALYZING');
        timer(0, 1000).pipe(
          switchMap(() => this.http.get<TicketMessage[]>(`/api/tickets/${ticket.ticketId}/messages`)),
          filter(messages => messages.some(message => message.sender === 'AI')),
          take(1),
          timeout(12000),
          catchError(() => {
            this.aiStatus.set('TIMEOUT');
            return of([]);
          }),
        ).subscribe(messages => {
          const reply = messages.find(message => message.sender === 'AI')?.text;
          if (reply) {
            this.aiReply.set(reply);
            this.aiStatus.set('ANSWERED');
          }
        });
      },
      error: () => {
        this.submitting.set(false);
        this.aiStatus.set('ERROR');
      },
    });
  }
}
