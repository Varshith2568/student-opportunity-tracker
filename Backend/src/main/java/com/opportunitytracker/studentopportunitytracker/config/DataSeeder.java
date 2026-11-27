package com.opportunitytracker.studentopportunitytracker.config;

import com.opportunitytracker.studentopportunitytracker.entity.Opportunity;
import com.opportunitytracker.studentopportunitytracker.entity.User;
import com.opportunitytracker.studentopportunitytracker.repository.ApplicationRepository;
import com.opportunitytracker.studentopportunitytracker.repository.OpportunityRepository;
import com.opportunitytracker.studentopportunitytracker.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final OpportunityRepository opportunityRepository;
    private final ApplicationRepository applicationRepository;

    public DataSeeder(
            UserRepository userRepository,
            OpportunityRepository opportunityRepository,
            ApplicationRepository applicationRepository
    ) {
        this.userRepository = userRepository;
        this.opportunityRepository = opportunityRepository;
        this.applicationRepository = applicationRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.save(new User("Admin User", "admin@gmail.com", "admin123", "ADMIN"));
            userRepository.save(new User(
                    "Demo Student",
                    "student@gmail.com",
                    "1234",
                    "STUDENT",
                    "Java, Spring Boot, SQL, React"
            ));
        } else {
            userRepository.findByEmail("student@gmail.com").ifPresent(student -> {
                if (student.getSkills() == null || student.getSkills().isBlank()) {
                    student.setSkills("Java, Spring Boot, SQL, React");
                    userRepository.save(student);
                }
            });
        }

        LocalDateTime now = LocalDateTime.now();
        opportunityRepository.findByCreatedAtIsNull().forEach(item -> {
            item.setCreatedAt(now);
            opportunityRepository.save(item);
        });

        applicationRepository.findAll().forEach(application -> {
            if (application.getUpdatedAt() == null) {
                application.setUpdatedAt(now);
                applicationRepository.save(application);
            }
        });

        if (opportunityRepository.count() == 0) {
            LocalDate today = LocalDate.now();
            opportunityRepository.saveAll(List.of(
                    new Opportunity(
                            "Java Backend Developer Internship",
                            "Infosys",
                            "Work with Spring Boot and REST APIs to build backend services for enterprise products. Mentorship from senior Java engineers included.",
                            "INTERNSHIP",
                            "Java, Spring Boot, REST, MySQL",
                            today.plusDays(8),
                            "https://www.infosys.com/careers"
                    ),
                    new Opportunity(
                            "Full Stack Development Internship",
                            "TCS",
                            "Contribute to a production React and Spring Boot portal used by campus hiring teams. Strong focus on clean UI and REST integration.",
                            "INTERNSHIP",
                            "React, JavaScript, Spring Boot, CSS",
                            today.plusDays(23),
                            "https://www.tcs.com/careers"
                    ),
                    new Opportunity(
                            "AI/ML Workshop",
                            "Google Developer Groups",
                            "Hands-on workshop covering supervised learning, model evaluation, and a mini project using Python and scikit-learn.",
                            "WORKSHOP",
                            "Python, Machine Learning, Data Analysis",
                            today.plusDays(6),
                            "https://developers.google.com"
                    ),
                    new Opportunity(
                            "Cybersecurity Workshop",
                            "Cisco Networking Academy",
                            "Learn threat modeling, secure coding basics, and network hygiene with labs designed for undergraduate students.",
                            "WORKSHOP",
                            "Cybersecurity, Networking, Linux",
                            today.plusDays(49),
                            "https://www.netacad.com"
                    ),
                    new Opportunity(
                            "Vision2Web Hackathon",
                            "VISION2WEB",
                            "48-hour full-stack hackathon. Build a working web product around education, campus life, or civic tech.",
                            "HACKATHON",
                            "React, Spring Boot, MySQL, UI/UX",
                            today.plusDays(15),
                            "https://vision2web.dev"
                    ),
                    new Opportunity(
                            "Generative AI Hackathon",
                            "Microsoft Learn Student Ambassadors",
                            "Prototype responsible generative AI features. Core judging is on working demos, not slide decks.",
                            "HACKATHON",
                            "Python, Generative AI, APIs",
                            today.plusDays(35),
                            "https://studentambassadors.microsoft.com"
                    ),
                    new Opportunity(
                            "Cloud Computing Certification",
                            "Amazon Web Services",
                            "Guided path toward AWS Cloud Practitioner with practice labs on compute, storage, and identity.",
                            "CERTIFICATION",
                            "AWS, Cloud, Linux",
                            today.plusDays(33),
                            "https://aws.amazon.com/training"
                    ),
                    new Opportunity(
                            "SQL Certification",
                            "Oracle Academy",
                            "Structured SQL certification covering queries, joins, aggregation, and schema design for campus placement prep.",
                            "CERTIFICATION",
                            "SQL, Database, MySQL",
                            today.plusDays(65),
                            "https://academy.oracle.com"
                    ),
                    new Opportunity(
                            "Data Science Competition",
                            "Kaggle Campus Challenge",
                            "Predict student outcome metrics from anonymized campus data. Submit a notebook and a short write-up.",
                            "COMPETITION",
                            "Python, Pandas, Machine Learning",
                            today.plusDays(11),
                            "https://www.kaggle.com"
                    ),
                    new Opportunity(
                            "Open Source Competition",
                            "GitHub Education",
                            "Ship meaningful pull requests to selected open source repos. Scoring based on code quality and review comments.",
                            "COMPETITION",
                            "Git, Java, JavaScript, Open Source",
                            today.minusDays(2),
                            "https://education.github.com"
                    )
            ));
        }
    }
}
