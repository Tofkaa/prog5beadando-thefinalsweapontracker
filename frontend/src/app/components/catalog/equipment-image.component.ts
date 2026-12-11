import {Component, computed, input, signal} from '@angular/core';
import {equipmentImage} from '../../core/model/equipment-images';
import {Equipment} from '../../core/model/equipment.model';

@Component({
  selector: 'app-equipment-image',
  template: `
    @if (url(); as src) {
      @if (failedUrl() !== src) {
        <img [src]="src" alt="" loading="lazy" decoding="async" referrerpolicy="no-referrer"
             (error)="failedUrl.set(src)">
      }
    }
  `,
  styles: `
    :host { display: block; }
    img {
      display: block;
      width: calc(100% - 1rem);
      height: clamp(3.5rem, 11vw, 6.5rem);
      margin: .25rem .5rem .65rem;
      object-fit: contain;
      padding: .4rem .6rem;
      border: 1px solid #96939c;
      border-radius: var(--radius);
      background: radial-gradient(ellipse at 50% 40%, #dcd9dd, #adaab2);
    }
  `,
})
export class EquipmentImageComponent {
  readonly item = input.required<Pick<Equipment, 'type' | 'name'>>();
  protected readonly url = computed(() => equipmentImage(this.item()));
  protected readonly failedUrl = signal<string | null>(null);
}
