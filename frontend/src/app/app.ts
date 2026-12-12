import {Component, OnInit, signal} from '@angular/core';
import {Router, RouterLink, RouterLinkActive, RouterOutlet} from '@angular/router';
import {finalize} from 'rxjs';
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
              <a routerLink="/admin" routerLinkActive="current" ariaCurrentWhenActive="page">Manage catalog</a>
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
      @if (accountError()) {
        <p role="alert">{{ accountError() }}</p>
      }
      <router-outlet></router-outlet>
    </main>
  `,
})
export class App implements OnInit {
  readonly accountError = signal('');
  readonly signingOut = signal(false);

  constructor(readonly viewMode: ViewModeService, readonly account: AccountService, private readonly router: Router) {}

  ngOnInit(): void {
    this.account.refresh().subscribe({
      error: () => this.accountError.set('The current session could not be checked.'),
    });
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
