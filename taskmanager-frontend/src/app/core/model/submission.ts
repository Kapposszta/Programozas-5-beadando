export interface Submission {
  id: number;
  assignmentId: number;
  submittedAt: string;
  textAnswer?: string;
  fileUrl?: string;
  score?: number;
  feedback?: string;
}
export interface CreateSubmission {
  textAnswer?: string;
  fileUrl?: string;
}
export interface GradeSubmission {
  score: number;
  feedback?: string;
}
