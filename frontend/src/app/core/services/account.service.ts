import {HttpClient, HttpErrorResponse, HttpParams} from '@angular/common/http';
import {Injectable, signal} from '@angular/core';
import {Observable, retry, switchMap, tap, throwError, timer} from 'rxjs';

interface Session {
  username: string;
  role: 'USER' | 'ADMIN';
}

@Injectable({providedIn: 'root'})
export class AccountService {
  private readonly current = signal<Session | null>(null);
  private readonly checkFailed = signal(false);
  readonly session = this.current.asReadonly();
  readonly sessionCheckFailed = this.checkFailed.asReadonly();

  constructor(private readonly http: HttpClient) {}

  refresh(): Observable<Session | null> {
    return this.http.get<Session | null>('/api/auth/session').pipe(
      retry({
        count: 2,
        delay: (error: HttpErrorResponse, attempt) => [0, 502, 503, 504].includes(error.status)
          ? timer(attempt * 500)
          : throwError(() => error),
      }),
      tap({
        next: session => {
          this.current.set(session);
          this.checkFailed.set(false);
        },
        error: () => this.checkFailed.set(true),
      }),
    );
  }

  register(username: string, password: string): Observable<void> {
    return this.refresh().pipe(
      switchMap(() => this.http.post<void>('/api/auth/register', {username, password})),
    );
  }

  login(username: string, password: string): Observable<Session | null> {
    const form = new HttpParams().set('username', username).set('password', password);
    return this.refresh().pipe(
      switchMap(() => this.http.post<void>('/api/auth/login', form)),
      switchMap(() => this.refresh()),
    );
  }

  logout(): Observable<Session | null> {
    return this.refresh().pipe(
      switchMap(() => this.http.post<void>('/api/auth/logout', null)),
      tap(() => this.current.set(null)),
      switchMap(() => this.refresh()),
    );
  }
}
