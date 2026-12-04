import {Injectable, signal} from '@angular/core';

export type ViewMode = 'casual' | 'hardcore';

const viewModeKey = 'finals-tracker.view-mode';

@Injectable({
  providedIn: 'root',
})
export class ViewModeService {
  private readonly selectedMode = signal<ViewMode>(this.loadMode());
  readonly mode = this.selectedMode.asReadonly();

  setMode(mode: ViewMode): void {
    this.selectedMode.set(mode);
    try {
      localStorage.setItem(viewModeKey, mode);
    } catch {
      // The view can still change if the browser blocks storage.
    }
  }

  private loadMode(): ViewMode {
    try {
      return localStorage.getItem(viewModeKey) === 'hardcore' ? 'hardcore' : 'casual';
    } catch {
      return 'casual';
    }
  }
}
