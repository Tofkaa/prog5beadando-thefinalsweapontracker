import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {Equipment} from '../model/equipment.model';

type WeaponKey = 'bodyDamage' | 'headshotDamage' | 'magazineSize' | 'reloadSeconds'
  | 'fireRateRpm' | 'falloffStartMeters' | 'falloffEndMeters' | 'minimumDamageMultiplier';
type GadgetKey = 'charges' | 'cooldownSeconds' | 'durationSeconds' | 'gadgetAmmo' | 'gadgetDamage' | 'gadgetHealth';
export type StatKey = WeaponKey | GadgetKey;

export type EquipmentRequest = Pick<Equipment, 'type' | 'name' | 'category' | 'contestantClasses' | 'source' | 'patchVersion'>
  & {weaponStats?: Partial<Pick<Equipment, WeaponKey>>; gadgetStats?: Partial<Pick<Equipment, GadgetKey>>};

export interface ArenyzeChange {
  before: Equipment | null;
  after: Omit<Equipment, 'id'>;
}

export interface ArenyzePreview {
  id: string;
  changes: ArenyzeChange[];
  skipped: string[];
}

@Injectable({providedIn: 'root'})
export class CatalogAdminService {
  private readonly path = '/api/admin/equipment';

  constructor(private readonly http: HttpClient) {}

  list(): Observable<Equipment[]> {
    return this.http.get<Equipment[]>(this.path);
  }

  save(request: EquipmentRequest, id?: number): Observable<Equipment> {
    return id === undefined ? this.http.post<Equipment>(this.path, request)
      : this.http.put<Equipment>(`${this.path}/${id}`, request);
  }

  archive(id: number): Observable<void> {
    return this.http.patch<void>(`${this.path}/${id}/archive`, null);
  }

  previewArenyze(): Observable<ArenyzePreview> {
    return this.http.post<ArenyzePreview>('/api/admin/arenyze/preview', null);
  }

  applyArenyze(id: string): Observable<void> {
    return this.http.post<void>(`/api/admin/arenyze/preview/${id}`, null);
  }
}
