# TP : Initiation aux Tests et à la Qualité du Code (Fullstack)

Bienvenue dans ce projet d'apprentissage ! Ce TP a pour objectif de vous faire découvrir et pratiquer l'écriture de tests automatisés et la mise en place de la qualité logicielle sur une stack Fullstack classique : **Java Spring Boot** (Backend) et **Angular** (Frontend).

---

## 🎯 Objectif du TP
Comprendre la différence entre les différents types de tests (**Unitaires** et **Intégration**) et savoir comment isoler les composants ou interagir avec une base de données en mémoire.

---

## 🏗️ Structure Globale du Projet

Le projet est divisé en deux parties autonomes :

```text
testing-java-angular/
├── backend/                  # Partie Backend (Spring Boot + Maven)
│   ├── pom.xml               # Fichier de dépendances Maven (JPA, H2, Test Starter)
│   └── src/
│       ├── main/java/...     # Code de l'application
│       └── test/java/...     # Code de nos tests
└── frontend/                 # Partie Frontend (Angular 17)
    ├── package.json          # Fichier de configuration NPM (Scripts, Karma, Jasmine)
    └── src/app/
        └── user-form/        # Composant de formulaire d'inscription testé
```

---

## 🖥️ Le Backend : Spring Boot & H2

Le backend gère l'inscription des utilisateurs. Il valide les données et les enregistre dans une base de données.

### ⚙️ Fonctionnalités & Règles Métier
1. Un nom d'utilisateur doit contenir **au moins 4 caractères**.
2. Un nom d'utilisateur doit être **unique** (non déjà enregistré en base).

### 🧪 Stratégie de Test du Backend
Nous avons implémenté trois types de tests complémentaires :

1. **Test Unitaire (`UserServiceTest`) :**
   * **But :** Tester uniquement la logique métier de `UserService`.
   * **Méthode :** On isole le service en simulant la base de données à l'aide d'un **Mock** de `UserRepository` via le framework **Mockito**.
2. **Test d'Intégration Web (`UserControllerTest`) :**
   * **But :** Tester l'exposition de l'API REST `/api/users`.
   * **Méthode :** On utilise `@WebMvcTest` et `MockMvc` pour simuler des appels HTTP (POST) et vérifier les codes de retour (`201 Created` ou `400 Bad Request`).
3. **Test d'Intégration Données (`UserRepositoryTest`) :**
   * **But :** Tester que les requêtes SQL vers la base de données fonctionnent.
   * **Méthode :** On utilise `@DataJpaTest` et une base de données en mémoire **H2** pour tester la persistance réelle sans impacter de base de données de production.

### 🚀 Comment lancer les tests backend ?
Déplacez-vous dans le dossier `backend` et exécutez la commande suivante :
```bash
cd backend
mvn clean test
```

---

## 🎨 Le Frontend : Angular 17

Le frontend affiche un formulaire d'inscription moderne pour capturer le pseudonyme et l'email de l'utilisateur.

### ⚙️ Fonctionnalités & Règles Métier
* Formulaire réactif (`ReactiveFormsModule`) avec les validations suivantes :
  * **Username :** Requis, minimum 4 caractères.
  * **Email :** Requis, format email valide (`xxx@yyy.zzz`).
* Le bouton "S'inscrire" reste **désactivé** tant que le formulaire n'est pas entièrement valide.

### 🧪 Stratégie de Test du Frontend
Dans `user-form.component.spec.ts`, nous utilisons **Jasmine** et **TestBed** pour valider le comportement de l'interface :
1. **Validation par défaut :** S'assurer que le formulaire commence dans un état invalide.
2. **Validation des champs :** Simuler la saisie d'un texte invalide (ex: `"abc"` pour le pseudo ou `"email-invalide"`) et vérifier que les contrôles de formulaire détectent l'erreur.
3. **Comportement de soumission :** Simuler un clic de soumission avec des données valides, s'assurer que l'événement `@Output` est émis avec les bonnes données et que le formulaire se réinitialise.

### 🚀 Comment lancer les tests frontend ?
Déplacez-vous dans le dossier `frontend` et exécutez l'une des commandes suivantes :

* **Mode interactif (ouvre un navigateur) :**
  ```bash
  cd frontend
  npm test
  ```
* **Mode Headless (idéal pour la CI, sans ouvrir de fenêtre) :**
  ```bash
  cd frontend
  npx ng test --watch=false --browsers=ChromeHeadless
  ```

---

## 🧠 Concepts Clés à Retenir pour le Futur
* **Le Mocking (avec Mockito) :** Permet d'isoler une classe en simulant le comportement de ses dépendances (évite d'appeler une vraie API ou une vraie base de données lors d'un test unitaire).
* **L'Assertion :** La vérification finale d'un test (ex: `assertEquals` en Java, `expect(...).toBe()` en JavaScript).
* **Le Rollback automatique :** L'annotation `@DataJpaTest` annule toutes les modifications en base à la fin de chaque test pour que le test suivant démarre dans un état propre.
