import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../base/service/auth.sevice';
import { CardComponent } from '../../components/card/card.component';
import { InputComponent } from '../../components/input/input.component';
import { ButtonComponent } from '../../components/button/button.component';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink, CardComponent, InputComponent, ButtonComponent],
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  // email pré-rempli quand on arrive depuis l'inscription
  private readonly registeredEmail = this.route.snapshot.queryParamMap.get('email');

  form = new FormGroup({
    email: new FormControl(this.registeredEmail ?? '', [Validators.required, Validators.email]),
    password: new FormControl('', Validators.required),
  });

  loading = signal(false);
  errorMessage = signal<string | null>(null);
  justRegistered = signal(this.registeredEmail !== null);

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.errorMessage.set(null);

    this.authService.login({
      email: this.form.value.email!,
      password: this.form.value.password!,
    }).subscribe({
      next: () => {
        const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl') ?? '/account';
        this.router.navigateByUrl(returnUrl);
      },
      error: (error: HttpErrorResponse) => {
        this.loading.set(false);
        this.justRegistered.set(false);
        if (error.status === 401) {
          this.errorMessage.set('E-mail ou mot de passe incorrect');
        } else {
          this.errorMessage.set('Connexion impossible, réessaie plus tard');
        }
      },
    });
  }
}
