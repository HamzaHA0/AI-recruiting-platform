# SMART RECRUITMENT PLATFORM
## Deep Reverse Engineering, Architectural Analysis & PFE Jury Defense Guide

This document is a comprehensive, deep-dive analysis of the **Smart Recruitment Platform** source code. It has been prepared to serve as a complete study guide and technical presentation manual for a graduation project (Projet de Fin d'Études - PFE) defense before an academic and industrial jury.

---

## TABLE OF CONTENTS
* [SECTION 1 – PROJECT OVERVIEW](#section-1-project-overview)
* [SECTION 2 – GLOBAL ARCHITECTURE](#section-2-global-architecture)
* [SECTION 3 – FOLDER STRUCTURE ANALYSIS](#section-3-folder-structure-analysis)
* [SECTION 4 – REACT FRONTEND ANALYSIS](#section-4-react-frontend-analysis)
* [SECTION 5 – SPRING BOOT BACKEND ANALYSIS](#section-5-spring-boot-backend-analysis)
* [SECTION 6 – SECURITY ANALYSIS](#section-6-security-analysis)
* [SECTION 7 – DATABASE ANALYSIS](#section-7-database-analysis)
* [SECTION 8 – AI MODULE ANALYSIS](#section-8-ai-module-analysis)
* [SECTION 9 – QDRANT ANALYSIS](#section-9-qdrant-analysis)
* [SECTION 10 – COMPLETE CV UPLOAD FLOW](#section-10-complete-cv-upload-flow)
* [SECTION 11 – COMPLETE JOB CREATION FLOW](#section-11-complete-job-creation-flow)
* [SECTION 12 – COMPLETE MATCHING FLOW](#section-12-complete-matching-flow)
* [SECTION 13 – API DOCUMENTATION](#section-13-api-documentation)
* [SECTION 14 – LIVE DEMO GUIDE](#section-14-live-demo-guide)
* [SECTION 15 – TESTING GUIDE](#section-15-testing-guide)
* [SECTION 16 – JURY QUESTIONS & ANSWERS](#section-16-jury-questions--answers)
* [SECTION 17 – PRESENTATION SCRIPT](#section-17-presentation-script)
* [SECTION 18 – CODE REVIEW NOTES](#section-18-code-review-notes)

---

## SECTION 1 – PROJECT OVERVIEW

### 1.1 The Problem
Traditional recruitment is crippled by inefficiencies. Modern HR departments receive hundreds of resumes (CVs) for a single open position. 
1. **Recruiter Fatigue & Screen Time**: HR specialists spend an average of **23 hours** screening resumes for a single hire. This manual review process leads to cognitive fatigue and human bias.
2. **The Keyword Matching Trap**: Traditional applicant tracking systems (ATS) rely on exact keyword matches. A candidate writing "Java Developer" might be rejected for a "Software Engineer (Java)" posting, even though the skills are identical. This results in high false-negative rates.
3. **Unstructured Data**: Resumes are received in diverse, unstructured formats (PDF, DOCX, TXT) with complex layouts. Manually converting this information into standard database profiles is time-consuming and error-prone.

### 1.2 Why AI and Vector DBs are Necessary
The Smart Recruitment Platform solves these limitations using advanced artificial intelligence (LLM parsing) and vector search:
* **Generative AI (Google Gemini)**: Rather than relying on simple text extraction, the platform uses multi-modal Generative AI to upload, parse, and structure resumes. It acts as an automated, intelligent reader that extracts skills and builds professional summaries.
* **Vector Embeddings**: Raw text is converted into high-dimensional numerical vectors ($N$-dimensional spaces). These vectors capture the **semantic context** of skills and roles.
* **Vector Databases (Qdrant)**: Traditional relational databases are not designed to compute distances between multi-dimensional arrays quickly. A vector database allows real-time semantic retrieval using cosine similarity, matching candidates to jobs based on conceptual fit rather than raw keywords.

### 1.3 Main Objectives of the Platform
* **Automate CV ingestion**: Extract clean metadata from PDF/DOCX resumes in seconds.
* **Eliminate lexical bias**: Provide semantic matching so that relevant candidates are never missed due to word choices.
* **Enable bi-directional matching**: Allow recruiters to find matching candidates for a job, and candidates to discover jobs matching their resumes.
* **Streamline the pipeline**: Offer a clean, responsive web application for managing jobs, applications, and pipelines.

### 1.4 Expected Users
1. **Candidates**: Upload resumes, update profiles, view AI-matched job offers with match gauges, and apply.
2. **Recruiters**: Post job offers, manage corporate profiles, review applications, and view semantic candidate matches sorted by matching score.
3. **Administrators**: Moderate user accounts, review overall dashboard metrics, and audit system performance.

### 1.5 Requirements Specification
* **Functional Requirements**:
  * Dual-role registration (Candidate & Recruiter) and secure JWT authentication.
  * Resume upload and structured parsing using Gemini AI.
  * Real-time semantic matching between Candidate profiles and Job Offers.
  * Custom match threshold adjustments for dynamic result filtering.
  * Job application submission and recruiter pipeline status management.
  * Centralized admin dashboard containing core metrics.
* **Non-Functional Requirements**:
  * **Security**: Role-based access control, hashed passwords (BCrypt), stateless JWT tokens.
  * **Latency**: Matching search operations must execute in under 100ms.
  * **Accuracy**: Skill extraction and text summarization must be formatted precisely in structured JSON.
  * **Extensibility**: Clean, modular, and feature-based project organization to easily swap AI models or databases.

---

## SECTION 2 – GLOBAL ARCHITECTURE

The Smart Recruitment Platform uses a modern, decoupled client-server architecture consisting of a React Single Page Application (SPA), a Spring Boot REST API backend, a MySQL relational database for transactional integrity, Qdrant for vector similarity queries, and Google Gemini for generative processing and embedding.

### 2.1 Technical Stack Integration
```mermaid
graph TD
    subgraph Frontend [React SPA Client]
        UI[Tailwind & Lucide UI Components]
        AxiosClient[Axios API Layer with Token Interceptors]
    end

    subgraph Backend [Spring Boot Web API]
        Controller[REST Controllers]
        Security[Spring Security + JWT Filter]
        Service[Core Services Layer]
        GeminiSDK[Google GenAI Java SDK Client]
        QdrantSDK[Qdrant gRPC Client SDK]
    end

    subgraph Storage [Persistence Layer]
        MySQL[(MySQL Transactional DB)]
        Qdrant[(Qdrant Vector DB)]
    end

    subgraph External [AI Cloud Services]
        Gemini[Google Gemini API]
    end

    UI --> AxiosClient
    AxiosClient <-->|HTTP REST & JSON + JWT| Security
    Security <--> Controller
    Controller <--> Service
    Service <-->|Spring Data JPA| MySQL
    Service <-->|gRPC Channels| QdrantSDK
    Service <-->|HTTPS REST| GeminiSDK
    QdrantSDK <-->|Index / Search vectors| Qdrant
    GeminiSDK <-->|Generate / Embed API calls| Gemini
```

### 2.2 Global Data Flow
1. **Authentication**: The user logs in via React. The request is processed by `AuthController`, authenticated against the `app_user` table in MySQL, and a JWT token signed with `JWT_SECRET` is returned.
2. **CV Upload and Parsing**:
   * The candidate uploads a resume file.
   * `ResumeController` passes it to `ResumeService`.
   * The file is sent to the **Gemini API** via the files endpoint. Gemini parses the file structure and outputs a JSON document adhering to a strict schema.
   * The extracted skills and experience summary are written to MySQL.
   * The extracted skills are converted into a dense vector embedding using Gemini's embedding model and saved in Qdrant under the `resumes` collection.
3. **Job Creation**:
   * The recruiter creates a job posting.
   * The backend saves the job details in MySQL.
   * The job's title, description, and required skills are aggregated, embedded as a vector, and stored in Qdrant under the `jobs` collection.
4. **Semantic Query Matching**:
   * The frontend requests matching jobs for a candidate.
   * `VectorStoreService` retrieves the candidate's resume embedding vector from Qdrant.
   * It performs a similarity search query against the `jobs` collection in Qdrant, filtering by the user's custom threshold.
   * The backend resolves the matching Job IDs against MySQL and returns the job details along with their similarity percentages.

### 2.3 System Sequence Diagram
```mermaid
sequenceDiagram
    autonumber
    actor Candidate as Candidate (React SPA)
    participant Spring as Spring Boot Backend
    participant MySQL as MySQL Database
    participant Gemini as Google Gemini API
    participant Qdrant as Qdrant Vector DB

    Candidate->>Spring: POST /api/resumes/upload (File Multipart)
    Note over Spring: Save file to uploads/ folder
    Spring->>Gemini: Upload PDF/DOCX (files.upload)
    Gemini-->>Spring: Return Uploaded File URI
    Spring->>Gemini: Request structured JSON parse (responseSchema)
    Gemini-->>Spring: Return JSON {skills, summary, extractedText}
    Spring->>MySQL: Save skills & summary to Candidate table; Save text to Resume table
    Spring->>Gemini: POST /embed (Get vector for Skills JSON)
    Gemini-->>Spring: Return float[] vector (768 dimensions)
    Spring->>Qdrant: Upsert vector to 'resumes' collection (Id=CandidateId)
    Qdrant-->>Spring: Acknowledge upsert
    Spring->>MySQL: Fetch Candidate Applications
    Spring->>Qdrant: Retrieve job vectors & compute cosine similarity
    Spring->>MySQL: Update matching scores in Application table
    Spring-->>Candidate: Return 200 OK (Resume metadata)
```

---

## SECTION 3 – FOLDER STRUCTURE ANALYSIS

The project adopts a highly modular, **feature-based** directory structure. This separates code into distinct business modules, adhering to the Single Responsibility Principle and preventing tight coupling between services.

### 3.1 Directory Tree
```
Smart-recruitment-platform/
├── docs/                                  # UML, database and sprint documentation
├── uploads/                               # Local storage for physical resumes
├── pom.xml                                # Maven build configuration & dependencies
├── src/main/java/com/recruitment/
│   ├── RecruitmentApplication.java        # Spring Boot Entry Point
│   ├── common/                            # Shared utilities and global exception filters
│   │   ├── util/MathUtils.java            # Cosine similarity calculations
│   │   └── ResourceNotFoundException.java # Global REST exception handlers
│   ├── config/                            # Server seeder and startup configs
│   │   └── DatabaseSeeder.java            # Automatic SQL/Vector DB seeder
│   ├── security/                          # Security configuration and filter chains
│   │   ├── JwtFilter.java                 # OncePerRequestFilter extracting Bearer tokens
│   │   ├── JwtUtils.java                  # Claims generator and signing tool
│   │   ├── SecurityConfig.java            # Web security filter configurations
│   │   └── UserDetailsServiceImpl.java    # User loader linking database to AuthContext
│   ├── auth/                              # Authentication module
│   │   ├── controller/AuthController.java
│   │   ├── service/AuthService.java
│   │   └── dto/                           # Login and Registration payloads
│   ├── account/                           # Candidate and Recruiter profiles
│   │   ├── controller/CandidateController.java
│   │   ├── entity/User.java               # Core entity for login
│   │   ├── entity/Candidate.java          # Candidate details (skills, resume link)
│   │   ├── entity/Recruiter.java          # Recruiter details (company link)
│   │   ├── entity/Company.java            # Corporate employer profiles
│   │   ├── repository/UserRepository.java
│   │   └── service/CandidateService.java
│   ├── job/                               # Job Offers postings
│   │   ├── controller/JobController.java
│   │   ├── entity/JobOffer.java           # Job descriptions, status, contract types
│   │   └── service/JobService.java        # Search, filter, and vector indexing services
│   ├── application/                       # Candidate job submissions
│   │   ├── controller/ApplicationController.java
│   │   ├── entity/Application.java        # Join entity between candidate and job offer
│   │   └── service/ApplicationService.java# Application score and pipeline services
│   ├── resume/                            # Physical files uploading
│   │   ├── controller/ResumeController.java
│   │   └── service/ResumeService.java     # Orchestration of Gemini parsing and storage
│   ├── ai/                                # Gemini API and Qdrant integration
│   │   ├── config/QdrantConfig.java       # Qdrant client connection bean
│   │   ├── controller/AiController.java   # Matching and embedding endpoints
│   │   ├── service/EmbeddingService.java  # Gemini vector generation
│   │   ├── service/ResumeParserService.java # Gemini multi-modal resume parsing
│   │   ├── service/SkillExtractor.java    # Gemini skill keywords extractor
│   │   └── service/VectorStoreService.java# Qdrant collection CRUD & search operations
│   └── dashboard/                         # Analytics and metrics module
│       ├── controller/DashboardController.java
│       └── service/DashboardService.java  # Admin statistical metrics builder
```

### 3.2 Key Folder Responsibilities
* **`common/`**: Houses utility classes like [MathUtils](file:///c:/Users/Alpha/Desktop/mfp/Smart-recruitment-platform/src/main/java/com/recruitment/common/util/MathUtils.java) (calculates cosine similarities) and custom runtime exceptions.
* **`security/`**: Configures the HTTP security filter chain, manages JWT parsing and signing, and defines security policies (CORS, authorized pathways).
* **`auth/`**: Validates registration requests, creates base users and profiles, hashes passwords, and authenticates credentials to issue tokens.
* **`account/`**: Maps user profiles (Candidate, Recruiter, Company) to database tables, handling profile updates and retrieving user context.
* **`job/`**: Manages the posting, filtering, and retrieval of job offers. It triggers vector generation when a new offer is saved.
* **`application/`**: Manages the application lifecycle. It uses vector search scores to save candidate matching percentages during application submissions.
* **`resume/`**: Oversees file handling on the server and coordinates the multi-modal parsing workflow with `ai/`.
* **`ai/`**: Configures and interacts with Gemini and Qdrant APIs. It manages collection initialization, vector uploads, and semantic search queries.
* **`dashboard/`**: Collects stats from database repositories to calculate average scores and system metrics for administrators.

---

## SECTION 4 – REACT FRONTEND ANALYSIS

The frontend application is built in React using Vite, TypeScript, Tailwind CSS, and Lucide icons. It follows a feature-based structure corresponding to user roles and dashboard functions.

### 4.1 Global Client Setup (`src/api/client.ts`)
All API calls are centralized using an Axios instance. It automatically attaches JWT Bearer tokens to outbound requests and handles response errors.
* **Request Interceptor**: Reads the token from `localStorage` and appends it to the `Authorization` header: `config.headers.Authorization = Bearer ${token}`.
* **Response Interceptor**: Catches HTTP errors (e.g., 401 Unauthorized, 403 Forbidden) and normalizes the error messages.

### 4.2 Key Features and Pages
```carousel
### Feature: Authentication (AuthPage, LoginForm, RegisterForm)
- **Path**: `frontend/src/features/auth/`
- **Purpose**: Authenticate users, registers candidate details, or creates corporate recruiter profiles.
- **State Management**: Form inputs, error banners, toggles between Login and Registration forms.
- **API Calls**: `api.auth.login(credentials)`, `api.auth.register(data)`.
- **UI Flow**: Clicking submit triggers validation, sends credentials, stores the returned token, role, and profileId in `localStorage`, and redirects users to their dashboard.
- **Jury Q**: Why store tokens in `localStorage` instead of HttpOnly cookies?
- **Jury A**: While HttpOnly cookies protect against XSS attacks, local storage allows straightforward frontend-based token management in split-domain API architectures.

<!-- slide -->

### Feature: Candidate Dashboard (CandidateDashboard, ResumeUpload, SkillsManager, AIRecommendations)
- **Path**: `frontend/src/features/candidate/`
- **Purpose**: Let candidates upload resumes, edit profiles, manage skills, and view semantic job matches.
- **State Management**: Tab switching state (`activeTab`), loading indicators, file uploads, skills lists, threshold sliders, and matching lists.
- **API Calls**: `api.candidates.profile.get()`, `api.candidates.resume.upload(file)`, `api.ai.matchResumeToJobs(candidateId, threshold)`.
- **UI Flow**: When a candidate drops a PDF, "Parse with AI" triggers a multipart upload. Once parsed, the UI updates with the extracted skills and matching jobs.
- **Jury Q**: How does the threshold slider dynamically update results?
- **Jury A**: It uses an `useEffect` hook listening to threshold changes, triggering a search call to `matchResumeToJobs` on the backend.

<!-- slide -->

### Feature: Recruiter Dashboard (RecruiterDashboard, JobPostForm, CandidateMatches, ApplicationPipeline)
- **Path**: `frontend/src/features/recruiter/`
- **Purpose**: Let recruiters post jobs, manage active listings, review applicants, and view matching candidate profiles.
- **State Management**: Active jobs lists, form validation state, candidate score indicators, pipeline status drop-downs, and applicant profiles.
- **API Calls**: `api.jobs.create(payload)`, `api.ai.matchJobToResumes(jobId, threshold)`, `api.applications.updateStatus(id, status)`.
- **UI Flow**: Posting a job generates a vector index. Selecting an active job displays applicant status queues alongside semantic matches.
- **Jury Q**: How does the UI prevent displaying candidates who do not match the job requirements?
- **Jury A**: The gRPC search request specifies a `scoreThreshold` filter, ensuring Qdrant only returns matches above that value.
```

---

## SECTION 5 – SPRING BOOT BACKEND ANALYSIS

The backend service is built on Spring Boot, using Spring Data JPA, Spring Security, and custom clients for Google Gemini and Qdrant.

### 5.1 Package and Class Relationships
```mermaid
classDiagram
    class AuthController {
        +register(RegisterRequest)
        +login(LoginRequest)
    }
    class AuthService {
        -UserRepository userRepository
        -PasswordEncoder passwordEncoder
        -JwtUtils jwtUtils
        +register(RegisterRequest)
        +login(LoginRequest)
    }
    class CandidateService {
        -UserRepository userRepository
        -CandidateRepository candidateRepository
        +getCurrentCandidate() Candidate
        +updateProfile(ProfileUpdateRequest)
    }
    class ResumeService {
        -ResumeRepository resumeRepository
        -GeminiAiService geminiService
        -VectorStoreService vectorStoreService
        +uploadResume(Candidate, MultipartFile)
        +refreshApplicationScores(Long, float[])
    }
    class JobService {
        -JobOfferRepository jobOfferRepository
        -GeminiAiService geminiService
        -VectorStoreService vectorStoreService
        +createJobOffer(Recruiter, CreateJobRequest)
    }
    class GeminiAiService {
        -SkillExtractor skillExtractor
        -EmbeddingService embeddingService
        -ResumeParserService resumeParserService
        +parseResumeFile(Path, String)
        +getEmbedding(String)
    }
    class VectorStoreService {
        -QdrantClient qdrantClient
        +saveResumeVector(Long, String, float[])
        +matchResumeToJobs(Long, float)
    }

    AuthController --> AuthService : calls
    AuthService --> JwtUtils : uses
    ResumeService --> GeminiAiService : delegates parsing
    ResumeService --> VectorStoreService : saves embeddings
    JobService --> GeminiAiService : generates job embeddings
    JobService --> VectorStoreService : saves job vectors
    GeminiAiService --> SkillExtractor : uses
    GeminiAiService --> EmbeddingService : uses
    GeminiAiService --> ResumeParserService : uses
```

### 5.2 Java File Component Details

#### 1. [ResumeService.java](file:///c:/Users/Alpha/Desktop/mfp/Smart-recruitment-platform/src/main/java/com/recruitment/resume/service/ResumeService.java)
* **Responsibility**: Manages physical resume uploads, runs AI-based parsing, updates relational metadata, generates vector embeddings, and stores them in Qdrant.
* **Core Methods**:
  * `uploadResume(Candidate candidate, MultipartFile file)`: 
    * Saves the incoming multipart file to the `uploads/` directory with a unique UUID.
    * Calls `geminiService.parseResumeFile()` to parse and extract resume data.
    * Serializes the extracted skills list into JSON and updates the candidate's profile.
    * Generates a skills vector using `geminiService.getEmbedding()` and stores it in Qdrant via `vectorStoreService.saveResumeVector()`.
    * Triggers `refreshApplicationScores()` to recalculate the candidate's scores for active jobs.
  * `refreshApplicationScores(Long candidateId, float[] newResumeEmbedding)`:
    * Retrieves all applications submitted by the candidate.
    * Fetches the job vectors from Qdrant, calculates similarity percentages using `MathUtils.cosineSimilarity()`, and updates the scores in MySQL.
  * `deleteResume(Candidate candidate)`:
    * Deletes the physical resume file from local storage, removes its metadata record from MySQL, resets candidate skills to `[]`, and deletes the vector index from Qdrant.
* **Interactions**:
  * **Called by**: `ResumeController`
  * **Calls to**: `ResumeRepository`, `CandidateRepository`, `ApplicationRepository`, `GeminiAiService`, `VectorStoreService`, `MathUtils`.

#### 2. [VectorStoreService.java](file:///c:/Users/Alpha/Desktop/mfp/Smart-recruitment-platform/src/main/java/com/recruitment/ai/service/VectorStoreService.java)
* **Responsibility**: Manages CRUD and similarity search operations in the Qdrant vector database.
* **Core Methods**:
  * `ensureCollectionExistsLazy(String collectionName)`:
    * Lazily initializes a collection (using cosine distance and a 768-dimension configuration) if it does not exist.
  * `saveResumeVector(Long candidateId, String skills, float[] embedding)`:
    * Creates a Qdrant point containing the vector and a payload with the candidate's ID and skills list, then uploads it to the `resumes` collection.
  * `saveJobOfferVector(Long jobOfferId, Long companyId, float[] embedding)`:
    * Creates a Qdrant point containing the vector and a payload with the job's ID and company's ID, then uploads it to the `jobs` collection.
  * `matchResumeToJobs(Long candidateId, float threshold)`:
    * Retrieves the candidate's resume embedding from Qdrant.
    * Queries the `jobs` collection to find vectors matching the resume embedding, filtered by the threshold.
    * Returns a list of `VectorMatch` items sorted by score.
  * `matchJobToResumes(Long jobOfferId, float threshold)`:
    * Retrieves the job's embedding from Qdrant.
    * Queries the `resumes` collection to find matching candidate vectors.
* **Interactions**:
  * **Called by**: `ResumeService`, `JobService`, `AiController`, `DatabaseSeeder`
  * **Calls to**: `QdrantClient`.

#### 3. [JobService.java](file:///c:/Users/Alpha/Desktop/mfp/Smart-recruitment-platform/src/main/java/com/recruitment/job/service/JobService.java)
* **Responsibility**: Manages job listings, processes search filters, and updates job vector indexes.
* **Core Methods**:
  * `createJobOffer(Recruiter recruiter, CreateJobRequest request)`:
    * Creates a new job offer linked to the recruiter's company and saves it in MySQL.
    * Aggregates the job title, description, and required skills into a single text block.
    * Generates a text embedding and stores it in Qdrant via `vectorStoreService.saveJobOfferVector()`.
  * `getActiveJobs(String keyword, String location, String contractType)`:
    * Retrieves active job offers from MySQL, filtered by keyword, location, and contract type.
* **Interactions**:
  * **Called by**: `JobController`, `RecruiterJobController`
  * **Calls to**: `JobOfferRepository`, `GeminiAiService`, `VectorStoreService`.

---

## SECTION 6 – SECURITY ANALYSIS

Authentication and authorization are managed by Spring Security using stateless JWT tokens, custom filter chains, and role-based access control (RBAC).

### 6.1 Authentication and Request Filters
```mermaid
sequenceDiagram
    autonumber
    actor Client as API Client (React)
    participant Filter as JwtFilter
    participant Provider as UserDetailsServiceImpl
    participant Context as SecurityContextHolder
    participant Endpoint as REST Controller

    Client->>Filter: Request with Authorization: Bearer <JWT>
    Note over Filter: Extract token from header
    Filter->>Filter: jwtUtils.validateToken(token, email)
    alt Token is valid
        Filter->>Filter: jwtUtils.getRoleFromToken(token)
        Filter->>Provider: loadUserByUsername(email)
        Provider-->>Filter: Return Spring UserDetails
        Filter->>Context: Set UsernamePasswordAuthenticationToken
        Note over Context: Security Context established
    end
    Filter->>Endpoint: Forward request down the filter chain
    Endpoint-->>Client: Return API response
```

### 6.2 Key Security Components
1. **[SecurityConfig.java](file:///c:/Users/Alpha/Desktop/mfp/Smart-recruitment-platform/src/main/java/com/recruitment/security/SecurityConfig.java)**:
   * Disables CSRF (since the backend is stateless and does not use cookies).
   * Configures cross-origin resource sharing (CORS) using properties set in `allowed-origins`.
   * Sets the session creation policy to `SessionCreationPolicy.STATELESS`.
   * Defines request matching rules:
     * Public access: `/api/auth/**`, `/api/jobs/**`, `/api/ai/embed`, `/swagger-ui/**`.
     * Private access: All other endpoints require authentication.
   * Registers `JwtFilter` before `UsernamePasswordAuthenticationFilter`.
2. **[JwtFilter.java](file:///c:/Users/Alpha/Desktop/mfp/Smart-recruitment-platform/src/main/java/com/recruitment/security/JwtFilter.java)**:
   * Extends `OncePerRequestFilter`. It intercepts every incoming HTTP request.
   * Extracts the `Authorization` header, verifying that it starts with `Bearer `.
   * Extracts the email and user roles, validates the token signature, and checks the token expiration date.
   * If the token is valid, it builds a `UsernamePasswordAuthenticationToken` containing the user's role (prefixed with `ROLE_`) and registers it in the `SecurityContextHolder`.
3. **[JwtUtils.java](file:///c:/Users/Alpha/Desktop/mfp/Smart-recruitment-platform/src/main/java/com/recruitment/security/JwtUtils.java)**:
   * Decodes the hexadecimal secret key (`JWT_SECRET`) and constructs an HMAC SHA signature key.
   * Generates token strings containing custom claims (e.g., role) and sets the expiration to 24 hours.
   * Extracts subject and roles claims from validated incoming tokens.
4. **[UserDetailsServiceImpl.java](file:///c:/Users/Alpha/Desktop/mfp/Smart-recruitment-platform/src/main/java/com/recruitment/security/UserDetailsServiceImpl.java)**:
   * Implements `UserDetailsService`.
   * Queries the database to find a user by their email address and wraps the user profile in a Spring Security `User` object with role authorities.

---

## SECTION 7 – DATABASE ANALYSIS

The platform uses a relational MySQL database to store user profiles, job listings, application status, and resume metadata, ensuring transactional integrity.

### 7.1 Database Entity Relationship (ER) Diagram
```mermaid
erDiagram
    app_user ||--|| candidate : "has profile (1:1)"
    app_user ||--|| recruiter : "has profile (1:1)"
    company ||--o{ recruiter : "employs (1:N)"
    company ||--o{ job_offer : "posts (1:N)"
    candidate ||--|| resume : "has resume (1:1)"
    candidate ||--o{ application : "submits (1:N)"
    job_offer ||--o{ application : "receives (1:N)"

    app_user {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar role "CANDIDATE, RECRUITER, ADMINISTRATOR"
        datetime created_at
    }

    candidate {
        bigint id PK
        bigint user_id FK
        varchar first_name
        varchar last_name
        varchar phone
        text skills "JSON Array"
        text experience_summary
    }

    recruiter {
        bigint id PK
        bigint user_id FK
        bigint company_id FK
    }

    company {
        bigint id PK
        varchar name
        text description
        varchar sector
        varchar location
        varchar website
    }

    job_offer {
        bigint id PK
        bigint company_id FK
        varchar title
        text description
        text required_skills "JSON Array"
        varchar location
        varchar contract_type
        varchar status "ACTIVE, INACTIVE"
        datetime created_at
    }

    resume {
        bigint id PK
        bigint candidate_id FK
        varchar file_path
        longtext extracted_text
        datetime uploaded_at
    }

    application {
        bigint id PK
        bigint candidate_id FK
        bigint job_id FK
        varchar status "PENDING, REVIEWING, ACCEPTED, REJECTED"
        float matching_score
        datetime applied_at
    }
```

### 7.2 Entity Detail Mappings

* **User (`app_user`)**:
  * **Role**: Stores login credentials.
  * **Properties**: `id`, `email` (unique index), `passwordHash`, `role` (enum: `CANDIDATE`, `RECRUITER`, `ADMINISTRATOR`), and `createdAt`.
* **Candidate (`candidate`)**:
  * **Role**: Stores candidate details, parsed skills, and summaries.
  * **Properties**: Linked to `User` via `@OneToOne`. Stores `firstName`, `lastName`, `phone`, `skills` (JSON array), and `experienceSummary` (parsed by Gemini).
* **Recruiter (`recruiter`)**:
  * **Role**: Associates a recruiter account with a company profile.
  * **Properties**: Linked to `User` via `@OneToOne` and `Company` via `@ManyToOne`.
* **Company (`company`)**:
  * **Role**: Stores details of employing companies.
  * **Properties**: `id`, `name`, `sector`, `location`, `website`, and `description`.
* **Job Offer (`job_offer`)**:
  * **Role**: Stores job listings posted by companies.
  * **Properties**: Linked to `Company` via `@ManyToOne`. Stores `title`, `description`, `requiredSkills` (JSON string array), `location`, `contractType`, `status` (enum: `ACTIVE`, `INACTIVE`), and `createdAt`.
* **Resume (`resume`)**:
  * **Role**: Stores resume file paths and the text parsed from them.
  * **Properties**: Linked to `Candidate` via `@OneToOne` (using `@JsonIgnore` to prevent infinite loops during serialization). Stores `filePath` and `extractedText`.
* **Application (`application`)**:
  * **Role**: Represents job applications submitted by candidates, tracking matching scores and pipeline status.
  * **Properties**: Linked to `Candidate` via `@ManyToOne` and `JobOffer` via `@ManyToOne`. Stores `status` (enum: `PENDING`, `ACCEPTED`, `REJECTED`, `INTERVIEW`) and `matchingScore` (calculated using vector similarity).

---

## SECTION 8 – AI MODULE ANALYSIS

The system's AI features are powered by the **Google Gemini API** (using the new `com.google.genai:google-genai` client library). Rather than using raw prompts and regex parsing, the application leverages structural schema mapping to guarantee reliable outputs.

### 8.1 Prompt Engineering and Schema Definitions

#### Resume Parsing (`ResumeParserService.java`)
The resume parser uses multi-modal inputs to read documents (PDFs, DOCXs, or TXT files) directly. To avoid parsing errors, the service defines a strict JSON output schema:
```java
Schema schema = Schema.builder()
        .type(Type.Known.OBJECT)
        .properties(Map.of(
                "skills", Schema.builder()
                        .type(Type.Known.ARRAY)
                        .items(Schema.builder().type(Type.Known.STRING).build())
                        .build(),
                "experienceSummary", Schema.builder().type(Type.Known.STRING).build(),
                "extractedText", Schema.builder().type(Type.Known.STRING).build()
        ))
        .required(List.of("skills", "experienceSummary", "extractedText"))
        .build();
```
* **Prompt**: *"Analyze this document. Extract the candidate's professional technical skills, soft skills, and languages as a flat list. Provide a brief professional summary of their experience. Finally, extract the clean, full text of their CV for indexing."*
* **Parameters**: The model temperature is set to `0.1f` to minimize hallucinations and keep responses deterministic. The response format is locked to `application/json`.

#### Skill Keywords Extraction (`SkillExtractor.java`)
Used to extract skills from text fields:
* **Prompt**: *"Extract all professional technical skills, soft skills, job titles, and languages from the text below as a flat list of keywords. Return ONLY a valid JSON array of strings (e.g. [\"Java\", \"React\", \"English\"]) with no other text, markdown formatting, or code blocks."*

### 8.2 Error Handling and Retry Logic
API integrations are vulnerable to transient network failures, rate limiting (HTTP 429), or cloud resource constraints. Both `SkillExtractor` and `EmbeddingService` implement an **exponential backoff retry algorithm**:
1. A loop runs up to a configurable maximum retry limit (`gemini.retry.max-attempts`).
2. If an exception occurs, the system calculates a delay based on the attempt number:
   $$\text{Delay} = \text{baseDelayMs} \times 2^{\text{attempt} - 1}$$
3. The thread sleeps for this duration before retrying.
4. If all retry attempts fail, the system catches the error, logs the failure, and throws a runtime exception to rollback active transactions.

---

## SECTION 9 – QDRANT ANALYSIS

Qdrant is an open-source vector similarity search engine. It stores vector embeddings alongside metadata payloads, enabling high-performance semantic search queries.

### 9.1 Vector Storage and Collections Configuration
* **The Concept**: Words, sentences, or documents are represented as high-dimensional vectors (dense float arrays). In this system, embeddings are generated using Gemini's embedding model, producing vectors with **768 dimensions**.
* **Cosine Distance**: Similarity queries measure the cosine of the angle between two vectors. This assesses the similarity of the context, regardless of the document length.
* **Collections Setup**:
  * `resumes`: Each point has `id = candidateId` with vector values. Payload contains: `{"candidateId": 12, "skills": "[\"Java\", \"Spring\"]"}`.
  * `jobs`: Each point has `id = jobOfferId` with vector values. Payload contains: `{"jobOfferId": 5, "companyId": 2}`.

### 9.2 The Cosine Similarity Metric
Qdrant uses cosine distance to match vectors, while the Spring Boot backend uses a utility class to calculate match percentages for transactional submissions:

$$\text{Cosine Similarity} = \frac{\mathbf{A} \cdot \mathbf{B}}{\|\mathbf{A}\| \|\mathbf{B}\|} = \frac{\sum_{i=1}^{n} A_i B_i}{\sqrt{\sum_{i=1}^{n} A_i^2} \sqrt{\sum_{i=1}^{n} B_i^2}}$$

In [MathUtils.java](file:///c:/Users/Alpha/Desktop/mfp/Smart-recruitment-platform/src/main/java/com/recruitment/common/util/MathUtils.java):
```java
public static float cosineSimilarity(float[] vectorA, float[] vectorB) {
    if (vectorA == null || vectorB == null || vectorA.length != vectorB.length) {
        return 0.0f;
    }
    double dotProduct = 0.0;
    double normA = 0.0;
    double normB = 0.0;
    for (int i = 0; i < vectorA.length; i++) {
        dotProduct += vectorA[i] * vectorB[i];
        normA += vectorA[i] * vectorA[i];
        normB += vectorB[i] * vectorB[i];
    }
    if (normA == 0.0 || normB == 0.0) {
        return 0.0f;
    }
    return (float) (dotProduct / (Math.sqrt(normA) * Math.sqrt(normB)));
}
```

### 9.3 Keyword Search vs. Semantic Search
| Metric / Approach | Keyword-Based Search (Traditional ATS) | Semantic Vector Search (Smart Recruitment) |
|---|---|---|
| **Matching Rule** | Matches exact character sequences (lexical). | Matches contextual concepts (semantic). |
| **Handling Synonyms**| Fails (e.g., treats "ML" and "Machine Learning" as different). | Succeeds (identifies them as contextually close). |
| **Language Tolerance**| Weak (cannot connect concepts across languages). | High (multilingual embeddings capture cross-lingual contexts). |
| **False-Negative Rate**| High (rejects qualified candidates due to wording). | Low (retrieves candidates based on conceptual skills). |
| **Search Performance**| Relies on heavy SQL `LIKE` statements or indexes. | Uses fast HNSW index approximations. |

---

## SECTION 10 – COMPLETE CV UPLOAD FLOW

This section details what happens in the system when a candidate clicks the **"Upload Resume"** button on the frontend.

### 10.1 Execution Tracing
1. **Frontend**: The candidate drops a PDF and clicks "Parse with AI". `ResumeUpload.tsx` receives the event and runs `onUpload()`, calling `api.candidates.resume.upload(file)`.
2. **REST Controller**: The request is routed to `ResumeController.uploadResume()`. Spring Security intercepts the request to verify the user has the `CANDIDATE` role.
3. **Save File**: The controller calls `ResumeService.uploadResume()`. The backend writes the physical file to the local `uploads/` folder using a unique ID: `resume_{candidateId}_{UUID}.pdf`.
4. **LLM Structured Extraction**: The file is sent to Google Gemini. Gemini parses the file layout and extracts structured candidate data (skills, summary, full text) based on the defined schema.
5. **Relational Database Write**:
   * The candidate's `skills` and `experienceSummary` columns are updated in the `candidate` table.
   * A new record is added to the `resume` table containing the path and full extracted text.
6. **Vector Vectorization**: The candidate's skills list is sent to Gemini's embedding model, returning a 768-dimension float array.
7. **Qdrant Indexing**: The backend sends a gRPC request to save this vector in Qdrant's `resumes` collection under the candidate's ID.
8. **Scores Synchronization**: The backend fetches all active job applications for the candidate, recalculates their match percentages using the new vector, and updates the `matching_score` values in MySQL.
9. **Response**: The backend returns HTTP 200 OK with the resume metadata. The frontend displays a success toast and refreshes the dashboard view.

### 10.2 Sequence Flow Diagram
```mermaid
sequenceDiagram
    autonumber
    Candidate Dashboard (React)->>ResumeController: POST /api/resumes/upload (MultipartFile)
    ResumeController->>ResumeService: uploadResume(candidate, file)
    Note over ResumeService: Write PDF to local folder /uploads/
    ResumeService->>GeminiAiService: parseResumeFile(filePath, mimeType)
    GeminiAiService->>ResumeParserService: parseResumeFile(...)
    Note over ResumeParserService: Upload file & request schema-based JSON parse
    ResumeParserService-->>ResumeService: Return CandidateProfile (JSON data)
    ResumeService->>CandidateRepository: Save Candidate details (skills & summary)
    ResumeService->>ResumeRepository: Save Resume text & metadata
    ResumeService->>GeminiAiService: getEmbedding(skillsJson)
    GeminiAiService-->>ResumeService: Return float[] vector
    ResumeService->>VectorStoreService: saveResumeVector(candidateId, skills, vector)
    VectorStoreService->>Qdrant: gRPC Upsert (PointId=candidateId)
    ResumeService->>ResumeService: refreshApplicationScores(...)
    Note over ResumeService: Calculate cosine similarities for submitted jobs & update MySQL
    ResumeService-->>ResumeController: Return Saved Resume Record
    ResumeController-->>Candidate Dashboard (React): Return HTTP 200 OK (JSON response)
```

---

## SECTION 11 – COMPLETE JOB CREATION FLOW

This section details what happens in the system when a recruiter submits a **"Post Job"** form.

### 11.1 Execution Tracing
1. **Frontend**: The recruiter fills out details (title, description, required skills, location, contract type) in `JobPostForm.tsx` and clicks submit. The frontend calls `api.jobs.create(payload)`.
2. **REST Controller**: `RecruiterJobController.createJob()` intercepts the POST request and validates the authorization headers.
3. **Database Transaction**:
   * The controller calls `JobService.createJobOffer()`.
   * The recruiter's company profile is retrieved from the session context.
   * The job listing is saved in the MySQL `job_offer` table with an `ACTIVE` status.
4. **Vector Embedding**: The service aggregates the job's properties into a text block, generates an embedding vector via Gemini, and sends a gRPC request to save the vector in Qdrant's `jobs` collection under the Job ID.
5. **Response**: The server returns the job details. The React client displays a success message and updates the job listings dashboard.

### 11.2 Sequence Flow Diagram
```mermaid
sequenceDiagram
    autonumber
    Recruiter Dashboard (React)->>RecruiterJobController: POST /api/recruiter/jobs (CreateJobRequest)
    RecruiterJobController->>JobService: createJobOffer(recruiter, request)
    Note over JobService: Retrieve Company ID from Recruiter object
    JobService->>JobOfferRepository: Save Job details to MySQL
    JobOfferRepository-->>JobService: Return Saved JobOffer
    JobService->>GeminiAiService: getEmbedding(jobTextAggregation)
    GeminiAiService-->>JobService: Return float[] vector
    JobService->>VectorStoreService: saveJobOfferVector(jobId, companyId, vector)
    VectorStoreService->>Qdrant: gRPC Upsert (PointId=jobId)
    JobService-->>RecruiterJobController: Return JobOffer details
    RecruiterJobController-->>Recruiter Dashboard (React): Return HTTP 200 OK (JobDetails JSON)
```

---

## SECTION 12 – COMPLETE MATCHING FLOW

This section details how the bi-directional matching works, explaining how candidate profiles and job listings are matched.

### 12.1 Execution Tracing
1. **Candidate Requests Recommendations**:
   * The candidate navigates to the "AI Jobs" tab on the frontend.
   * React queries the REST endpoint: `GET /api/ai/match/resume-to-jobs?candidateId=12&threshold=0.55`.
   * `AiController` processes the query and calls `vectorStoreService.matchResumeToJobs()`.
   * `VectorStoreService` retrieves the candidate's vector from Qdrant's `resumes` collection.
   * It runs a semantic search on the `jobs` collection, filtering out vectors with similarity scores below `0.55`.
   * Qdrant returns matching job IDs and scores.
   * `AiController` resolves the job IDs to retrieve details from MySQL, compiles a list of matches, and returns it to the client.
2. **Recruiter Reviews Matching Candidates**:
   * The recruiter opens a job listing and views matched profiles.
   * The frontend calls: `GET /api/ai/match/job-to-resumes?jobId=5&threshold=0.60`.
   * `VectorStoreService` retrieves the job's vector from Qdrant's `jobs` collection.
   * It runs a similarity search on the `resumes` collection, filtering out candidate vectors below `0.60`.
   * The backend resolves the candidate IDs to retrieve profiles from MySQL and returns the match list.

### 12.2 Matching Sequence Diagram
```mermaid
sequenceDiagram
    autonumber
    React App (Dashboard)->>AiController: GET /api/ai/match/resume-to-jobs?candidateId=X&threshold=Y
    AiController->>VectorStoreService: matchResumeToJobs(candidateId, threshold)
    VectorStoreService->>Qdrant: gRPC retrieve (Collection=resumes, PointId=candidateId)
    Qdrant-->>VectorStoreService: Return float[] vector
    VectorStoreService->>Qdrant: gRPC search (Collection=jobs, vector, threshold)
    Qdrant-->>VectorStoreService: Return List of Scored Points (Job IDs & Scores)
    VectorStoreService-->>AiController: Return List<VectorMatch>
    loop For each matching Job ID
        AiController->>JobOfferRepository: Find Active Job Details in MySQL
        JobOfferRepository-->>AiController: Return Job details
    end
    AiController-->>React App (Dashboard): Return List<JobMatchResponse> (sorted by score)
```

---

## SECTION 13 – API DOCUMENTATION

This section documents the backend REST API endpoints.

| Method | Endpoint | Payload Structure | Response Structure | Auth Required | Access Role |
|---|---|---|---|---|---|
| **POST** | `/api/auth/register` | `RegisterRequest` (JSON) | `{"message": "..."}` | No | Public |
| **POST** | `/api/auth/login` | `LoginRequest` (JSON) | `LoginResponse` (JSON) | No | Public |
| **GET** | `/api/candidates/profile`| None | `Candidate` Profile (JSON) | Yes | `CANDIDATE` |
| **PUT** | `/api/candidates/profile`| `ProfileUpdateRequest` | Updated `Candidate` (JSON)| Yes | `CANDIDATE` |
| **POST** | `/api/resumes/upload` | Multipart File | Saved `Resume` (JSON) | Yes | `CANDIDATE` |
| **DELETE**| `/api/resumes` | None | `{"message": "..."}` | Yes | `CANDIDATE` |
| **GET** | `/api/jobs` | Query parameters | `JobSummary[]` (JSON) | No | Public |
| **GET** | `/api/jobs/{id}` | Path variable | `JobDetail` (JSON) | No | Public |
| **POST** | `/api/recruiter/jobs` | `CreateJobRequest` (JSON) | Saved `JobOffer` (JSON) | Yes | `RECRUITER` |
| **GET** | `/api/recruiter/jobs` | None | `JobSummary[]` (JSON) | Yes | `RECRUITER` |
| **POST** | `/api/applications/apply`| `{"jobId": 1}` | Saved `Application` (JSON) | Yes | `CANDIDATE` |
| **GET** | `/api/applications/my` | None | `Application[]` (JSON) | Yes | `CANDIDATE` |
| **PUT** | `/api/applications/{id}/status`| `{"status": "ACCEPTED"}`| Updated `Application` (JSON)| Yes | `RECRUITER` |
| **GET** | `/api/ai/match/resume-to-jobs`| Candidate ID & threshold| `JobMatchResponse[]` | Yes | `CANDIDATE` |
| **GET** | `/api/ai/match/job-to-resumes`| Job ID & threshold | `CandidateMatchResponse[]`| Yes | `RECRUITER` |
| **GET** | `/api/dashboard/metrics` | None | `AdminMetricsResponse` | Yes | `ADMINISTRATOR`|

### 13.1 Endpoint Inputs and Error Handling
* **`POST /api/auth/register`**:
  * **Input**: Email, password, role, profile details.
  * **Errors**: `400 Bad Request` (validation failures), `409 Conflict` (if the email is already registered).
* **`POST /api/resumes/upload`**:
  * **Input**: Multipart file payload.
  * **Errors**: `400 Bad Request` (empty file or unsupported format), `401 Unauthorized` (missing token), `500 Internal Error` (Gemini API or upload failures).
* **`POST /api/applications/apply`**:
  * **Input**: Job ID value.
  * **Errors**: `400 Bad Request` (candidate has already applied or does not have a resume uploaded), `404 Not Found` (job listing not found).

---

## SECTION 14 – LIVE DEMO GUIDE

Follow these steps to run a live demonstration of the platform.

### 14.1 Installation & Startup
```mermaid
flowchart LR
    Start([Start Infrastructure]) --> MySQL[Launch MySQL]
    Start --> Qdrant[Launch Qdrant]
    MySQL & Qdrant --> Boot[Run Spring Boot backend]
    Boot --> Client[Launch React frontend]
```

#### Step 1: Start MySQL Database
* Ensure MySQL is running locally on port `3306`.
* Create the target schema:
  ```sql
  CREATE DATABASE jobs_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
  ```

#### Step 2: Start Qdrant Vector Engine
* Run Qdrant locally using Docker:
  ```bash
  docker run -p 6333:6333 -p 6334:6334 -v qdrant_storage:/qdrant/storage qdrant/qdrant
  ```

#### Step 3: Configure Environment Variables
Create a file named `.env` in the root backend directory:
```properties
GEMINI_API_KEY=AIzaSyYourGeminiApiKeyHere
GEMINI_EMBEDDING_MODEL=gemini-embedding-001
GEMINI_GENERATION_MODEL=gemini-2.5-flash
CORS_ALLOWED_ORIGINS=http://localhost:5173
QDRANT_HOST=localhost
QDRANT_PORT=6334
QDRANT_USE_TLS=false
QDRANT_API_KEY=
QDRANT_RESUME_COLLECTION=resumes
QDRANT_JOB_COLLECTION=jobs
QDRANT_SEARCH_LIMIT=50
QDRANT_VECTOR_DIM=768
GEMINI_RETRY_MAX_ATTEMPTS=3
GEMINI_RETRY_BASE_DELAY_MS=1000
APP_UPLOAD_DIR=uploads
JWT_SECRET=0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF0123456789ABCDEF
```
*Note: `JWT_SECRET` must be a 256-bit hexadecimal string.*

#### Step 4: Run the Backend Service
* Open a terminal in the root directory and run the application:
  ```bash
  mvn clean spring-boot:run
  ```
* On startup, the `DatabaseSeeder` will initialize database records and populate vector stores.

#### Step 5: Start the React Frontend
* Open a terminal in the `frontend/` folder.
* Install dependencies and start the development server:
  ```bash
  npm install
  npm run dev
  ```
* The application will open at `http://localhost:5173`.

### 14.2 Troubleshooting Common Issues

* **Error**: *"Driver com.mysql.cj.jdbc.Driver claims to not accept jdbcUrl"*
  * **Cause**: Incorrect database connection string or incorrect syntax in the properties file.
  * **Solution**: Ensure your configuration file uses standard property syntax: `spring.datasource.url=jdbc:mysql://localhost:3306/jobs_db`.
* **Error**: *"Qdrant Connection Refused"*
  * **Cause**: Qdrant Docker container is not running, or ports are misconfigured.
  * **Solution**: Run `docker ps` to verify that ports `6333` (REST) and `6334` (gRPC) are mapped correctly.
* **Error**: *"Gemini API Key Unauthorized (401)"*
  * **Cause**: Invalid API key, or billing issues on the Google Cloud Console.
  * **Solution**: Verify your key using a curl request:
    ```bash
    curl -H "Content-Type: application/json" -d "{'contents':[{'parts':[{'text':'Hello'}]}]}" "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=YOUR_API_KEY"
    ```

---

## SECTION 15 – TESTING GUIDE

This section explains how to test and verify the platform's core workflows.

### 15.1 Testing Authentication
* **Scenario**: Create a new candidate profile and log in.
* **Verification**:
  * Send a POST request to `/api/auth/register` with candidate details.
  * Verify that a new record is added to the `app_user` and `candidate` tables in MySQL.
  * Send a POST request to `/api/auth/login` and verify that the response contains a valid JWT token.

### 15.2 Testing Resume Upload and AI Processing
* **Scenario**: Upload a resume file to parse and generate vector embeddings.
* **Verification**:
  * Send a POST request to `/api/resumes/upload` with a PDF file attached.
  * Verify that:
    * The physical file is saved to the local `uploads/` folder.
    * The parsed skills and experience summary are written to MySQL.
    * The skills list is saved as a vector in Qdrant. You can check the collection status using a curl request:
      ```bash
      curl http://localhost:6333/collections/resumes
      ```

### 15.3 Testing Job Postings and Embeddings
* **Scenario**: Create a new job post and verify it is indexed.
* **Verification**:
  * Send a POST request to `/api/recruiter/jobs` containing job details.
  * Verify that:
    * The job details are saved to MySQL.
    * The job embedding vector is saved in Qdrant's `jobs` collection. You can inspect the collection status using:
      ```bash
      curl http://localhost:6333/collections/jobs
      ```

### 15.4 Testing Semantic Matching
* **Scenario**: Match candidate resumes against active job posts.
* **Verification**:
  * Send a GET request to `/api/ai/match/resume-to-jobs` with a candidate's ID.
  * Verify that the matching jobs are returned in order of similarity, and that only jobs meeting the score threshold are included.

---

## SECTION 16 – JURY QUESTIONS & ANSWERS

This section lists common questions a graduation project (PFE) jury might ask, along with professional responses.

### 16.1 System Architecture Questions
1. **Q**: Why choose a decoupled architecture with React and Spring Boot?
   * **A**: A decoupled architecture separates frontend rendering from backend business logic. This allows developers to work on the client and server independently, improves scalability, enables CDN deployment for static pages, and supports code reuse (e.g., calling the same API from a mobile application).
2. **Q**: How does the system handle communication with Qdrant?
   * **A**: The backend uses Qdrant's gRPC client SDK on port `6334`. gRPC uses HTTP/2 connections and protocol buffers, which reduces payload size and latency compared to standard REST services.
3. **Q**: What role does Google Gemini play in the architecture?
   * **A**: Gemini serves two functions: parsing unstructured resumes into formatted JSON data based on a defined schema, and generating dense 768-dimension vector embeddings to represent skills and job requirements.
4. **Q**: Why is a vector database necessary when MySQL supports full-text search?
   * **A**: MySQL full-text search is based on lexical matching (finding exact words or wildcard patterns). It cannot recognize synonyms or contextual meaning. A vector database indexes dense embeddings, allowing the system to perform semantic searches based on contextual similarity.
5. **Q**: How are MySQL and Qdrant synchronized?
   * **A**: The synchronization is managed at the application layer. When a resume or job posting is saved or updated in MySQL, the service generates its vector embedding and writes it to Qdrant within a single transaction lifecycle.
6. **Q**: What happens to vector indexes if database transactions fail?
   * **A**: The service methods are marked with `@Transactional`. If database writes fail, transactions roll back. However, write operations to external services like Qdrant cannot be automatically rolled back. To prevent inconsistencies, vector writes are executed after MySQL database updates succeed.
7. **Q**: What is the impact of keeping the physical resume files on the server?
   * **A**: Storing files on the local filesystem works well for single-instance setups. For multi-node cloud deployments, however, this would prevent access across servers. In production, files should be stored in a shared object storage system, such as AWS S3 or Google Cloud Storage.
8. **Q**: How does the application scale to handle large volumes of concurrent uploads?
   * **A**: Spring Boot uses standard servlet thread pools. High-volume resume parsing is CPU-intensive and depends on the API rate limits of external LLMs. In production, parsing tasks should be handled asynchronously using message queues (e.g., RabbitMQ, Kafka) and background workers.
9. **Q**: What is the utility of `DatabaseSeeder.java`?
   * **A**: It seeds default database records (users, companies, recruiters, candidates, job listings, and applications) on startup. It also calls Gemini to generate embeddings and registers them in Qdrant, ensuring the application is ready for immediate demonstration.
10. **Q**: Why are matching scores recalculated when a candidate uploads a new resume?
    * **A**: Uploading a new resume updates the candidate's skills list and vector embedding. Recalculating the matching scores ensures the similarity percentages stored in the relational database remain accurate.

### 16.2 React Frontend Questions
11. **Q**: What is the state management architecture on the frontend?
    * **A**: The application uses local component state (`useState`) to manage UI components, and the browser's local storage (`localStorage`) to handle user sessions and roles. In larger deployments, a global state manager like React Context, Redux Toolkit, or Zustand would be preferred.
12. **Q**: How does Axios handle authorization headers automatically?
    * **A**: The application configures an Axios interceptor that runs before every outgoing request. If a JWT token exists in `localStorage`, the interceptor automatically adds it to the request headers: `config.headers.Authorization = Bearer <token>`.
13. **Q**: Why did you group frontend directories by features rather than files?
    * **A**: Grouping by features (e.g., `auth/`, `candidate/`, `recruiter/`) keeps related components, forms, and pages together. This makes the codebase easier to maintain, test, and scale compared to keeping all files in a single flat directory.
14. **Q**: How are unauthorized users prevented from accessing dashboard pages?
    * **A**: Dashboard components use a `useEffect` hook that checks for a valid session token and role on mount. If a user is unauthorized, the application redirects them to the login page.
15. **Q**: What is the role of Lucide React in the UI?
    * **A**: Lucide React provides SVG icons as React components, ensuring high-quality, scalable graphics that align with Tailwind CSS styling.
16. **Q**: How does React render dynamic arrays like skills without performance issues?
    * **A**: React renders lists using unique `key` properties for each element. This allows React's virtual DOM reconciliation algorithm to identify which items changed and update only those nodes.
17. **Q**: How are HTTP request states (loading, error, success) handled in the UI?
    * **A**: They are managed using local component state flags (e.g., `loading`, `uploading`). When a request begins, the flags trigger loading spinner overlays or skeleton placeholders, and display success or error toasts on completion.
18. **Q**: What is the benefit of using TypeScript for the React client?
    * **A**: TypeScript adds static typing, which catches syntax errors during development and provides autocomplete suggestions for API payloads.
19. **Q**: How is the threshold slider implemented to update matches?
    * **A**: The threshold value is bound to a slider input. Changes update a component state variable, which triggers a new API request to fetch matching results.
20. **Q**: How are candidate skill tags parsed and rendered in the candidate list?
    * **A**: Skills are stored as a JSON-formatted string in the candidate database table. The React client pulls this string and parses it using `JSON.parse(skillsJson || '[]')` to render the individual skill tags.

### 16.3 Spring Boot Backend Questions
21. **Q**: What is the purpose of Spring Boot's dependency injection container?
    * **A**: Dependency injection decodes and manages class dependencies, promoting loose coupling, simplified unit testing, and centralized control over service instances.
22. **Q**: Why use constructor injection instead of `@Autowired` field injection?
    * **A**: Constructor injection ensures required dependencies cannot be null, supports immutable fields (`final`), and allows class instantiation without starting a Spring container, making testing easier.
23. **Q**: How are database transactions handled in service classes?
    * **A**: Classes or methods are annotated with `@Transactional`. This ensures that database operations within the method run in a single transaction block. If an error occurs, the transaction rolls back to keep the database consistent.
24. **Q**: What is the purpose of `@PreAuthorize` annotations in controllers?
    * **A**: They secure REST endpoints by checking roles (e.g., `hasRole('CANDIDATE')`) before invoking methods, providing method-level authorization.
25. **Q**: How are global exceptions handled and formatted for clients?
    * **A**: A class annotated with `@RestControllerAdvice` acts as a global interceptor. It catches exceptions thrown by controllers, logs the details, and returns structured JSON error responses with appropriate HTTP status codes.
26. **Q**: Why does the User entity keep password credentials write-only?
    * **A**: The property is marked with `@JsonProperty(access = Access.WRITE_ONLY)`. This prevents password hashes from being serialized and exposed in JSON API responses, protecting security credentials.
27. **Q**: What is the purpose of `@PrePersist` hooks in entities?
    * **A**: They run code before saving a record to the database, which is useful for setting default values like timestamp dates on creation.
28. **Q**: How does `@Transactional` handle rollback exceptions?
    * **A**: By default, transactions roll back on runtime exceptions (`RuntimeException`) but not on checked exceptions. If needed, you can customize this behavior using the `rollbackFor` attribute.
29. **Q**: Why does the Resume entity exclude Candidate references from JSON serialization?
    * **A**: The association is annotated with `@JsonIgnore` to prevent infinite loops during JSON serialization, since the `Candidate` entity also reference `Resume`.
30. **Q**: How does the backend prevent duplicate registrations?
    * **A**: The `AuthService` queries the database using `existsByEmail()` before registering a new user. If the email is already in use, the service throws a custom exception that resolves to a `409 Conflict` HTTP response.

### 16.4 Security & Authentication Questions
31. **Q**: What is JWT, and what are its advantages?
    * **A**: JSON Web Token is a compact, URL-safe container format. It allows the server to verify user identity and roles without storing session state in memory, supporting stateless scalability.
32. **Q**: What information is stored in the JWT payload claims?
    * **A**: The payload stores the user's email as the subject, along with their roles (e.g., `CANDIDATE`). Sensitive data like passwords should never be included in the token.
33. **Q**: How does the backend sign and verify JWT tokens?
    * **A**: Tokens are signed using the HMAC SHA algorithm and a private key (`JWT_SECRET`). On subsequent requests, the server verifies the token signature using the same key.
34. **Q**: How does BCrypt hash passwords?
    * **A**: BCrypt uses a slow hashing algorithm and a unique, random salt value for each password. This protects hashes against dictionary and rainbow table attacks.
35. **Q**: Why is CSRF disabled in `SecurityConfig.java`?
    * **A**: Cross-Site Request Forgery depends on the browser sending session cookies automatically. Since the backend is stateless and authentication tokens are passed in headers rather than cookies, CSRF protection is not required.
36. **Q**: How does role authorization map to Spring Security's GrantedAuthority?
    * **A**: During token validation, user roles are extracted and prefixed with `ROLE_` (e.g., `ROLE_CANDIDATE`). This maps them to Spring Security's authority checker.
37. **Q**: What is the utility of `OncePerRequestFilter`?
    * **A**: It ensures that a filter runs exactly once for each request lifecycle, preventing redundant processing during nested requests.
38. **Q**: How does the system handle expired tokens?
    * **A**: The validator parses token claims and checks the expiration timestamp. If the token is expired, the filter throws an exception and the API client receives a `401 Unauthorized` response.
39. **Q**: What are the security risks of configuring `cors.allowed-origins` to `*`?
    * **A**: Allowing all origins permits scripts on external domains to make API requests using authenticated user credentials. For production, allowed origins should be restricted to trusted domains.
40. **Q**: How is user authentication checked inside service classes?
    * **A**: Services check authentication using `SecurityContextHolder.getContext().getAuthentication()`, retrieving details like the user's username (email) directly from the context.

### 16.5 AI & Qdrant Integration Questions
41. **Q**: What is structural schema generation in LLM APIs?
    * **A**: Structural generation uses a predefined schema to enforce the output format of an LLM. This ensures responses parse reliably into structured objects, preventing format errors.
42. **Q**: How does Gemini's Multi-Modal File API process uploads?
    * **A**: The application uploads documents to Gemini's files endpoint, which extracts their text content. The model then processes this text alongside the prompt to produce a structured JSON response.
43. **Q**: What is the difference between gRPC and REST connections?
    * **A**: REST runs HTTP/1.1 requests using text-based JSON payloads. gRPC runs on HTTP/2 connections and uses protocol buffers to serialize binary data, which improves performance and reduces network usage.
44. **Q**: How does the exponential backoff retry mechanism work?
    * **A**: It retries failed requests after a delay that doubles with each attempt. This helps the system recover from temporary issues without overloading external APIs.
45. **Q**: What is HNSW indexing in vector databases?
    * **A**: Hierarchical Navigable Small World is a graph-based indexing algorithm. It groups vectors in a multi-layered graph to speed up search queries, finding nearest neighbors in logarithmic time.
46. **Q**: Why is Cosine distance used instead of Euclidean distance for matching text?
    * **A**: Cosine distance measures the angle between vectors, assessing similarity based on context rather than document length. Euclidean distance measures straight-line distance, which can be skewed by longer documents.
47. **Q**: How does Gemini handle parsing for different file formats?
    * **A**: Gemini handles parsing directly by using multi-modal capabilities of `gemini-2.5-flash`. It processes PDFs, DOCX, and TXT files, converting their visual and textual layouts into clean text.
48. **Q**: What parameters affect LLM creativity during resume parsing?
    * **A**: The `temperature` parameter controls creativity. Setting it to `0.1f` ensures the model returns factual, consistent extractions with minimal variation.
49. **Q**: How do search limit parameters prevent performance degradation in Qdrant?
    * **A**: Limiting search results (e.g., to 50 matches) bounds query response times and prevents the JVM from consuming excessive memory when resolving IDs.
50. **Q**: What are vector dimensions, and why is `qdrant.vector-dim` configured to 768?
    * **A**: Vector dimensions represent the number of coordinate points used to store semantic features. The `gemini-embedding-001` model generates vectors with 768 dimensions, so the Qdrant collection must be configured to match.

---

## SECTION 17 – PRESENTATION SCRIPT

This oral presentation script is designed for a **4-student group** defending their project before a PFE jury. The presentation is structured to run for **15 to 20 minutes**.

### Slide & Speaker Distribution
```mermaid
gantt
    title Oral Presentation Timeline (20 Minutes)
    dateFormat  m
    axisFormat %M
    section Student 1
    Introduction & Problem Statement :active, 0, 5m
    section Student 2
    Architecture & Backend Implementation :active, 5m, 10m
    section Student 3
    Frontend SPA & Security Flows :active, 10m, 15m
    section Student 4
    Gemini Parsing & Vector Search Demo :active, 15m, 20m
```

---

### Student 1: Introduction, Problem Statement & Requirements
* **Speaker**: *Student 1*
* **Duration**: 5 Minutes
* **Visuals**: Title slide, Problem diagram (recruitment bottlenecks), Platform Objectives.

#### Speaking Script:
> "Good morning, members of the jury. Today, we are proud to present our graduation project: the Smart Recruitment Platform.
>
> In the modern job market, HR departments face a common problem: resume overload. Recruiter fatigue is real; screening resumes manually takes an average of 23 hours per hire. More importantly, traditional applicant tracking systems rely on exact keyword matches. This lexical approach often rejects qualified candidates simply because they used different words to describe their skills.
>
> Our platform addresses this challenge. By combining generative AI with semantic vector search, we've built a system that reads resumes contextually, extracts skills, and matches candidates to jobs based on conceptual fit rather than raw keywords.
>
> We designed the platform for three target users: Candidates, Recruiters, and Administrators. Functional requirements include resume parsing, bi-directional matching with dynamic threshold controls, and pipeline management.
>
> I will now hand over to [Student 2], who will present the system architecture and backend design."

* **Transition Sentence**: *"Let's examine how this system is structured. I will now hand over to [Student 2], who will walk us through the system architecture and backend design."*

---

### Student 2: Global Architecture & Spring Boot Backend
* **Speaker**: *Student 2*
* **Duration**: 5 Minutes
* **Visuals**: Architecture diagram, directory structure layout, JPA Entity ER diagram.

#### Speaking Script:
> "Thank you, [Student 1]. Let's examine the global architecture.
>
> Our platform uses a decoupled client-server architecture. The frontend is a React application styled with Tailwind CSS. The backend is built on Spring Boot, using Spring Data JPA for data management and Spring Security for authentication.
>
> We chose MySQL to handle transactional data, such as user accounts and job applications. For semantic search, we integrated Qdrant, a high-performance vector database, and Google Gemini to parse resumes and generate vector embeddings.
>
> The backend code is organized around business features rather than file types. This means that features like `auth`, `account`, `job`, `application`, and `ai` are contained in their own packages. This keeps the code modular, reusable, and easy to test.
>
> For example, our `ResumeService` coordinates the entire resume lifecycle: it saves the uploaded file, calls Gemini to parse the content, updates the database, generates the vector embedding, and indexes it in Qdrant.
>
> Next, [Student 3] will explain how we secured the platform and built the React client."

* **Transition Sentence**: *"To explain how these features are presented to users securely, [Student 3] will now walk us through the frontend application and the security filter chain."*

---

### Student 3: React Frontend & Security Architecture
* **Speaker**: *Student 3*
* **Duration**: 5 Minutes
* **Visuals**: Axios interceptor diagram, Spring Security filter chain workflow, JWT token structure.

#### Speaking Script:
> "Thank you, [Student 2].
>
> The frontend of our platform is a React Single Page Application (SPA) designed to be fast and responsive. We organized the frontend code by features to match the backend structure.
>
> To secure user access, we implemented stateless JWT authentication. When a user logs in, the backend authenticates their credentials against MySQL and returns a JWT token signed with an HMAC SHA algorithm.
>
> On the frontend, we use an Axios client with a request interceptor. This interceptor reads the token from local storage and appends it to the authorization header of every outgoing request.
>
> On the backend, incoming requests pass through a custom filter chain. The `JwtFilter` intercepts requests, extracts and validates the token, and sets the authentication context. We also used Spring Security's `@PreAuthorize` annotation to restrict endpoint access based on user roles, such as `CANDIDATE` or `RECRUITER`.
>
> Now, [Student 4] will demonstrate the application's AI and semantic matching features."

* **Transition Sentence**: *"Now, to see these systems in action, [Student 4] will guide us through a live demonstration of the AI parsing and vector matching features."*

---

### Student 4: AI Matching Workflow & Live Demonstration
* **Speaker**: *Student 4*
* **Duration**: 5 Minutes
* **Visuals**: Live application interface, upload and matching flows, Qdrant collection status.

#### Speaking Script:
> "Thank you, [Student 3]. I will now demonstrate the core AI matching workflow.
>
> First, I will log in as a candidate and upload a resume. Watch the terminal logs; you will see the system upload the PDF to Gemini, parse it based on our JSON schema, and write the extracted skills to MySQL.
>
> Next, the system generates a 768-dimension embedding vector of these skills and saves it in Qdrant. We can query Qdrant to confirm the vector is indexed.
>
> Now, look at the job recommendations tab. The system queries Qdrant to find matching jobs and displays them sorted by their similarity score. We can adjust the threshold slider to filter the matches in real time.
>
> Next, I will log in as a recruiter. When I view the job posting, the system shows candidate profiles matched by Qdrant, complete with matching percentages.
>
> In conclusion, our platform demonstrates how generative AI and vector databases can streamline recruitment. It solves the limitations of keyword matching, automate resume screening, and provides a scalable architecture for modern HR needs.
>
> Thank you for your time. We are now ready to answer any questions you may have."

---

## SECTION 18 – CODE REVIEW NOTES

This section reviews the design patterns and clean code practices used in the codebase, and suggests areas for future improvement.

### 18.1 Applied Design Patterns
* **Facade Pattern (`GeminiAiService.java`)**:
  * **How it works**: Acts as a simplified interface to a complex subsystem of AI services (`SkillExtractor`, `EmbeddingService`, `ResumeParserService`).
  * **Jury Defense**: Instead of forcing controllers to depend on multiple AI services, they interact with `GeminiAiService`, which delegates requests to the appropriate components.
* **Repository Pattern (Spring Data JPA)**:
  * **How it works**: Abstracts database operations behind interface definitions (`UserRepository`, `JobOfferRepository`).
  * **Jury Defense**: Separates business logic from data access, allowing developers to change database technologies without modifying services.
* **Data Transfer Object (DTO) Pattern**:
  * **How it works**: Uses dedicated classes (`RegisterRequest`, `LoginResponse`, `CreateJobRequest`) to pass data between the client and server.
  * **Jury Defense**: Prevents JPA entities from leaking to API clients, reducing security risks and data overhead.
* **Delegation Pattern**:
  * **How it works**: Services delegate specific tasks to specialized components (e.g., `ResumeService` delegates vector matching calculations to `MathUtils`).
  * **Jury Defense**: Keeps classes focused on a single responsibility, making them easier to maintain and test.

### 18.2 Clean Code Practices
* **Separation of Concerns**: Business logic is separated from HTTP controllers and database entities.
* **Structured Logging**: Services use SLF4J loggers to record execution times and API responses, helping developers trace issues during production.
* **Modular Code Structure**: Backend packages and React components are organized by business features, making the codebase easier to scale.
* **Input Validation**: Controllers use `@Valid` annotations to validate incoming request data, rejecting incorrect payloads before they reach service layers.

### 18.3 Potential Areas for Improvement
* **Rate Limiting**:
  * **Issue**: The Gemini API has rate limits (RPM/TPM). Rapid, concurrent resume uploads could trigger HTTP 429 rate limit errors.
  * **Improvement**: Implement rate limiting on the backend (e.g., using Bucket4j) to queue and pace incoming requests.
* **API Caching**:
  * **Issue**: Generating embeddings for the same text multiple times creates redundant API calls and increases costs.
  * **Improvement**: Implement a caching layer (e.g., using Redis) to store generated vectors for common text blocks.
* **Asynchronous Task Processing**:
  * **Issue**: PDF uploading and AI parsing are executed synchronously, which blocks threads and can cause timeouts during heavy traffic.
  * **Improvement**: Process parsing tasks asynchronously using message queues (e.g., RabbitMQ, ActiveMQ) and return status updates via WebSockets.
* **Vector Index Quantization**:
  * **Issue**: Storing high-dimensional vectors in memory can become expensive as the number of candidates grows.
  * **Improvement**: Enable scalar quantization in Qdrant to compress vector sizes and reduce memory usage without losing significant search accuracy.
