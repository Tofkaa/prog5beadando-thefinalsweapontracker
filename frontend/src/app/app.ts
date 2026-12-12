import {Component, OnInit, signal} from '@angular/core';
import {Router, RouterLink, RouterLinkActive, RouterOutlet} from '@angular/router';
import {catchError, EMPTY, finalize} from 'rxjs';
import {AccountService} from './core/services/account.service';
import {ViewModeService} from './core/services/view-mode.service';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <header>
      <div class="app-header">
        <a class="brand" routerLink="/">THE FINALS <span>Weapon Tracker</span></a>
        <div class="account-nav">
          @if (account.session(); as session) {
            <a routerLink="/saved" routerLinkActive="current" ariaCurrentWhenActive="page">Saved comparisons</a>
            @if (session.role === 'ADMIN') {
              <a routerLink="/admin" routerLinkActive="current" [routerLinkActiveOptions]="{exact: true}"
                 ariaCurrentWhenActive="page">Manage catalog</a>
              <a routerLink="/admin/patch-notes" routerLinkActive="current"
                 ariaCurrentWhenActive="page">Manage patch notes</a>
            }
            <span>{{ session.username }}</span>
            <button type="button" class="account-link" [disabled]="signingOut()"
                    (click)="signOut()">Sign out</button>
          } @else {
            <a routerLink="/login">Sign in</a>
          }
        </div>
        <nav aria-label="Main navigation">
          <a routerLink="/weapons" routerLinkActive="current" ariaCurrentWhenActive="page">Weapons</a>
          <a routerLink="/gadgets" routerLinkActive="current" ariaCurrentWhenActive="location">Gadgets &amp; Specializations</a>
          <a routerLink="/patch-notes" routerLinkActive="current" ariaCurrentWhenActive="page">Patch Notes</a>
        </nav>
        <div class="view-switch" role="group" aria-label="View mode">
          <button type="button" [attr.aria-pressed]="viewMode.mode() === 'casual'"
                  (click)="viewMode.setMode('casual')">Casual</button>
          <button type="button" [attr.aria-pressed]="viewMode.mode() === 'hardcore'"
                  (click)="viewMode.setMode('hardcore')">Hardcore</button>
        </div>
      </div>
    </header>
    <main>
      @if (account.sessionCheckFailed()) {
        <p role="alert">The current session could not be checked.</p>
        <button type="button" [disabled]="checkingSession()" (click)="checkSession()">Retry session check</button>
      }
      @if (accountError()) {
        <p role="alert">{{ accountError() }}</p>
      }
      <router-outlet></router-outlet>
    </main>
  `,
})
export class App implements OnInit {
  readonly accountError = signal('');
  readonly checkingSession = signal(false);
  readonly signingOut = signal(false);

  constructor(readonly viewMode: ViewModeService, readonly account: AccountService, private readonly router: Router) {}

  ngOnInit(): void {
    this.checkSession();
  }

  checkSession(): void {
    this.checkingSession.set(true);
    this.account.refresh().pipe(
      catchError(() => EMPTY),
      finalize(() => this.checkingSession.set(false)),
    ).subscribe();
  }

  signOut(): void {
    this.accountError.set('');
    this.signingOut.set(true);
    this.account.logout().pipe(finalize(() => this.signingOut.set(false))).subscribe({
      next: () => void this.router.navigateByUrl('/'),
      error: () => this.accountError.set('Sign out could not be completed.'),
    });
  }
}
