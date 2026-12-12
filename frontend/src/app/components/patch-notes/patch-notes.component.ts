import {TitleCasePipe} from '@angular/common';
import {Component, computed, inject, linkedSignal, signal} from '@angular/core';
import {toSignal} from '@angular/core/rxjs-interop';
import {ActivatedRoute, RouterLink} from '@angular/router';
import {catchError, of} from 'rxjs';
import {patchStatLabel} from '../../core/model/patch-notes';
import {PatchNotesService} from '../../core/services/patch-notes.service';

@Component({
  selector: 'app-patch-notes',
  imports: [RouterLink, TitleCasePipe],
  templateUrl: './patch-notes.component.html',
  styleUrl: './patch-notes.component.css',
})
export class PatchNotesComponent {
  private readonly params = toSignal(inject(ActivatedRoute).queryParamMap);
  protected readonly patches = toSignal(inject(PatchNotesService).list().pipe(
    catchError(() => of(null)),
  ));
  protected readonly statLabel = patchStatLabel;
  protected readonly query = linkedSignal(() => this.params()?.get('q') ?? '');
  protected readonly equipmentId = computed(() => Number(this.params()?.get('itemId')) || null);
  protected readonly equipmentName = computed(() => this.patches()
    ?.flatMap(patch => patch.changes)
    .find(change => change.equipmentId === this.equipmentId())
    ?.item);
  protected readonly direction = signal('');
  protected readonly notes = computed(() => {
    const query = this.query().trim().toLowerCase();
    const direction = this.direction();
    const equipmentId = this.equipmentId();
    const matches = (text: string) => text.toLowerCase().includes(query);

    return (this.patches() ?? []).flatMap(note => {
      const displayDate = note.date.replaceAll('-', '.');
      const patchMatches = [
        `Update ${note.version}`, note.date, displayDate, note.summary,
      ].some(matches);

      const changes = note.changes.filter(change => {
        if ((equipmentId !== null && change.equipmentId !== equipmentId)
          || (direction && change.direction !== direction)) {
          return false;
        }

        return patchMatches || [
          change.item, change.summary, change.direction,
          ...change.stats.map(stat => patchStatLabel(stat.field)),
        ].some(matches);
      });

      const showPatchSummary = patchMatches && !direction && equipmentId === null;
      return changes.length || showPatchSummary ? [{...note, displayDate, changes}] : [];
    });
  });
}
