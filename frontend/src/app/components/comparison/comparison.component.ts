import {Component, OnInit, signal} from '@angular/core';
import {ActivatedRoute, RouterLink} from '@angular/router';
import {Comparison, Equipment} from '../../core/model/equipment.model';
import {EquipmentService} from '../../core/services/equipment.service';

@Component({
  selector: 'app-comparison',
  imports: [RouterLink],
  templateUrl: './comparison.component.html',
})
export class ComparisonComponent implements OnInit {
  readonly comparison = signal<Comparison | null>(null);
  readonly error = signal('');
  readonly stats: { label: string; key: 'bodyDamage' | 'magazineSize' | 'reloadSeconds'; unit: string }[] = [
    {label: 'Body damage', key: 'bodyDamage', unit: 'HP'},
    {label: 'Magazine size', key: 'magazineSize', unit: 'rounds'},
    {label: 'Reload time', key: 'reloadSeconds', unit: 's'},
  ];

  constructor(private equipmentService: EquipmentService, private route: ActivatedRoute) {}

  ngOnInit(): void {
    const params = this.route.snapshot.queryParamMap;
    const firstId = params.get('firstId');
    const secondId = params.get('secondId');
    if (!firstId || !secondId) {
      this.error.set('Select two weapons from the catalog.');
      return;
    }
    this.equipmentService.compare(firstId, secondId).subscribe({
      next: comparison => this.comparison.set(comparison),
      error: response => this.error.set(response.error?.detail ?? 'The comparison could not be loaded.'),
    });
  }

  formatStat(weapon: Equipment, key: 'bodyDamage' | 'magazineSize' | 'reloadSeconds', unit: string): string {
    const value = weapon[key];
    return value == null ? '—' : `${value} ${unit}`;
  }
}
