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
      width: 100%;
      height: clamp(3.2rem, 11vw, 6rem);
      object-fit: contain;
      padding: .3rem .6rem;
    }
  `,
})
export class EquipmentImageComponent {
  readonly item = input.required<Pick<Equipment, 'type' | 'name'>>();
  protected readonly url = computed(() => equipmentImage(this.item()));
  protected readonly failedUrl = signal<string | null>(null);
}
