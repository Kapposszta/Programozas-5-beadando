import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';

import { AssignmentService } from '../../core/service/assignment.service';
import { SubmissionService } from '../../core/service/submission.service';
import { AuthService } from '../../core/auth/auth.service';

import { Assignment } from '../../core/model/assignment';
import { Submission } from '../../core/model/submission';

@Component({
  selector: 'app-assignment-detail',
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './assignment-detail.html',
})
export class AssignmentDetail {
  assignment: Assignment | null = null;
  id: number;

  loading = true;
  errorMsg: string | null = null;

  mySubmission: Submission | null = null;
  mySubmissionLoading = false;
  mySubmissionNotFound = false;

  submitForm: FormGroup;

  submissions: Submission[] = [];
  submissionsLoading = false;
  submissionsError: string | null = null;

  gradeForms: Record<number, FormGroup> = {};

  constructor(
    route: ActivatedRoute,
    private assignmentsApi: AssignmentService,
    private submissionsApi: SubmissionService,
    public auth: AuthService,
    private cdr: ChangeDetectorRef,
    fb: FormBuilder
  ) {
    this.id = Number(route.snapshot.paramMap.get('id'));

    this.submitForm = fb.group({
      textAnswer: [''],
      fileUrl: [''],
    });

    this.load();
  }

  load() {
    this.loading = true;
    this.errorMsg = null;

    this.assignmentsApi.getOne(this.id).subscribe({
      next: (a) => {
        this.assignment = a;
        this.loading = false;

        if (this.auth.isStudent()) {
          this.loadMySubmission();
        }
        if (this.auth.isInstructor()) {
          this.loadSubmissions();
        }

        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Load assignment error:', err);
        this.assignment = null;
        this.loading = false;
        this.errorMsg = `Failed to load assignment. Status: ${err?.status ?? 'unknown'}`;
      },
    });
  }

  loadMySubmission() {
    this.mySubmissionLoading = true;
    this.mySubmissionNotFound = false;
    this.mySubmission = null;

    this.submissionsApi.getMySubmission(this.id).subscribe({
      next: (s) => {
        this.mySubmission = s;
        this.mySubmissionLoading = false;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('getMySubmission error:', err);

        if (err?.status === 404) {
          this.mySubmissionNotFound = true;
          this.mySubmissionLoading = false;
          this.cdr.detectChanges();
          return;
        }

        this.mySubmissionNotFound = false;
        this.mySubmissionLoading = false;
        this.cdr.detectChanges();
      },
    });
  }

  submit() {
    const body = this.submitForm.value;

    this.submissionsApi.submit(this.id, body).subscribe({
      next: () => {
        alert('Leadás sikeres!');
        this.submitForm.reset();

        this.loadMySubmission();
      },
      error: (err) => {
        console.error(err);
        alert(`Leadás sikertelen (status: ${err?.status ?? 'unknown'})`);
      },
    });
  }

  loadSubmissions() {
    this.submissionsLoading = true;
    this.submissionsError = null;

    this.submissionsApi.listForAssignment(this.id).subscribe({
      next: (list) => {
        this.submissions = list ?? [];
        this.submissionsLoading = false;

        for (const s of this.submissions) {
          if (!this.gradeForms[s.id]) {
            this.gradeForms[s.id] = new FormBuilder().group({
              score: [s.score ?? 0, [Validators.required, Validators.min(0), Validators.max(100)]],
              feedback: [s.feedback ?? ''],
            });
          }
        }

        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error(err);
        this.submissions = [];
        this.submissionsLoading = false;
        this.submissionsError = `Failed to load submissions (status: ${err?.status ?? 'unknown'})`;
      },
    });
  }

  grade(submissionId: number) {
    const form = this.gradeForms[submissionId];
    if (!form || form.invalid) {
      alert('Érvénytelen pontszám (0–100).');
      return;
    }

    this.submissionsApi.grade(submissionId, form.value).subscribe({
      next: () => {
        alert('Osztályzás mentve!');
        this.loadSubmissions();
      },
      error: (err) => {
        console.error(err);
        alert(`Osztályzás sikertelen (status: ${err?.status ?? 'unknown'})`);
      },
    });
  }
}
