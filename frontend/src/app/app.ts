import {Component} from '@angular/core';
import {RouterLink, RouterLinkActive, RouterOutlet} from '@angular/router';
import {ViewModeService} from './core/services/view-mode.service';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <header>
      <div class="app-header">
        <a class="brand" routerLink="/">THE FINALS <span>Weapon Tracker</span></a>
        <nav aria-label="Catalogs">
          <a routerLink="/weapons" routerLinkActive="current" ariaCurrentWhenActive="page">Weapons</a>
          <a routerLink="/gadgets" routerLinkActive="current" ariaCurrentWhenActive="page">Gadgets</a>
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
      <router-outlet></router-outlet>
    </main>
  `,
})
export class App {
  constructor(readonly viewMode: ViewModeService) {}
}
