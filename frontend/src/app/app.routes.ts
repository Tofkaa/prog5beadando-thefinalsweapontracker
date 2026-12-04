import {Routes} from '@angular/router';
import {ComparisonComponent} from './components/comparison/comparison.component';
import {WeaponListComponent} from './components/weapon-list/weapon-list.component';

export const routes: Routes = [
  {path: 'weapons', component: WeaponListComponent},
  {path: 'compare', component: ComparisonComponent},
  {path: '', redirectTo: 'weapons', pathMatch: 'full'},
];
