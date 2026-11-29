import {Component, inject, OnInit} from '@angular/core';
import { RouterOutlet } from '@angular/router';
import {AuthService} from './base/service/auth.sevice';
import {HttpClient} from '@angular/common/http';
import {environment} from '../environments/environment';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {

  private readonly http = inject(HttpClient);

  ngOnInit(): void {
    this.http.get(`${environment.apiUrl}/users/me`).subscribe({
      next: (user) => console.log('/users/me OK', user),
      error: (error) => console.error('Erreur', error.status),
    });
  }

}
