import {TitleCasePipe} from '@angular/common';
import {Component, OnInit, signal} from '@angular/core';
import {Router} from '@angular/router';
import {Equipment} from '../../core/model/equipment.model';
import {EquipmentService} from '../../core/services/equipment.service';

@Component({
  selector: 'app-weapon-list',
  imports: [TitleCasePipe],
  templateUrl: './weapon-list.component.html',
})
export class WeaponListComponent implements OnInit {
  readonly weapons = signal<Equipment[] | null>(null);
  readonly error = signal('');
  selectedIds: number[] = [];

  constructor(private equipmentService: EquipmentService, private router: Router) {}

  ngOnInit(): void {
    this.equipmentService.listWeapons().subscribe({
      next: weapons => this.weapons.set(weapons),
      error: () => this.error.set('The weapon list could not be loaded.'),
    });
  }

  toggleSelection(id: number): void {
    if (this.selectedIds.includes(id)) {
      this.selectedIds = this.selectedIds.filter(selectedId => selectedId !== id);
    } else if (this.selectedIds.length < 2) {
      this.selectedIds = [...this.selectedIds, id];
    }
  }

  compare(): void {
    if (this.selectedIds.length === 2) {
      const [firstId, secondId] = this.selectedIds;
      void this.router.navigate(['/compare'], {queryParams: {firstId, secondId}});
    }
  }
}
