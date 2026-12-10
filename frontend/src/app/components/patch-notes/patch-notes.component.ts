import {Component, computed, signal} from '@angular/core';
import {RouterLink} from '@angular/router';

const patchNotes = [
  {
    version: '12.7.0',
    date: '2026-12-10',
    url: 'https://www.reachthefinals.com/patchnotes/12-70',
    highlights: [
      {heading: 'Weapon balance', text: 'The 93R gains damage. The CB-01 Repeater hits harder at a lower fire rate, while the Chimera-XB loses damage and fire rate.'},
      {heading: 'Gadgets and modes', text: 'The Mimic Device receives a damage-handling fix. Cashout and Ranked vaults take longer to open.'},
    ],
  },
  {
    version: '12.6.0',
    date: '2026-12-03',
    url: 'https://www.reachthefinals.com/patchnotes/12-60',
    highlights: [
      {heading: 'Third anniversary', text: 'The anniversary bundle returns with skins for the Sledgehammer, XP-54 and FAMAS.'},
    ],
  },
  {
    version: '12.5.0',
    date: '2026-11-26',
    url: 'https://www.reachthefinals.com/patchnotes/12-50',
    highlights: [
      {heading: 'The Grand Major', text: 'The update previews the 2026 Stockholm tournament and its Twitch Drops.'},
    ],
  },
  {
    version: '8.5.0',
    date: '2025-10-16',
    url: 'https://www.reachthefinals.com/patchnotes/850',
    highlights: [
      {heading: 'World Tour', text: 'The Rushdown event gives contestants a short speed boost when they pick up a drop from an eliminated opponent.'},
      {heading: 'Store', text: 'The update introduces Halloween cosmetics and previews five esports team bundles.'},
    ],
  },
].map(note => ({...note, displayDate: note.date.replaceAll('-', '.')}));

@Component({
  selector: 'app-patch-notes',
  imports: [RouterLink],
  templateUrl: './patch-notes.component.html',
  styleUrl: './patch-notes.component.css',
})
export class PatchNotesComponent {
  protected readonly query = signal('');
  protected readonly notes = computed(() => {
    const query = this.query().trim().toLowerCase();
    return patchNotes.filter(note => [
      `update ${note.version}`, note.date, note.displayDate,
      ...note.highlights.flatMap(({heading, text}) => [heading, text]),
    ].some(value => value.toLowerCase().includes(query)));
  });
}
