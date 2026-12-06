package com.recruitment.config;

import com.recruitment.ai.service.GeminiAiService;
import com.recruitment.ai.service.VectorStoreService;
import com.recruitment.common.util.MathUtils;
import com.recruitment.account.entity.Candidate;
import com.recruitment.account.entity.Company;
import com.recruitment.account.entity.Recruiter;
import com.recruitment.account.entity.Role;
import com.recruitment.account.entity.User;
import com.recruitment.account.repository.CandidateRepository;
import com.recruitment.account.repository.CompanyRepository;
import com.recruitment.account.repository.RecruiterRepository;
import com.recruitment.account.repository.UserRepository;
import com.recruitment.resume.entity.Resume;
import com.recruitment.resume.repository.ResumeRepository;
import com.recruitment.job.entity.JobOffer;
import com.recruitment.job.entity.JobStatus;
import com.recruitment.job.repository.JobOfferRepository;
import com.recruitment.application.entity.Application;
import com.recruitment.application.entity.ApplicationStatus;
import com.recruitment.application.repository.ApplicationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@Profile("!test")
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);

    private final UserRepository userRepository;
    private final CandidateRepository candidateRepository;
    private final RecruiterRepository recruiterRepository;
    private final CompanyRepository companyRepository;
    private final JobOfferRepository jobOfferRepository;
    private final ApplicationRepository applicationRepository;
    private final PasswordEncoder passwordEncoder;
    private final ResumeRepository resumeRepository;
    private final GeminiAiService geminiService;
    private final VectorStoreService vectorStoreService;

    @Value("${qdrant.vector-dim:768}")
    private int vectorDim;

    public DatabaseSeeder(UserRepository userRepository, CandidateRepository candidateRepository,
                          RecruiterRepository recruiterRepository, CompanyRepository companyRepository,
                          JobOfferRepository jobOfferRepository, ApplicationRepository applicationRepository,
                          PasswordEncoder passwordEncoder, ResumeRepository resumeRepository,
                          GeminiAiService geminiService, VectorStoreService vectorStoreService) {
        this.userRepository = userRepository;
        this.candidateRepository = candidateRepository;
        this.recruiterRepository = recruiterRepository;
        this.companyRepository = companyRepository;
        this.jobOfferRepository = jobOfferRepository;
        this.applicationRepository = applicationRepository;
        this.passwordEncoder = passwordEncoder;
        this.resumeRepository = resumeRepository;
        this.geminiService = geminiService;
        this.vectorStoreService = vectorStoreService;
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting database seeding (Wipe and Seed mode)...");

        // 1. Wipe all local data to start clean
        log.info("Wiping existing database data before seeding...");
        applicationRepository.deleteAll();
        resumeRepository.deleteAll();
        candidateRepository.deleteAll();
        recruiterRepository.deleteAll();
        jobOfferRepository.deleteAll();
        companyRepository.deleteAll();
        userRepository.deleteAll();

        // 2. Wipe Qdrant vector store collections
        log.info("Wiping Qdrant vector store data before seeding...");
        vectorStoreService.clearAllData();

        // 3. Create Admin User
        User admin = new User();
        admin.setEmail("admin@pt45.com");
        admin.setPasswordHash(passwordEncoder.encode("admin123"));
        admin.setRole(Role.ADMINISTRATOR);
        userRepository.save(admin);
        log.info("Seeded Admin user: admin@pt45.com");

        // 4. Create 10 Recruiters & 10 Companies
        String[] sectors = {"IT", "Healthcare", "Finance", "Education", "Retail", "Transportation", "Real Estate", "Entertainment", "Energy", "Agriculture"};
        String[] locations = {"Rabat", "Casablanca", "Marrakech", "Tangier", "Agadir", "Fes", "Oujda", "Meknes", "Kenitra", "Tetouan"};

        List<Company> companies = new ArrayList<>();
        List<Recruiter> recruitersList = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            Company company = new Company();
            company.setName("Tech Solutions " + (i + 1));
            company.setSector(sectors[i]);
            company.setDescription("Leading company specializing in " + sectors[i] + " innovation and customer success based in " + locations[i] + ".");
            company.setLocation(locations[i] + ", Morocco");
            company.setWebsite("https://techsolutions" + (i + 1) + ".ma");
            company = companyRepository.save(company);
            companies.add(company);

            User recruiterUser = new User();
            recruiterUser.setEmail("recruiter" + (i + 1) + "@pt45.com");
            recruiterUser.setPasswordHash(passwordEncoder.encode("recruiter123"));
            recruiterUser.setRole(Role.RECRUITER);
            userRepository.save(recruiterUser);

            Recruiter recruiter = new Recruiter();
            recruiter.setUser(recruiterUser);
            recruiter.setCompany(company);
            recruiter = recruiterRepository.save(recruiter);
            recruitersList.add(recruiter);
        }
        log.info("Seeded 10 Recruiter accounts and 10 Companies.");

        // 5. Create 39 Candidates with distinct skills
        String[] firstNames = {"Yassine", "Fatima", "John", "Sarah", "Mehdi", "Amine", "Sophia", "David", "Emma", "Omar", "Lina", "Adam", "Eva", "Karim", "Sofia", "Rayan", "Layla", "Tariq", "Nour", "Sami", "Hiba", "Zouhair", "Youssef", "Kenza", "Anas", "Salma", "Khalid", "Ghita", "Othmane", "Meriem", "Hamza", "Walid", "Asmae", "Saad", "Chaimae", "Badr", "Nadia", "Jalil", "Imane"};
        String[] lastNames = {"Alami", "Zahra", "Doe", "Smith", "Tazi", "Idrissi", "Johnson", "Brown", "Davis", "Bennani", "Filali", "Mansouri", "El Amrani", "Jabri", "Sebaï", "Moussaoui", "Lahlou", "Cherkaoui", "Bouazzaoui", "Alaoui", "Berrada", "Naji", "Fassi", "Kabbaj", "Harrak", "Zouiten", "Guessous", "Benjelloun", "Raji", "Slaoui", "Tahiri", "Hajji", "Daoudi", "Kassimi", "Mellakh", "Kadiri", "Semmah", "Chraibi", "El Fassi"};

        String[][] candidateSkills = {
            {"Java", "Spring Boot", "MySQL", "Docker"},
            {"Python", "Machine Learning", "NLP", "SQL"},
            {"React", "JavaScript", "HTML", "CSS", "TypeScript"},
            {"Swift", "iOS", "Xcode", "Git"},
            {"Docker", "Kubernetes", "AWS", "Linux"},
            {"Python", "NLP", "PyTorch", "TensorFlow"},
            {"Node.js", "Express", "MongoDB", "REST API"},
            {"Angular", "TypeScript", "CSS", "HTML"},
            {"PHP", "Laravel", "MySQL", "Git"},
            {"Figma", "Design", "CSS", "UI/UX"},
            {"Security", "Linux", "Network", "Cryptography"},
            {"AWS", "Azure", "Terraform", "Cloud"},
            {"Selenium", "Java", "Testing", "QA"},
            {"C++", "Linux", "Embedded", "C"},
            {"Spark", "Python", "SQL", "Hadoop"},
            {"Agile", "Scrum", "Product", "Jira"},
            {"Kotlin", "Android", "Java", "Git"},
            {"Rust", "Backend", "WebAssembly", "C++"},
            {"Go", "Docker", "REST API", "Kubernetes"},
            {"React", "Node.js", "MongoDB", "Express", "JavaScript"},
            {"Java", "Hibernate", "PostgreSQL", "Spring Boot"},
            {"Python", "FastAPI", "PostgreSQL", "Docker"},
            {"Vue.js", "JavaScript", "HTML", "CSS"},
            {"Ruby", "Rails", "PostgreSQL", "Git"},
            {"C#", ".NET Core", "SQL Server", "REST API"},
            {"Flutter", "Dart", "Android", "iOS"},
            {"Salesforce", "Apex", "SOQL", "Cloud"},
            {"Kubernetes", "Terraform", "Ansible", "GCP"},
            {"Python", "Django", "MySQL", "HTML"},
            {"TypeScript", "Node.js", "GraphQL", "PostgreSQL"},
            {"Scala", "Spark", "Kafka", "Java"},
            {"Haskell", "Functional Programming", "Git"},
            {"Objective-C", "iOS", "Xcode"},
            {"Solidity", "Blockchain", "Ethereum", "Smart Contracts"},
            {"Unity", "C#", "Game Development", "3D"},
            {"R", "Statistics", "Data Analysis", "SQL"},
            {"Bash", "Linux", "Shell Scripting", "SysAdmin"},
            {"Docker", "Jenkins", "CI/CD", "GitLab"},
            {"HTML", "CSS", "Bootstrap", "jQuery"}
        };

        List<Candidate> seededCandidates = new ArrayList<>();

        for (int i = 0; i < 39; i++) {
            User candidateUser = new User();
            candidateUser.setEmail("candidate" + (i + 1) + "@pt45.com");
            candidateUser.setPasswordHash(passwordEncoder.encode("candidate123"));
            candidateUser.setRole(Role.CANDIDATE);
            userRepository.save(candidateUser);

            Candidate candidate = new Candidate();
            candidate.setUser(candidateUser);
            candidate.setFirstName(firstNames[i]);
            candidate.setLastName(lastNames[i]);
            candidate.setPhone("+2126" + String.format("%08d", i));
            
            // Format skills array to JSON
            StringBuilder skillsJson = new StringBuilder("[");
            for (int s = 0; s < candidateSkills[i].length; s++) {
                skillsJson.append("\"").append(candidateSkills[i][s]).append("\"");
                if (s < candidateSkills[i].length - 1) {
                    skillsJson.append(", ");
                }
            }
            skillsJson.append("]");
            candidate.setSkills(skillsJson.toString());

            String expSummary = "Dedicated professional specializing in " + String.join(", ", candidateSkills[i]) + 
                    " with a strong commitment to writing clean, maintainable code and solving complex technical challenges.";
            candidate.setExperienceSummary(expSummary);
            candidate = candidateRepository.save(candidate);
            
            seedCandidateResumeVector(candidate);
            seededCandidates.add(candidate);
        }
        log.info("Seeded 39 Candidate accounts and their resume vector embeddings.");

        // 6. Create 20 Job Offers (2 per Recruiter/Company)
        String[] jobTitles = {
            "Senior Java Developer", "DevOps Engineer",
            "Frontend React Engineer", "Mobile iOS Developer",
            "Python Data Scientist", "NLP AI Specialist",
            "Node.js API Developer", "Angular Frontend Developer",
            "PHP Laravel Backend", "UI/UX Product Designer",
            "Cybersecurity Analyst", "Cloud Architect",
            "QA Automation Engineer", "Embedded Systems C++ Developer",
            "Data Engineer", "Product Manager",
            "Android Kotlin Developer", "Rust Backend Engineer",
            "Go Microservices Developer", "Fullstack Developer (MERN)"
        };

        String[] jobDescriptions = {
            "We are seeking a Senior Java Backend Engineer with strong expertise in Spring Boot APIs, JPA/Hibernate, and relational database design to lead our core services team.",
            "Looking for a DevOps specialist to manage our containerization, build CI/CD pipelines using Jenkins/GitLab, and automate infrastructure on AWS using Terraform.",
            "Join us as a React Frontend Engineer. You will craft highly responsive web interfaces, implement state management, and work closely with product designers.",
            "We are hiring a Swift/iOS mobile developer to build our consumer app, optimize performance, and integrate native frameworks and hardware APIs.",
            "Looking for a Data Scientist to build predictive models, run text classification tasks, and work on data cleaning pipelines using Pandas and Scikit-Learn.",
            "Seeking an AI engineer with strong NLP skills. You will work with large language models, build retrieval-augmented generation (RAG) pipelines, and tune vector search.",
            "Join our backend team building fast, scalable REST APIs using Node.js, Express, and MongoDB. Experience with GraphQL is a plus.",
            "We are looking for an Angular Developer to work on our enterprise management console, build reusable components, and optimize application loading times.",
            "Looking for a Laravel PHP developer to maintain and expand our e-commerce platform. Knowledge of Vue.js and relational database optimization is key.",
            "Seeking a creative UI/UX designer. You will build user journeys, design wireframes and high-fidelity mockups in Figma, and write CSS layouts.",
            "Hiring a Cybersecurity Analyst to monitor security alerts, perform vulnerability scans, audit system configurations, and design secure network baselines.",
            "Seeking a Cloud Architect to design fault-tolerant, scalable architectures on AWS/Azure, migrate on-premise workloads, and manage cloud costs.",
            "Looking for a QA Automation Engineer to write automated tests using Selenium/Java, run regression tests, and collaborate with developers on quality.",
            "We are seeking an Embedded Developer with C/C++ skills to build firmware for low-power microcontrollers and interface with hardware protocols.",
            "Hiring a Data Engineer to design ETL pipelines, manage large-scale data warehouses using Snowflake, and write Spark processing jobs in Python.",
            "Seeking an Agile Product Manager to define the product roadmap, translate business requirements into user stories, and coordinate scrum sprints.",
            "Looking for an Android Developer to build mobile features using Kotlin and Jetpack Compose, ensuring app responsiveness and high quality.",
            "Join our systems team writing high-performance microservices in Rust. You will optimize latency, memory usage, and build WebAssembly modules.",
            "Seeking a Go Developer to build concurrent microservices, design event-driven architectures with Kafka, and write robust unit tests.",
            "Hiring a Fullstack Developer proficient in React, Node.js, and MongoDB to build end-to-end features and manage database deployments."
        };

        String[][] jobRequiredSkills = {
            {"Java", "Spring Boot", "MySQL"},
            {"Docker", "Kubernetes", "AWS"},
            {"React", "JavaScript", "TypeScript"},
            {"Swift", "iOS", "Xcode"},
            {"Python", "Machine Learning", "Pandas"},
            {"Python", "NLP", "PyTorch"},
            {"Node.js", "Express", "MongoDB"},
            {"Angular", "TypeScript", "CSS"},
            {"PHP", "Laravel", "MySQL"},
            {"Figma", "Design", "CSS"},
            {"Security", "Linux", "Network"},
            {"AWS", "Azure", "Terraform"},
            {"Selenium", "Java", "Testing"},
            {"C++", "Linux", "Embedded"},
            {"Spark", "Python", "SQL"},
            {"Agile", "Scrum", "Product"},
            {"Kotlin", "Android", "Java"},
            {"Rust", "Backend", "WebAssembly"},
            {"Go", "Docker", "REST API"},
            {"React", "Node.js", "MongoDB"}
        };

        String[] jobContracts = {
            "CDI", "CDI", "CDI", "CDD", "CDI", "CDI", "CDD", "CDI", "Freelance", "CDI",
            "CDI", "CDD", "CDI", "CDD", "CDI", "CDI", "CDD", "CDI", "Freelance", "CDI"
        };

        List<JobOffer> seededJobs = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            int companyIndex = i / 2;
            Company company = companies.get(companyIndex);

            JobOffer job = new JobOffer();
            job.setCompany(company);
            job.setTitle(jobTitles[i]);
            job.setDescription(jobDescriptions[i]);
            job.setLocation(locations[companyIndex]);
            job.setContractType(jobContracts[i]);
            job.setStatus(JobStatus.ACTIVE);

            // Format required skills to JSON
            StringBuilder skillsJson = new StringBuilder("[");
            for (int s = 0; s < jobRequiredSkills[i].length; s++) {
                skillsJson.append("\"").append(jobRequiredSkills[i][s]).append("\"");
                if (s < jobRequiredSkills[i].length - 1) {
                    skillsJson.append(", ");
                }
            }
            skillsJson.append("]");
            job.setRequiredSkills(skillsJson.toString());

            job = jobOfferRepository.save(job);
            seedJobOfferVector(job);
            seededJobs.add(job);
        }
        log.info("Seeded 20 Job Offer posts and vector embeddings.");

        // 7. Seed Applications (with matching scores calculated on vectors)
        // Seed first 20 candidates to their corresponding job index
        for (int i = 0; i < 20; i++) {
            seedApplication(seededCandidates.get(i), seededJobs.get(i));
        }

        // Seed 10 extra random applications to ensure rich testing data
        Random rand = new Random(42);
        for (int i = 0; i < 10; i++) {
            Candidate candidate = seededCandidates.get(rand.nextInt(39));
            JobOffer job = seededJobs.get(rand.nextInt(20));
            // Check if application already exists
            boolean exists = applicationRepository.findAll().stream()
                    .anyMatch(a -> a.getCandidate().getId().equals(candidate.getId()) && a.getJob().getId().equals(job.getId()));
            if (!exists) {
                seedApplication(candidate, job);
            }
        }
        
        log.info("Database seeding successfully completed.");
    }

    private float[] getEmbeddingSafely(String text) {
        try {
            // Sleep 300ms between calls to stay friendly to Gemini API rate limits
            Thread.sleep(300);
            return geminiService.getEmbedding(text);
        } catch (Exception e) {
            log.warn("Gemini embedding failed, using fallback vector. Error: {}", e.getMessage());
            // Fallback deterministic unit vector based on hash
            float[] vector = new float[vectorDim];
            Random rand = new Random(text.hashCode());
            float sum = 0.0f;
            for (int i = 0; i < vectorDim; i++) {
                vector[i] = rand.nextFloat() - 0.5f;
                sum += vector[i] * vector[i];
            }
            float norm = (float) Math.sqrt(sum);
            for (int i = 0; i < vectorDim; i++) {
                vector[i] /= norm;
            }
            return vector;
        }
    }

    private void seedCandidateResumeVector(Candidate candidate) {
        Resume resume = new Resume();
        resume.setCandidate(candidate);
        resume.setFilePath("uploads/mock_resume_" + candidate.getId() + ".pdf");
        resume.setExtractedText(candidate.getFirstName() + " " + candidate.getLastName() + " profile. " + candidate.getExperienceSummary() + " Tech Stack: " + candidate.getSkills());
        resumeRepository.save(resume);

        float[] embedding = getEmbeddingSafely(candidate.getSkills());
        vectorStoreService.saveResumeVector(candidate.getId(), candidate.getSkills(), embedding);
    }

    private void seedJobOfferVector(JobOffer job) {
        String textToEmbed = job.getTitle() + " " + job.getDescription() + " " + job.getRequiredSkills();
        float[] embedding = getEmbeddingSafely(textToEmbed);
        vectorStoreService.saveJobOfferVector(job.getId(), job.getCompany().getId(), embedding);
    }

    private void seedApplication(Candidate candidate, JobOffer job) {
        float[] candEmbed = getEmbeddingSafely(candidate.getSkills());
        String jobText = job.getTitle() + " " + job.getDescription() + " " + job.getRequiredSkills();
        float[] jobEmbed = getEmbeddingSafely(jobText);

        float rawScore = MathUtils.cosineSimilarity(candEmbed, jobEmbed);
        float scorePercentage = Math.max(0.0f, Math.min(1.0f, rawScore)) * 100.0f;

        Application app = new Application();
        app.setCandidate(candidate);
        app.setJob(job);
        app.setStatus(ApplicationStatus.PENDING);
        app.setMatchingScore(scorePercentage);
        applicationRepository.save(app);
        log.info("Seeded application for candidate: {} to job: {} with score: {}%", 
                candidate.getFirstName(), job.getTitle(), Math.round(scorePercentage));
    }
}
