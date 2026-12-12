import {TitleCasePipe} from '@angular/common';
import {Component, computed, input, signal} from '@angular/core';
import {RouterLink} from '@angular/router';
import {Equipment} from '../../core/model/equipment.model';
import {gadgetStats, weaponStats} from '../../core/model/equipment-stats';
import {ItemPatchChange, patchStatLabel} from '../../core/model/patch-notes';

@Component({
  selector: 'app-equipment-details',
  imports: [RouterLink, TitleCasePipe],
  template: `
    <details #panel (toggle)="expanded.set(panel.open)">
      <summary [attr.aria-label]="'More info about ' + item().name">More info</summary>
      @if (expanded()) {
        <dl>
          <div><dt>Class</dt><dd>{{ item().contestantClasses.join(', ') | titlecase }}</dd></div>
          <div><dt>Category</dt><dd>{{ item().category ?? '—' }}</dd></div>
          @for (stat of stats(); track stat.key) {
            <div><dt>{{ stat.label }}</dt><dd>{{ stat.value }} {{ stat.unit }}</dd></div>
          } @empty {
            <div><dt>Stats</dt><dd>No numeric data</dd></div>
          }
          <div><dt>Stats source</dt><dd>{{ item().source }}</dd></div>
          <div><dt>Verified stats patch</dt><dd>{{ item().patchVersion ?? 'Unknown' }}</dd></div>
        </dl>
        <p><strong>Latest recorded balance changes</strong></p>
        @if (history() === null) {
          <p>Patch history could not be loaded.</p>
        } @else {
          @for (entry of latest(); track entry.label) {
            @if (entry.change; as change) {
              <p>
                <strong>{{ entry.label }}</strong> ·
                <a [href]="change.url">{{ change.version }}</a> | <time [attr.datetime]="change.date">{{ change.date.replaceAll('-', '.') }}</time>
                <br>{{ change.summary }}
              </p>
              @if (change.stats.length) {
                <ul>
                  @for (stat of change.stats; track stat.field) {
                    <li>{{ statLabel(stat.field) }} · {{ stat.before ?? '—' }} → {{ stat.after ?? '—' }}</li>
                  }
                </ul>
              }
            } @else {
              <p>{{ entry.label }} · No entry in the indexed notes.</p>
            }
          }
        }
        @if (history()?.length) {
          <a routerLink="/patch-notes" [queryParams]="{itemId: item().id}">View patch history</a>
        }
      }
    </details>
  `,
  styles: `
    :host { display: block; padding: 0 .85rem .75rem; }
    summary { width: fit-content; color: var(--red-link); cursor: pointer; }
    dl { margin: .65rem 0; }
    dl div { display: flex; justify-content: space-between; gap: .5rem; border-top: 1px solid var(--border); padding-block: .2rem; }
    dd { margin: 0; text-align: end; overflow-wrap: anywhere; min-width: 0; }
    p { margin: .5rem 0; }
    time { color: var(--muted); }
  `,
})
export class EquipmentDetailsComponent {
  readonly item = input.required<Equipment>();
  readonly history = input.required<ItemPatchChange[] | null>();
  protected readonly expanded = signal(false);
  protected readonly statLabel = patchStatLabel;
  protected readonly stats = computed(() => {
    const item = this.item();
    return (item.type === 'WEAPON' ? weaponStats : gadgetStats)
      .filter(stat => item[stat.key] != null)
      .map(stat => ({...stat, value: item[stat.key]}));
  });
  protected readonly latest = computed(() => (['BUFF', 'NERF'] as const).map(direction => ({
    label: direction === 'BUFF' ? 'Buff' : 'Nerf',
    change: this.history()?.find(change => change.direction === direction),
  })));
}
