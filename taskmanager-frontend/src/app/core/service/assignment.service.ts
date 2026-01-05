import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Assignment, CreateAssignment } from '../model/assignment';

@Injectable({ providedIn: 'root' })
export class AssignmentService {
  private base = environment.apiBaseUrl + '/api/assignments';

  constructor(private http: HttpClient) {}

  list() {
    return this.http.get<Assignment[]>(this.base);
  }

  getOne(id: number) {
    return this.http.get<Assignment>(`${this.base}/${id}`);
  }

  create(body: CreateAssignment) {
    return this.http.post<Assignment>(this.base, body);
  }
}
