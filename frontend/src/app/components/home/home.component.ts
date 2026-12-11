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
      @for (card of cards; track card.route) {
        <a [routerLink]="card.route">
          <img #art [src]="card.art" alt="" decoding="async" referrerpolicy="no-referrer" (error)="art.hidden = true">
          <span class="home-card-label">{{ card.label }}</span>
          <span class="home-card-arrow" aria-hidden="true">→</span>
        </a>
      }
    </div>
  `,
})
export class HomeComponent {
  protected readonly cards = [
    {route: '/weapons', label: 'Weapons',
      art: 'https://images.squarespace-cdn.com/content/v1/62d66fa29e72c560f8efc020/793c0a4e-7ae5-4d70-961d-baba2671557b/Banner.png?format=750w'},
    {route: '/gadgets', label: 'Gadgets & Specializations',
      art: 'https://images.squarespace-cdn.com/content/v1/62d66fa29e72c560f8efc020/970c03e2-ddbe-424a-b586-f57b6f4c9512/S11_BANNER.jpg?format=750w'},
    {route: '/patch-notes', label: 'Patch Notes',
      art: 'https://images.squarespace-cdn.com/content/v1/62d66fa29e72c560f8efc020/a24cc367-4fd9-4d13-8c16-af2393d6baea/S12_TF_3RD_ANNIVERSARY_JACKET_INGAME_MAILBOX.jpg?format=750w'},
  ];
}
