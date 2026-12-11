import {Component, computed, inject, linkedSignal, signal} from '@angular/core';
import {toSignal} from '@angular/core/rxjs-interop';
import {ActivatedRoute, RouterLink} from '@angular/router';
import {patchNotes} from '../../core/model/patch-notes';

@Component({
  selector: 'app-patch-notes',
  imports: [RouterLink],
  templateUrl: './patch-notes.component.html',
  styleUrl: './patch-notes.component.css',
})
export class PatchNotesComponent {
  private readonly params = toSignal(inject(ActivatedRoute).queryParamMap);
  protected readonly query = linkedSignal(() => this.params()?.get('q') ?? '');
  protected readonly direction = signal('');
  protected readonly notes = computed(() => {
    const query = this.query().trim().toLowerCase();
    const direction = this.direction();
    const matches = (text: string) => text.toLowerCase().includes(query);

    return patchNotes.flatMap(note => {
      const patchMatches = [`Update ${note.version}`, note.date, note.displayDate, note.summary].some(matches);
      const changes = note.changes.filter(change =>
        (!direction || change.direction === direction)
        && (patchMatches || [change.item, change.summary, change.direction].some(matches)));
      return changes.length || (patchMatches && !direction) ? [{...note, changes}] : [];
    });
  });
}
