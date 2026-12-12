import {HttpClient, HttpParams} from '@angular/common/http';
import {Injectable, signal} from '@angular/core';
import {Observable, switchMap, tap} from 'rxjs';

interface Session {
  username: string;
  role: 'USER' | 'ADMIN';
}

@Injectable({providedIn: 'root'})
export class AccountService {
  private readonly current = signal<Session | null>(null);
  readonly session = this.current.asReadonly();

  constructor(private readonly http: HttpClient) {}

  refresh(): Observable<Session | null> {
    return this.http.get<Session | null>('/api/auth/session').pipe(
      tap(session => this.current.set(session)),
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
