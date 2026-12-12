import {HttpErrorResponse} from '@angular/common/http';
import {Component, OnInit, signal} from '@angular/core';
import {RouterLink} from '@angular/router';
import {finalize, Observable} from 'rxjs';
import {SavedComparisonService, SavedComparisonSummary} from '../../core/services/saved-comparison.service';

@Component({
  selector: 'app-saved-comparisons',
  imports: [RouterLink],
  templateUrl: './saved-comparisons.component.html',
})
export class SavedComparisonsComponent implements OnInit {
  readonly items = signal<SavedComparisonSummary[] | null>(null);
  readonly signedOut = signal(false);
  readonly error = signal('');
  readonly busy = signal(false);
  readonly action = signal<{id: number; type: 'rename' | 'delete'} | null>(null);

  constructor(private readonly savedComparisons: SavedComparisonService) {}

  ngOnInit(): void {
    this.savedComparisons.list().subscribe({
      next: items => this.items.set(items),
      error: (response: HttpErrorResponse) => this.handleError(response),
    });
  }

  rename(event: Event, id: number, name: string): void {
    event.preventDefault();
    const trimmed = name.trim();
    if (!trimmed) {
      this.error.set('Enter a name for the comparison.');
      return;
    }

    this.change(this.savedComparisons.rename(id, trimmed), () =>
      this.items.update(items => items?.map(item => item.id === id ? {...item, name: trimmed} : item) ?? []));
  }

  delete(id: number): void {
    this.change(this.savedComparisons.delete(id), () =>
      this.items.update(items => items?.filter(item => item.id !== id) ?? []));
  }

  private change(request: Observable<void>, update: () => void): void {
    if (this.busy()) {
      return;
    }
    this.error.set('');
    this.busy.set(true);
    request.pipe(finalize(() => this.busy.set(false))).subscribe({
      next: () => {
        update();
        this.action.set(null);
      },
      error: (response: HttpErrorResponse) => this.handleError(response),
    });
  }

  private handleError(response: HttpErrorResponse): void {
    if (response.status === 401) {
      this.signedOut.set(true);
      return;
    }
    this.error.set(response.error?.detail ?? 'The request could not be completed.');
  }
}
