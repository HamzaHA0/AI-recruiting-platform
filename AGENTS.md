# Smart Recruitment Platform — Agent Rules

## Rule 1: Follow the Architecture

Always follow the feature-based package structure defined in [`docs/project.md`](docs/project.md):

```
com.recruitment
├── common      # Shared code (exceptions, response, mapper, constants, utils)
├── config      # Application configuration (DatabaseSeeder, GeminiProperties, etc.)
├── security    # JWT + Spring Security (SecurityConfig, JwtFilter, JwtUtils, UserDetailsServiceImpl)
├── auth        # Authentication (controller, service, dto)
├── account     # User identity and profiles (entity, repository, service, dto)
├── job         # Job offers (controller, service, dto, entity, repository)
├── application # Applications (controller, service, dto, entity, repository)
├── resume      # Resume upload/parsing (controller, service, dto, entity, repository, parser)
├── ai          # AI, embeddings, Qdrant, Gemini, matching (controller, service, dto, entity, repository, client)
└── dashboard   # Admin metrics (controller, service, dto)
```

- Business areas get their own module; don't split prematurely (no `user/`, `candidate/`, `recruiter/`, `embedding/`, `qdrant/`, `matching/` top-level modules).
- Keep role names consistent: `ADMINISTRATOR`, `RECRUITER`, `CANDIDATE`.

## Rule 2: Always Apply Tests

- Every service class must have a unit test using `@ExtendWith(MockitoExtension.class)`.
- Every controller class must have an integration test using `@SpringBootTest(webEnvironment = MOCK)` + `@AutoConfigureMockMvc`.
- After any change, run `mvn test` (or the relevant subset) and confirm all tests pass before committing.
- Use the test patterns already established in `src/test/java/com/recruitment/`.
