import {TitleCasePipe} from '@angular/common';
import {HttpErrorResponse} from '@angular/common/http';
import {Component, inject, OnInit, signal} from '@angular/core';
import {FormArray, FormControl, FormGroup, ReactiveFormsModule, Validators} from '@angular/forms';
import {RouterLink} from '@angular/router';
import {finalize, forkJoin} from 'rxjs';
import {Equipment} from '../../core/model/equipment.model';
import {gadgetStats, StatKey, weaponStats} from '../../core/model/equipment-stats';
import {Direction, PatchChange, PatchEdit, PatchNote, patchStatLabel, PatchStatChange} from '../../core/model/patch-notes';
import {CatalogAdminService} from '../../core/services/catalog-admin.service';
import {PatchNotesService} from '../../core/services/patch-notes.service';

class StatForm extends FormGroup<{
  field: FormControl<StatKey>;
  value: FormControl<number | null>;
}> {
  constructor(field: StatKey, value: number | null, readonly recorded?: PatchStatChange) {
    super({field: new FormControl(field, {nonNullable: true}), value: new FormControl(value)});
  }
}

class ChangeForm extends FormGroup<{
  equipmentId: FormControl<number | null>;
  direction: FormControl<Direction>;
  summary: FormControl<string>;
  stats: FormArray<StatForm>;
}> {
  constructor(readonly entry?: PatchChange) {
    super({
      equipmentId: new FormControl(entry?.equipmentId ?? null),
      direction: new FormControl(entry?.direction ?? 'BUFF', {nonNullable: true}),
      summary: new FormControl(entry?.summary ?? '', {nonNullable: true, validators: [Validators.required]}),
      stats: new FormArray((entry?.stats ?? []).map(stat => new StatForm(stat.field, stat.after, stat))),
    });
  }
}

type PatchForm = FormGroup<{
  version: FormControl<string>;
  date: FormControl<string>;
  url: FormControl<string>;
  summary: FormControl<string>;
  changes: FormArray<ChangeForm>;
}>;

@Component({
  selector: 'app-patch-admin',
  imports: [ReactiveFormsModule, RouterLink, TitleCasePipe],
  templateUrl: './patch-admin.component.html',
  styleUrl: './patch-admin.component.css',
})
export class PatchAdminComponent implements OnInit {
  private readonly patchService = inject(PatchNotesService);
  private readonly catalog = inject(CatalogAdminService);
  protected readonly patches = signal<PatchNote[] | null>(null);
  protected readonly items = signal<Equipment[]>([]);
  protected readonly editor = signal<{form: PatchForm; note?: PatchNote} | null>(null);
  protected readonly statLabel = patchStatLabel;
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly error = signal('');
  protected readonly status = signal('');

  ngOnInit(): void {
    this.load();
  }

  protected begin(note?: PatchNote): void {
    this.error.set('');
    this.status.set('');
    const form: PatchForm = new FormGroup({
      version: this.required(note?.version),
      date: this.required(note?.date),
      url: this.required(note?.url),
      summary: this.required(note?.summary),
      changes: new FormArray((note?.changes ?? []).map(change => new ChangeForm(change))),
    });
    this.editor.set({note, form});
  }

  protected addChange(form: PatchForm): void {
    form.controls.changes.push(new ChangeForm());
  }

  protected chosenItem(change: ChangeForm): Equipment | undefined {
    return this.items().find(item => item.id === change.controls.equipmentId.value);
  }

  protected fields(item: Equipment) {
    return item.type === 'WEAPON' ? weaponStats : gadgetStats;
  }

  protected availableFields(change: ChangeForm, item: Equipment, current?: StatForm) {
    return this.fields(item).filter(field => !change.controls.stats.controls
      .some(other => other !== current && other.controls.field.value === field.key));
  }

  protected addStat(change: ChangeForm, item: Equipment): void {
    const field = this.availableFields(change, item)[0];
    if (field) {
      change.controls.stats.push(new StatForm(field.key, item[field.key]));
    }
  }

  protected resetNewStats(change: ChangeForm): void {
    if (!change.entry?.stats.length) {
      change.controls.stats.clear();
    }
  }

  protected resetStatValue(stat: StatForm, item: Equipment, key: string): void {
    const field = this.fields(item).find(field => field.key === key);
    if (field) {
      stat.controls.value.setValue(item[field.key]);
    }
  }

  protected save(form: PatchForm, note?: PatchNote): void {
    if (this.saving() || form.invalid) {
      return;
    }
    const edit: PatchEdit = {
      ...form.getRawValue(),
      revision: note?.revision,
      changes: form.controls.changes.controls.map(change => {
        const item = this.chosenItem(change);
        return {
          id: change.entry?.id,
          equipmentId: change.controls.equipmentId.value,
          direction: change.controls.direction.value,
          summary: change.controls.summary.value,
          stats: change.controls.stats.controls.map(stat => {
            const field = stat.controls.field.value;
            return {
              field,
              expected: stat.recorded ? stat.recorded.after : item?.[field] ?? null,
              value: stat.controls.value.value,
            };
          }),
        };
      }),
    };
    this.error.set('');
    this.saving.set(true);
    this.patchService.save(edit).pipe(finalize(() => this.saving.set(false))).subscribe({
      next: saved => {
        this.status.set(`Update ${saved.version} saved.`);
        this.editor.set(null);
        this.load();
      },
      error: response => this.showError(response),
    });
  }

  private required(value = ''): FormControl<string> {
    return new FormControl(value, {nonNullable: true, validators: [Validators.required]});
  }

  private load(): void {
    this.loading.set(true);
    forkJoin({patches: this.patchService.list(), items: this.catalog.list()})
      .pipe(finalize(() => this.loading.set(false))).subscribe({
        next: ({patches, items}) => {
          this.patches.set(patches);
          this.items.set(items);
        },
        error: response => {
          this.patches.set(null);
          this.showError(response);
        },
      });
  }

  private showError(response: HttpErrorResponse): void {
    this.error.set([401, 403].includes(response.status)
      ? 'Sign in with an administrator account to edit patch notes.'
      : response.error?.detail ?? 'The patch notes request could not be completed.');
  }
}
