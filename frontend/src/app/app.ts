import {Component} from '@angular/core';
import {RouterLink, RouterOutlet} from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterOutlet],
  template: `
    <header>
      <a routerLink="/weapons">THE FINALS <span>Weapon Tracker</span></a>
    </header>
    <main>
      <router-outlet></router-outlet>
    </main>
  `,
})
export class App {}
