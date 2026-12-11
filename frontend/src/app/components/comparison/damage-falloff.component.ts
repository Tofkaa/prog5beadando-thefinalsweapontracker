import {DecimalPipe} from '@angular/common';
import {Component, computed, effect, ElementRef, input, signal, viewChild} from '@angular/core';
import {LineChart} from 'echarts/charts';
import type {LineSeriesOption} from 'echarts/charts';
import {AxisPointerComponent, DataZoomComponent, GridComponent} from 'echarts/components';
import type {DataZoomComponentOption, GridComponentOption} from 'echarts/components';
import {init, use} from 'echarts/core';
import type {ComposeOption, EChartsType} from 'echarts/core';
import {CanvasRenderer} from 'echarts/renderers';
import {Comparison, Equipment} from '../../core/model/equipment.model';

use([LineChart, GridComponent, AxisPointerComponent, DataZoomComponent, CanvasRenderer]);

type DamageChartOption = ComposeOption<LineSeriesOption | GridComponentOption | DataZoomComponentOption>;

interface DamageProfile {
  name: string;
  start: number;
  end: number;
  damage: number;
  minimum: number;
  colorToken: string;
  lineType: 'solid' | 'dashed';
}

@Component({
  selector: 'app-damage-falloff',
  imports: [DecimalPipe],
  templateUrl: './damage-falloff.component.html',
  styleUrl: './damage-falloff.component.css',
})
export class DamageFalloffComponent {
  readonly pair = input.required<Comparison>();
  protected readonly damageMode = signal<'bodyDamage' | 'headshotDamage'>('bodyDamage');
  protected readonly damageLabel = computed(() => this.damageMode() === 'bodyDamage' ? 'Body damage' : 'Headshot damage');
  private readonly chart = viewChild<ElementRef<HTMLDivElement>>('chart');
  private chartInstance?: EChartsType;
  protected readonly cursor = signal<{distance: number; x: number; right: boolean} | null>(null);

  readonly profiles = computed(() => {
    const {first, second} = this.pair();
    const damageMode = this.damageMode();
    return [
      this.profile(first, first[damageMode], '--chart-red', 'solid'),
      this.profile(second, second[damageMode], '--chart-yellow', 'dashed'),
    ].filter(profile => profile !== null);
  });

  readonly unavailable = computed(() => {
    const {first, second} = this.pair();
    const names = this.profiles().map(profile => profile.name);
    return [first.name, second.name].filter(name => !names.includes(name)).join(', ');
  });

  constructor() {
    effect(onCleanup => {
      const host = this.chart()?.nativeElement;
      const profiles = this.profiles();
      if (!host || !profiles.length) {
        return;
      }

      const chart = init(host);
      this.chartInstance = chart;
      chart.setOption(this.options(host, profiles));

      const renderer = chart.getZr();
      const clearCursor = () => this.cursor.set(null);
      renderer.on('mousemove', ({offsetX, offsetY}) => {
        const point = [offsetX, offsetY];
        if (!chart.containPixel({gridIndex: 0}, point)) {
          clearCursor();
          return;
        }

        const distance = chart.convertFromPixel({xAxisIndex: 0}, offsetX);
        this.cursor.set({distance, x: offsetX, right: offsetX > chart.getWidth() / 2});
      });
      renderer.on('globalout', clearCursor);
      chart.on('datazoom', clearCursor);

      const observer = new ResizeObserver(() => {
        chart.resize();
        clearCursor();
      });
      observer.observe(host);
      onCleanup(() => {
        observer.disconnect();
        chart.dispose();
        this.chartInstance = undefined;
        clearCursor();
      });
    });
  }

  protected resetZoom(): void {
    this.chartInstance?.dispatchAction({type: 'dataZoom', start: 0, end: 100});
  }

  protected damageAt(profile: DamageProfile, distance: number): number {
    const progress = Math.max(0, Math.min(1, (distance - profile.start) / (profile.end - profile.start)));
    return profile.damage + (profile.minimum - profile.damage) * progress;
  }

  private profile(
    weapon: Equipment, damage: number | null, colorToken: string, lineType: DamageProfile['lineType'],
  ): DamageProfile | null {
    const {
      name, falloffStartMeters: start,
      falloffEndMeters: end, minimumDamageMultiplier: multiplier,
    } = weapon;
    if (damage == null || start == null || end == null || multiplier == null ||
        ![damage, start, end, multiplier].every(Number.isFinite) ||
        damage < 0 || start < 0 || end <= start || multiplier < 0 || multiplier > 1) {
      return null;
    }

    return {name, damage, start, end, minimum: damage * multiplier, colorToken, lineType};
  }

  private options(host: HTMLElement, profiles: DamageProfile[]): DamageChartOption {
    const distanceMax = Math.max(20, ...profiles.map(profile => Math.ceil(profile.end / 20) * 20));
    const damageMax = Math.max(4, ...profiles.map(profile => Math.ceil(profile.damage / 4) * 4));
    const palette = getComputedStyle(host);
    const label = palette.getPropertyValue('--chart-label').trim();
    const grid = palette.getPropertyValue('--chart-grid').trim();

    return {
      animation: false,
      grid: {left: 52, right: 22, top: 16, bottom: 86},
      xAxis: {
        type: 'value',
        min: 0,
        max: distanceMax,
        name: 'Distance (m)',
        nameLocation: 'middle',
        nameGap: 27,
        nameTextStyle: {color: label},
        axisLabel: {color: label, hideOverlap: true},
        axisLine: {show: true, lineStyle: {color: grid}},
        splitLine: {show: false},
        axisPointer: {show: true, snap: false, triggerTooltip: false, label: {show: false}, lineStyle: {color: label}},
      },
      yAxis: {
        type: 'value',
        min: 0,
        max: damageMax,
        axisLabel: {color: label, hideOverlap: true},
        splitLine: {lineStyle: {color: grid}},
      },
      dataZoom: [
        {
          type: 'inside',
          xAxisIndex: 0,
          filterMode: 'none',
          minValueSpan: 1,
          zoomOnMouseWheel: 'ctrl',
          moveOnMouseWheel: false,
        },
        {
          type: 'slider',
          xAxisIndex: 0,
          filterMode: 'none',
          minValueSpan: 1,
          bottom: 7,
          height: 23,
          showDetail: false,
          showDataShadow: false,
          borderColor: grid,
          backgroundColor: 'transparent',
          fillerColor: '#f9d94833',
          handleStyle: {color: label},
        },
      ],
      series: profiles.map(profile => ({
        type: 'line',
        name: profile.name,
        showSymbol: false,
        lineStyle: {color: palette.getPropertyValue(profile.colorToken).trim(), type: profile.lineType, width: 2.5},
        data: [0, profile.start, profile.end, distanceMax].map(distance => [distance, this.damageAt(profile, distance)]),
      })),
    };
  }
}
