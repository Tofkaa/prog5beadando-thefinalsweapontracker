import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {Comparison} from '../model/equipment.model';

export interface SavedComparisonSummary {
  id: number;
  name: string;
  firstName: string;
  secondName: string;
}

export interface SavedComparison {
  id: number;
  name: string;
  comparison: Comparison;
}

@Injectable({providedIn: 'root'})
export class SavedComparisonService {
  private readonly path = '/api/saved-comparisons';

  constructor(private readonly http: HttpClient) {}

  list(): Observable<SavedComparisonSummary[]> {
    return this.http.get<SavedComparisonSummary[]>(this.path);
  }

  get(id: string): Observable<SavedComparison> {
    return this.http.get<SavedComparison>(`${this.path}/${encodeURIComponent(id)}`);
  }

  save(name: string, firstId: number, secondId: number): Observable<SavedComparisonSummary> {
    return this.http.post<SavedComparisonSummary>(this.path, {name, firstId, secondId});
  }

  rename(id: number, name: string): Observable<void> {
    return this.http.patch<void>(`${this.path}/${id}`, {name});
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.path}/${id}`);
  }
}
