# Architecture & Code Review — Smart Recruitment Platform

> **Date:** 2026-06-16
> **Scope:** Backend (Spring Boot) + Frontend (React/Vite) — AI module (Gemini + Qdrant)

---

## Table of Contents

1. [Backend: Feature-Based Architecture](#1-backend-feature-based-architecture)
2. [Backend: Files That Need Splitting](#2-backend-files-that-need-splitting)
3. [Frontend: Architecture Issues](#3-frontend-architecture-issues)
4. [AI Service & Qdrant: Code Review](#4-ai-service--qdrant-code-review)
5. [Priority Recommendations](#5-summary--priority-recommendations)

---

## 1. Backend: Feature-Based Architecture

### ✅ Following the Plan

The package structure matches `docs/project.md` closely:

```
com.recruitment
├── common        # Shared exceptions, handler
├── config        # DatabaseSeeder, GeminiProperties
├── security      # JwtFilter, JwtUtils, SecurityConfig
├── auth          # AuthController, AuthService, Login/Register DTOs
├── account       # User, Candidate, Recruiter, Company entities + repositories
├── job           # JobOffer, JobStatus, JobService, JobController, DTOs
├── application   # Application, ApplicationService, ApplicationController
├── resume        # Resume entity, ResumeService, ResumeController
├── ai            # GeminiAiService, VectorStoreService, AiController
└── dashboard     # DashboardController, DashboardService, AdminMetricsResponse
```

### ❌ Violations / Gaps vs `docs/project.md`

| Expected (per docs) | Actual State | Impact |
|---|---|---|
| `common/exception/`, `common/response/`, `common/mapper/`, `common/constants/`, `common/utils/` | `common/` is flat — 4 standalone exception files | Missing `ApiResponse`, generic `BusinessException`, constants, utility classes |
| `account/service/` + `account/dto/` | **Missing** — profile logic is in `AuthService`; controllers use entities directly | No DTO layer for profile updates; leaking JPA entities to API responses |
| `resume/parser/DocumentParser` | `resume/parser/` is **empty** | No document parsing abstraction; all parsing in `GeminiAiService` |
| `ai/entity/` (ResumeCollection, JobOfferCollection) + `ai/repository/` | `ai/entity/` and `ai/repository/` are **empty** | No domain entities for Qdrant collection metadata |
| `ai/client/` (QdrantClient wrapper) | Qdrant config is in `ai/config/` — OK, but no dedicated client wrapper | Tight coupling to raw Qdrant gRPC client |
| `security/UserDetailsServiceImpl` | **Missing** | No proper Spring Security `UserDetailsService`; auth relies on direct token extraction |
| `config/FloatArrayConverter` | **Missing** | No JPA converter for float arrays if needed later |
| `application/dto/` | **Empty** | Application controller returns entities directly |

---

## 2. Backend: Files That Need Splitting

| File | Lines | Responsibilities | Recommendation |
|---|---|---|---|
| `GeminiAiService.java` | 306 | 4 responsibilities: skill extraction, embedding gen, resume file parsing, mock fallbacks | Split → `SkillExtractor`, `EmbeddingService`, `ResumeParserService` |
| `VectorStoreService.java` | 352 | CRUD + search + inner `VectorMatch` class + `cosineSimilarity()` static | Extract `VectorMatch` → `ai/dto/VectorMatch.java`; extract `cosineSimilarity` → `common/util/MathUtils.java` |
| `AiController.java` | 187 | Contains inner DTOs `CandidateMatchResponse`, `JobMatchResponse` | Extract DTOs to `ai/dto/` package |
| `ResumeService.java` | 206 | Upload + fallback + score refresh all in one | Extract `ApplicationScoreService` for score refresh |
| `DatabaseSeeder.java` | 259 | Monolithic seeder with AI calls | Could split per module (AccountSeeder, JobSeeder, etc.) |

### Line Count Summary

| Threshold | Files |
|---|---|
| > 300 lines | `GeminiAiService` (306), `VectorStoreService` (352) |
| > 200 lines | `AiController` (187), `ResumeService` (206), `DatabaseSeeder` (259) |

---

## 3. Frontend: Architecture Issues

### ❌ Not Feature-Based

Currently flat `pages/` + `components/` — no feature grouping:

```
frontend/src/
├── components/     # Navbar, Footer, JobCard (shared)
├── pages/          # 8 flat page files
└── App.jsx
```

**Recommended:**
```
frontend/src/
├── features/
│   ├── auth/      (AuthPage, LoginForm, RegisterForm)
│   ├── jobs/      (JobsPage, JobDetailPage, JobCard, JobSearchBar, JobFilters)
│   ├── candidate/ (CandidateDashboard, ProfileForm, SkillsManager, ResumeUpload, AIRecommendations, ApplicationList)
│   ├── recruiter/ (RecruiterDashboard, CompanyProfile, JobPostForm, JobList, CandidateMatches, ApplicationPipeline)
│   ├── admin/     (AdminDashboard, MetricsCards, UserModerationTable)
│   └── home/      (HomePage, LandingPage)
├── components/
│   ├── Navbar.jsx
│   ├── Footer.jsx
│   └── ui/ (Badge, MatchGauge, SkeletonCard, Toast)
└── App.jsx
```

### ❌ Files Too Large

| File | Lines | Problem |
|---|---|---|
| `CandidateDashboard.jsx` | 523 | 3 tabs (profile, AI recommendations, applications) in one file |
| `RecruiterDashboard.jsx` | 486 | 4 tabs (jobs, post-job, company, job detail + matches + pipeline) |
| `HomePage.jsx` | ~380 | Hero, stats, categories, featured jobs, CTA banner all in one |
| `AuthPage.jsx` | ~260 | Both login + register forms + admin hint in one component |

### ❌ Repeated Patterns

- **Skeleton loaders** — duplicated inline in every page (JobsPage, HomePage, CandidateDashboard)
- **Toast/feedback notifications** — inline JSX with inline styles in every page (5+ occurrences)
- **Match gauge bar** — duplicated in `JobCard.jsx` and `RecruiterDashboard.jsx`
- **Inline `fetch()` calls** — no centralized API service layer, no React Query / SWR
- **`localStorage.getItem()` everywhere** — no auth context/provider

---

## 4. AI Service & Qdrant: Code Review

### 4.1 `GeminiAiService.java` — Issues

| # | Issue | Severity | Detail |
|---|---|---|---|
| 1 | **No interface** | Medium | Concrete class only — hard to mock, swap implementations, or test |
| 2 | **`DUMMY_KEY_FOR_TESTS` in production** | High | Test concern baked into 4 methods. Use `@Profile("test")` + conditional beans instead |
| 3 | **Fallback + production in same path** | High | `if (apiKey == null \|\| "DUMMY_KEY_FOR_TESTS".equals(apiKey))` gate on every method call — anti-pattern |
| 4 | **`generateMockVector()` in production** | Medium | 40 lines of mock vector math in a production service. Should be `@Profile("dev")` or test-only |
| 5 | **Potential recursion in fallback** | High | `getFallbackProfile()` calls `geminiService.parseResumeFile(filePath, "text/plain")` — if fallback fails again, it re-enters |
| 6 | **`ObjectMapper` per instance** | Low | `new ObjectMapper()` in field — should be injected as Spring bean |
| 7 | **No retry logic** | Medium | Gemini API failure immediately triggers fallback instead of retrying with backoff |

### 4.2 `VectorStoreService.java` — Issues

| # | Issue | Severity | Detail |
|---|---|---|---|
| 1 | **Field injection** | Medium | `@Autowired private QdrantClient` — inconsistent with constructor injection in `GeminiAiService` |
| 2 | **`VectorMatch` inner class** | Medium | Static inner DTO in a service file — extract to `ai/dto/VectorMatch.java` |
| 3 | **`cosineSimilarity()` static** | Low | Utility math in service — extract to `common/util/MathUtils.java` |
| 4 | **Hardcoded limit=100** | Low | Search result limit should be configurable via `@Value` |
| 5 | **No pagination** | Medium | `matchJobToResumes` / `matchResumeToJobs` return max 100, no cursor/page support |
| 6 | **`@Value` field injection** | Medium | `resumeCollection` / `jobCollection` use field injection — inconsistency |

### 4.3 `AiController.java` — Issues

| # | Issue | Severity | Detail |
|---|---|---|---|
| 1 | **Field injection** | Medium | 4 `@Autowired` fields instead of constructor |
| 2 | **Inner DTO classes** | Medium | `CandidateMatchResponse` (30 lines), `JobMatchResponse` (30 lines) inside controller |
| 3 | **`@CrossOrigin("*")`** | High | Overly permissive CORS for production — should be env-configurable |
| 4 | **No `@Valid` validation** | Low | Endpoints accept raw params without validation |

### 4.4 Configuration Classes — Issues

| File | Lines | Observations |
|---|---|---|
| `QdrantConfig.java` | 32 | ✅ Clean builder pattern, API key support, TLS option |
| `GeminiGenAiConfig.java` | 27 | ⚠️ Uses `DUMMY_KEY_FOR_TESTS` — consistent but reinforces coupling |
| `GeminiProperties.java` | 22 | ✅ Clean `@ConfigurationProperties(prefix = "gemini")` |

### 4.5 Test Quality

| Aspect | Status | Notes |
|---|---|---|
| `@ExtendWith(MockitoExtension.class)` | ✅ | Used correctly in all test classes |
| Test coverage | ✅ | Fallback paths, success paths, error paths covered |
| `ReflectionTestUtils` for `@Value` fields | ⚠️ | `VectorStoreServiceTest` uses reflection to set fields — better to use `@TestPropertySource` |
| `ReflectionTestUtils` for mock fields | ⚠️ | `GeminiAiServiceTest` uses reflection to set `client.models`/`client.files` — fragile |
| `AiControllerTest` | ❓ | Should verify HTTP status codes and JSON response shapes |

---

## 5. Summary — Priority Recommendations

### P0 — Immediate Fixes

- [ ] Extract all inner DTOs from `AiController` and `VectorStoreService` into `ai/dto/`
- [ ] Replace field injection with constructor injection in `VectorStoreService`, `AiController`, `DatabaseSeeder`, `ResumeService`
- [ ] Remove `DUMMY_KEY_FOR_TESTS` logic — use `@Profile("test")` configuration beans
- [ ] Fix potential recursion in `ResumeService.runFallback()` → `geminiService.parseResumeFile()` → `getFallbackProfile()`

### P1 — Splitting for Maintainability

- [ ] Split `GeminiAiService` → `SkillExtractor`, `EmbeddingService`, `ResumeParserService`
- [ ] Split `CandidateDashboard.jsx` → `ProfileForm`, `SkillsManager`, `ResumeUpload`, `AIRecommendations`, `ApplicationList`
- [ ] Split `RecruiterDashboard.jsx` → `CompanyProfile`, `JobPostForm`, `JobList`, `CandidateMatches`, `ApplicationPipeline`
- [ ] Split `AuthPage.jsx` → `LoginForm`, `RegisterForm`

### P2 — Architecture Improvements

- [ ] Restructure frontend to `features/` layout (feature-based)
- [ ] Create centralized frontend API layer (e.g., `src/api/`) with interceptors + error handling
- [ ] Add `account/service/` + `account/dto/` on backend
- [ ] Create `UserDetailsServiceImpl` for proper Spring Security integration
- [ ] Add `resume/parser/DocumentParser` interface + implementations (PDFBox, POI)
- [ ] Extract `cosineSimilarity` to `common/util/MathUtils.java`
- [ ] Extract `VectorMatch` to `ai/dto/VectorMatch.java`

### P3 — Security & Observability

- [ ] Replace `@CrossOrigin("*")` with configurable CORS per environment
- [ ] Add `@Valid` / `@Validated` request validation to all controller endpoints
- [ ] Add structured logging / metrics for AI service calls (latency, success rate)
- [ ] Make Qdrant search `limit` configurable; add pagination support
- [ ] Add retry with exponential backoff for Gemini API calls before falling back

---

## File Size Reference

### Backend (Java)

| File | Lines | Module |
|---|---|---|
| `VectorStoreService.java` | 352 | ai/service |
| `GeminiAiService.java` | 306 | ai/service |
| `DatabaseSeeder.java` | 259 | config |
| `ResumeService.java` | 206 | resume/service |
| `AiController.java` | 187 | ai/controller |
| `AuthService.java` | 115 | auth/service |
| `ApplicationService.java` | 105 | application/service |
| `JobService.java` | 95 | job/service |
| `DashboardService.java` | 86 | dashboard/service |
| `SecurityConfig.java` | 79 | security |
| `JwtUtils.java` | 67 | security |
| `JwtFilter.java` | 60 | security |
| `GlobalExceptionHandler.java` | 37 | common |

### Frontend (React)

| File | Lines | Type |
|---|---|---|
| `CandidateDashboard.jsx` | 523 | page |
| `RecruiterDashboard.jsx` | 486 | page |
| `HomePage.jsx` | ~380 | page |
| `AuthPage.jsx` | ~260 | page |
| `AdminDashboard.jsx` | 259 | page |
| `JobDetailPage.jsx` | 251 | page |
| `JobsPage.jsx` | 201 | page |
| `Navbar.jsx` | ~180 | component |
| `LandingPage.jsx` | ~160 | page |
| `JobCard.jsx` | ~110 | component |
| `Footer.jsx` | ~25 | component |

---

*Review generated by architecture audit on 2026-06-16.*
