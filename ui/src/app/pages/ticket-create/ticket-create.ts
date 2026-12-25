import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Sidebar } from '../../layout/sidebar/sidebar';

@Component({
  imports: [RouterLink, Sidebar],
  selector: 'app-ticket-create',
  styleUrl: './ticket-create.css',
  templateUrl: './ticket-create.html',
})
export class TicketCreate {}
