import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {Catalog, Comparison, Equipment} from '../model/equipment.model';

@Injectable({
  providedIn: 'root',
})
export class EquipmentService {
  constructor(private readonly http: HttpClient) {}

  list(catalog: Catalog): Observable<Equipment[]> {
    return this.http.get<Equipment[]>(`/api/${catalog}`);
  }

  compare(firstId: string, secondId: string): Observable<Comparison> {
    return this.http.get<Comparison>('/api/comparisons', {params: {firstId, secondId}});
  }
}
