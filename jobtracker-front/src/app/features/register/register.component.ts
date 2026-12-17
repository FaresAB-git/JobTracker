import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService } from '../../base/service/auth.sevice';
import { CardComponent } from '../../components/card/card.component';
import { InputComponent } from '../../components/input/input.component';
import { ButtonComponent } from '../../components/button/button.component';

@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule, RouterLink, CardComponent, InputComponent, ButtonComponent],
  templateUrl: './register.component.html',
  styleUrl: './register.component.css'
})
export class RegisterComponent {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  form = new FormGroup({
    firstName: new FormControl('', [Validators.required, Validators.maxLength(100)]),
    lastName: new FormControl('', [Validators.required, Validators.maxLength(100)]),
    email: new FormControl('', [Validators.required, Validators.email]),
    password: new FormControl('', [Validators.required, Validators.minLength(12), Validators.maxLength(72)]),
  });

  loading = signal(false);
  errorMessage = signal<string | null>(null);

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.errorMessage.set('Vérifie les champs en rouge');
      return;
    }

    this.loading.set(true);
    this.errorMessage.set(null);

    const email = this.form.value.email!;

    this.authService.register({
      firstName: this.form.value.firstName!,
      lastName: this.form.value.lastName!,
      email: email,
      password: this.form.value.password!,
    }).subscribe({
      next: () => {
        this.router.navigate(['/login'], { queryParams: { email: email } });
      },
      error: (error: HttpErrorResponse) => {
        this.loading.set(false);
        if (error.status === 409 || error.status === 400) {
          this.errorMessage.set(error.error?.message ?? 'Inscription impossible');
        } else {
          this.errorMessage.set('Inscription impossible, réessaie plus tard');
        }
      },
    });
  }
}
