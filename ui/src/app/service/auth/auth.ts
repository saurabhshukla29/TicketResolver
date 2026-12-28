import { inject, Injectable, signal } from '@angular/core';
import { HttpClient, HttpInterceptorFn } from '@angular/common/http';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, finalize, map, Observable, shareReplay, switchMap, tap, throwError } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class Auth {
  private http = inject(HttpClient);
  private router = inject(Router);
  readonly token = signal('');
  readonly currentUser = signal<{ firstName?: string; lastName?: string; email?: string } | null>(null);
  private pending?: Observable<string>;

  refresh() {
    // parallel requests share one refresh call
    return this.pending ??= this.http.post<{ accessToken: string }>('/api/auth/refresh', {}).pipe(
      map(res => res.accessToken),
      tap(token => this.token.set(token)),
      finalize(() => (this.pending = undefined)),
      shareReplay(1),
    );
  }

  logout() {
    this.http.post('/api/auth/logout', {}).subscribe(() => {
      this.token.set('');
      this.currentUser.set(null);
      this.router.navigateByUrl('/login');
    });
  }

  loadCurrentUser() {
    return this.http.get<{ firstName?: string; lastName?: string; email?: string }>('/api/users/me').pipe(
      tap(user => this.currentUser.set(user)),
    );
  }
}

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (req.url.startsWith('/api/auth/')) return next(req);
  const auth = inject(Auth);
  const router = inject(Router);
  const send = (token: string) =>
    next(req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }));

  return send(auth.token()).pipe(
    catchError(err => {
      if (err.status !== 401) return throwError(() => err);
      return auth.refresh().pipe(
        catchError(e => { router.navigateByUrl('/login'); return throwError(() => e); }),
        switchMap(send),
      );
    }),
  );
};

export const authGuard: CanActivateFn = () =>
  inject(Auth).token() ? true : inject(Router).parseUrl('/login');