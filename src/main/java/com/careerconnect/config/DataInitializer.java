package com.careerconnect.config;

import com.careerconnect.entity.Job;
import com.careerconnect.entity.User;
import com.careerconnect.enums.JobStatus;
import com.careerconnect.enums.Role;
import com.careerconnect.repository.JobRepository;
import com.careerconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // ─── Admin ────────────────────────────────────────────────────
        if (userRepository.findByEmail("admin@cc.com").isEmpty()) {
            User admin = new User();
            admin.setName("Platform Admin");
            admin.setEmail("admin@cc.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);
            System.out.println("✅ Default admin created: admin@cc.com / admin123");
        }

        // ─── Skip job seeding if jobs already exist ────────────────────
        if (jobRepository.count() > 0) return;

        // ─── Employers ─────────────────────────────────────────────────
        User techVision = createEmployer("TechVision Inc",    "hr@techvision.com",   "techvision123",  "TechVision Inc");
        User dataFlow   = createEmployer("DataFlow AI",       "hr@dataflow.com",     "dataflow123",    "DataFlow AI");
        User creativeS  = createEmployer("Creative Studio",   "hr@creativestudio.com","creative123",   "Creative Studio");
        User finCorp    = createEmployer("FinCorp Solutions", "hr@fincorp.com",       "fincorp123",    "FinCorp Solutions");
        User globalOps  = createEmployer("GlobalOps Ltd",     "hr@globalops.com",    "globalops123",  "GlobalOps Ltd");

        // ─── 50 Sample Jobs ────────────────────────────────────────────

        // === Technology (10) ===
        save(techVision, "Technology", "Senior Java Developer",
                "Full-time", "Bangalore", "₹18–24 LPA",
                "Lead backend services using Java 17, Spring Boot, and microservices architecture. Work with a team of 8 engineers on enterprise-grade SaaS products.",
                "5+ years Java experience, Spring Boot, REST APIs, SQL/NoSQL, Git, Agile.");

        save(techVision, "Technology", "React Frontend Engineer",
                "Full-time", "Remote", "₹12–18 LPA",
                "Build responsive, accessible UIs for our B2B platform. Collaborate closely with designers and backend teams.",
                "3+ years React, TypeScript, Redux or Zustand, REST integration, Jest.");

        save(techVision, "Technology", "Full Stack Developer",
                "Full-time", "Hyderabad", "₹14–20 LPA",
                "Develop and maintain full-stack features using Spring Boot and Angular. Participate in code reviews and design sessions.",
                "3+ years full stack, Spring Boot, Angular, MySQL, REST APIs.");

        save(techVision, "Technology", "Mobile App Developer (Android)",
                "Full-time", "Pune", "₹10–15 LPA",
                "Design and build advanced applications for the Android platform. Own the entire mobile development lifecycle.",
                "2+ years Android, Kotlin, Jetpack Compose, Firebase, REST APIs.");

        save(techVision, "Technology", "iOS Developer",
                "Full-time", "Mumbai", "₹12–17 LPA",
                "Build and ship iOS applications to the App Store. Work in a cross-functional agile team.",
                "2+ years Swift, SwiftUI, Xcode, Core Data, REST API integration.");

        save(techVision, "Technology", "Software Engineer Intern",
                "Internship", "Bangalore", "₹20K/month",
                "Join our engineering team for a 6-month internship. Work on real features and gain hands-on experience.",
                "B.Tech/M.Tech in CS or related. Knowledge of Java or Python. Good problem-solving skills.");

        save(techVision, "Technology", "Backend Engineer (Node.js)",
                "Full-time", "Chennai", "₹10–16 LPA",
                "Build scalable APIs and backend services with Node.js, Express, and PostgreSQL.",
                "2+ years Node.js, Express, PostgreSQL, Redis, Docker basics.");

        save(techVision, "Technology", "QA Automation Engineer",
                "Full-time", "Noida", "₹8–13 LPA",
                "Design and maintain automated test suites using Selenium and TestNG for our web platforms.",
                "2+ years Selenium, Java, TestNG, CI/CD pipelines, JIRA.");

        save(techVision, "Technology", "Technical Lead",
                "Full-time", "Bangalore", "₹28–38 LPA",
                "Lead a team of 10+ developers. Drive architecture decisions, code quality, and delivery of complex features.",
                "8+ years software development, 2+ years in lead role, strong Java/Cloud knowledge.");

        save(techVision, "Technology", "Embedded Systems Engineer",
                "Full-time", "Coimbatore", "₹8–12 LPA",
                "Develop firmware and embedded software for IoT devices. Work closely with hardware teams.",
                "2+ years C/C++, RTOS, microcontrollers (ARM/STM32), serial protocols (SPI, I2C, UART).");

        // === Data Science & AI (8) ===
        save(dataFlow, "Data Science & AI", "Data Scientist",
                "Full-time", "Bangalore", "₹16–22 LPA",
                "Build machine learning models for customer behaviour prediction. Own model lifecycle from data collection to production deployment.",
                "3+ years Python, Scikit-learn, TensorFlow/PyTorch, SQL, Statistics, ML fundamentals.");

        save(dataFlow, "Data Science & AI", "Machine Learning Engineer",
                "Full-time", "Remote", "₹18–26 LPA",
                "Design and deploy ML pipelines and serve models at scale. Work with petabyte-scale datasets.",
                "4+ years Python, MLOps, Kubernetes, Docker, Kafka, feature stores.");

        save(dataFlow, "Data Science & AI", "Data Analyst",
                "Full-time", "Hyderabad", "₹6–10 LPA",
                "Analyse business data to generate insights. Create dashboards and reports using Tableau and SQL.",
                "2+ years SQL, Excel, Tableau/Power BI, Python basics, business communication.");

        save(dataFlow, "Data Science & AI", "NLP Engineer",
                "Full-time", "Pune", "₹17–24 LPA",
                "Build NLP models for text classification, NER, and sentiment analysis for our AI products.",
                "3+ years Python, HuggingFace Transformers, NLTK/spaCy, BERT fine-tuning.");

        save(dataFlow, "Data Science & AI", "Business Intelligence Analyst",
                "Full-time", "Mumbai", "₹8–12 LPA",
                "Design and develop BI reports and data models. Translate business requirements into data solutions.",
                "2+ years Power BI or Tableau, SQL, data warehousing concepts, stakeholder management.");

        save(dataFlow, "Data Science & AI", "AI Research Intern",
                "Internship", "Bangalore", "₹25K/month",
                "Work with our AI research team on generative AI and LLM fine-tuning experiments.",
                "M.Tech/PhD in AI/ML or pursuing. Knowledge of deep learning frameworks. Publications a plus.");

        save(dataFlow, "Data Science & AI", "Data Engineer",
                "Full-time", "Chennai", "₹14–20 LPA",
                "Build and maintain scalable data pipelines. Manage our data lake and warehouse infrastructure.",
                "3+ years Python, Apache Spark, Airflow, AWS/GCP, SQL, ETL design.");

        save(dataFlow, "Data Science & AI", "Computer Vision Engineer",
                "Full-time", "Hyderabad", "₹15–22 LPA",
                "Build vision models for object detection, segmentation, and image classification for our robotics platform.",
                "2+ years Python, OpenCV, PyTorch, YOLO, CNN architectures, GPU training.");

        // === Design (6) ===
        save(creativeS, "Design", "Senior UI/UX Designer",
                "Full-time", "Mumbai", "₹14–20 LPA",
                "Lead product design for our SaaS platform. Create wireframes, prototypes, and final UI assets using Figma.",
                "4+ years UI/UX design, Figma, user research, design systems, prototyping.");

        save(creativeS, "Design", "Graphic Designer",
                "Full-time", "Delhi", "₹5–8 LPA",
                "Create visual assets for digital marketing campaigns, social media, and brand identity materials.",
                "2+ years graphic design, Adobe Creative Suite (Photoshop, Illustrator, InDesign).");

        save(creativeS, "Design", "Product Designer",
                "Full-time", "Bangalore", "₹12–18 LPA",
                "Own end-to-end product design including research, wireframing, prototyping, and usability testing.",
                "3+ years product design, Figma, user research, A/B testing, design thinking.");

        save(creativeS, "Design", "Motion Graphics Designer",
                "Full-time", "Remote", "₹7–11 LPA",
                "Create engaging motion graphics and animated content for product demos, ads, and social media.",
                "2+ years After Effects, Premiere Pro, Cinema 4D basics, storytelling skills.");

        save(creativeS, "Design", "UI Designer Intern",
                "Internship", "Bangalore", "₹15K/month",
                "Assist senior designers with UI screens and component design. Learn design systems and Figma workflows.",
                "Pursuing design degree or self-taught. Basic Figma knowledge. Portfolio required.");

        save(creativeS, "Design", "Brand Designer",
                "Full-time", "Mumbai", "₹9–13 LPA",
                "Shape and evolve our visual brand identity across digital and physical touchpoints.",
                "3+ years branding, Adobe Suite, typography, colour theory, brand guidelines experience.");

        // === Marketing (6) ===
        save(creativeS, "Marketing", "Digital Marketing Manager",
                "Full-time", "Delhi", "₹10–15 LPA",
                "Plan and execute integrated digital marketing campaigns across SEO, SEM, email, and social. Own the marketing funnel.",
                "4+ years digital marketing, Google Ads, Meta Ads, SEO/SEM, Analytics, HubSpot.");

        save(creativeS, "Marketing", "Content Writer",
                "Full-time", "Remote", "₹4–7 LPA",
                "Write compelling blog posts, case studies, email campaigns, and website copy to drive organic traffic and leads.",
                "2+ years content writing, SEO basics, excellent grammar, ability to interview SMEs.");

        save(creativeS, "Marketing", "Social Media Specialist",
                "Full-time", "Bangalore", "₹5–9 LPA",
                "Manage and grow our social media presence on LinkedIn, Instagram and Twitter. Create engaging content and analyse performance.",
                "2+ years social media management, content creation, analytics, scheduling tools.");

        save(creativeS, "Marketing", "SEO Specialist",
                "Full-time", "Hyderabad", "₹6–10 LPA",
                "Develop and execute comprehensive SEO strategies to improve organic rankings and traffic.",
                "2+ years SEO, Ahrefs/SEMrush, technical SEO, link building, Google Search Console.");

        save(creativeS, "Marketing", "Marketing Intern",
                "Internship", "Mumbai", "₹12K/month",
                "Support the marketing team across content, social media, and email campaigns. Gain hands-on exposure to B2B marketing.",
                "Pursuing degree in Marketing/Communications. Good writing skills. Curious and proactive.");

        save(creativeS, "Marketing", "Growth Hacker",
                "Full-time", "Bangalore", "₹12–18 LPA",
                "Drive rapid user acquisition and retention experiments across channels. Own growth metrics.",
                "3+ years growth marketing, A/B testing, SQL basics, funnel analytics, product-led growth.");

        // === Finance (5) ===
        save(finCorp, "Finance", "Financial Analyst",
                "Full-time", "Mumbai", "₹8–12 LPA",
                "Analyse financial data, build models, and support investment decisions. Prepare monthly P&L reports.",
                "2+ years financial modelling, Excel, accounting principles, CFA Level 1 preferred.");

        save(finCorp, "Finance", "Chartered Accountant",
                "Full-time", "Delhi", "₹12–18 LPA",
                "Handle statutory audits, tax filings, and financial reporting for our group entities.",
                "Qualified CA, 2+ years post-qualification experience, Tally, GST, Income Tax knowledge.");

        save(finCorp, "Finance", "Risk Analyst",
                "Full-time", "Mumbai", "₹9–14 LPA",
                "Identify, assess, and mitigate financial and operational risks across the organisation.",
                "2+ years risk management, financial modelling, credit risk assessment, Excel.");

        save(finCorp, "Finance", "Tax Consultant",
                "Contract", "Remote", "₹6–10 LPA",
                "Provide expert tax advisory services to corporate clients for GST, income tax, and transfer pricing matters.",
                "CA/CMA, 3+ years in tax consulting, strong knowledge of Indian tax laws and GST portal.");

        save(finCorp, "Finance", "Finance Intern",
                "Internship", "Mumbai", "₹15K/month",
                "Assist with financial reporting, data analysis, and bookkeeping tasks. Gain exposure to corporate finance.",
                "Pursuing CA/MBA Finance. Good Excel skills. Basic accounting knowledge.");

        // === HR (4) ===
        save(globalOps, "Human Resources", "HR Manager",
                "Full-time", "Bangalore", "₹10–14 LPA",
                "Lead end-to-end HR operations including recruitment, onboarding, performance management, and employee engagement.",
                "5+ years HR experience, strong communication, HRMS tools, labour law knowledge.");

        save(globalOps, "Human Resources", "Technical Recruiter",
                "Full-time", "Hyderabad", "₹6–10 LPA",
                "Source, screen, and pipeline engineering talent across various tech stacks. Own full recruiting lifecycle.",
                "2+ years tech recruiting, LinkedIn Recruiter, ATS tools, Boolean search, stakeholder management.");

        save(globalOps, "Human Resources", "HR Business Partner",
                "Full-time", "Pune", "₹8–12 LPA",
                "Partner with business leaders to drive HR strategy, workforce planning, and talent development.",
                "4+ years HR generalist or HRBP experience, organisational development, change management.");

        save(globalOps, "Human Resources", "Talent Acquisition Intern",
                "Internship", "Remote", "₹10K/month",
                "Support the TA team with sourcing, screening, and scheduling interviews. Learn recruiting tools and processes.",
                "Pursuing MBA HR or related. Good communication. Proactive attitude.");

        // === Sales (4) ===
        save(globalOps, "Sales", "B2B Sales Executive",
                "Full-time", "Delhi", "₹6–10 LPA + incentives",
                "Own a sales territory and drive new business acquisition for our SaaS product. Manage the full sales cycle.",
                "2+ years B2B sales, CRM tools (Salesforce/HubSpot), strong negotiation, self-motivated.");

        save(globalOps, "Sales", "Account Manager",
                "Full-time", "Mumbai", "₹8–13 LPA",
                "Manage and grow relationships with existing enterprise clients. Drive renewals and upsell opportunities.",
                "3+ years account management, excellent communication, CRM, client-facing experience.");

        save(globalOps, "Sales", "Sales Development Representative",
                "Full-time", "Bangalore", "₹5–8 LPA + incentives",
                "Prospect and qualify new leads through outbound calls, emails, and LinkedIn. Book demos for AEs.",
                "1+ year outbound sales, cold calling, email cadences, CRM basics. Ambitious and target-driven.");

        save(globalOps, "Sales", "VP of Sales",
                "Full-time", "Mumbai", "₹40–60 LPA",
                "Lead and scale the sales organisation. Define go-to-market strategies, own revenue targets, and build a high-performing team.",
                "10+ years sales leadership, enterprise SaaS, quota-carrying experience, team management.");

        // === Operations (4) ===
        save(globalOps, "Operations", "Operations Manager",
                "Full-time", "Chennai", "₹10–15 LPA",
                "Oversee daily operations, streamline processes, and ensure quality delivery across departments.",
                "5+ years operations management, process improvement (Lean/Six Sigma preferred), strong leadership.");

        save(globalOps, "Operations", "Supply Chain Analyst",
                "Full-time", "Pune", "₹7–11 LPA",
                "Monitor and optimise supply chain processes. Coordinate with vendors and logistics partners.",
                "2+ years supply chain, ERP systems (SAP preferred), Excel, analytical mindset.");

        save(globalOps, "Operations", "Project Manager",
                "Full-time", "Bangalore", "₹12–18 LPA",
                "Lead cross-functional projects ensuring they are delivered on time, within scope and budget.",
                "4+ years project management, PMP or PMI certification preferred, JIRA, stakeholder management.");

        save(globalOps, "Operations", "Business Analyst",
                "Full-time", "Hyderabad", "₹8–13 LPA",
                "Bridge business and technology teams by gathering requirements, creating BRDs, and driving solution delivery.",
                "3+ years BA experience, requirements gathering, SQL, process mapping, Agile/Scrum.");

        // === DevOps & Cloud (3) ===
        save(techVision, "DevOps & Cloud", "DevOps Engineer",
                "Full-time", "Bangalore", "₹14–20 LPA",
                "Manage CI/CD pipelines, container orchestration, and cloud infrastructure for our production workloads.",
                "3+ years DevOps, Docker, Kubernetes, Jenkins/GitHub Actions, AWS/GCP, Terraform.");

        save(techVision, "DevOps & Cloud", "Cloud Solutions Architect",
                "Full-time", "Remote", "₹24–34 LPA",
                "Design and architect cloud-native solutions on AWS/Azure. Own migration and modernisation projects.",
                "5+ years cloud architecture, AWS/Azure certifications preferred, Kubernetes, networking, security.");

        save(dataFlow,   "DevOps & Cloud", "Site Reliability Engineer",
                "Full-time", "Hyderabad", "₹18–25 LPA",
                "Maintain system reliability, observability, and performance for our data platform running at scale.",
                "4+ years SRE/operations, Prometheus/Grafana, incident management, on-call experience, Kubernetes.");

        System.out.println("✅ Seeded 50 sample jobs across 8 categories.");
    }

    private User createEmployer(String name, String email, String password, String company) {
        if (userRepository.findByEmail(email).isPresent()) {
            return userRepository.findByEmail(email).get();
        }
        User emp = new User();
        emp.setName(name);
        emp.setEmail(email);
        emp.setPassword(passwordEncoder.encode(password));
        emp.setRole(Role.EMPLOYER);
        emp.setCompany(company);
        emp.setCreatedAt(LocalDateTime.now());
        return userRepository.save(emp);
    }

    private void save(User employer, String category, String title,
                      String type, String location, String salary,
                      String description, String requirements) {
        Job job = new Job();
        job.setEmployer(employer);
        job.setCategory(category);
        job.setTitle(title);
        job.setCompany(employer.getCompany());
        job.setType(type);
        job.setLocation(location);
        job.setSalary(salary);
        job.setDescription(description);
        job.setRequirements(requirements);
        job.setStatus(JobStatus.OPEN);
        job.setCreatedAt(LocalDateTime.now());
        jobRepository.save(job);
    }
}
