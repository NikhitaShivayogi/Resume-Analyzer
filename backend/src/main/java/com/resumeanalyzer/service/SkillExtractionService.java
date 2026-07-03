package com.resumeanalyzer.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SkillExtractionService {

    // Comprehensive tech skills dictionary with aliases
    private static final Map<String, List<String>> SKILL_ALIASES = new LinkedHashMap<>();
    private static final Set<String> ALL_KNOWN_SKILLS = new LinkedHashSet<>();

    static {
        // Programming Languages
        addSkill("Java", List.of("java", "java8", "java11", "java17", "core java", "advanced java"));
        addSkill("Python", List.of("python", "python3", "python2", "py"));
        addSkill("JavaScript", List.of("javascript", "js", "es6", "es2015", "ecmascript", "vanilla js"));
        addSkill("TypeScript", List.of("typescript", "ts"));
        addSkill("C++", List.of("c++", "cpp", "c plus plus"));
        addSkill("C#", List.of("c#", "csharp", "c sharp", ".net"));
        addSkill("Go", List.of("golang", "go lang"));
        addSkill("Rust", List.of("rust", "rust lang"));
        addSkill("Kotlin", List.of("kotlin"));
        addSkill("Swift", List.of("swift", "swiftui"));
        addSkill("PHP", List.of("php", "php7", "php8"));
        addSkill("Ruby", List.of("ruby", "ruby on rails", "rails"));
        addSkill("Scala", List.of("scala"));
        addSkill("R", List.of(" r ", "r programming", "r language"));

        // Web Frameworks
        addSkill("Spring Boot", List.of("spring boot", "springboot", "spring-boot"));
        addSkill("Spring", List.of("spring framework", "spring mvc", "spring core"));
        addSkill("React", List.of("react", "reactjs", "react.js", "react js"));
        addSkill("Angular", List.of("angular", "angularjs", "angular.js", "angular 2+"));
        addSkill("Vue.js", List.of("vue", "vuejs", "vue.js", "vue js"));
        addSkill("Node.js", List.of("node", "nodejs", "node.js", "node js", "express", "expressjs"));
        addSkill("Django", List.of("django", "django rest framework", "drf"));
        addSkill("Flask", List.of("flask"));
        addSkill("FastAPI", List.of("fastapi", "fast api"));
        addSkill("Next.js", List.of("next", "nextjs", "next.js"));
        addSkill("NestJS", List.of("nestjs", "nest.js", "nest js"));
        addSkill("Laravel", List.of("laravel"));
        addSkill("ASP.NET", List.of("asp.net", "aspnet", "asp net", ".net core"));

        // Databases
        addSkill("MySQL", List.of("mysql", "my sql"));
        addSkill("PostgreSQL", List.of("postgresql", "postgres", "psql"));
        addSkill("MongoDB", List.of("mongodb", "mongo", "mongo db"));
        addSkill("Redis", List.of("redis", "redis cache"));
        addSkill("Oracle", List.of("oracle", "oracle db", "oracle database"));
        addSkill("SQL Server", List.of("sql server", "mssql", "microsoft sql server"));
        addSkill("SQLite", List.of("sqlite", "sqlite3"));
        addSkill("Cassandra", List.of("cassandra", "apache cassandra"));
        addSkill("Elasticsearch", List.of("elasticsearch", "elastic search", "elk"));
        addSkill("DynamoDB", List.of("dynamodb", "dynamo db", "amazon dynamodb"));
        addSkill("SQL", List.of("sql", "structured query language", "pl/sql", "t-sql"));

        // Cloud & DevOps
        addSkill("AWS", List.of("aws", "amazon web services", "amazon aws", "ec2", "s3", "lambda", "rds"));
        addSkill("Azure", List.of("azure", "microsoft azure", "azure cloud"));
        addSkill("GCP", List.of("gcp", "google cloud", "google cloud platform"));
        addSkill("Docker", List.of("docker", "docker container", "dockerfile", "docker-compose"));
        addSkill("Kubernetes", List.of("kubernetes", "k8s", "kubectl", "helm"));
        addSkill("Jenkins", List.of("jenkins", "jenkins ci", "jenkins pipeline"));
        addSkill("CI/CD", List.of("ci/cd", "cicd", "continuous integration", "continuous deployment", "continuous delivery"));
        addSkill("Terraform", List.of("terraform", "terraform iac"));
        addSkill("Ansible", List.of("ansible"));
        addSkill("GitHub Actions", List.of("github actions", "github ci"));
        addSkill("Linux", List.of("linux", "unix", "ubuntu", "centos", "bash", "shell scripting"));

        // Architecture & Patterns
        addSkill("Microservices", List.of("microservices", "micro services", "microservice architecture"));
        addSkill("REST API", List.of("rest", "restful", "rest api", "restful api", "rest services"));
        addSkill("GraphQL", List.of("graphql", "graph ql"));
        addSkill("gRPC", List.of("grpc", "grpc api"));
        addSkill("Message Queue", List.of("kafka", "rabbitmq", "activemq", "message queue", "event streaming"));
        addSkill("Design Patterns", List.of("design patterns", "solid principles", "solid", "oop", "object oriented"));

        // Testing
        addSkill("JUnit", List.of("junit", "junit4", "junit5", "unit testing"));
        addSkill("Mockito", List.of("mockito", "mocking"));
        addSkill("Jest", List.of("jest", "jest testing"));
        addSkill("Selenium", List.of("selenium", "selenium webdriver"));
        addSkill("Cypress", List.of("cypress", "cypress testing"));
        addSkill("TDD", List.of("tdd", "test driven development", "bdd", "behavior driven"));

        // Data Science & ML
        addSkill("Machine Learning", List.of("machine learning", "ml", "supervised learning", "unsupervised learning"));
        addSkill("Deep Learning", List.of("deep learning", "dl", "neural networks", "cnn", "rnn", "lstm"));
        addSkill("TensorFlow", List.of("tensorflow", "tensor flow", "tf"));
        addSkill("PyTorch", List.of("pytorch", "torch"));
        addSkill("Pandas", List.of("pandas", "pandas dataframe"));
        addSkill("NumPy", List.of("numpy", "num py"));
        addSkill("Scikit-learn", List.of("scikit-learn", "sklearn", "scikit learn"));
        addSkill("NLP", List.of("nlp", "natural language processing", "text processing"));
        addSkill("Data Analysis", List.of("data analysis", "data analytics", "data science", "data engineering"));

        // Tools & Others
        addSkill("Git", List.of("git", "github", "gitlab", "bitbucket", "version control"));
        addSkill("Maven", List.of("maven", "apache maven"));
        addSkill("Gradle", List.of("gradle"));
        addSkill("Hibernate", List.of("hibernate", "jpa", "orm", "hibernate orm"));
        addSkill("Agile", List.of("agile", "scrum", "kanban", "sprint", "jira"));
        addSkill("HTML/CSS", List.of("html", "css", "html5", "css3", "sass", "scss", "less"));
        addSkill("Tailwind CSS", List.of("tailwind", "tailwindcss", "tailwind css"));
        addSkill("Bootstrap", List.of("bootstrap", "bootstrap 4", "bootstrap 5"));
        addSkill("Redux", List.of("redux", "redux toolkit", "zustand", "state management"));
        addSkill("Webpack", List.of("webpack", "vite", "rollup", "bundler"));
        addSkill("Swagger", List.of("swagger", "openapi", "api documentation"));
        addSkill("Postman", List.of("postman", "api testing"));
        addSkill("Figma", List.of("figma", "ui design", "ux design"));
    }

    private static void addSkill(String canonicalName, List<String> aliases) {
        SKILL_ALIASES.put(canonicalName.toLowerCase(), aliases);
        ALL_KNOWN_SKILLS.add(canonicalName);
    }

    public List<String> extractSkills(String text) {
        if (text == null || text.isEmpty()) return Collections.emptyList();

        String lowerText = text.toLowerCase();
        Set<String> foundSkills = new LinkedHashSet<>();

        for (Map.Entry<String, List<String>> entry : SKILL_ALIASES.entrySet()) {
            String canonicalName = entry.getKey();
            List<String> aliases = entry.getValue();

            for (String alias : aliases) {
                if (containsSkill(lowerText, alias)) {
                    // Find the proper canonical name
                    for (String skill : ALL_KNOWN_SKILLS) {
                        if (skill.toLowerCase().equals(canonicalName)) {
                            foundSkills.add(skill);
                            break;
                        }
                    }
                    break;
                }
            }
        }

        return new ArrayList<>(foundSkills);
    }

    private boolean containsSkill(String text, String skill) {
        // Use word boundary matching for short skills to avoid false positives
        if (skill.length() <= 3) {
            return text.contains(" " + skill + " ") ||
                   text.contains("\n" + skill + "\n") ||
                   text.contains("," + skill + ",") ||
                   text.startsWith(skill + " ") ||
                   text.endsWith(" " + skill);
        }
        return text.contains(skill);
    }

    public List<String> findMissingSkills(List<String> resumeSkills, List<String> jdSkills) {
        Set<String> resumeSkillsLower = resumeSkills.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        return jdSkills.stream()
                .filter(skill -> !isSkillPresent(skill, resumeSkillsLower))
                .collect(Collectors.toList());
    }

    public List<String> findMatchedSkills(List<String> resumeSkills, List<String> jdSkills) {
        Set<String> resumeSkillsLower = resumeSkills.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        return jdSkills.stream()
                .filter(skill -> isSkillPresent(skill, resumeSkillsLower))
                .collect(Collectors.toList());
    }

    private boolean isSkillPresent(String skill, Set<String> resumeSkillsLower) {
        String skillLower = skill.toLowerCase();

        // Direct match
        if (resumeSkillsLower.contains(skillLower)) return true;

        // Check aliases (e.g., Spring ≈ Spring Boot)
        List<String> aliases = SKILL_ALIASES.get(skillLower);
        if (aliases != null) {
            for (String alias : aliases) {
                if (resumeSkillsLower.stream().anyMatch(rs -> rs.contains(alias) || alias.contains(rs))) {
                    return true;
                }
            }
        }

        // Partial match for compound skills
        for (String resumeSkill : resumeSkillsLower) {
            if (resumeSkill.contains(skillLower) || skillLower.contains(resumeSkill)) {
                return true;
            }
        }

        return false;
    }

    public Map<String, List<String>> getLearningRecommendations(List<String> missingSkills) {
        Map<String, List<String>> recommendations = new LinkedHashMap<>();

        for (String skill : missingSkills) {
            List<String> resources = getLearningResourcesForSkill(skill);
            if (!resources.isEmpty()) {
                recommendations.put(skill, resources);
            }
        }

        return recommendations;
    }

    private List<String> getLearningResourcesForSkill(String skill) {
        String skillLower = skill.toLowerCase();
        List<String> resources = new ArrayList<>();

        if (skillLower.contains("docker")) {
            resources.add("Docker Official Documentation: docs.docker.com");
            resources.add("Docker for Beginners - YouTube");
            resources.add("Play with Docker (free labs): labs.play-with-docker.com");
        } else if (skillLower.contains("kubernetes") || skillLower.contains("k8s")) {
            resources.add("Kubernetes Official Docs: kubernetes.io/docs");
            resources.add("Kubernetes for Beginners - TechWorld with Nana");
            resources.add("KodeKloud Kubernetes Course");
        } else if (skillLower.contains("aws")) {
            resources.add("AWS Free Tier: aws.amazon.com/free");
            resources.add("AWS Certified Cloud Practitioner - A Cloud Guru");
            resources.add("AWS Skill Builder: skillbuilder.aws");
        } else if (skillLower.contains("spring")) {
            resources.add("Spring Official Guides: spring.io/guides");
            resources.add("Spring Boot Tutorial - Baeldung.com");
            resources.add("Java Brains Spring Boot Course - YouTube");
        } else if (skillLower.contains("react")) {
            resources.add("React Official Docs: react.dev");
            resources.add("Full Stack Open - University of Helsinki (free)");
            resources.add("React - The Complete Guide - Udemy");
        } else if (skillLower.contains("python")) {
            resources.add("Python Official Tutorial: docs.python.org/3/tutorial");
            resources.add("Automate the Boring Stuff with Python (free)");
            resources.add("Python for Everybody - Coursera");
        } else if (skillLower.contains("machine learning") || skillLower.contains("ml")) {
            resources.add("Machine Learning by Andrew Ng - Coursera");
            resources.add("fast.ai - Practical Deep Learning (free)");
            resources.add("Scikit-learn Documentation: scikit-learn.org");
        } else if (skillLower.contains("microservices")) {
            resources.add("Microservices.io - Pattern Reference");
            resources.add("Building Microservices - Sam Newman (book)");
            resources.add("Spring Microservices in Action - Manning");
        } else if (skillLower.contains("sql") || skillLower.contains("mysql") || skillLower.contains("postgresql")) {
            resources.add("SQLZoo - Interactive SQL Tutorial (free)");
            resources.add("Mode Analytics SQL Tutorial (free)");
            resources.add("PostgreSQL Tutorial: postgresqltutorial.com");
        } else if (skillLower.contains("git")) {
            resources.add("Git Official Documentation: git-scm.com/doc");
            resources.add("Learn Git Branching (interactive): learngitbranching.js.org");
            resources.add("GitHub Skills: skills.github.com");
        } else {
            resources.add("Search on Coursera, Udemy, or YouTube for: " + skill + " tutorial");
            resources.add("Official documentation for " + skill);
        }

        return resources;
    }
}
