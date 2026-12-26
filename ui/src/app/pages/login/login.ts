import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})

export class Login {
  private http = inject(HttpClient);
  private router = inject(Router);
  token = '';   // move to an AuthService next

  login(event: Event, email: string, password: string) {
    event.preventDefault();
    this.http.post<{ accessToken: string }>('/api/auth/login', { email, password })
      .subscribe({
        next: res => { this.token = res.accessToken; this.router.navigateByUrl('/'); },
        error: () => alert('Login failed'),
      });
  }

  google() {
    window.location.href = 'http://localhost:8081/oauth2/authorization/google';
  }
}

