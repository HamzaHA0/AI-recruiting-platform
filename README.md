# 🎯 PT45 – Plateforme de Recrutement Intelligente
## Intelligent Recruitment Platform with CV/Job AI Matching

PT45 is a modern, AI-powered recruiting platform that automates CV screening and optimizes matching using Natural Language Processing (NLP) and vector search. Candidates upload their resumes, recruiters post job descriptions, and Google Gemini extracts profiles and matches candidates with job postings.

---

## 🛠️ Technology Stack

| Layer | Technologies | Key Role |
| :--- | :--- | :--- |
| **Frontend** | React, Vite, TailwindCSS | Fast, beautiful, responsive candidate & recruiter dashboards. |
| **Backend** | Spring Boot 4, Java 25, Spring Data JPA | Scalable REST APIs, MVC pipelines, and business logic. |
| **Database** | MySQL / MariaDB | Core entity state (Users, Companies, Applications). |
| **Vector DB** | Qdrant / MariaDB Vector Search | Efficient similarity search on 1536-dimensional vectors. |
| **AI / NLP** | Google Gemini API (via Spring AI) | CV skill parsing, semantic understanding, text-to-vectors. |
| **Document Parser** | Apache PDFBox, Apache POI | Text extraction from PDF & DOCX resumes. |
| **Security** | Spring Security, JWT (jjwt) | Role-Based Access Control (`CANDIDATE`, `RECRUITER`, `ADMINISTRATOR`). |

---

## 📂 Navigation & Documentation Hub

To navigate the project architecture, diagrams, and Scrum Agile setup, click the links below:

### 🔄 Scrum-Agile Dashboard
* **[Agile Workflow & DoD](file:///c:/Users/bleus/Desktop/Jobs_seeking/docs/scrum/README.md)**: Describes our 5 stages (Product Backlog → Sprint Backlog → In Progress → Code Review → Done) and Scrum roles.
* **[Agile User Stories](file:///c:/Users/bleus/Desktop/Jobs_seeking/docs/scrum/USER_STORIES.md)**: Standardized user stories for Candidates, Recruiters, and Admins with Gherkin acceptance criteria.
* **[Product & Active Sprint Backlogs](file:///c:/Users/bleus/Desktop/Jobs_seeking/docs/scrum/PRODUCT_BACKLOG.md)**: MoSCoW prioritization, Epics classification, and active Sprint Board.
* **[Sprint Planning & Estimation](file:///c:/Users/bleus/Desktop/Jobs_seeking/docs/scrum/SPRINT_PLANNING.md)**: Details on Story Points (Fibonacci), capacity calculation, and planning guidelines.

### 🏛️ Architecture & Diagrams
* **[Project Architecture Guidelines](file:///c:/Users/bleus/Desktop/Jobs_seeking/docs/project.md)**: Details package structure migration under `com.recruitment`.
* **[Usecase Diagram (Mermaid)](file:///c:/Users/bleus/Desktop/Jobs_seeking/docs/usecase.mmd)**: Visual representation of actors and system bounds.
* **[Class Diagram (Mermaid)](file:///c:/Users/bleus/Desktop/Jobs_seeking/docs/class.mmd)**: Model entities relationship map.
* **[Sequence Diagram (Mermaid)](file:///c:/Users/bleus/Desktop/Jobs_seeking/docs/squence.mmd)**: Execution flow of core matching APIs.

### 🛠️ Step-by-Step: How to Maintain the Scrum Docs
1. **To Add a Feature**: Follow the guide in [USER_STORIES.md](file:///c:/Users/bleus/Desktop/Jobs_seeking/docs/scrum/USER_STORIES.md) to draft a new story with Gherkin scenarios.
2. **To Prioritize & Catalog**: Follow the guide in [PRODUCT_BACKLOG.md](file:///c:/Users/bleus/Desktop/Jobs_seeking/docs/scrum/PRODUCT_BACKLOG.md) to prioritize it via MoSCoW and add it to the tables.
3. **To Plan a Sprint**: Follow the guide in [SPRINT_PLANNING.md](file:///c:/Users/bleus/Desktop/Jobs_seeking/docs/scrum/SPRINT_PLANNING.md) to calculate capacity, velocity, and load committed tasks.
4. **To Progress Development**: Follow the guide in [Scrum README](file:///c:/Users/bleus/Desktop/Jobs_seeking/docs/scrum/README.md) to transition tasks through the state pipeline.

---

## 🚀 Getting Started

### Prerequisites
* Java 25
* Node.js (v18+)
* MySQL / MariaDB
* Qdrant (Docker recommended: `docker run -p 6333:6333 qdrant/qdrant`)

### Run the Backend
```bash
# Clean and run Maven Spring Boot target
mvn clean spring-boot:run
```

### Run the Frontend
```bash
# Navigate to frontend, install packages, and boot Dev Server
cd frontend
npm install
npm run dev
```
