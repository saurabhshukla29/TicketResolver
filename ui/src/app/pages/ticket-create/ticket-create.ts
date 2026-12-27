import { Component, inject } from '@angular/core';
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

  submitTicket(event: Event, title: string, category: string, priority: string, description: string) {
    event.preventDefault();
    this.http.post('/api/tickets', { title, category, priority, description })
      .subscribe({
      next: () => this.router.navigateByUrl('/tickets'),
      error: () => alert('Could not create ticket'),
    });
  }
}
