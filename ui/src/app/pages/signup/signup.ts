import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router, RouterLink } from '@angular/router';

@Component({
  imports: [RouterLink],
  selector: 'app-signup',
  styleUrl: './signup.css',
  templateUrl: './signup.html',
})
export class Signup {
  private http = inject(HttpClient);
  private router = inject(Router);

  register(event: Event, firstName: string, lastName: string, email: string, password: string, confirmPassword: string) {
    event.preventDefault();

    if (password !== confirmPassword) {
      alert('Passwords do not match');
      return;
    }

    this.http.post(
      'http://localhost:8081/api/auth/register',
      {
        Email: email,
        Password: password,
        FirstName: firstName,
        LastName: lastName,
      },
    ).subscribe({
      next: () => this.router.navigateByUrl('/login'),
      error: (err) => {
        alert(err.status === 409 ? 'An account with this email already exists' : 'Registration failed');
        console.error('Registration failed', err);
      },
    });
  }
}
