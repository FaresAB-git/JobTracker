import { Component, effect, inject, signal } from '@angular/core';
import { rxResource } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { UserService } from '../../base/service/user.service';
import { AuthService } from '../../base/service/auth.sevice';
import { CardComponent } from '../../components/card/card.component';
import { InputComponent } from '../../components/input/input.component';
import { ButtonComponent } from '../../components/button/button.component';

@Component({
  selector: 'app-account',
  imports: [ReactiveFormsModule, CardComponent, InputComponent, ButtonComponent],
  templateUrl: './account.component.html',
  styleUrl: './account.component.css'
})
export class AccountComponent {
  private readonly userService = inject(UserService);
  private readonly authService = inject(AuthService);

  user = rxResource({
    loader: () => this.userService.getCurrentUser(),
  });

  infoForm = new FormGroup({
    firstName: new FormControl('', [Validators.required, Validators.maxLength(100)]),
    lastName: new FormControl('', [Validators.required, Validators.maxLength(100)]),
    email: new FormControl('', [Validators.required, Validators.email]),
  });

  passwordForm = new FormGroup({
    currentPassword: new FormControl('', Validators.required),
    newPassword: new FormControl('', [Validators.required, Validators.minLength(12), Validators.maxLength(72)]),
  });

  infoSaving = signal(false);
  infoMessage = signal<string | null>(null);
  infoError = signal<string | null>(null);

  passwordSaving = signal(false);
  passwordMessage = signal<string | null>(null);
  passwordError = signal<string | null>(null);

  constructor() {
    // remplit le formulaire quand l'utilisateur est chargé
    effect(() => {
      const user = this.user.value();
      if (user) {
        this.infoForm.setValue({
          firstName: user.firstName,
          lastName: user.lastName,
          email: user.email,
        });
      }
    });
  }

  saveInfo(): void {
    if (this.infoForm.invalid) {
      this.infoForm.markAllAsTouched();
      return;
    }

    this.infoSaving.set(true);
    this.infoMessage.set(null);
    this.infoError.set(null);

    this.userService.updateCurrentUser({
      firstName: this.infoForm.value.firstName!,
      lastName: this.infoForm.value.lastName!,
      email: this.infoForm.value.email!,
    }).subscribe({
      next: (user) => {
        this.infoSaving.set(false);
        this.infoMessage.set('Informations enregistrées');
        this.user.set(user);
      },
      error: (error: HttpErrorResponse) => {
        this.infoSaving.set(false);
        this.infoError.set(error.error?.message ?? 'Enregistrement impossible');
      },
    });
  }

  changePassword(): void {
    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      return;
    }

    this.passwordSaving.set(true);
    this.passwordMessage.set(null);
    this.passwordError.set(null);

    this.userService.changePassword({
      currentPassword: this.passwordForm.value.currentPassword!,
      newPassword: this.passwordForm.value.newPassword!,
    }).subscribe({
      next: () => {
        this.passwordSaving.set(false);
        this.passwordMessage.set('Mot de passe modifié');
        this.passwordForm.reset();
      },
      error: (error: HttpErrorResponse) => {
        this.passwordSaving.set(false);
        this.passwordError.set(error.error?.message ?? 'Modification impossible');
      },
    });
  }

  deleteAccount(): void {
    const confirmed = confirm('Supprimer ton compte ? Toutes tes données seront effacées définitivement.');
    if (!confirmed) {
      return;
    }

    this.userService.deleteCurrentUser().subscribe({
      next: () => this.authService.logout(),
      error: () => alert('Suppression impossible, réessaie plus tard'),
    });
  }

  logout(): void {
    this.authService.logout();
  }
}
