# Admin Dashboard Code Explanation

Ce document explique le code du module **Admin Dashboard** cote Back-end, principalement les fichiers:

- `src/main/java/com/recruitment/dashboard/controller/DashboardController.java`
- `src/main/java/com/recruitment/dashboard/service/DashboardService.java`

Il explique aussi la logique CRUD utilisee par l'administrateur pour les utilisateurs et les offres d'emploi.

---

## 1. Role general du Admin Dashboard

Le **Admin Dashboard** permet a l'administrateur de superviser la plateforme.

Il permet de:

- consulter les statistiques globales de la plateforme;
- afficher la liste des utilisateurs;
- supprimer ou moderer un utilisateur;
- afficher la liste des offres;
- changer le statut d'une offre;
- supprimer une offre;
- consulter le profil detaille d'un utilisateur.

Dans le code, le module admin est dans le package:

```text
src/main/java/com/recruitment/dashboard
```

Il contient:

```text
dashboard
├── controller
│   └── DashboardController.java
├── dto
│   └── AdminMetricsResponse.java
└── service
    └── DashboardService.java
```

---

## 2. Fichier DashboardController.java

Chemin:

```text
src/main/java/com/recruitment/dashboard/controller/DashboardController.java
```

### Role du fichier

`DashboardController` est le controller REST du module admin.

Son role est de recevoir les requetes HTTP venant du Front-end admin, puis de deleguer la logique metier a `DashboardService`.

Il ne contient pas la logique metier complexe. Il fait surtout:

- exposer les endpoints REST;
- verifier l'acces admin;
- appeler le service;
- retourner une reponse HTTP;
- gerer les erreurs simples avec `try/catch`.

### Annotations importantes

```java
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMINISTRATOR')")
public class DashboardController
```

Explication:

- `@RestController`: indique que cette classe expose des APIs REST.
- `@RequestMapping("/api/admin")`: tous les endpoints commencent par `/api/admin`.
- `@PreAuthorize("hasRole('ADMINISTRATOR')")`: seuls les utilisateurs avec le role `ADMINISTRATOR` peuvent acceder a ces endpoints.

Donc, meme si un candidat ou un recruteur connait l'URL, il ne peut pas acceder a ces routes sans le bon role.

### Injection du service

```java
@Autowired
private DashboardService dashboardService;
```

Le controller utilise `DashboardService` pour executer la logique metier.

---

## 3. Endpoints dans DashboardController

## 3.1 GET /api/admin/metrics

Code:

```java
@GetMapping("/metrics")
public ResponseEntity<?> getMetrics()
```

### Role

Cet endpoint retourne les statistiques globales de la plateforme.

Il appelle:

```java
AdminMetricsResponse metrics = dashboardService.getMetrics();
```

### Donnees retournees

La reponse contient un objet `AdminMetricsResponse` avec:

- `totalCandidates`
- `totalRecruiters`
- `activeJobPostings`
- `totalApplications`
- `aiMatchingEfficiency`

### Ce que je dis au jury

> Cet endpoint donne a l'administrateur une vision globale de la plateforme: combien il y a de candidats, recruteurs, offres actives, candidatures, et la moyenne des scores de matching IA.

---

## 3.2 GET /api/admin/users

Code:

```java
@GetMapping("/users")
public ResponseEntity<?> getAllUsers()
```

### Role

Cet endpoint retourne tous les utilisateurs de la plateforme.

Il appelle:

```java
List<Map<String, Object>> users = dashboardService.getAllUsers();
```

### Pourquoi utiliser `Map<String, Object>` ici?

Parce que les informations affichees ne viennent pas uniquement de l'entite `User`.

Pour un candidat, le nom vient de `Candidate.firstName` et `Candidate.lastName`.

Pour un recruteur, le nom affiche vient de `Company.name`.

Pour un administrateur, le nom est fixe a `System Administrator`.

### Ce que je dis au jury

> Ici, je ne retourne pas seulement les donnees brutes de la table `app_user`. J'enrichis les donnees selon le role pour afficher un nom lisible dans le dashboard admin.

---

## 3.3 DELETE /api/admin/users/{id}

Code:

```java
@DeleteMapping("/users/{id}")
public ResponseEntity<?> deleteUser(@PathVariable Long id)
```

### Role

Cet endpoint permet a l'administrateur de supprimer ou moderer un utilisateur.

Il appelle:

```java
dashboardService.deleteUser(id);
```

### Logique

- Le controller recoit l'id dans l'URL.
- Il appelle le service.
- Si tout se passe bien, il retourne un message de succes.
- Si l'utilisateur n'existe pas, le service lance une exception.

### Ce que je dis au jury

> Cet endpoint represente la partie moderation utilisateur. L'administrateur peut supprimer un compte, et le service supprime aussi le profil associe selon le role.

---

## 3.4 GET /api/admin/jobs

Code:

```java
@GetMapping("/jobs")
public ResponseEntity<?> getAllJobs()
```

### Role

Cet endpoint retourne toutes les offres d'emploi, peu importe leur statut.

Il appelle:

```java
List<JobOffer> jobs = dashboardService.getAllJobs();
```

### Difference avec /api/jobs

`/api/jobs` est un endpoint public qui retourne seulement les offres actives.

`/api/admin/jobs` est un endpoint admin qui retourne toutes les offres, y compris les offres fermees.

### Ce que je dis au jury

> L'admin a une vue complete sur les offres, pas seulement les offres actives visibles par les candidats.

---

## 3.5 PUT /api/admin/jobs/{id}/status

Code:

```java
@PutMapping("/jobs/{id}/status")
public ResponseEntity<?> updateJobStatus(
        @PathVariable Long id,
        @RequestBody Map<String, String> request)
```

### Role

Cet endpoint permet a l'administrateur de changer le statut d'une offre.

Le body attendu est:

```json
{
  "status": "ACTIVE"
}
```

ou:

```json
{
  "status": "CLOSED"
}
```

### Logique dans le controller

1. Lire `status` depuis le body.
2. Verifier que `status` n'est pas null.
3. Convertir le texte en enum `JobStatus`:

```java
JobStatus status = JobStatus.valueOf(statusStr.toUpperCase());
```

4. Appeler:

```java
JobOffer updated = dashboardService.toggleJobStatusAdmin(id, status);
```

5. Retourner l'offre mise a jour.

### Gestion d'erreur

Si le statut est invalide, le controller retourne:

```text
Error: Invalid status value
```

### Ce que je dis au jury

> Cet endpoint ne fait pas seulement un update classique. Quand l'offre est fermee, son vecteur est supprime de Qdrant. Quand elle est reactivee, son embedding est regenere et stocke de nouveau dans Qdrant.

---

## 3.6 DELETE /api/admin/jobs/{id}

Code:

```java
@DeleteMapping("/jobs/{id}")
public ResponseEntity<?> deleteJob(@PathVariable Long id)
```

### Role

Cet endpoint permet a l'administrateur de supprimer une offre.

Il appelle:

```java
dashboardService.deleteJobAdmin(id);
```

### Logique

La suppression se fait a deux niveaux:

1. supprimer le vecteur de l'offre dans Qdrant;
2. supprimer l'offre dans MySQL.

### Ce que je dis au jury

> Comme les offres sont aussi utilisees dans le matching IA, supprimer une offre demande aussi de supprimer son embedding dans Qdrant pour eviter des resultats incoherents.

---

## 3.7 GET /api/admin/users/{id}/profile

Code:

```java
@GetMapping("/users/{id}/profile")
public ResponseEntity<?> getUserProfile(@PathVariable Long id)
```

### Role

Cet endpoint permet a l'administrateur de consulter le profil detaille d'un utilisateur.

Il appelle:

```java
Map<String, Object> profile = dashboardService.getUserProfileAdmin(id);
```

### Reponse selon le role

Si l'utilisateur est candidat, la reponse contient les informations candidat:

- candidateId
- firstName
- lastName
- phone
- skills
- experienceSummary
- resumeId
- resumeFilePath

Si l'utilisateur est recruteur, la reponse contient les informations entreprise:

- companyName
- companySector
- companyLocation
- companyWebsite
- companyDescription

### Ce que je dis au jury

> Cet endpoint permet a l'admin de voir plus que les informations de connexion. Il voit le profil metier selon le role de l'utilisateur.

---

# 4. Fichier DashboardService.java

Chemin:

```text
src/main/java/com/recruitment/dashboard/service/DashboardService.java
```

## Role du fichier

`DashboardService` contient la logique metier du dashboard administrateur.

Il communique avec plusieurs repositories:

```java
UserRepository
CandidateRepository
RecruiterRepository
JobOfferRepository
ApplicationRepository
ResumeRepository
```

Il communique aussi avec les services IA:

```java
VectorStoreService
GeminiAiService
```

Cela montre que le dashboard admin ne fait pas seulement de l'affichage. Il peut aussi modifier l'etat du systeme et garder Qdrant synchronise avec MySQL.

---

# 5. Methodes de DashboardService

## 5.1 getMetrics()

Code:

```java
public AdminMetricsResponse getMetrics()
```

### Role

Calcule les statistiques globales affichees dans le dashboard admin.

### Etapes

1. Compter les candidats:

```java
long totalCandidates = candidateRepository.count();
```

2. Compter les recruteurs:

```java
long totalRecruiters = recruiterRepository.count();
```

3. Compter les offres actives:

```java
long activeJobs = jobOfferRepository.findAll().stream()
        .filter(job -> job.getStatus() == JobStatus.ACTIVE)
        .count();
```

4. Recuperer toutes les candidatures:

```java
List<Application> allApps = applicationRepository.findAll();
```

5. Calculer le nombre total de candidatures:

```java
long totalApplications = allApps.size();
```

6. Calculer la moyenne des scores IA:

```java
avgScore = allApps.stream()
        .mapToDouble(app -> app.getMatchingScore() != null ? app.getMatchingScore() : 0.0)
        .average()
        .orElse(0.0);
```

7. Construire `AdminMetricsResponse`.

### Ce que je dis au jury

> Cette methode agrege les donnees de plusieurs modules: account, job et application. Elle donne une vue synthetique de l'activite globale de la plateforme.

---

## 5.2 getAllUsers()

Code:

```java
public List<Map<String, Object>> getAllUsers()
```

### Role

Retourne une liste simplifiee de tous les utilisateurs.

### Etapes

1. Recuperer tous les users:

```java
List<User> users = userRepository.findAll();
```

2. Pour chaque user, creer une map avec:

```java
id
email
role
createdAt
name
```

3. Determiner `name` selon le role.

### Si role CANDIDATE

Le service cherche le profil candidat:

```java
candidateRepository.findByUserId(u.getId())
```

Puis le nom devient:

```java
firstName + " " + lastName
```

### Si role RECRUITER

Le service cherche le recruteur:

```java
recruiterRepository.findByUserId(u.getId())
```

Puis le nom devient le nom de l'entreprise:

```java
r.getCompany().getName()
```

### Si role ADMINISTRATOR

Le nom devient:

```java
System Administrator
```

### Ce que je dis au jury

> Cette methode prepare une version propre des utilisateurs pour le front-end. Elle evite d'exposer directement toute l'entite `User`, notamment le password hash.

---

## 5.3 deleteUser(Long id)

Code:

```java
@Transactional
public void deleteUser(Long id)
```

### Role

Supprime un utilisateur et son profil associe.

### Pourquoi @Transactional?

Parce que la suppression peut toucher plusieurs tables.

Exemple:

- supprimer le profil candidat;
- supprimer ensuite le user.

Si une operation echoue, la transaction peut etre annulee pour eviter un etat incoherent.

### Etapes

1. Chercher le user:

```java
User user = userRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Error: User not found"));
```

2. Si le user est candidat:

```java
candidateRepository.findByUserId(id)
        .ifPresent(candidateRepository::delete);
```

3. Si le user est recruteur:

```java
recruiterRepository.findByUserId(id)
        .ifPresent(recruiterRepository::delete);
```

4. Supprimer le user:

```java
userRepository.delete(user);
```

### Type CRUD

Cette methode correspond a l'operation **DELETE** dans CRUD.

### Ce que je dis au jury

> Avant de supprimer l'utilisateur principal, je supprime son profil metier selon son role. Cela evite de garder un profil candidat ou recruteur orphelin.

---

## 5.4 getAllJobs()

Code:

```java
public List<JobOffer> getAllJobs()
```

### Role

Retourne toutes les offres d'emploi.

Code:

```java
return jobOfferRepository.findAll();
```

### Type CRUD

Cette methode correspond a l'operation **READ**.

### Ce que je dis au jury

> Cette methode donne a l'admin une vue complete de toutes les offres, actives ou fermees.

---

## 5.5 toggleJobStatusAdmin(Long id, JobStatus status)

Code:

```java
@Transactional
public JobOffer toggleJobStatusAdmin(Long id, JobStatus status)
```

### Role

Change le statut d'une offre depuis le dashboard admin.

### Etapes

1. Chercher l'offre:

```java
JobOffer jobOffer = jobOfferRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Error: Job offer not found"));
```

2. Modifier le statut:

```java
jobOffer.setStatus(status);
```

3. Sauvegarder dans MySQL:

```java
JobOffer updatedJob = jobOfferRepository.save(jobOffer);
```

4. Synchroniser Qdrant.

### Cas 1: status CLOSED

Si l'offre est fermee:

```java
vectorStoreService.deleteJobOfferVector(id);
```

Pourquoi?

Parce qu'une offre fermee ne doit plus apparaitre dans les resultats de matching IA.

### Cas 2: status ACTIVE

Si l'offre est reactivee:

```java
String textToEmbed = updatedJob.getTitle() + " " + updatedJob.getDescription() + " " + updatedJob.getRequiredSkills();
float[] embedding = geminiService.getEmbedding(textToEmbed);
vectorStoreService.saveJobOfferVector(updatedJob.getId(), updatedJob.getCompany().getId(), embedding);
```

Pourquoi?

Parce que l'offre doit redevenir disponible dans le matching IA. Donc on regenere son embedding et on le stocke dans Qdrant.

### Type CRUD

Cette methode correspond a l'operation **UPDATE**.

### Ce que je dis au jury

> Cette methode montre que l'admin dashboard n'est pas un simple CRUD. Il synchronise aussi la base vectorielle Qdrant avec l'etat metier de l'offre.

---

## 5.6 deleteJobAdmin(Long id)

Code:

```java
@Transactional
public void deleteJobAdmin(Long id)
```

### Role

Supprime une offre depuis le dashboard admin.

### Etapes

1. Chercher l'offre:

```java
JobOffer jobOffer = jobOfferRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Error: Job offer not found"));
```

2. Supprimer le vecteur Qdrant:

```java
vectorStoreService.deleteJobOfferVector(id);
```

3. Supprimer l'offre MySQL:

```java
jobOfferRepository.delete(jobOffer);
```

### Type CRUD

Cette methode correspond a l'operation **DELETE**.

### Ce que je dis au jury

> Quand l'admin supprime une offre, je supprime d'abord son vecteur Qdrant, puis l'entite relationnelle. Comme ca, le moteur IA ne garde pas une offre qui n'existe plus dans MySQL.

---

## 5.7 getUserProfileAdmin(Long userId)

Code:

```java
public Map<String, Object> getUserProfileAdmin(Long userId)
```

### Role

Retourne un profil detaille selon le role de l'utilisateur.

### Etapes communes

1. Chercher le user:

```java
User user = userRepository.findById(userId)
        .orElseThrow(() -> new RuntimeException("Error: User not found"));
```

2. Ajouter les informations communes:

```java
id
email
role
createdAt
```

### Si l'utilisateur est CANDIDATE

Le service ajoute:

```java
candidateId
firstName
lastName
phone
skills
experienceSummary
resumeId
resumeFilePath
```

Il utilise:

```java
candidateRepository.findByUserId(userId)
resumeRepository.findByCandidateId(c.getId())
```

### Si l'utilisateur est RECRUITER

Le service ajoute les informations entreprise:

```java
companyName
companySector
companyLocation
companyWebsite
companyDescription
```

Il utilise:

```java
recruiterRepository.findByUserId(userId)
```

### Type CRUD

Cette methode correspond a l'operation **READ**.

### Ce que je dis au jury

> Cette methode permet a l'admin de consulter un profil detaille sans creer plusieurs endpoints separes pour chaque role. Le service adapte la reponse selon le role.

---

# 6. CRUD Logique du Admin Dashboard

## 6.1 CRUD sur les utilisateurs

### READ users

Endpoint:

```text
GET /api/admin/users
```

Controller:

```java
DashboardController.getAllUsers()
```

Service:

```java
DashboardService.getAllUsers()
```

Role:

Afficher tous les utilisateurs avec un nom lisible selon leur role.

### READ user profile

Endpoint:

```text
GET /api/admin/users/{id}/profile
```

Controller:

```java
DashboardController.getUserProfile()
```

Service:

```java
DashboardService.getUserProfileAdmin()
```

Role:

Afficher les details d'un candidat ou d'un recruteur.

### DELETE user

Endpoint:

```text
DELETE /api/admin/users/{id}
```

Controller:

```java
DashboardController.deleteUser()
```

Service:

```java
DashboardService.deleteUser()
```

Role:

Supprimer/moderer un utilisateur et son profil associe.

### CREATE / UPDATE user

Dans ce dashboard admin, il n'y a pas d'endpoint pour creer ou modifier directement un utilisateur. La creation utilisateur se fait dans le module `auth` via:

```text
POST /api/auth/register
```

Donc, pour les users, l'admin dashboard implemente surtout:

- READ
- DELETE
- READ detail

---

## 6.2 CRUD sur les offres

### READ jobs

Endpoint:

```text
GET /api/admin/jobs
```

Controller:

```java
DashboardController.getAllJobs()
```

Service:

```java
DashboardService.getAllJobs()
```

Role:

Afficher toutes les offres.

### UPDATE job status

Endpoint:

```text
PUT /api/admin/jobs/{id}/status
```

Body:

```json
{
  "status": "CLOSED"
}
```

ou:

```json
{
  "status": "ACTIVE"
}
```

Controller:

```java
DashboardController.updateJobStatus()
```

Service:

```java
DashboardService.toggleJobStatusAdmin()
```

Role:

Changer le statut d'une offre et synchroniser Qdrant.

### DELETE job

Endpoint:

```text
DELETE /api/admin/jobs/{id}
```

Controller:

```java
DashboardController.deleteJob()
```

Service:

```java
DashboardService.deleteJobAdmin()
```

Role:

Supprimer une offre dans MySQL et son vecteur dans Qdrant.

### CREATE job

La creation d'offre n'est pas faite par l'admin dashboard. Elle est faite par le recruteur via:

```text
POST /api/recruiters/jobs
```

Donc, pour les jobs, l'admin dashboard implemente:

- READ
- UPDATE status
- DELETE

---

# 7. Relation entre Admin Dashboard, MySQL et Qdrant

Le dashboard admin agit sur deux types de stockage:

## MySQL

MySQL stocke les donnees metier:

- users;
- candidates;
- recruiters;
- resumes;
- jobs;
- applications.

Les repositories JPA lisent et modifient ces donnees.

## Qdrant

Qdrant stocke les embeddings des offres.

Quand une offre est fermee:

```java
vectorStoreService.deleteJobOfferVector(id);
```

Quand une offre est reactivee:

```java
float[] embedding = geminiService.getEmbedding(textToEmbed);
vectorStoreService.saveJobOfferVector(updatedJob.getId(), updatedJob.getCompany().getId(), embedding);
```

Quand une offre est supprimee:

```java
vectorStoreService.deleteJobOfferVector(id);
```

Cela garde la recherche IA coherente avec l'etat reel des offres.

---

# 8. Flow complet: admin ferme une offre

1. Admin clique sur un bouton dans le Front-end.
2. Le Front-end appelle:

```text
PUT /api/admin/jobs/{id}/status
```

3. `DashboardController.updateJobStatus()` recoit l'id et le status.
4. Le controller convertit le status en `JobStatus`.
5. Le controller appelle `DashboardService.toggleJobStatusAdmin()`.
6. Le service cherche l'offre dans MySQL.
7. Le service met le status a `CLOSED`.
8. Le service sauvegarde l'offre.
9. Le service supprime le vecteur de l'offre dans Qdrant.
10. L'offre ne participe plus au matching IA.

Phrase a dire:

> Quand l'admin ferme une offre, je ne change pas seulement un champ dans MySQL. Je supprime aussi son embedding dans Qdrant pour que l'offre ne soit plus recommandee aux candidats.

---

# 9. Flow complet: admin reactive une offre

1. Admin change le status vers `ACTIVE`.
2. Le controller appelle `toggleJobStatusAdmin()`.
3. Le service met le status a `ACTIVE`.
4. Le service sauvegarde l'offre dans MySQL.
5. Le service reconstruit le texte:

```java
title + description + requiredSkills
```

6. Le service appelle Gemini pour generer un embedding.
7. Le service sauvegarde le vecteur dans Qdrant.
8. L'offre redevient disponible dans le matching IA.

Phrase a dire:

> Quand une offre redevient active, je regenere son embedding pour la remettre dans le moteur de recommandation.

---

# 10. Flow complet: admin supprime une offre

1. Admin clique sur delete.
2. Le Front-end appelle:

```text
DELETE /api/admin/jobs/{id}
```

3. `DashboardController.deleteJob()` appelle `DashboardService.deleteJobAdmin()`.
4. Le service cherche l'offre.
5. Le service supprime son vecteur Qdrant.
6. Le service supprime l'offre MySQL.

Phrase a dire:

> La suppression d'une offre est faite proprement: on supprime le vecteur IA et ensuite l'entite relationnelle.

---

# 11. Flow complet: admin consulte les metrics

1. Admin ouvre le dashboard.
2. Front-end appelle:

```text
GET /api/admin/metrics
```

3. `DashboardController.getMetrics()` appelle `DashboardService.getMetrics()`.
4. Le service calcule:

```text
total candidates
total recruiters
active jobs
total applications
average AI score
```

5. Le controller retourne `AdminMetricsResponse`.
6. Le Front-end affiche les cards de metrics.

Phrase a dire:

> Les metrics sont calculees a partir des repositories existants. Cela montre que le dashboard admin regroupe plusieurs modules du projet.

---

# 12. Questions possibles du jury

## Pourquoi `@PreAuthorize` est sur toute la classe?

Parce que tous les endpoints de `DashboardController` sont reserves a l'administrateur. Cela evite de repeter l'annotation sur chaque methode.

## Pourquoi le controller utilise `try/catch`?

Pour retourner une reponse HTTP claire en cas d'erreur, par exemple `badRequest` avec un message.

## Pourquoi `DashboardService` utilise plusieurs repositories?

Parce que le dashboard admin regroupe les donnees de plusieurs modules: account, job, application et resume.

## Pourquoi supprimer le vecteur Qdrant quand une offre est fermee?

Parce qu'une offre fermee ne doit plus apparaitre dans les recommandations IA.

## Pourquoi regenerer l'embedding quand une offre est active?

Parce que l'offre doit redevenir disponible pour le matching semantique.

## Pourquoi `deleteUser()` est transactionnel?

Parce qu'il supprime potentiellement plusieurs elements: profil candidat ou recruteur, puis user.

## Est-ce un CRUD complet?

Pour les offres, l'admin peut lire, mettre a jour le statut et supprimer. La creation est reservee au recruteur. Pour les users, l'admin peut lire, voir le detail et supprimer. La creation est faite via auth/register.

---

# 13. Resume court a memoriser

Le `DashboardController` expose les endpoints admin sous `/api/admin` et protege tout avec le role `ADMINISTRATOR`. Il recoit les requetes HTTP et appelle `DashboardService`.

Le `DashboardService` contient la logique metier: calcul des metrics, recuperation des users, suppression user, recuperation des jobs, changement de statut des offres, suppression des offres et affichage du profil detaille.

La partie la plus importante est la synchronisation avec Qdrant. Quand une offre est fermee ou supprimee, son vecteur est supprime de Qdrant. Quand elle est reactivee, son embedding est regenere avec Gemini et sauvegarde dans Qdrant.

Donc l'admin dashboard ne gere pas seulement des donnees relationnelles dans MySQL; il garde aussi le moteur IA coherent avec l'etat reel des offres.
