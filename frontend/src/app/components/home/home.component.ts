import {Component} from '@angular/core';
import {RouterLink} from '@angular/router';

@Component({
  selector: 'app-home',
  imports: [RouterLink],
  template: `
    <div class="home-intro">
      <h1>Equipment catalog</h1>
      <p>Choose two items to compare their in-game stats.</p>
    </div>
    <div class="home-catalogs">
      <a routerLink="/weapons">Weapons <span aria-hidden="true">→</span></a>
      <a routerLink="/gadgets">Gadgets &amp; Specializations <span aria-hidden="true">→</span></a>
      <a routerLink="/patch-notes">Patch Notes <span aria-hidden="true">→</span></a>
    </div>
  `,
})
export class HomeComponent {}
