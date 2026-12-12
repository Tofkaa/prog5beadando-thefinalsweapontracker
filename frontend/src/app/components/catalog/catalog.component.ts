import {TitleCasePipe} from '@angular/common';
import {Component, computed, effect, ElementRef, inject, OnInit, signal, viewChild} from '@angular/core';
import {toSignal} from '@angular/core/rxjs-interop';
import {ActivatedRoute, RouterLink, RouterLinkActive} from '@angular/router';
import {catchError, map, of} from 'rxjs';
import {Catalog, ContestantClass, Equipment} from '../../core/model/equipment.model';
import {indexPatchHistory} from '../../core/model/patch-notes';
import {EquipmentService} from '../../core/services/equipment.service';
import {PatchNotesService} from '../../core/services/patch-notes.service';
import {ViewModeService} from '../../core/services/view-mode.service';
import {EquipmentDetailsComponent} from './equipment-details.component';
import {EquipmentImageComponent} from './equipment-image.component';

@Component({
  selector: 'app-catalog',
  imports: [RouterLink, RouterLinkActive, TitleCasePipe, EquipmentDetailsComponent, EquipmentImageComponent],
  templateUrl: './catalog.component.html',
  styleUrl: './catalog.component.css',
  host: {'[style.--compare-dock-height]': 'dockHeight() + "px"'},
})
export class CatalogComponent implements OnInit {
  readonly catalog: Catalog;
  readonly classes: ContestantClass[] = ['LIGHT', 'MEDIUM', 'HEAVY'];
  readonly items = signal<Equipment[] | null>(null);
  protected readonly patchHistory = toSignal(inject(PatchNotesService).list().pipe(
    map(indexPatchHistory), catchError(() => of(null)),
  ));
  readonly error = signal('');
  readonly search = signal('');
  readonly classFilter = signal('');
  readonly selected = signal<Equipment[]>([]);
  private readonly selectionDock = viewChild<ElementRef<HTMLElement>>('selectionDock');
  protected readonly dockHeight = signal(0);
  readonly pair = computed(() => {
    const [first, second] = this.selected();
    return first && second ? {firstId: first.id, secondId: second.id, catalog: this.catalog} : null;
  });
  readonly groups = computed(() => {
    const query = this.search().trim().toLowerCase();
    const classFilter = this.classFilter();
    const items = (this.items() ?? []).filter(item =>
      item.name.toLowerCase().includes(query)
      && (!classFilter || item.contestantClasses.some(contestantClass => contestantClass === classFilter)));

    if (this.viewMode.mode() === 'hardcore') {
      const byCategory = new Map<string, Equipment[]>();
      for (const item of items) {
        const category = item.category ?? 'Other';
        const groupItems = byCategory.get(category) ?? [];
        groupItems.push(item);
        byCategory.set(category, groupItems);
      }
      return Array.from(byCategory, ([name, groupItems]) => ({name, items: groupItems}))
        .sort((first, second) => first.name.localeCompare(second.name));
    }

    return this.classes
      .filter(contestantClass => !classFilter || contestantClass === classFilter)
      .map(contestantClass => ({
        name: contestantClass,
        items: items.filter(item => item.contestantClasses.includes(contestantClass)),
      }))
      .filter(group => group.items.length > 0);
  });

  constructor(private readonly equipmentService: EquipmentService, route: ActivatedRoute,
              readonly viewMode: ViewModeService) {
    this.catalog = route.snapshot.data['catalog'];

    effect(onCleanup => {
      const dock = this.selectionDock()?.nativeElement;
      if (!dock) {
        this.dockHeight.set(0);
        return;
      }

      const observer = new ResizeObserver(() => this.dockHeight.set(dock.offsetHeight));
      observer.observe(dock, {box: 'border-box'});
      onCleanup(() => observer.disconnect());
    });
  }

  ngOnInit(): void {
    this.equipmentService.list(this.catalog).subscribe({
      next: items => this.items.set(items),
      error: () => this.error.set('The catalog could not be loaded.'),
    });
  }

  isSelected(item: Equipment): boolean {
    return this.selected().some(selected => selected.id === item.id);
  }

  toggleSelection(item: Equipment): void {
    const selected = this.selected();
    if (this.isSelected(item)) {
      this.selected.set(selected.filter(entry => entry.id !== item.id));
    } else if (selected.length < 2) {
      this.selected.set([...selected, item]);
    }
  }
}
