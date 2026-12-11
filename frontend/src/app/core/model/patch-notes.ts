import {Equipment} from './equipment.model';
import {gadgetStats, StatKey, weaponStats} from './equipment-stats';

export type Direction = 'BUFF' | 'NERF';

export interface PatchStatChange {
  field: StatKey;
  before: number | null;
  after: number | null;
}

export interface PatchChange {
  id: number;
  equipmentId: number | null;
  type: Equipment['type'];
  item: string;
  direction: Direction;
  summary: string;
  stats: PatchStatChange[];
}

export interface PatchNote {
  version: string;
  date: string;
  url: string;
  summary: string;
  revision: number;
  changes: PatchChange[];
}

export interface PatchEdit {
  version: string;
  date: string;
  url: string;
  summary: string;
  revision?: number;
  changes: {
    id?: number;
    equipmentId: number | null;
    direction: Direction;
    summary: string;
    stats: {field: StatKey; expected: number | null; value: number | null}[];
  }[];
}

export type ItemPatchChange = PatchChange & Pick<PatchNote, 'version' | 'date' | 'url'>;

export function indexPatchHistory(notes: PatchNote[]) {
  const history = new Map<number, ItemPatchChange[]>();
  for (const {version, date, url, changes} of notes) {
    for (const change of changes) {
      if (change.equipmentId !== null) {
        const entries = history.get(change.equipmentId) ?? [];
        entries.push({...change, version, date, url});
        history.set(change.equipmentId, entries);
      }
    }
  }
  return history;
}

const statLabels = new Map([...weaponStats, ...gadgetStats].map(stat => [stat.key, stat.label]));

export function patchStatLabel(field: StatKey): string {
  return statLabels.get(field) ?? field;
}
