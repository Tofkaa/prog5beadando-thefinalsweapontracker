import {TitleCasePipe} from '@angular/common';
import {HttpErrorResponse} from '@angular/common/http';
import {Component, computed, inject} from '@angular/core';
import {toSignal} from '@angular/core/rxjs-interop';
import {ActivatedRoute, RouterLink} from '@angular/router';
import {catchError, map, of, startWith, switchMap} from 'rxjs';
import {Catalog, Comparison} from '../../core/model/equipment.model';
import {EquipmentService} from '../../core/services/equipment.service';
import {ViewModeService} from '../../core/services/view-mode.service';
import {DamageFalloffComponent} from './damage-falloff.component';
import {gadgetStats, weaponStats} from './comparison-stats';

type ComparisonState =
  | {status: 'loading'; catalog: Catalog}
  | {status: 'error'; catalog: Catalog; message: string}
  | {status: 'ready'; catalog: Catalog; pair: Comparison};

@Component({
  selector: 'app-comparison',
  imports: [RouterLink, TitleCasePipe, DamageFalloffComponent],
  templateUrl: './comparison.component.html',
  styleUrl: './comparison.component.css',
})
export class ComparisonComponent {
  private readonly equipmentService = inject(EquipmentService);
  private readonly route = inject(ActivatedRoute);
  readonly mode = inject(ViewModeService).mode;

  readonly state = toSignal(this.route.queryParamMap.pipe(
    switchMap(params => {
      const catalog = params.get('catalog') === 'gadgets' ? 'gadgets' : 'weapons';
      const firstId = params.get('firstId');
      const secondId = params.get('secondId');

      if (!firstId || !secondId) {
        return of<ComparisonState>({
          status: 'error',
          catalog,
          message: `Select two ${catalog} from the catalog.`,
        });
      }

      return this.equipmentService.compare(firstId, secondId).pipe(
        map((pair): ComparisonState => ({
          status: 'ready',
          catalog: pair.first.type === 'GADGET' ? 'gadgets' : 'weapons',
          pair,
        })),
        catchError((response: HttpErrorResponse) => of<ComparisonState>({
          status: 'error',
          catalog,
          message: response.error?.detail ?? 'The comparison could not be loaded.',
        })),
        startWith<ComparisonState>({status: 'loading', catalog}),
      );
    }),
  ), {initialValue: {status: 'loading', catalog: 'weapons'} as ComparisonState});

  readonly rows = computed(() => {
    const state = this.state();
    if (state.status !== 'ready') {
      return [];
    }

    const stats = state.catalog === 'gadgets' ? gadgetStats : weaponStats;
    const detailed = this.mode() === 'hardcore';
    const {first, second} = state.pair;
    return stats.filter(stat => detailed || stat.casual).map(stat => {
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
    if (value == null) {
      return '—';
    }
    if (other == null) {
      return 'Available';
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
