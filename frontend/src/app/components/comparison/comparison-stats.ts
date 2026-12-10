import {Equipment} from '../../core/model/equipment.model';

type StatKey = keyof Pick<Equipment, 'bodyDamage' | 'magazineSize' | 'reloadSeconds' |
  'headshotDamage' | 'fireRateRpm' | 'falloffStartMeters' | 'falloffEndMeters' |
  'minimumDamageMultiplier' | 'charges' | 'cooldownSeconds' | 'durationSeconds' |
  'gadgetAmmo' | 'gadgetDamage' | 'gadgetHealth'>;

interface Stat {
  key: StatKey;
  label: string;
  unit: string;
  casual?: boolean;
  duration?: boolean;
}

export const weaponStats: readonly Stat[] = [
  {key: 'bodyDamage', label: 'Body damage', unit: 'HP', casual: true},
  {key: 'headshotDamage', label: 'Headshot damage', unit: 'HP'},
  {key: 'magazineSize', label: 'Magazine size', unit: 'rounds', casual: true},
  {key: 'reloadSeconds', label: 'Reload time', unit: 's', casual: true, duration: true},
  {key: 'fireRateRpm', label: 'Fire rate', unit: 'RPM'},
  {key: 'falloffStartMeters', label: 'Falloff starts', unit: 'm'},
  {key: 'falloffEndMeters', label: 'Falloff ends', unit: 'm'},
  {key: 'minimumDamageMultiplier', label: 'Minimum damage multiplier', unit: ''},
];

export const gadgetStats: readonly Stat[] = [
  {key: 'charges', label: 'Charges', unit: '', casual: true},
  {key: 'gadgetAmmo', label: 'Ammo', unit: '', casual: true},
  {key: 'gadgetDamage', label: 'Damage', unit: 'HP', casual: true},
  {key: 'cooldownSeconds', label: 'Cooldown', unit: 's', casual: true, duration: true},
  {key: 'durationSeconds', label: 'Effect duration', unit: 's', duration: true},
  {key: 'gadgetHealth', label: 'Health', unit: 'HP'},
];
