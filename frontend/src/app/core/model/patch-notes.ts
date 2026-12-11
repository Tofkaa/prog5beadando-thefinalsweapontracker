import {Equipment} from './equipment.model';

type Direction = 'Buff' | 'Nerf';
type Change = readonly [Equipment['type'], item: string, Direction, summary: string];

interface PatchNote {
  version: string;
  date: string;
  slug: string;
  summary: string;
  changes?: readonly Change[];
}

const notes: readonly PatchNote[] = [
  {version: '12.7.0', date: '2026-12-10', slug: '12-70', summary: 'Anniversary update, balance changes and slower vault openings.', changes: [
    ['WEAPON', '93R', 'Buff', 'Damage 24 → 25.'],
    ['WEAPON', 'CB-01 Repeater', 'Buff', 'Damage 85 → 88, with faster ADS zoom.'],
    ['WEAPON', 'CB-01 Repeater', 'Nerf', 'Fire rate 82 → 66 RPM.'],
    ['WEAPON', 'Chimera-XB', 'Nerf', 'Damage 48 → 47 and fire rate 280 → 260 RPM.'],
    ['WEAPON', 'Flamethrower', 'Buff', 'Impact damage 26 → 30 and heat per tick 25 → 60.'],
    ['SPECIALIZATION', 'Shockwave', 'Buff', 'A charged shot now applies a 2-second Glitch effect.'],
  ]},
  {version: '12.6.0', date: '2026-12-03', slug: '12-60', summary: 'Anniversary bundle returns with skins for Sledgehammer, XP-54 and FAMAS.'},
  {version: '12.5.0', date: '2026-11-26', slug: '12-50', summary: 'Grand Major 2026 preview and Twitch Drops.'},
  {version: '12.4.0', date: '2026-11-19', slug: '12-40', summary: 'Store refresh ahead of the Grand Major.'},
  {version: '12.3.0', date: '2026-11-12', slug: '12-30', summary: 'Balance changes to shields, healing, heat and specializations.', changes: [
    ['GADGET', 'Dome Shield', 'Nerf', 'Shield health 600 → 400. Proportional decay keeps its undamaged duration.'],
    ['GADGET', 'Healing Emitter', 'Nerf', 'Maximum healing per second 20 → 15.'],
    ['SPECIALIZATION', 'Shockwave', 'Nerf', 'Cooldown 12 → 15 s and Glitch duration 2 → 1 s.'],
    ['WEAPON', 'Flamethrower', 'Nerf', 'Impact damage 30 → 26 and heat per tick 50 → 25.'],
  ]},
  {version: '12.2.0', date: '2026-11-05', slug: '12-20', summary: 'Changes to Medium rifles.', changes: [
    ['WEAPON', 'AKM', 'Buff', 'Magazine size 34 → 36.'],
    ['WEAPON', 'Chimera-XB', 'Buff', 'Damage 47 → 48 and fire rate 260 → 280 RPM.'],
    ['WEAPON', 'FCAR', 'Buff', 'Damage 23 → 25.'],
    ['WEAPON', 'FCAR', 'Nerf', 'Fire rate 530 → 500 RPM and magazine size 25 → 20.'],
  ]},
  {version: '12.0.0', date: '2026-10-20', slug: '12-00', summary: 'Season 12 launch and equipment balance changes.', changes: [
    ['GADGET', 'Explosive Mine', 'Buff', 'Damage 120 → 145.'],
    ['GADGET', 'Flashbang', 'Buff', 'Minimum flash duration 1.5 → 2 s and maximum 4.5 → 5 s.'],
    ['GADGET', 'Pyro Grenade', 'Buff', 'Gains explosive impact damage alongside burning.'],
    ['GADGET', 'Pyro Mine', 'Nerf', 'Explosive damage 55 → 45.'],
    ['GADGET', 'Smoke Grenade', 'Buff', 'Larger smoke radius and duration 9 → 13 s.'],
    ['WEAPON', 'LH1', 'Nerf', 'Damage 44 → 40 and falloff starts at 35 m instead of 50 m.'],
    ['WEAPON', 'SR-84', 'Buff', 'Damage 118 → 122.'],
    ['WEAPON', 'XP-54', 'Nerf', 'Magazine size 36 → 34.'],
  ]},
  {version: '8.5.0', date: '2025-10-16', slug: '850', summary: 'Rushdown temporarily boosts speed in World Tour after picking up an opponent’s drop.'},
];

export const patchNotes = notes.map(note => ({
  ...note,
  displayDate: note.date.replaceAll('-', '.'),
  url: `https://www.reachthefinals.com/patchnotes/${note.slug}`,
  changes: (note.changes ?? []).map(([type, item, direction, summary]) => ({type, item, direction, summary})),
}));

export function itemPatchHistory(item: Pick<Equipment, 'name' | 'type'>) {
  const name = item.name.trim().toLowerCase();
  return patchNotes.flatMap(({changes, version, date, displayDate, url}) => changes
    .filter(change => change.type === item.type && change.item.toLowerCase() === name)
    .map(change => ({...change, version, date, displayDate, url})));
}
