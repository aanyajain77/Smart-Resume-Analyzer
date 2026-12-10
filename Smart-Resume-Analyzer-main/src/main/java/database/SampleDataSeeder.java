package database;

import model.Candidate;
import model.Job;
import service.MatchingService;
import service.RecommendationService;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Seeds realistic dummy candidates, job listings, and initial match evaluations
 * when the database is empty or when the user resets sample data from Settings.
 */
public final class SampleDataSeeder {

    private SampleDataSeeder() {}

    public static void seedIfEmpty() {
        if (DatabaseManager.getAllCandidates().isEmpty() && DatabaseManager.getAllJobs().isEmpty()) {
            seedSampleData();
        }
    }

    public static synchronized void resetAndSeedSampleData() {
        DatabaseManager.clearAllData();
        seedSampleData();
    }

    public static synchronized void seedSampleData() {
        try {
            List<Candidate> candidates = buildSampleCandidates();
            List<Candidate> insertedCandidates = new ArrayList<>();
            for (Candidate c : candidates) {
                try {
                    DatabaseManager.insertCandidate(c);
                    insertedCandidates.add(c);
                } catch (Exception ignored) {}
            }

            List<Job> jobs = buildSampleJobs();
            List<Job> insertedJobs = new ArrayList<>();
            for (Job j : jobs) {
                try {
                    DatabaseManager.insertJob(j);
                    insertedJobs.add(j);
                } catch (Exception ignored) {}
            }

            // Generate initial saved match evaluations for key candidate-job pairs
            if (!insertedCandidates.isEmpty() && !insertedJobs.isEmpty()) {
                MatchingService matchingService = new MatchingService(new RecommendationService());
                int[][] pairs = {
                        {0, 0}, // Alice -> Senior Java Backend
                        {3, 1}, // David -> Full Stack Engineer
                        {2, 2}, // Carol -> Data Engineer
                        {5, 3}, // Marcus -> Cloud DevOps Engineer
                        {4, 4}, // Elena -> Frontend React Dev
                        {1, 0}, // Bob -> Senior Java Backend
                        {6, 1}, // Priya -> Full Stack Engineer
                        {0, 3}, // Alice -> Cloud DevOps Engineer
                        {3, 4}, // David -> Frontend React Dev
                        {7, 4}  // Lucas -> Frontend React Dev
                };
                for (int[] pair : pairs) {
                    if (pair[0] < insertedCandidates.size() && pair[1] < insertedJobs.size()) {
                        matchingService.analyze(insertedCandidates.get(pair[0]), insertedJobs.get(pair[1]));
                    }
                }
            }
            DatabaseManager.syncFallbackFilesFromDatabase();
        } catch (Exception e) {
            System.err.println("[SampleDataSeeder] Warning while seeding sample data: " + e.getMessage());
        }
    }

    private static List<Candidate> buildSampleCandidates() {
        List<Candidate> list = new ArrayList<>();

        list.add(makeCandidate(
                "Alice Johnson", "alice.johnson@example.com", "+1 (555) 234-5678",
                "B.Tech in Computer Science and Engineering (Stanford University)", 6.0,
                "Java, Spring Boot, Spring Security, Hibernate, JPA, MySQL, Redis, Docker, Kubernetes, AWS, Kafka, Microservices, REST API, JUnit, CI/CD, Git, Linux, SQL",
                "Distributed Payment Gateway: High-throughput engine built with Java, Spring Boot, MySQL, and Kafka | Cloud Resource Autoscaler: Automated monitoring service using AWS, Docker, and REST APIs | Real-Time Analytics Dashboard: Telemetry aggregator with Redis and Spring Data",
                "AWS Certified Solutions Architect - Associate | Oracle Certified Professional: Java SE 11 Developer",
                resolveResumePath("resume1_alice.txt"),
                "Shortlisted"
        ));

        list.add(makeCandidate(
                "Bob Smith", "bob.smith@example.com", "+1 (555) 987-6543",
                "BCA in Computer Applications (Texas State University)", 2.0,
                "Java, HTML, CSS, JavaScript, SQL, SQLite, MySQL, Git, OOP, Data Structures, JUnit",
                "Library Management System: Java desktop application managing inventories and loans | Student Grade Portal: Web dashboard built with HTML, CSS, and JavaScript",
                "Coursera Java Programming Foundations",
                resolveResumePath("resume2_bob.txt"),
                "Reviewed"
        ));

        list.add(makeCandidate(
                "Carol Williams", "carol.williams@example.com", "+1 (555) 432-1098",
                "Master of Science in Data Science (University of Washington)", 4.5,
                "Python, SQL, Spark, Kafka, AWS, Docker, Kubernetes, PostgreSQL, MongoDB, Redis, Linux, Machine Learning, Pandas, NumPy, Git",
                "Streaming Fraud Detection: Real-time anomaly pipeline with Kafka, Python, Spark, and PostgreSQL | Cloud Data Lakehouse: Automated 10TB+ telemetry ingestion on AWS S3 and Docker",
                "AWS Certified Solutions Architect - Associate",
                resolveResumePath("resume3_carol.txt"),
                "Shortlisted"
        ));

        list.add(makeCandidate(
                "David Brown", "david.brown@example.com", "+1 (555) 678-1234",
                "Bachelor of Science in Information Technology (CUNY)", 3.5,
                "Java, Spring Boot, Hibernate, React, TypeScript, JavaScript, SQL, MySQL, PostgreSQL, Docker, Git, REST API, HTML, CSS, Redux, Node.js",
                "E-Commerce Marketplace: Full stack web platform with React, Spring Boot, MySQL, and Docker | Task Collaboration Portal: Real-time workspace built with Node.js, React, and MongoDB",
                "Oracle Certified Associate: Java SE 8 Programmer",
                resolveResumePath("resume4_david.txt"),
                "Shortlisted"
        ));

        list.add(makeCandidate(
                "Elena Rostova", "elena.rostova@example.com", "+1 (555) 312-8890",
                "M.Tech in Software Engineering (MIT)", 5.0,
                "React, TypeScript, JavaScript, HTML, CSS, Tailwind CSS, Redux, GraphQL, Node.js, Git, CI/CD, REST API",
                "Design System Kit: Reusable React and TypeScript UI kit with WCAG accessibility | Live Analytics Studio: Interactive browser workspace powered by GraphQL and Redux",
                "Google Cloud Certified Associate Cloud Engineer | Coursera Meta Front-End Developer",
                resolveResumePath("resume5_elena.txt"),
                "Shortlisted"
        ));

        list.add(makeCandidate(
                "Marcus Vance", "marcus.vance@example.com", "+1 (555) 741-9920",
                "B.E. in Computer Engineering (University of Colorado)", 4.0,
                "AWS, Docker, Kubernetes, Linux, Jenkins, CI/CD, Bash, Python, Git, GitHub, SQL",
                "Multi-Region EKS Platform: Infrastructure automation with AWS, Kubernetes, Docker, and CI/CD | Automated Release Orchestrator: Jenkins and Python deployment pipeline",
                "AWS Certified Solutions Architect - Associate | Certified Kubernetes Administrator",
                resolveResumePath("resume6_marcus.txt"),
                "Reviewed"
        ));

        list.add(makeCandidate(
                "Priya Nair", "priya.nair@example.com", "+1 (555) 609-4412",
                "B.Tech in Computer Science (Illinois Institute of Technology)", 1.5,
                "Java, Python, SQL, HTML, CSS, Git, JUnit, Data Structures, OOP, MySQL",
                "Campus Placement Tracker: Java and MySQL portal for student applications | Log Anomaly Checker: Python CLI tool parsing error logs",
                "Coursera Java Programming Foundations",
                resolveResumePath("resume7_priya.txt"),
                "New"
        ));

        list.add(makeCandidate(
                "Lucas Meyer", "lucas.meyer@example.com", "+1 (555) 882-3041",
                "Associate Diploma in Web Development (Portland Community College)", 0.8,
                "HTML, CSS, JavaScript, Git, GitHub",
                "Portfolio Landing Builder: Static site template built with HTML, CSS, and JavaScript",
                "",
                resolveResumePath("resume8_lucas.txt"),
                "Rejected"
        ));

        return list;
    }

    private static List<Job> buildSampleJobs() {
        List<Job> list = new ArrayList<>();

        list.add(makeJob(
                "Senior Java Backend", "TechCorp Systems",
                "Java, Spring Boot, MySQL, Docker, REST API",
                "Kubernetes, AWS, Kafka, Redis",
                5.0, "Bachelor's Degree",
                "Distributed Microservices & Cloud Deployments"
        ));

        list.add(makeJob(
                "Full Stack Engineer", "NovaPay Fintech",
                "Java, Spring Boot, React, TypeScript, SQL",
                "Docker, PostgreSQL, REST API, Redux",
                3.0, "Bachelor's Degree",
                "Full-Stack Web Platform & API Design"
        ));

        list.add(makeJob(
                "Data Engineer", "DataGrid Analytics",
                "Python, SQL, Spark, Kafka, AWS",
                "Docker, PostgreSQL, Pandas, NumPy",
                4.0, "Master's Degree",
                "Real-Time Streaming & ETL Pipelines"
        ));

        list.add(makeJob(
                "Cloud DevOps Engineer", "SkyScale Cloud",
                "AWS, Docker, Kubernetes, Linux, CI/CD",
                "Python, Jenkins, Bash, GitHub",
                3.5, "Bachelor's Degree",
                "Container Orchestration & Release Automation"
        ));

        list.add(makeJob(
                "Frontend React Dev", "PixelCraft Studio",
                "React, TypeScript, JavaScript, HTML, CSS",
                "Tailwind CSS, Redux, GraphQL, Git",
                2.5, "Bachelor's Degree",
                "Design Systems & Interactive UI Engineering"
        ));

        return list;
    }

    private static Candidate makeCandidate(String name, String email, String phone, String edu,
                                           double exp, String skills, String projects,
                                           String certs, String resumePath, String status) {
        Candidate c = new Candidate(name, email, phone, edu, exp, null, null, null, resumePath);
        c.setSkillsFromCommaSeparated(skills);
        c.setProjectsFromJoined(projects);
        c.setCertificationsFromJoined(certs);
        c.setStatus(status);
        return c;
    }

    private static Job makeJob(String title, String company, String reqSkills, String prefSkills,
                               double minExp, String reqEdu, String reqProj) {
        Job j = new Job(title, company, null, null, minExp, reqEdu, reqProj);
        j.setRequiredSkillsFromCommaSeparated(reqSkills);
        j.setPreferredSkillsFromCommaSeparated(prefSkills);
        return j;
    }

    private static String resolveResumePath(String fileName) {
        File direct = new File("resumes", fileName);
        if (direct.exists()) return "resumes/" + fileName;
        File nested = new File("Smart-Resume-Analyzer-main/resumes", fileName);
        if (nested.exists()) return nested.getPath().replace("\\", "/");
        return "resumes/" + fileName;
    }
}
