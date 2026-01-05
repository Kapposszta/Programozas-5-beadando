import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Submission } from '../model/submission';

export interface CreateSubmission {
  textAnswer?: string;
  fileUrl?: string;
}

export interface GradeDTO {
  score: number;
  feedback?: string;
}

@Injectable({ providedIn: 'root' })
export class SubmissionService {
  private base = `${environment.apiBaseUrl}/api`;

  constructor(private http: HttpClient) {}

  submit(assignmentId: number, body: CreateSubmission) {
    return this.http.post<Submission>(`${this.base}/assignments/${assignmentId}/submit`, body);
  }

  getMySubmission(assignmentId: number) {
    return this.http.get<Submission>(`${this.base}/assignments/${assignmentId}/my-submission`);
  }

  listForAssignment(assignmentId: number) {
    return this.http.get<Submission[]>(`${this.base}/assignments/${assignmentId}/submissions`);
  }

  grade(submissionId: number, dto: GradeDTO) {
    return this.http.put<Submission>(`${this.base}/submissions/${submissionId}/grade`, dto);
  }
}
