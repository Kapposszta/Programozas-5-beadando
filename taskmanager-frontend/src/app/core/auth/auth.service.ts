import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export type Role = 'STUDENT' | 'INSTRUCTOR';

export interface MeDTO {
  id: number;
  name: string;
  email: string;
  role: Role;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private uKey = 'auth_u';
  private pKey = 'auth_p';

  me: MeDTO | null = null;

  constructor(private http: HttpClient) {}

  setCredentials(username: string, password: string) {
    localStorage.setItem(this.uKey, username);
    localStorage.setItem(this.pKey, password);
  }

  clear() {
    localStorage.removeItem(this.uKey);
    localStorage.removeItem(this.pKey);
    this.me = null;
  }

  isLoggedIn(): boolean {
    return !!localStorage.getItem(this.uKey) && !!localStorage.getItem(this.pKey);
  }

  getAuthHeader(): string | null {
    const u = localStorage.getItem(this.uKey);
    const p = localStorage.getItem(this.pKey);
    if (!u || !p) return null;
    return 'Basic ' + btoa(`${u}:${p}`);
  }

  async fetchMe(): Promise<MeDTO> {
    const me = await this.http.get<MeDTO>(`${environment.apiBaseUrl}/api/me`).toPromise();
    this.me = me ?? null;
    return me!;
  }

  async login(username: string, password: string): Promise<void> {
    this.setCredentials(username, password);
    try {
      await this.fetchMe();
    } catch (e) {
      this.clear();
      throw e;
    }
  }

  logout(): void {
    this.clear();
  }

  isInstructor(): boolean {
    return this.me?.role === 'INSTRUCTOR';
  }

  isStudent(): boolean {
    return this.me?.role === 'STUDENT';
  }
}
