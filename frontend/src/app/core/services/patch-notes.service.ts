import {HttpClient} from '@angular/common/http';
import {Injectable, inject} from '@angular/core';
import {PatchEdit, PatchNote} from '../model/patch-notes';

@Injectable({providedIn: 'root'})
export class PatchNotesService {
  private readonly http = inject(HttpClient);
  private readonly adminUrl = '/api/admin/patch-notes';

  list() {
    return this.http.get<PatchNote[]>('/api/patch-notes');
  }

  save(edit: PatchEdit) {
    return edit.revision === undefined
      ? this.http.post<PatchNote>(this.adminUrl, edit)
      : this.http.put<PatchNote>(this.adminUrl + '/' + encodeURIComponent(edit.version), edit);
  }
}
