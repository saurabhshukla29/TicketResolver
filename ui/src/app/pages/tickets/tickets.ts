import { Component, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Sidebar } from '../../layout/sidebar/sidebar';
import { HttpClient } from '@angular/common/http';
import { DatePipe } from '@angular/common';
import { error } from 'console';

@Component({
  imports: [RouterLink, Sidebar, DatePipe],
  selector: 'app-tickets',
  styleUrl: './tickets.css',
  templateUrl: './tickets.html',
})
export class Tickets {
  tickets = signal<any[]>([]);

  constructor() {
    inject(HttpClient).get<any[]>('/api/tickets')
      .subscribe(list => this.tickets.set(list),
        error => console.error('Failed to fetch tickets', error));
  }
}
