import {TitleCasePipe} from '@angular/common';
import {HttpErrorResponse} from '@angular/common/http';
import {Component, computed, inject} from '@angular/core';
import {toSignal} from '@angular/core/rxjs-interop';
import {ActivatedRoute, RouterLink} from '@angular/router';
import {catchError, map, Observable, of, startWith, switchMap} from 'rxjs';
import {Catalog, Comparison} from '../../core/model/equipment.model';
import {EquipmentService} from '../../core/services/equipment.service';
import {ViewModeService} from '../../core/services/view-mode.service';
import {SavedComparisonService} from '../../core/services/saved-comparison.service';
import {DamageFalloffComponent} from './damage-falloff.component';
import {EquipmentImageComponent} from '../catalog/equipment-image.component';
import {gadgetStats, weaponStats} from '../../core/model/equipment-stats';
import {SaveComparisonComponent} from './save-comparison.component';

type ComparisonState =
  | {status: 'loading'; catalog: Catalog; saved: boolean}
  | {status: 'error'; catalog: Catalog; saved: boolean; message: string}
  | {status: 'ready'; catalog: Catalog; saved: boolean; pair: Comparison; name?: string};

const catalogByType = {
  WEAPON: 'weapons',
  GADGET: 'gadgets',
  SPECIALIZATION: 'specializations',
} as const;

@Component({
  selector: 'app-comparison',
  imports: [RouterLink, TitleCasePipe, DamageFalloffComponent, SaveComparisonComponent, EquipmentImageComponent],
  templateUrl: './comparison.component.html',
  styleUrl: './comparison.component.css',
})
export class ComparisonComponent {
  private readonly equipmentService = inject(EquipmentService);
  private readonly route = inject(ActivatedRoute);
  private readonly savedComparisons = inject(SavedComparisonService);
  readonly mode = inject(ViewModeService).mode;
  protected readonly catalogPaths: Record<Catalog, string> = {
    weapons: '/weapons',
    gadgets: '/gadgets',
    specializations: '/gadgets/specializations',
  };
  protected readonly titles: Record<Catalog, string> = {
    weapons: 'Weapon comparison',
    gadgets: 'Gadget comparison',
    specializations: 'Specialization comparison',
  };

  readonly state = toSignal(this.route.queryParamMap.pipe(
    switchMap(params => {
      const requestedCatalog = params.get('catalog');
      const catalog = requestedCatalog === 'gadgets' || requestedCatalog === 'specializations' ? requestedCatalog : 'weapons';
      const savedId = params.get('savedId');
      const firstId = params.get('firstId');
      const secondId = params.get('secondId');

      let request: Observable<{pair: Comparison; name?: string}>;
      if (savedId !== null) {
        request = this.savedComparisons.get(savedId).pipe(map(saved => ({pair: saved.comparison, name: saved.name})));
      } else if (firstId && secondId) {
        request = this.equipmentService.compare(firstId, secondId).pipe(map(pair => ({pair})));
      } else {
        return of<ComparisonState>({
          status: 'error',
          catalog,
          saved: false,
          message: `Select two ${catalog} from the catalog.`,
        });
      }

      const saved = savedId !== null;

      return request.pipe(
        map(({pair, name}): ComparisonState => ({
          status: 'ready',
          catalog: catalogByType[pair.first.type],
          pair,
          saved,
          name,
        })),
        catchError((response: HttpErrorResponse) => of<ComparisonState>({
          status: 'error',
          catalog,
          saved,
          message: response.status === 401
            ? 'Sign in to open a saved comparison.'
            : response.error?.detail ?? 'The comparison could not be loaded.',
        })),
        startWith<ComparisonState>({status: 'loading', catalog, saved}),
      );
    }),
  ), {initialValue: {status: 'loading', catalog: 'weapons', saved: false} as ComparisonState});

  readonly rows = computed(() => {
    const state = this.state();
    if (state.status !== 'ready') {
      return [];
    }

    const stats = state.catalog === 'weapons' ? weaponStats : gadgetStats;
    const detailed = this.mode() === 'hardcore';
    const {first, second} = state.pair;
    const shared = stats.filter(stat => first[stat.key] != null && second[stat.key] != null);
    const primary = shared.filter(stat => stat.casual);
    const visible = detailed ? stats : [
      ...primary,
      ...shared.filter(stat => !stat.casual).slice(0, Math.max(0, 3 - primary.length)),
    ];
    return visible.map(stat => {
      const values = [first[stat.key], second[stat.key]];
      return {
        ...stat,
        cells: values.map((value, index) => {
          const other = values[1 - index];
          return {
            exact: this.formatStat(value, stat.unit),
            relative: this.relativeLabel(value, other, stat.duration ?? false),
            bar: this.barWidth(value, other),
          };
        }),
      };
    });
  });

  private formatStat(value: number | null, unit: string): string {
    if (value == null) {
      return '—';
    }
    return unit ? `${value} ${unit}` : String(value);
  }

  private relativeLabel(value: number | null, other: number | null, duration: boolean): string {
    if (value == null || other == null) {
      return '—';
    }
    if (value === other) {
      return 'Same';
    }
    if (duration) {
      return value > other ? 'Longer' : 'Shorter';
    }
    return value > other ? 'More' : 'Less';
  }

  private barWidth(value: number | null, other: number | null): number | null {
    if (value == null || other == null) {
      return null;
    }
    const max = Math.max(value, other);
    return max > 0 ? 100 * value / max : 0;
  }
}
