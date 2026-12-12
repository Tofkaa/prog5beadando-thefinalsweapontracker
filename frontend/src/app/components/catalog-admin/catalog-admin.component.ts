import {TitleCasePipe} from '@angular/common';
import {HttpErrorResponse} from '@angular/common/http';
import {Component, computed, OnInit, signal} from '@angular/core';
import {RouterLink} from '@angular/router';
import {finalize, switchMap, tap} from 'rxjs';
import {ContestantClass, Equipment} from '../../core/model/equipment.model';
import {ArenyzeChange, ArenyzePreview, CatalogAdminService, EquipmentRequest, StatKey} from '../../core/services/catalog-admin.service';

interface StatField {
  key: StatKey;
  label: string;
  step?: number;
  max?: number;
}

const weaponFields: StatField[] = [
  {key: 'bodyDamage', label: 'Body damage (HP)', step: 0.01},
  {key: 'headshotDamage', label: 'Headshot damage (HP)', step: 0.01},
  {key: 'magazineSize', label: 'Magazine size (rounds)'},
  {key: 'reloadSeconds', label: 'Reload time (s)', step: 0.01},
  {key: 'fireRateRpm', label: 'Fire rate (RPM)'},
  {key: 'falloffStartMeters', label: 'Falloff start (m)', step: 0.01},
  {key: 'falloffEndMeters', label: 'Falloff end (m)', step: 0.01},
  {key: 'minimumDamageMultiplier', label: 'Minimum damage multiplier', step: 0.01, max: 1},
];
const gadgetFields: StatField[] = [
  {key: 'charges', label: 'Charges'},
  {key: 'gadgetAmmo', label: 'Ammo'},
  {key: 'gadgetDamage', label: 'Damage (HP)', step: 0.01},
  {key: 'gadgetHealth', label: 'Health (HP)', step: 0.01},
  {key: 'cooldownSeconds', label: 'Cooldown (s)', step: 0.01},
  {key: 'durationSeconds', label: 'Effect duration (s)', step: 0.01},
];

@Component({
  selector: 'app-catalog-admin',
  imports: [TitleCasePipe, RouterLink],
  templateUrl: './catalog-admin.component.html',
  styleUrl: './catalog-admin.component.css',
})
export class CatalogAdminComponent implements OnInit {
  readonly classes: ContestantClass[] = ['LIGHT', 'MEDIUM', 'HEAVY'];
  readonly items = signal<Equipment[] | null>(null);
  readonly search = signal('');
  readonly typeFilter = signal('');
  readonly classFilter = signal<ContestantClass | ''>('');
  readonly statusFilter = signal('');
  readonly filteredItems = computed(() => {
    const query = this.search().trim().toLowerCase();
    const type = this.typeFilter();
    const contestantClass = this.classFilter();
    const status = this.statusFilter();
    return (this.items() ?? []).filter(item =>
      item.name.toLowerCase().includes(query) &&
      (!type || item.type === type) &&
      (!contestantClass || item.contestantClasses.includes(contestantClass)) &&
      (!status || item.archived === (status === 'archived')),
    );
  });
  readonly editor = signal<{item?: Equipment} | null>(null);
  readonly type = signal<Equipment['type']>('WEAPON');
  readonly fields = computed(() => this.type() === 'WEAPON' ? weaponFields : gadgetFields);
  readonly pendingArchive = signal<number | null>(null);
  readonly busy = signal(false);
  readonly error = signal('');
  readonly status = signal('');
  readonly importPreview = signal<ArenyzePreview | null>(null);

  constructor(private readonly admin: CatalogAdminService) {}

  ngOnInit(): void {
    this.admin.list().subscribe({
      next: items => this.items.set(items),
      error: (response: HttpErrorResponse) => this.showError(response),
    });
  }

  begin(item?: Equipment): void {
    this.type.set(item?.type ?? 'WEAPON');
    this.pendingArchive.set(null);
    this.error.set('');
    this.status.set('');
    this.editor.set({item});
  }

  chooseClassFilter(value: string): void {
    this.classFilter.set(this.classes.find(contestantClass => contestantClass === value) ?? '');
  }

  chooseType(value: string): void {
    if (value === 'WEAPON' || value === 'GADGET' || value === 'SPECIALIZATION') {
      this.type.set(value);
    }
  }

  save(event: Event, form: HTMLFormElement, id?: number): void {
    event.preventDefault();
    if (this.busy()) {
      return;
    }

    const data = new FormData(form);
    const contestantClasses = this.classes.filter(contestantClass => data.getAll('classes').includes(contestantClass));
    if (contestantClasses.length === 0) {
      this.error.set('Choose at least one class.');
      return;
    }

    const stats = Object.fromEntries(this.fields().map(field => {
      const value = data.get(field.key);
      return [field.key, value === '' || value === null ? null : Number(value)];
    }));
    const type = this.type();
    const request: EquipmentRequest = {
      type,
      name: this.textField(data, 'name'),
      category: this.textField(data, 'category'),
      contestantClasses,
      source: this.textField(data, 'source'),
      patchVersion: this.textField(data, 'patchVersion'),
      ...(type === 'WEAPON' ? {weaponStats: stats} : {gadgetStats: stats}),
    };

    this.error.set('');
    this.busy.set(true);
    this.admin.save(request, id).pipe(finalize(() => this.busy.set(false))).subscribe({
      next: item => {
        this.items.update(items => [...(items ?? []).filter(entry => entry.id !== item.id), item]
          .sort((a, b) => a.type.localeCompare(b.type) || a.name.localeCompare(b.name)));
        this.editor.set(null);
        this.status.set(`${item.name} saved.`);
      },
      error: (response: HttpErrorResponse) => this.showError(response),
    });
  }

  archive(item: Equipment): void {
    if (this.busy()) {
      return;
    }
    this.error.set('');
    this.busy.set(true);
    this.admin.archive(item.id).pipe(finalize(() => this.busy.set(false))).subscribe({
      next: () => {
        this.items.update(items => items?.map(entry => entry.id === item.id ? {...entry, archived: true} : entry) ?? []);
        this.pendingArchive.set(null);
        this.status.set(`${item.name} archived.`);
      },
      error: (response: HttpErrorResponse) => this.showError(response),
    });
  }

  previewArenyze(): void {
    this.error.set('');
    this.status.set('');
    this.importPreview.set(null);
    this.busy.set(true);
    this.admin.previewArenyze().pipe(finalize(() => this.busy.set(false))).subscribe({
      next: preview => this.importPreview.set(preview),
      error: (response: HttpErrorResponse) => this.showError(response),
    });
  }

  applyArenyze(preview: ArenyzePreview): void {
    this.error.set('');
    this.busy.set(true);
    this.admin.applyArenyze(preview.id).pipe(
      tap(() => {
        this.importPreview.set(null);
        const count = preview.changes.length;
        this.status.set(`Imported ${count} equipment ${count === 1 ? 'record' : 'records'} from Arenyze.`);
      }),
      switchMap(() => this.admin.list()),
      finalize(() => this.busy.set(false)),
    ).subscribe({
      next: items => this.items.set(items),
      error: (response: HttpErrorResponse) => {
        if (response.status === 409) {
          this.importPreview.set(null);
        }
        this.showError(response);
      },
    });
  }

  importDifferences({before, after}: ArenyzeChange) {
    const stats = after.type === 'WEAPON' ? weaponFields : gadgetFields;
    const changes = [
      {label: 'Name', before: before?.name, after: after.name},
      {label: 'Category', before: before?.category, after: after.category},
      {label: 'Classes', before: before?.contestantClasses.join(', '), after: after.contestantClasses.join(', ')},
      {label: 'Source', before: before?.source, after: after.source},
      {label: 'Game patch', before: before?.patchVersion, after: after.patchVersion},
      ...stats.map(field => ({label: field.label, before: before?.[field.key], after: after[field.key]})),
    ];
    return changes.filter(change => (change.before ?? null) !== (change.after ?? null));
  }

  private textField(data: FormData, name: string): string {
    const value = data.get(name);
    return typeof value === 'string' ? value : '';
  }

  private showError(response: HttpErrorResponse): void {
    if (response.status === 401 || response.status === 403) {
      this.items.set(null);
      this.editor.set(null);
      this.error.set('Sign in with an administrator account to manage the catalog.');
    } else {
      this.error.set(response.error?.detail ?? 'The catalog request could not be completed.');
    }
  }
}
