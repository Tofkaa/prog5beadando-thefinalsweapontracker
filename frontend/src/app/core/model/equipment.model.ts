export type Catalog = 'weapons' | 'gadgets';
export type ContestantClass = 'LIGHT' | 'MEDIUM' | 'HEAVY';

export interface Equipment {
  id: number;
  name: string;
  type: 'WEAPON' | 'GADGET';
  contestantClasses: ContestantClass[];
  category: string | null;
  bodyDamage: number | null;
  headshotDamage: number | null;
  fireRateRpm: number | null;
  magazineSize: number | null;
  reloadSeconds: number | null;
  falloffStartMeters: number | null;
  falloffEndMeters: number | null;
  minimumDamageMultiplier: number | null;
  charges: number | null;
  cooldownSeconds: number | null;
  durationSeconds: number | null;
  gadgetAmmo: number | null;
  gadgetDamage: number | null;
  gadgetHealth: number | null;
  source: string;
  patchVersion: string | null;
  archived: boolean;
}

export interface Comparison {
  first: Equipment;
  second: Equipment;
}
