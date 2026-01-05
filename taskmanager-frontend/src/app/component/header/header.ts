import { Component } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'app-header',
  imports: [RouterLink],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class Header {
  constructor(public auth: AuthService, private router: Router) {
    this.refreshMe();
  }

  async refreshMe() {
    if (this.auth.isLoggedIn() && !this.auth.me) {
      try {
        await this.auth.fetchMe();
      } catch {
        this.auth.logout();
      }
    }
  }

  logout() {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
