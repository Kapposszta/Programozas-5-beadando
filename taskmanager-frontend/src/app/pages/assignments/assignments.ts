import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AssignmentService } from '../../core/service/assignment.service';
import { Assignment } from '../../core/model/assignment';
import { AuthService } from '../../core/auth/auth.service';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

@Component({
  selector: 'app-assignments',
  imports: [RouterLink, ReactiveFormsModule],
  templateUrl: './assignments.html',
  styleUrl: './assignments.css',
})
export class Assignments {
  list: Assignment[] = [];

  createForm: FormGroup;

  constructor(
    private api: AssignmentService,
    private router: Router,
    public auth: AuthService,
    fb: FormBuilder
  ) {
    this.createForm = fb.group({
      title: ['', [Validators.required]],
      description: ['', [Validators.required]],
      deadline: ['', [Validators.required]],
    });

    this.load();
  }

  load() {
    this.api.list().subscribe({
      next: (data) => {
        console.log('assignments:', data);
        this.list = data;
      },
      error: (err) => {
        console.error(err);
        alert(`Failed to load assignments (status: ${err?.status ?? 'unknown'})`);
      },
    });
  }

  create() {
    if (this.createForm.invalid) {
      alert('Fill all fields!');
      return;
    }

    const body = {
      title: this.createForm.value.title,
      description: this.createForm.value.description,
      deadline: new Date(this.createForm.value.deadline).toISOString(),
    };

    this.api.create(body).subscribe({
      next: () => {
        alert('Created!');
        this.createForm.reset();
        this.load();
      },
      error: (err) => {
        console.error(err);
        alert(`Create failed (status: ${err?.status ?? 'unknown'})`);
      },
    });
  }
}
