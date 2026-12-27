import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';
import { Auth } from '../../service/auth/auth';

@Component({
  imports: [RouterLink],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})

export class Login {
  private http = inject(HttpClient);
  private router = inject(Router);
  private auth = inject(Auth);



  login(event: Event, email: string, password: string) {
    event.preventDefault();
    this.http.post<{ accessToken: string }>('http://localhost:8081/api/auth/login', { Email: email, Password: password })
      .subscribe({
        next: res => {  this.auth.token.set(res.accessToken); 
                        this.router.navigateByUrl('/');
                      },
        error: (err) => {alert('Login failed'); console.error('Login failed', err);},
      });
  }

  google() {
    window.location.href = 'http://localhost:8080/oauth2/authorization/google';
  }
}

