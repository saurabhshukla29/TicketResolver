import { Component, DestroyRef, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { DatePipe } from '@angular/common';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { firstValueFrom, interval, startWith, switchMap } from 'rxjs';
import { Auth } from '../../service/auth/auth';

interface TicketMessage {
  id: number;
  ticketId: number;
  sender: 'CUSTOMER' | 'AI' | 'AGENT';
  text: string;
  createdAt: string;
}

interface Ticket {
  ticketId: number;
  title: string;
  category: string;
  priority: string;
  status: string;
}

interface DailyMessageLimit {
  limit: number;
  sent: number;
  remaining: number;
}

@Component({
  selector: 'app-ticket-chat',
  imports: [RouterLink, DatePipe],
  templateUrl: './ticket-chat.html',
  styleUrl: './ticket-chat.css',
})
export class TicketChat {
  private http = inject(HttpClient);
  private router = inject(Router);
  private destroyRef = inject(DestroyRef);
  private id = inject(ActivatedRoute).snapshot.paramMap.get('id');
  private url = `/api/tickets/${this.id}`;
  messages = signal<TicketMessage[]>([]);
  ticket = signal<Ticket | null>(null);
  loading = signal(true);
  error = signal('');
  closing = signal<'resolve' | null>(null);
  sending = signal(false);
  dailyLimit = signal<DailyMessageLimit>({ limit: 50, sent: 0, remaining: 50 });

  private auth = inject(Auth);
private abort = new AbortController();

constructor() {
  this.loadLimit();
  this.destroyRef.onDestroy(() => this.abort.abort());
  this.listen();
}

private async listen() {
  while (!this.abort.signal.aborted) {
    try {
      const res = await fetch(`${this.url}/stream`, {
        headers: { Authorization: `Bearer ${this.auth.token()}` },
        signal: this.abort.signal,
      });
      if (res.status === 401) await firstValueFrom(this.auth.refresh());
      if (res.ok && res.body) {
        const reader = res.body.pipeThrough(new TextDecoderStream()).getReader();
        while (!(await reader.read()).done) this.reload();
      }
    } catch {
      // connection dropped or page closed
    }
    await new Promise(resolve => setTimeout(resolve, 3000));
  }
}

  private reload() {
    this.loadTicket();
    this.http.get<TicketMessage[]>(`${this.url}/messages`).subscribe({
      next: list => { this.messages.set(list); this.loading.set(false); },
      error: () => { this.loading.set(false); this.error.set('Could not load ticket messages.'); },
    });
  }

  loadTicket() {
    this.http.get<Ticket>(this.url).subscribe({
      next: ticket => this.ticket.set(ticket),
      error: () => this.error.set('Could not load ticket details.'),
    });
  }

  loadLimit() {
    this.http.get<DailyMessageLimit>(`${this.url}/messages/limit`).subscribe({
      next: limit => this.dailyLimit.set(limit),
      error: () => this.error.set('Could not load the daily message limit.'),
    });
  }

  send(event: Event, input: HTMLTextAreaElement) {
    event.preventDefault();
    const text = input.value.trim();
    if (!text || this.sending() || this.dailyLimit().remaining <= 0) return;
    this.sending.set(true);
    this.error.set('');
    this.http.post<TicketMessage>(`${this.url}/messages`, { text }).subscribe({
      next: message => {
        this.messages.update(list => [...list, message]);
        input.value = '';
        this.sending.set(false);
        this.loadLimit();
      },
      error: error => {
        this.sending.set(false);
        this.error.set(error.status === 429
          ? 'You have reached the 50-message daily limit.'
          : 'Could not send your message. Please try again.');
      },
    });
  }

  senderLabel(sender: TicketMessage['sender']) {
    return sender === 'AI' ? 'AI support' : sender === 'AGENT' ? 'Support agent' : 'You';
  }

  close(action: 'resolve') {
    this.closing.set(action);
    this.error.set('');
    this.http.post(`${this.url}/${action}`, {}).subscribe({
      next: () => {
        this.router.navigateByUrl('/tickets');
      },
      error: () => {
        this.closing.set(null);
        this.error.set('Could not resolve the ticket. Please try again.');
      },
    });
  }
}