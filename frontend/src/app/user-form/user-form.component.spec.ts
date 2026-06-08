import { ComponentFixture, TestBed } from '@angular/core/testing';
import { UserFormComponent } from './user-form.component';
import { ReactiveFormsModule } from '@angular/forms';

describe('UserFormComponent', () => {
  let component: UserFormComponent;
  let fixture: ComponentFixture<UserFormComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [UserFormComponent, ReactiveFormsModule]
    }).compileComponents();

    fixture = TestBed.createComponent(UserFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('devrait créer le composant', () => {
    expect(component).toBeTruthy();
  });

  it('devrait être invalide par défaut (champs vides)', () => {
    expect(component.userForm.valid).toBeFalse();
  });

  describe('Validation du champ username', () => {
    it('devrait être invalide si le nom est vide (required)', () => {
      const usernameControl = component.userForm.get('username');
      usernameControl?.setValue('');
      expect(usernameControl?.valid).toBeFalse();
      expect(usernameControl?.errors?.['required']).toBeTruthy();
    });

    it('devrait être invalide si le nom fait moins de 4 caractères (minlength)', () => {
      const usernameControl = component.userForm.get('username');
      usernameControl?.setValue('abc');
      expect(usernameControl?.valid).toBeFalse();
      expect(usernameControl?.errors?.['minlength']).toBeTruthy();
    });

    it('devrait être valide si le nom fait au moins 4 caractères', () => {
      const usernameControl = component.userForm.get('username');
      usernameControl?.setValue('alex');
      expect(usernameControl?.valid).toBeTrue();
    });
  });

  describe('Validation du champ email', () => {
    it('devrait être invalide si l\'email est vide (required)', () => {
      const emailControl = component.userForm.get('email');
      emailControl?.setValue('');
      expect(emailControl?.valid).toBeFalse();
      expect(emailControl?.errors?.['required']).toBeTruthy();
    });

    it('devrait être invalide si le format de l\'email n\'est pas respecté (email)', () => {
      const emailControl = component.userForm.get('email');
      emailControl?.setValue('invalid-email');
      expect(emailControl?.valid).toBeFalse();
      expect(emailControl?.errors?.['email']).toBeTruthy();
    });

    it('devrait être valide si le format de l\'email est correct', () => {
      const emailControl = component.userForm.get('email');
      emailControl?.setValue('alex@example.com');
      expect(emailControl?.valid).toBeTrue();
    });
  });

  describe('Soumission du formulaire', () => {
    it('devrait émettre l\'événement userRegistered et réinitialiser le formulaire si les données sont valides', () => {
      // Espionner l'émetteur d'événements (EventEmitter)
      spyOn(component.userRegistered, 'emit');

      // Remplir le formulaire avec des valeurs valides
      component.userForm.setValue({
        username: 'marcel',
        email: 'marcel@example.com'
      });
      expect(component.userForm.valid).toBeTrue();

      // Soumettre le formulaire
      component.onSubmit();

      // Vérifier que l'événement a bien été émis avec les bonnes données
      expect(component.userRegistered.emit).toHaveBeenCalledWith({
        username: 'marcel',
        email: 'marcel@example.com'
      });

      // Vérifier que le formulaire a été réinitialisé après soumission
      expect(component.userForm.get('username')?.value).toBeNull();
      expect(component.userForm.get('email')?.value).toBeNull();
    });

    it('ne devrait pas émettre l\'événement si le formulaire est invalide', () => {
      spyOn(component.userRegistered, 'emit');

      component.userForm.setValue({
        username: 'abc', // Invalide (moins de 4 caractères)
        email: 'invalide'
      });
      expect(component.userForm.valid).toBeFalse();

      component.onSubmit();

      expect(component.userRegistered.emit).not.toHaveBeenCalled();
    });
  });
});
