# PFE Soutenance Master Guide - Plateforme de Recrutement Intelligente

## 0. Note de fidelite au code reel

Ce guide est base sur le code present dans `C:\Users\Alpha\Desktop\mfp\Smart-recruitment-platform`.

Point important: la demande mentionne un service **FastAPI AI Service**, mais le depot analyse ne contient pas de service FastAPI, de `main.py`, de `requirements.txt` ou de dossier Python applicatif. Dans l'implementation actuelle, l'IA est integree au backend **Spring Boot** dans `src/main/java/com/recruitment/ai` avec `GeminiAiService`, `ResumeParserService`, `EmbeddingService`, `SkillExtractor`, `VectorStoreService`, `QdrantConfig` et `GeminiGenAiConfig`.

Phrase a dire au jury: "FastAPI est une evolution possible pour isoler le service IA, mais dans cette version l'IA est implementee dans Spring Boot avec le SDK Gemini Java et le client Qdrant afin de reduire la complexite de deploiement."

---

# 1. Script complet de presentation orale

Bonjour Mesdames et Messieurs les membres du jury.

Je vais vous presenter mon projet de fin d'etudes intitule **Plateforme de Recrutement Intelligente**. L'objectif est de moderniser le recrutement en combinant une application web classique avec des fonctionnalites d'intelligence artificielle: analyse automatique de CV, extraction de competences, generation d'embeddings et recherche semantique avec Qdrant.

L'application s'adresse a trois acteurs: le candidat, le recruteur et l'administrateur. Le candidat cree son profil, depose son CV, recoit des recommandations d'offres et postule. Le recruteur gere son entreprise, publie des offres, consulte les candidatures et voit les candidats les plus proches semantiquement d'une offre. L'administrateur suit les indicateurs globaux et gere la moderation.

## Contexte

Le recrutement traditionnel repose beaucoup sur la lecture manuelle des CV et la recherche par mots-cles. Cette methode est lente et peut manquer des correspondances pertinentes. Par exemple, un candidat peut ecrire "developpement backend Java" et une offre peut demander "Spring Boot API Engineer". Une recherche par mots exacts peut etre limitee, alors qu'une recherche semantique compare le sens global.

Notre systeme transforme les CV et les offres en vecteurs numeriques. Ces vecteurs sont stockes dans Qdrant. Ensuite, la plateforme peut rechercher les elements les plus proches par similarite cosinus.

## Problematique

Comment automatiser et ameliorer le matching entre candidats et offres d'emploi, tout en gardant une application securisee, maintenable et utilisable par plusieurs roles?

## Objectifs

1. Creer une plateforme web complete de recrutement.
2. Permettre aux candidats de gerer leur profil et leur CV.
3. Permettre aux recruteurs de publier et gerer des offres.
4. Utiliser Gemini pour analyser les CV et generer des embeddings.
5. Utiliser Qdrant pour la recherche vectorielle.
6. Calculer un score de matching entre CV et offre.
7. Donner des recommandations aux candidats et aux recruteurs.
8. Fournir un tableau de bord administrateur.

## Acteurs

### Candidat

Le role `CANDIDATE` est defini dans `src/main/java/com/recruitment/account/entity/Role.java`. Le candidat peut appeler `/api/candidates/profile`, `/api/candidates/skills`, `/api/candidates/upload-resume`, `/api/candidates/resume`, `/api/jobs`, `/api/applications/apply`, `/api/applications/my-applications` et `/api/ai/match/resume-to-jobs`.

### Recruteur

Le role `RECRUITER` est cree lors de l'inscription dans `AuthService.register()`. Le recruteur gere son entreprise avec `/api/recruiters/company`, ses offres avec `/api/recruiters/jobs`, les candidatures avec `/api/applications/job/{jobId}` et le matching candidats avec `/api/ai/match/job-to-resumes`.

### Administrateur

Le role `ADMINISTRATOR` accede aux routes `/api/admin/metrics`, `/api/admin/users`, `/api/admin/jobs` et `/api/admin/users/{id}/profile`.

## Technologies et choix

- **React + Vite + TypeScript**: interface dynamique, rapide et typee.
- **Spring Boot**: API REST, securite, JPA, transactions et logique metier.
- **MySQL**: stockage relationnel des utilisateurs, profils, offres, candidatures et CV.
- **Gemini**: parsing semantique des CV et generation d'embeddings.
- **Qdrant**: stockage vectoriel et recherche semantique.
- **JWT**: authentification stateless.

---

# 2. Architecture generale

L'application fonctionne ainsi:

1. Le frontend React appelle le backend Spring Boot avec Axios.
2. Le backend verifie la securite avec JWT.
3. Les donnees metier sont stockees dans MySQL via Spring Data JPA.
4. Les CV et offres sont transformes en embeddings via Gemini.
5. Les embeddings sont stockes et recherches dans Qdrant.

Le frontend utilise `frontend/src/api/client.ts`. Ce fichier cree un client Axios, ajoute automatiquement `Authorization: Bearer <token>` et centralise les erreurs. La base URL vient de `frontend/src/config.ts`, par defaut `http://localhost:8080/api`.

## Modules backend

- `account`: `User`, `Candidate`, `Recruiter`, `Company`, roles et profils.
- `auth`: inscription, connexion, DTOs `LoginRequest`, `LoginResponse`, `RegisterRequest`.
- `security`: `SecurityConfig`, `JwtFilter`, `JwtUtils`, `UserDetailsServiceImpl`.
- `job`: offres d'emploi.
- `application`: candidatures et statuts.
- `resume`: upload, suppression, telechargement et metadata CV.
- `ai`: Gemini, embeddings, Qdrant, matching.
- `dashboard`: metriques et moderation admin.
- `common`: exceptions et `MathUtils`.
- `config`: `GeminiProperties`, `DatabaseSeeder`.

---

# 3. Flux de donnees complet

## Connexion

1. `AuthPage.tsx` appelle `auth.login()`.
2. `frontend/src/api/auth.ts` appelle `POST /auth/login`.
3. `AuthController.login()` recoit `LoginRequest`.
4. `AuthService.login()` cherche le user via `UserRepository.findByEmail()`.
5. Le mot de passe est verifie par `PasswordEncoder.matches()`.
6. `JwtUtils.generateToken()` cree le JWT avec le role.
7. Le frontend stocke `token`, `email`, `role`, `profileId`, `name` dans `localStorage`.
8. `App.tsx` redirige selon le role.

## Creation d'une offre

1. Le recruteur remplit `JobPostForm.tsx`.
2. `jobs.create()` appelle `POST /recruiters/jobs`.
3. `RecruiterJobController.postJob()` recupere le recruteur courant.
4. `JobService.createJobOffer()` cree et sauvegarde `JobOffer`.
5. Le texte `title + description + requiredSkills` est envoye a `GeminiAiService.getEmbedding()`.
6. `EmbeddingService.getEmbedding()` appelle Gemini.
7. `VectorStoreService.saveJobOfferVector()` stocke le vecteur dans Qdrant.

## Upload et analyse CV

1. `ResumeUpload.tsx` envoie un fichier via `candidates.resume.upload()`.
2. `ResumeController.uploadResume()` recoit `MultipartFile` sur `POST /api/candidates/upload-resume`.
3. `ResumeService.uploadResume()` sauvegarde le fichier dans `app.upload-dir`.
4. Le MIME type est detecte: PDF, DOCX ou TXT.
5. `ResumeParserService.parseResumeFile()` envoie le fichier a Gemini.
6. Gemini retourne `skills`, `experienceSummary`, `extractedText` dans `CandidateProfile`.
7. `Candidate.skills` et `Candidate.experienceSummary` sont mis a jour.
8. `Resume` est sauvegarde avec `filePath` et `extractedText`.
9. `EmbeddingService` genere un vecteur depuis les competences.
10. `VectorStoreService.saveResumeVector()` stocke le vecteur candidat dans Qdrant.
11. `refreshApplicationScores()` recalcule les scores existants.

## Matching et candidature

Pour les recommandations candidat, `/api/ai/match/resume-to-jobs` recupere le vecteur CV et cherche les offres proches dans Qdrant. Pour les recommandations recruteur, `/api/ai/match/job-to-resumes` recupere le vecteur offre et cherche les CV proches. Lorsqu'un candidat postule via `/api/applications/apply`, `ApplicationService.applyToJob()` recupere les deux vecteurs, calcule `MathUtils.cosineSimilarity()`, transforme le score en pourcentage et sauvegarde une `Application` avec statut `PENDING`.

---

# 4. Workflow IA reel

## CV upload

Fichiers: `ResumeUpload.tsx`, `frontend/src/api/candidates.ts`, `ResumeController.java`, `ResumeService.java`. Le fichier est envoye en `multipart/form-data`. Le backend sauvegarde le fichier localement avec un nom unique `resume_<candidateId>_<uuid>.<extension>`.

## CV parsing

Fichier: `src/main/java/com/recruitment/ai/service/ResumeParserService.java`. La methode `parseResumeFile(Path filePath, String mimeType)` verifie que Gemini est active, upload le fichier avec `client.files.upload()`, demande une reponse JSON avec `skills`, `experienceSummary`, `extractedText`, convertit la reponse en `CandidateProfile`, puis supprime le fichier temporaire Gemini dans `finally`.

## Skill extraction

`SkillExtractor.extractSkills(String text)` existe pour extraire des competences depuis un texte brut. Dans le workflow actuel d'upload CV, le parsing principal est fait par `ResumeParserService`.

## Embedding generation

Fichier: `EmbeddingService.java`. `getEmbedding(String text)` appelle `client.models.embedContent(embeddingModel, text, config)`. La dimension vient de `qdrant.vector-dim`, par defaut `768`. Le service applique des retries avec delai exponentiel.

## Qdrant storage

Fichier: `VectorStoreService.java`.

- CV: `saveResumeVector(candidateId, skills, embedding)` stocke dans `resumeCollection` avec payload `candidateId`, `skills`.
- Offre: `saveJobOfferVector(jobOfferId, companyId, embedding)` stocke dans `jobCollection` avec payload `jobOfferId`, `companyId`.

`ensureCollectionExistsLazy()` cree les collections si necessaire avec `Distance.Cosine`.

## Similarity search et score

`matchResumeToJobs(candidateId, threshold)` cherche les offres proches du CV. `matchJobToResumes(jobOfferId, threshold)` cherche les CV proches de l'offre. `ApplicationService.applyToJob()` calcule un score sauvegarde avec `MathUtils.cosineSimilarity()`, borne entre 0 et 1 puis multiplie par 100.

---

# 5. Analyse des dossiers et fichiers importants

## Racine

### `pom.xml`

Configure Maven et les dependances backend: Spring Web, JPA, Security, Validation, MySQL, JJWT, Google GenAI, Qdrant client et dependances de test.

### `src/main/resources/application.properties`

Configure MySQL, JPA, Gemini, Qdrant, CORS, port `8080`, `app.upload-dir` et `JWT_SECRET`.

### `docs/project.md`

Document d'architecture qui recommande la structure `com.recruitment` par fonctionnalite.

### `frontend/package.json`

Declare React, Vite, TypeScript, Axios, React Router, lucide-react, TailwindCSS et les scripts `dev`, `build`, `lint`, `type-check`.

## Backend root

### `RecruitmentApplication.java`

Point d'entree Spring Boot. Contient la methode `main()` qui demarre l'application.

## `account`

- `Role.java`: enum `CANDIDATE`, `RECRUITER`, `ADMINISTRATOR`.
- `User.java`: entite `app_user`, champs `id`, `email`, `passwordHash`, `role`, `createdAt`.
- `Candidate.java`: profil candidat avec `firstName`, `lastName`, `phone`, `skills`, `experienceSummary`.
- `Recruiter.java`: profil recruteur relie a `User` et `Company`.
- `Company.java`: entreprise avec `name`, `description`, `sector`, `location`, `website`.
- `UserRepository.java`: `findByEmail`, `existsByEmail`.
- `CandidateRepository.java`: `findByUserId`, `findByUserEmail`.
- `RecruiterRepository.java`: `findByUserId`, `findByUserEmail`.
- `CompanyRepository.java`: CRUD JPA.
- `CandidateService.java`: `getCurrentCandidate`, `getProfile`, `updateProfile`, `updateSkills`, `getCandidateById`.
- `RecruiterService.java`: `getCurrentRecruiter`, `getCompany`, `updateCompany`.
- `CandidateController.java`: `GET/PUT /api/candidates/profile`, `PUT /api/candidates/skills`, `GET /api/candidates/{id}`.
- `RecruiterController.java`: `GET/PUT /api/recruiters/company`.

## `auth`

- `RegisterRequest.java`: payload inscription.
- `LoginRequest.java`: email/password.
- `LoginResponse.java`: token, email, role, profileId, name.
- `AuthService.java`: inscription, creation profil, verification mot de passe, JWT.
- `AuthController.java`: `POST /api/auth/register`, `POST /api/auth/login`.

## `security`

- `SecurityConfig.java`: CSRF off, CORS, stateless, endpoints publics, JWT filter, BCrypt.
- `JwtUtils.java`: `generateToken`, `getEmailFromToken`, `getRoleFromToken`, `isTokenExpired`, `validateToken`.
- `JwtFilter.java`: lit `Authorization`, valide le token, remplit `SecurityContextHolder`.
- `UserDetailsServiceImpl.java`: charge un utilisateur par email.

## `job`

- `JobOffer.java`: entite offre avec entreprise, titre, description, skills, location, contrat, statut, date.
- `JobStatus.java`: `ACTIVE`, `CLOSED`.
- `CreateJobRequest.java`: title, description, requiredSkills, location, contractType.
- `JobSummaryResponse.java`: DTO liste, methode `from`.
- `JobDetailResponse.java`: DTO detail, methode `from`.
- `JobOfferRepository.java`: CRUD + `findByCompanyId`.
- `JobService.java`: CRUD offre + generation/suppression vecteurs Qdrant.
- `JobController.java`: `GET /api/jobs`, `GET /api/jobs/{id}`.
- `RecruiterJobController.java`: `POST/GET/PUT/DELETE /api/recruiters/jobs` et statut.

## `resume`

- `Resume.java`: metadata CV, `candidate`, `filePath`, `extractedText`, `uploadedAt`.
- `ResumeRepository.java`: `findByCandidateId`.
- `ResumeService.java`: upload, parsing Gemini, profil, embedding, Qdrant, refresh scores, delete.
- `ResumeController.java`: upload, get, delete, download CV avec controle d'acces.

## `application`

- `Application.java`: candidature, candidat, job, statut, score, date.
- `ApplicationStatus.java`: `PENDING`, `ACCEPTED`, `REJECTED`, `INTERVIEW`.
- `ApplicationRepository.java`: `findByCandidateId`, `findByJobId`, `existsByCandidateIdAndJobId`.
- `ApplicationService.java`: postuler, lister, verifier ownership, changer statut, calculer score.
- `ApplicationController.java`: endpoints candidatures.

## `ai`

- `GeminiGenAiConfig.java`: beans Gemini `v1beta` et `v1`.
- `QdrantConfig.java`: bean `QdrantClient`.
- `CandidateProfile.java`: skills, experienceSummary, extractedText.
- `VectorMatch.java`: id, score.
- `CandidateMatchResponse.java`: candidat enrichi + score.
- `JobMatchResponse.java`: offre enrichie + score.
- `GeminiAiService.java`: facade IA.
- `ResumeParserService.java`: parsing CV Gemini.
- `EmbeddingService.java`: embeddings Gemini.
- `SkillExtractor.java`: extraction competences depuis texte.
- `VectorStoreService.java`: integration Qdrant complete.
- `AiController.java`: embed, match job-to-resumes, match resume-to-jobs.

## `dashboard`

- `AdminMetricsResponse.java`: metriques admin.
- `DashboardService.java`: metriques, utilisateurs, moderation, jobs, profils.
- `DashboardController.java`: endpoints `/api/admin/**`, proteges par `ADMINISTRATOR`.

## Frontend important

- `frontend/src/App.tsx`: routes et `ProtectedRoute`.
- `frontend/src/api/client.ts`: Axios + JWT.
- `frontend/src/api/auth.ts`: login/register.
- `frontend/src/api/jobs.ts`: offres publiques et recruteur.
- `frontend/src/api/candidates.ts`: profil, skills, CV.
- `frontend/src/api/ai.ts`: matching IA.
- `frontend/src/api/applications.ts`: candidatures.
- `frontend/src/api/admin.ts`: administration.
- `AuthPage.tsx`: login/register frontend.
- `CandidateDashboard.tsx`: profil, CV, recommandations, candidatures.
- `ResumeUpload.tsx`: upload CV et animation parsing.
- `AIRecommendations.tsx`: offres recommandees avec seuil.
- `JobsPage.tsx`: recherche offres publiques.
- `RecruiterDashboard.tsx`: entreprise, offres, candidats, pipeline.
- `JobPostForm.tsx`: creation/modification offre.
- `CandidateMatches.tsx`: candidats recommandes.
- `AdminDashboard.tsx`: administration.

---

# 6. How to Explain the Code to the Jury

- `AuthService.java`: "Cette classe contient la logique metier d'authentification. Elle cree le bon profil selon le role et genere le JWT."
- `SecurityConfig.java`: "Cette configuration rend l'API stateless, active JWT, CORS et les protections par roles."
- `JwtFilter.java`: "Ce filtre lit le token Bearer et authentifie la requete dans Spring Security."
- `ResumeService.java`: "C'est le coeur du workflow CV: stockage, parsing Gemini, mise a jour candidat, embedding, Qdrant, refresh scores."
- `ResumeParserService.java`: "Il envoie le CV a Gemini et impose une reponse JSON structuree."
- `EmbeddingService.java`: "Il transforme le texte en vecteur numerique pour comparer le sens."
- `VectorStoreService.java`: "Il isole toute l'integration Qdrant: collections, upsert, delete, retrieve, search."
- `JobService.java`: "Il gere les offres et garde Qdrant synchronise avec chaque changement important."
- `ApplicationService.java`: "Il cree les candidatures et calcule le score de matching."
- `AiController.java`: "Il expose les fonctionnalites IA au frontend."
- `CandidateDashboard.tsx`: "Il orchestre l'experience candidat: profil, CV, IA, candidatures."
- `RecruiterDashboard.tsx`: "Il orchestre l'experience recruteur: entreprise, offres, matching et pipeline."
- `AdminDashboard.tsx`: "Il fournit la supervision et la moderation."

---

# 7. Questions the Jury May Ask

1. **Quelle est la problematique?** Automatiser le matching CV-offres avec securite et maintenabilite.
2. **Quels sont les roles?** `CANDIDATE`, `RECRUITER`, `ADMINISTRATOR`.
3. **Ou sont definis les roles?** Dans `Role.java`.
4. **Comment fonctionne l'inscription?** `AuthController.register()` appelle `AuthService.register()`, qui cree `User` puis profil.
5. **Comment fonctionne la connexion?** `AuthService.login()` verifie email/password et genere un JWT.
6. **Pourquoi JWT?** Pour une authentification stateless sans session serveur.
7. **Ou est stocke le token?** Dans `localStorage` cote frontend.
8. **Comment le token est envoye?** `frontend/src/api/client.ts` ajoute `Authorization: Bearer`.
9. **Comment les roles sont proteges?** Avec `@PreAuthorize` et `SecurityConfig`.
10. **Pourquoi separer controller et service?** Controller = HTTP, service = logique metier.
11. **Que stocke MySQL?** Utilisateurs, profils, entreprises, offres, candidatures, CV.
12. **Que stocke Qdrant?** Les embeddings des CV et des offres.
13. **Pourquoi Qdrant?** Il est specialise dans la recherche vectorielle.
14. **Pourquoi pas seulement MySQL?** MySQL n'est pas optimise pour la recherche vectorielle semantique.
15. **Comment le CV est parse?** Par `ResumeParserService` avec Gemini.
16. **Quels formats CV?** PDF, DOCX, TXT selon la detection d'extension.
17. **Ou est stocke le fichier CV?** Dans `app.upload-dir`, par defaut `uploads`.
18. **Que contient `Resume`?** `candidate`, `filePath`, `extractedText`, `uploadedAt`.
19. **Ou sont stockees les competences?** Dans `Candidate.skills` sous forme JSON string.
20. **Pourquoi Gemini?** Pour comprendre le CV et generer des embeddings.
21. **Que fait `CandidateProfile`?** DTO de sortie du parsing Gemini.
22. **Comment generer un embedding?** `EmbeddingService.getEmbedding()` appelle `embedContent`.
23. **Quelle dimension?** `qdrant.vector-dim`, defaut `768`.
24. **Comment Qdrant est configure?** `QdrantConfig` cree `QdrantClient`.
25. **Comment les collections sont creees?** `ensureCollectionExistsLazy()` les cree avec distance cosinus.
26. **Quelles collections?** Une pour resumes, une pour jobs.
27. **Que se passe-t-il a la creation d'offre?** Sauvegarde MySQL + embedding + Qdrant.
28. **Que se passe-t-il a la fermeture d'offre?** Le vecteur Qdrant est supprime.
29. **Que se passe-t-il a la reactivation?** L'embedding est regenere et upsert dans Qdrant.
30. **Comment postuler?** `POST /api/applications/apply?jobId=...`.
31. **Comment eviter les doublons?** `existsByCandidateIdAndJobId()`.
32. **Comment le score est calcule?** Similarite cosinus entre vecteur CV et vecteur offre.
33. **Si le candidat n'a pas de CV?** `applyToJob()` renvoie une erreur.
34. **Comment obtenir des recommandations candidat?** `/api/ai/match/resume-to-jobs`.
35. **Comment obtenir des candidats pour une offre?** `/api/ai/match/job-to-resumes`.
36. **Pourquoi un threshold?** Pour filtrer les faibles correspondances.
37. **Ou est gere le threshold cote candidat?** `AIRecommendations.tsx`.
38. **Que fait `DashboardService.getMetrics()`?** Calcule candidats, recruteurs, offres actives, candidatures, score moyen.
39. **Comment proteger le telechargement CV?** `ResumeController.downloadResume()` verifie role et relation candidature/entreprise.
40. **Pourquoi DTOs?** Pour separer payload API et entites JPA.
41. **Pourquoi `@Transactional`?** Pour garantir la coherence des operations liees.
42. **Qu'est-ce que JPA?** Mapping objet-relationnel entre classes et tables.
43. **Qu'est-ce qu'un repository?** Une abstraction d'acces donnees Spring Data.
44. **Pourquoi React?** UI dynamique par composants.
45. **Pourquoi Spring Boot?** Backend robuste, securise et testable.
46. **Pourquoi MySQL?** Donnees relationnelles fiables.
47. **Pourquoi Qdrant?** Recherche semantique performante.
48. **Pourquoi ne pas tout faire cote frontend?** Securite, secrets API et logique metier doivent rester backend.
49. **Le projet utilise-t-il FastAPI?** Non, pas dans cette version.
50. **Recherche semantique vs mots-cles?** La semantique compare le sens, pas seulement les termes exacts.
51. **Comment gerer les erreurs Gemini?** Retries avec delai exponentiel.
52. **Que se passe-t-il si Gemini est desactive?** Les services IA lancent une exception.
53. **Pourquoi `DatabaseSeeder` a un fallback?** Pour creer des donnees demo meme si Gemini echoue.
54. **Limite actuelle?** L'IA est dans le backend; extraction microservice possible plus tard.
55. **Amelioration future?** File asynchrone, service IA separe, stockage objet, notifications.

---

# 8. Deep Technical Questions

## Spring Boot architecture

Spring Boot structure le backend en controllers, services, repositories, entities et DTOs. Dans ce projet, les modules sont organises par fonctionnalite: `auth`, `account`, `job`, `application`, `resume`, `ai`, `dashboard`.

## Dependency Injection

Spring injecte automatiquement les dependances. Exemple: `JobService` utilise `JobOfferRepository`, `GeminiAiService` et `VectorStoreService` sans les instancier manuellement.

## REST APIs

Les endpoints sont crees avec `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`.

## DTOs

Les DTOs transportent les donnees: `LoginRequest`, `LoginResponse`, `CreateJobRequest`, `JobSummaryResponse`, `CandidateMatchResponse`, `JobMatchResponse`.

## JPA

Les entites utilisent `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@OneToOne`, `@ManyToOne`, `@Enumerated`.

## Repository Pattern

Les interfaces etendent `JpaRepository`. Spring implemente automatiquement des methodes comme `findByEmail` ou `findByCandidateId`.

## JWT/Security

`JwtUtils` cree le token, `JwtFilter` le valide, `SecurityConfig` configure les routes publiques/protegees et `@PreAuthorize` gere les roles.

## FastAPI

Non implemente. A defendre comme evolution possible, pas comme composant actuel.

## NLP

Le NLP est utilise via Gemini pour analyser le CV et extraire des competences, un resume d'experience et du texte exploitable.

## Embeddings

Un embedding represente le sens d'un texte dans un vecteur numerique. Deux textes proches ont des vecteurs proches.

## Vector Databases et Qdrant

Qdrant stocke les embeddings et permet de rechercher les vecteurs les plus proches. Le projet utilise la distance cosinus.

## Similarity Search et Semantic Search

La similarite cherche les vecteurs proches. La recherche semantique permet de trouver des correspondances de sens entre CV et offres.

## Cosine Similarity

`MathUtils.cosineSimilarity()` calcule `dot(A,B) / (||A|| * ||B||)`. Si les vecteurs sont invalides, la methode retourne `0.0f`.

---

# 9. How to Defend Design Choices

- **React**: dashboards dynamiques, composants reutilisables, bon ecosysteme.
- **Spring Boot**: REST, securite, JPA, transactions, structure claire.
- **FastAPI**: choix cible possible pour un futur service IA, mais non implemente actuellement.
- **Qdrant**: base specialisee pour recherche vectorielle et similarite cosinus.
- **MySQL**: stockage relationnel fiable pour les donnees metier.
- **Architecture modulaire**: separation par domaine, plus simple qu'un microservice premature.
- **Gemini**: parsing CV structure et embeddings dans une meme integration.
- **JWT**: authentification stateless adaptee aux APIs REST.

---

# 10. Live Demo Guide

## Preparation

Lancer MySQL avec `jobs_db`, Qdrant, le backend sur `localhost:8080`, puis le frontend Vite.

## Demo candidat

1. Ouvrir `/auth`, connecter un candidat.
2. Montrer la redirection vers `/dashboard/candidate`.
3. Aller dans Profile, uploader un CV PDF/DOCX/TXT.
4. Dire: "Le backend sauvegarde le CV, Gemini extrait les competences, l'embedding est stocke dans Qdrant."
5. Aller dans AI Jobs, ajuster le seuil.
6. Dire: "L'API `/api/ai/match/resume-to-jobs` cherche les offres proches du CV."
7. Cliquer Apply.
8. Dire: "La candidature sauvegarde un score calcule par similarite cosinus."

## Demo recruteur

1. Se connecter comme recruteur.
2. Aller dans Company et montrer les infos entreprise.
3. Aller dans Post a Job.
4. Remplir l'offre et cliquer `Publish & Vectorize`.
5. Dire: "L'offre est sauvegardee puis vectorisee dans Qdrant."
6. Ouvrir l'offre et montrer les candidats recommandes.
7. Montrer les candidatures et changer un statut.

## Demo admin

1. Se connecter comme admin.
2. Montrer les metriques.
3. Montrer utilisateurs et offres.
4. Dire: "L'admin supervise la plateforme, modere les comptes et gere le statut des offres."

---

# 11. If the Professor Opens a Random File

- `RecruitmentApplication.java`: point d'entree Spring Boot.
- `AuthController.java`: endpoints register/login.
- `AuthService.java`: logique inscription, login et JWT.
- `RegisterRequest.java`: payload inscription.
- `LoginResponse.java`: token, role, profileId.
- `SecurityConfig.java`: regles de securite, CORS, JWT filter.
- `JwtUtils.java`: creation et validation token.
- `JwtFilter.java`: authentification de chaque requete.
- `User.java`: identite centrale.
- `Candidate.java`: profil candidat et skills.
- `Recruiter.java`: profil recruteur lie a entreprise.
- `Company.java`: donnees entreprise.
- `CandidateController.java`: endpoints profil candidat.
- `RecruiterController.java`: endpoints entreprise recruteur.
- `JobOffer.java`: offre d'emploi.
- `JobService.java`: CRUD offre + synchronisation Qdrant.
- `JobController.java`: offres publiques.
- `RecruiterJobController.java`: offres recruteur.
- `Resume.java`: metadata CV.
- `ResumeService.java`: upload, parsing, embedding, Qdrant.
- `ResumeController.java`: routes CV.
- `Application.java`: candidature avec score.
- `ApplicationService.java`: postuler, score, statuts.
- `ApplicationController.java`: endpoints candidatures.
- `GeminiAiService.java`: facade IA.
- `ResumeParserService.java`: parsing CV Gemini.
- `EmbeddingService.java`: embeddings Gemini.
- `SkillExtractor.java`: extraction competences texte.
- `VectorStoreService.java`: integration Qdrant.
- `AiController.java`: endpoints IA.
- `DashboardService.java`: metriques et moderation.
- `DashboardController.java`: endpoints admin.
- `MathUtils.java`: similarite cosinus.
- `frontend/src/api/client.ts`: Axios + JWT.
- `frontend/src/App.tsx`: routes et protection par role.
- `AuthPage.tsx`: login/register frontend.
- `CandidateDashboard.tsx`: experience candidat.
- `ResumeUpload.tsx`: upload CV.
- `AIRecommendations.tsx`: recommandations offres.
- `JobsPage.tsx`: recherche offres publiques.
- `RecruiterDashboard.tsx`: experience recruteur.
- `JobPostForm.tsx`: creation offre.
- `CandidateMatches.tsx`: candidats recommandes.
- `AdminDashboard.tsx`: administration.

---

# 12. Project Story

Un recruteur se connecte. `AuthService.login()` valide ses identifiants et retourne un JWT. Le frontend stocke ce token et l'utilise dans toutes les requetes suivantes.

Le recruteur ouvre le dashboard, clique sur `Post a Job`, remplit `JobPostForm.tsx`, puis clique sur `Publish & Vectorize`. Le frontend appelle `POST /api/recruiters/jobs`. `RecruiterJobController` identifie le recruteur courant avec `SecurityContextHolder`, puis appelle `JobService.createJobOffer()`.

`JobService` sauvegarde l'offre dans MySQL, construit un texte avec titre, description et competences, appelle `GeminiAiService.getEmbedding()`, puis stocke le vecteur dans Qdrant avec `VectorStoreService.saveJobOfferVector()`.

De son cote, un candidat se connecte et depose son CV. `ResumeController` recoit le fichier, puis `ResumeService.uploadResume()` le sauvegarde localement, appelle `ResumeParserService`, met a jour `Candidate.skills`, sauvegarde `Resume`, genere l'embedding et l'enregistre dans Qdrant.

Quand le candidat ouvre AI Jobs, `/api/ai/match/resume-to-jobs` recupere son vecteur CV et cherche les offres proches dans Qdrant. Les resultats sont enrichis depuis MySQL et affiches dans React.

Si le candidat postule, `ApplicationService.applyToJob()` recupere les deux vecteurs, calcule la similarite cosinus, cree une `Application` avec statut `PENDING` et sauvegarde le score.

Quand le recruteur consulte son offre, `/api/ai/match/job-to-resumes` part du vecteur de l'offre et cherche les CV les plus proches. Le recruteur obtient une liste de candidats pertinents.

Ainsi, l'application couvre tout le cycle: creation d'offre, analyse CV, vectorisation, recherche semantique, recommandation et candidature.

---

# 13. Emergency Revision Sheet

## A memoriser

- Acteurs: `CANDIDATE`, `RECRUITER`, `ADMINISTRATOR`.
- Frontend: React, Vite, TypeScript, Axios.
- Backend: Spring Boot, REST, JPA, Security.
- Base: MySQL.
- IA: Gemini SDK Java.
- Vector DB: Qdrant.
- FastAPI: non implemente, evolution possible.
- Auth: `AuthService`, `JwtUtils`, `JwtFilter`, `SecurityConfig`.
- CV: `ResumeController`, `ResumeService`, `ResumeParserService`.
- Embedding: `EmbeddingService`.
- Qdrant: `VectorStoreService`.
- Score: `MathUtils.cosineSimilarity()`.
- Offre: `JobService.createJobOffer()` sauvegarde et vectorise.
- Candidature: `ApplicationService.applyToJob()` calcule et sauvegarde le score.

## Endpoints essentiels

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/jobs`
- `GET /api/jobs/{id}`
- `GET /api/candidates/profile`
- `PUT /api/candidates/profile`
- `POST /api/candidates/upload-resume`
- `GET /api/candidates/resume`
- `POST /api/recruiters/jobs`
- `GET /api/recruiters/jobs`
- `POST /api/applications/apply`
- `GET /api/applications/my-applications`
- `GET /api/ai/match/resume-to-jobs`
- `GET /api/ai/match/job-to-resumes`
- `GET /api/admin/metrics`

## Phrases courtes

IA: "Nous transformons les CV et les offres en embeddings. Ces embeddings sont stockes dans Qdrant. Ensuite, nous utilisons la similarite cosinus pour trouver les profils et les offres les plus proches semantiquement."

Architecture: "React gere l'interface, Spring Boot expose les APIs et la logique metier, MySQL garde les donnees relationnelles, Gemini analyse et vectorise les textes, et Qdrant effectue la recherche semantique."

FastAPI: "FastAPI est une evolution possible pour isoler le service IA, mais dans le code actuel l'IA est integree dans Spring Boot avec le SDK Gemini Java et le client Qdrant."
