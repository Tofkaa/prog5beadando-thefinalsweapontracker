import {HttpErrorResponse} from '@angular/common/http';
import {Component, input, signal} from '@angular/core';
import {Router, RouterLink} from '@angular/router';
import {finalize} from 'rxjs';
import {Comparison} from '../../core/model/equipment.model';
import {AccountService} from '../../core/services/account.service';
import {SavedComparisonService} from '../../core/services/saved-comparison.service';

@Component({
  selector: 'app-save-comparison',
  imports: [RouterLink],
  template: `
    <section class="save-comparison" aria-label="Save comparison">
      @if (saved()) {
        <p role="status">Comparison saved. <a routerLink="/saved">View saved comparisons</a></p>
      } @else if (account.session() && !signedOut()) {
        <form class="saved-form" (submit)="submit($event, name.value)">
          <label>Comparison name <input #name maxlength="80" required></label>
          <button type="submit" [disabled]="busy()">Save comparison</button>
        </form>
        @if (error()) {
          <p role="alert">{{ error() }}</p>
        }
      } @else {
        <p><a routerLink="/login" [queryParams]="{returnTo: router.url}">Sign in</a> to save this comparison.</p>
      }
    </section>
  `,
})
export class SaveComparisonComponent {
  readonly pair = input.required<Comparison>();
  readonly saved = signal(false);
  readonly signedOut = signal(false);
  readonly busy = signal(false);
  readonly error = signal('');

  constructor(readonly account: AccountService, readonly router: Router,
              private readonly savedComparisons: SavedComparisonService) {}

  submit(event: Event, name: string): void {
    event.preventDefault();
    if (this.busy()) {
      return;
    }
    if (!name.trim()) {
      this.error.set('Enter a name for the comparison.');
      return;
    }

    const {first, second} = this.pair();
    this.error.set('');
    this.busy.set(true);
    this.savedComparisons.save(name, first.id, second.id)
      .pipe(finalize(() => this.busy.set(false)))
      .subscribe({
        next: () => this.saved.set(true),
        error: (response: HttpErrorResponse) => {
          if (response.status === 401) {
            this.signedOut.set(true);
          } else {
            this.error.set(response.error?.detail ?? 'The comparison could not be saved.');
          }
        },
      });
  }
}
