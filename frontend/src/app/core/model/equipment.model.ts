export interface Equipment {
  id: number;
  name: string;
  contestantClasses: ('LIGHT' | 'MEDIUM' | 'HEAVY')[];
  bodyDamage: number | null;
  magazineSize: number | null;
  reloadSeconds: number | null;
  source: string;
  patchVersion: string | null;
}

export interface Comparison {
  first: Equipment;
  second: Equipment;
}
