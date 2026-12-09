import {Component, computed, effect, ElementRef, input, viewChild} from '@angular/core';
import {Comparison, Equipment} from '../../core/model/equipment.model';

interface DamageProfile {
  name: string;
  start: number;
  end: number;
  damage: number;
  minimum: number;
  colorToken: string;
  dash: number[];
}

@Component({
  selector: 'app-damage-falloff',
  templateUrl: './damage-falloff.component.html',
  styleUrl: './damage-falloff.component.css',
})
export class DamageFalloffComponent {
  readonly pair = input.required<Comparison>();
  private readonly chart = viewChild<ElementRef<HTMLCanvasElement>>('chart');

  readonly profiles = computed(() => {
    const {first, second} = this.pair();
    return [
      this.profile(first, '--chart-red', []),
      this.profile(second, '--chart-yellow', [8, 5]),
    ].filter(profile => profile !== null);
  });

  readonly unavailable = computed(() => {
    const {first, second} = this.pair();
    const names = this.profiles().map(profile => profile.name);
    return [first.name, second.name].filter(name => !names.includes(name)).join(', ');
  });

  constructor() {
    effect(onCleanup => {
      const canvas = this.chart()?.nativeElement;
      const profiles = this.profiles();
      if (!canvas || !profiles.length) {
        return;
      }

      const observer = new ResizeObserver(() => this.draw(canvas, profiles));
      observer.observe(canvas);
      onCleanup(() => observer.disconnect());
    });
  }

  private profile(weapon: Equipment, colorToken: string, dash: number[]): DamageProfile | null {
    const {
      name, bodyDamage: damage, falloffStartMeters: start,
      falloffEndMeters: end, minimumDamageMultiplier: multiplier,
    } = weapon;
    if (damage == null || start == null || end == null || multiplier == null ||
        ![damage, start, end, multiplier].every(Number.isFinite) ||
        damage < 0 || start < 0 || end <= start || multiplier < 0 || multiplier > 1) {
      return null;
    }

    return {name, damage, start, end, minimum: damage * multiplier, colorToken, dash};
  }

  private draw(canvas: HTMLCanvasElement, profiles: DamageProfile[]): void {
    const ctx = canvas.getContext('2d');
    const width = canvas.clientWidth;
    const height = canvas.clientHeight;
    if (!ctx || width < 100 || height < 100) {
      return;
    }

    const scale = window.devicePixelRatio || 1;
    canvas.width = Math.round(width * scale);
    canvas.height = Math.round(height * scale);
    ctx.scale(scale, scale);

    const left = 42;
    const right = width - 18;
    const top = 18;
    const bottom = height - 31;
    const distanceMax = Math.max(20, ...profiles.map(profile => Math.ceil(profile.end / 20) * 20));
    const damageMax = Math.max(4, ...profiles.map(profile => Math.ceil(profile.damage / 4) * 4));
    const x = (distance: number) => left + distance / distanceMax * (right - left);
    const y = (damage: number) => bottom - damage / damageMax * (bottom - top);

    const palette = getComputedStyle(canvas);
    ctx.font = '12px system-ui, sans-serif';
    ctx.fillStyle = palette.getPropertyValue('--chart-label').trim();
    ctx.strokeStyle = palette.getPropertyValue('--chart-grid').trim();
    for (let tick = 0; tick <= 4; tick++) {
      const distance = distanceMax * tick / 4;
      const damage = damageMax * tick / 4;
      ctx.beginPath();
      ctx.moveTo(left, y(damage));
      ctx.lineTo(right, y(damage));
      ctx.stroke();
      ctx.textAlign = 'right';
      ctx.textBaseline = 'middle';
      ctx.fillText(String(damage), left - 8, y(damage));
      ctx.textAlign = 'center';
      ctx.textBaseline = 'top';
      ctx.fillText(String(distance), x(distance), bottom + 7);
    }

    ctx.lineWidth = 2.5;
    for (const profile of profiles) {
      ctx.strokeStyle = palette.getPropertyValue(profile.colorToken).trim();
      ctx.setLineDash(profile.dash);
      ctx.beginPath();
      ctx.moveTo(x(0), y(profile.damage));
      ctx.lineTo(x(profile.start), y(profile.damage));
      ctx.lineTo(x(profile.end), y(profile.minimum));
      ctx.lineTo(x(distanceMax), y(profile.minimum));
      ctx.stroke();
    }
  }
}
