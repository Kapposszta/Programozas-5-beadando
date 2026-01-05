export interface Assignment {
  id: number;
  title: string;
  description: string;
  deadline: string;
  archived: boolean;
}
export interface CreateAssignment {
  title: string;
  description: string;
  deadline: string;
}
