import {Routes} from '@angular/router';
import {AccountComponent} from './components/account/account.component';
import {CatalogAdminComponent} from './components/catalog-admin/catalog-admin.component';
import {CatalogComponent} from './components/catalog/catalog.component';
import {ComparisonComponent} from './components/comparison/comparison.component';
import {HomeComponent} from './components/home/home.component';
import {SavedComparisonsComponent} from './components/saved-comparisons/saved-comparisons.component';

export const routes: Routes = [
  {path: '', component: HomeComponent, pathMatch: 'full'},
  {path: 'weapons', component: CatalogComponent, data: {catalog: 'weapons'}},
  {path: 'gadgets', children: [
    {path: '', component: CatalogComponent, data: {catalog: 'gadgets'}, pathMatch: 'full'},
    {path: 'specializations', component: CatalogComponent, data: {catalog: 'specializations'}},
  ]},
  {path: 'patch-notes', title: 'Patch Notes | THE FINALS Weapon Tracker',
    loadComponent: () => import('./components/patch-notes/patch-notes.component').then(module => module.PatchNotesComponent)},
  {path: 'compare', component: ComparisonComponent},
  {path: 'login', component: AccountComponent},
  {path: 'register', component: AccountComponent, data: {registering: true}},
  {path: 'saved', component: SavedComparisonsComponent},
  {path: 'admin', component: CatalogAdminComponent},
  {path: 'admin/patch-notes', title: 'Manage patch notes | THE FINALS Weapon Tracker',
    loadComponent: () => import('./components/patch-admin/patch-admin.component').then(module => module.PatchAdminComponent)},
];
