package com.placement.preparation.jobmatching;

import java.time.LocalDate;
import com.placement.preparation.entity.Job;
import com.placement.preparation.repository.JobRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

@Service
public class JobMatchingService {

    private final JobRepository jobRepository;
    private final WebClient webClient;

    public JobMatchingService(
            JobRepository jobRepository,
            WebClient.Builder webClientBuilder,
            @Value("${ai.service.url}") String aiServiceUrl) {

        this.jobRepository = jobRepository;
        this.webClient = webClientBuilder
                .baseUrl(aiServiceUrl)
                .build();
    }

public List<JobMatchResponse> findMatches(String resumeText) {
    return findMatches(resumeText, null);
}

public List<JobMatchResponse> findMatches(
        String resumeText,
        String targetJobDescription) {

        deactivateExpiredJobs();
        
        String resume = resumeText == null
                ? ""
                : resumeText.toLowerCase(Locale.ROOT);

        java.time.LocalDate today = java.time.LocalDate.now();

List<Job> jobs = new ArrayList<>();

jobs.addAll(
        jobRepository.findByActiveTrueAndApplicationDeadlineGreaterThanEqual(today)
);

jobs.addAll(
        jobRepository.findByActiveTrueAndApplicationDeadlineIsNull()
);

        List<JobMatchResponse> results = new ArrayList<>();

        for (Job job : jobs) {

            List<String> requiredSkills = new ArrayList<>(
        parseSkills(job.getRequiredSkills())
);

List<String> descriptionSkills =
        extractSkillsFromDescription(job.getDescription());

for (String skill : descriptionSkills) {
    boolean alreadyExists = requiredSkills.stream()
            .anyMatch(existing ->
                    existing.equalsIgnoreCase(skill)
            );

    if (!alreadyExists) {
        requiredSkills.add(skill);
    }
}

            List<String> matchingSkills = new ArrayList<>();
            List<String> missingSkills = new ArrayList<>();

            for (String skill : requiredSkills) {

                if (containsSkill(resume, skill)) {
                    matchingSkills.add(skill);
                } else {
                    missingSkills.add(skill);
                }
            }

            int keywordScore = calculateScore(
        requiredSkills.size(),
        matchingSkills.size()
);

double semanticScore =
        calculateSemanticScore(
                resumeText,
                job.getDescription()
        );

int resumeScore = calculateFinalScore(
        keywordScore,
        semanticScore
);

int finalScore = resumeScore;

if (targetJobDescription != null
        && !targetJobDescription.isBlank()) {

    String candidateJobText =
            (job.getJobTitle() == null ? "" : job.getJobTitle())
            + "\n"
            + (job.getDescription() == null ? "" : job.getDescription());

    double roleSimilarity = calculateSemanticScore(
            targetJobDescription,
            candidateJobText
    );

    int roleRelevanceScore = (int) Math.round(
            Math.max(0.0, Math.min(1.0, roleSimilarity)) * 100.0
    );

// Prioritize the selected job profile while retaining resume relevance.
finalScore = (int) Math.round(
        resumeScore * 0.30
        + roleRelevanceScore * 0.70
);
}

            results.add(
                    new JobMatchResponse(
                            job.getId(),
                            job.getJobTitle(),
                            job.getCompany(),
                            job.getLocation(),
                            finalScore,
                            matchingSkills,
                            missingSkills,
                            job.getDescription(),
                            job.getApplyUrl(),
                            job.getSource()
                    )
            );
        }

// Sort highest-scoring opportunities first.
results.sort(
        Comparator.comparingInt(
                JobMatchResponse::getMatchScore
        ).reversed()
);

// Remove duplicate listings while preserving the best-scoring copy.
Set<String> seenJobs = new HashSet<>();
List<JobMatchResponse> uniqueResults = new ArrayList<>();

for (JobMatchResponse result : results) {

    String title = normalizeDuplicateValue(
            result.getJobTitle()
    );

    String company = normalizeDuplicateValue(
            result.getCompany()
    );

    String location = normalizeDuplicateValue(
            result.getLocation()
    );

    String uniqueKey = title + "|" + company + "|" + location;

    if (seenJobs.add(uniqueKey)) {
        uniqueResults.add(result);
    } else {
        System.out.println(
                "[JOB DEDUPE] Duplicate skipped: " + uniqueKey
        );
    }
}

return uniqueResults;
        }

    private double calculateSemanticScore(
            String resumeText,
            String jobDescription) {

        if (resumeText == null || resumeText.isBlank()
                || jobDescription == null
                || jobDescription.isBlank()) {
            return 0.0;
        }

        try {

        Map<String, Object> response =
                webClient.post()
                .uri("/similarity").bodyValue(
                Map.of("resume_text",resumeText,"job_description",jobDescription))
                        .retrieve()
                        .bodyToMono(Map.class)
                        .block();

            if (response == null
                    || response.get("similarity") == null) {
                return 0.0;
            }

            Object value = response.get("similarity");

            return Double.parseDouble(
                    value.toString()
            );

        } catch (Exception exception) {

            System.out.println(
                    "AI similarity service unavailable. "
                    + "Using keyword score only."
            );

            return 0.0;
        }
    }

   
private int calculateFinalScore(
        int keywordScore,
        double semanticScore) {

    int semanticPercentage =
            (int) Math.round(
                    Math.max(0.0, Math.min(1.0, semanticScore)) * 100
            );

    int finalScore = (int) Math.round(
            (keywordScore * 0.70)
                    + (semanticPercentage * 0.30)
    );

    return Math.max(0, Math.min(100, finalScore));
}

    
private List<String> parseSkills(String skills) {

    if (skills == null || skills.isBlank()) {
        return new ArrayList<>();
    }

    return Arrays.stream(skills.split(","))
            .map(String::trim)
            .filter(skill -> !skill.isBlank())
            .distinct()
            .toList();
}



private List<String> extractSkillsFromDescription(String description) {

    List<String> detectedSkills = new ArrayList<>();

    if (description == null || description.isBlank()) {
        return detectedSkills;
    }

    String text = description.toLowerCase(Locale.ROOT);

    String[][] skillAliases = {
            {"JavaScript", "javascript"},
            {"ReactJS", "react.js", "reactjs"},
            {"Node.js", "node.js", "nodejs"},
            {"Express.js", "express.js", "express"},
            {"REST APIs", "rest api", "rest apis", "restful api", "restful apis"},
            {"HTML5", "html5", "html"},
            {"CSS3", "css3", "css"},
            {"TypeScript", "typescript"},
            {"VB.NET", "vb.net", "vb net", "vbnet"},
            {"Visual Basic", "visual basic"},
            {"Java", "java"},
            {"Python", "python"},
            {"Spring Boot", "spring boot", "springboot"},
            {"SQL", "sql"},
            {"MySQL", "mysql", "my sql"},
            {"MongoDB", "mongodb"},
            {"Git", "git"},
            {"GitHub", "github"},
            {"Docker", "docker"},
            {"Kubernetes", "kubernetes"},
            {"AWS", "aws"},
            {"Azure", "azure"},
            {"Linux", "linux"},
            {"Postman", "postman"},
            {"Node.js", "node.js", "nodejs"},
            {"C++", "c++"},
            {"C#", "c#"},
            {"PHP", "php"},
            {"Angular", "angular"},
            {"Vue.js", "vue.js", "vuejs"},
            {"Database Management", "database management"},
            {"Problem Solving", "problem-solving", "problem solving"},
            {"Debugging", "debugging"},
            {"Microservices", "microservices", "microservice"},
{"Spring Security", "spring security", "springsecurity"},
{"JUnit", "junit"},
{"Maven", "maven"},
{"Gradle", "gradle"},
{"Apache Kafka", "apache kafka", "kafka"},
{"PostgreSQL", "postgresql", "postgres"},
{"Oracle Database", "oracle database"},
{"Redis", "redis"},
{"CI/CD", "ci/cd", "continuous integration", "continuous delivery"},
{"API Development", "api development", "api development and integration"},
{"Distributed Systems", "distributed systems"},
{"Agile", "agile"},
{"Jenkins", "jenkins"},
{"Unit Testing", "unit testing"},
{"System Design", "system design"},
{"Electronics", "electronics"},
{"Analog Electronics", "analog electronics"},
{"Digital Electronics", "digital electronics"},
{"Circuit Analysis", "circuit analysis"},
{"Electronic Circuits", "electronic circuits"},
{"Electronic Components", "electronic components"},
{"Circuit Testing", "circuit testing"},
{"PCB Design", "pcb design", "printed circuit board"},
{"Embedded Systems", "embedded systems"},
{"Microcontrollers", "microcontrollers"},
{"Oscilloscope", "oscilloscope", "oscilloscopes"},
{"Multimeter", "multimeter", "multimeters"},
{"Signal Processing", "signal processing"},
{"Communication Systems", "communication systems"},
{"VLSI", "vlsi"},
{"Verilog", "verilog"},
{"VHDL", "vhdl"},
{"FPGA", "fpga"},
{"Firmware", "firmware"},
{"Instrumentation", "instrumentation"},
{"Semiconductor Devices", "semiconductor devices"},
{"Power Electronics", "power electronics"},
{"Electrical Engineering", "electrical engineering"},
{"Electrical Circuits", "electrical circuits"},
{"Electrical Machines", "electrical machines"},
{"Power Systems", "power systems"},
{"Electrical Measurements", "electrical measurements"},
{"Power Distribution", "power distribution"},
{"Motor Control", "motor control"},
{"PLC", "plc"},
{"Industrial Automation", "industrial automation"},
{"Electrical Maintenance", "electrical maintenance"},
{"Electrical Safety", "electrical safety"},
{"Transformers", "transformers"},
{"Generators", "generators"},
{"Control Systems", "control systems"},
{"Mechanical Engineering", "mechanical engineering"},
{"Engineering Drawing", "engineering drawing"},
{"CAD", "cad", "computer-aided design"},
{"Machine Design", "machine design"},
{"Manufacturing Processes", "manufacturing processes"},
{"Materials Science", "materials science"},
{"Thermodynamics", "thermodynamics"},
{"Fluid Mechanics", "fluid mechanics"},
{"Strength of Materials", "strength of materials"},
{"GD&T", "gd&t"},
{"SolidWorks", "solidworks"},
{"CATIA", "catia"},
{"ANSYS", "ansys"},
{"Finite Element Analysis", "finite element analysis"},
{"3D Modeling", "3d modeling", "3d modelling"},
{"CNC Machining", "cnc machining"},
{"Metrology", "metrology"},
{"Quality Control", "quality control"},
{"Lean Manufacturing", "lean manufacturing"},
{"Six Sigma", "six sigma"},
{"Civil Engineering", "civil engineering"},
{"Construction Methods", "construction methods"},
{"Building Materials", "building materials"},
{"Structural Analysis", "structural analysis"},
{"Surveying", "surveying"},
{"Quantity Estimation", "quantity estimation"},
{"Estimation and Costing", "estimation and costing"},
{"Site Supervision", "site supervision"},
{"Construction Safety", "construction safety"},
{"Geotechnical Engineering", "geotechnical engineering"},
{"Transportation Engineering", "transportation engineering"},
{"Environmental Engineering", "environmental engineering"},
{"Reinforced Concrete", "reinforced concrete"},
{"STAAD Pro", "staad pro"},
{"Revit", "revit"},
{"AutoCAD", "autocad"},
{"Construction Management", "construction management"},
{"Accounting", "accounting", "accounting principles"},
{"General Ledger", "general ledger"},
{"Accounts Payable", "accounts payable"},
{"Accounts Receivable", "accounts receivable"},
{"Bank Reconciliation", "bank reconciliation"},
{"Financial Reporting", "financial reporting"},
{"Bookkeeping", "bookkeeping"},
{"Auditing", "auditing"},
{"Taxation", "taxation"},
{"Budgeting", "budgeting"},
{"Human Resources", "human resources"},
{"Talent Acquisition", "talent acquisition"},
{"Recruitment", "recruitment"},
{"Employee Engagement", "employee engagement"},
{"Digital Marketing", "digital marketing"},
{"SEO", "seo", "search engine optimization"},
{"Social Media Marketing", "social media marketing"},
{"Content Writing", "content writing"},
{"Google Analytics", "google analytics"},
{"Google Ads", "google ads"},
{"Business Analysis", "business analysis"},
{"Requirements Gathering", "requirements gathering", "requirement gathering"},
{"Stakeholder Management", "stakeholder management"},
{"Inventory Management", "inventory management"},
{"Supply Chain Management", "supply chain management"},
{"Procurement", "procurement"},
{"Logistics", "logistics"}
    };

    for (String[] skill : skillAliases) {
        for (int i = 1; i < skill.length; i++) {

            String alias = skill[i];

            String regex = "(?<![a-z0-9+#.])"
        + java.util.regex.Pattern.quote(alias)
        + "(?![a-z0-9+#.])";

            if (java.util.regex.Pattern
                    .compile(regex)
                    .matcher(text)
                    .find()) {

                detectedSkills.add(skill[0]);
                break;
            }
        }
    }

    return detectedSkills.stream()
            .distinct()
            .toList();
}



    private int calculateScore(
            int totalSkills,
            int matchedSkills) {

        if (totalSkills == 0) {
            return 0;
        }

        return (int) Math.round(
                (matchedSkills * 100.0)
                        / totalSkills
        );
    }

    private boolean containsSkill(
            String resume,
            String skill) {

        String normalizedSkill =
                skill.toLowerCase(
                        Locale.ROOT
                ).trim();

        if (normalizedSkill.equals("c++")) {
            return resume.contains("c++");
        }

        if (normalizedSkill.equals("c")) {
            return resume.matches(
                    ".*\\bc\\b.*"
            );
        }

        if (normalizedSkill.equals("node.js")) {
            return resume.contains("node.js")
                    || resume.contains("nodejs");
        }

        
if (normalizedSkill.equals("rest api")
        || normalizedSkill.equals("rest apis")
        || normalizedSkill.equals("restful api")
        || normalizedSkill.equals("restful apis")) {
    return resume.contains("rest api")
            || resume.contains("rest apis")
            || resume.contains("restful api")
            || resume.contains("restful apis")
            || resume.contains("restful");
}

if (normalizedSkill.equals("reactjs")
        || normalizedSkill.equals("react.js")
        || normalizedSkill.equals("react")) {
    return resume.contains("react.js")
            || resume.contains("reactjs")
            || resume.contains("react");
}


        if (normalizedSkill.equals("spring boot")) {
            return resume.contains("spring boot")
                    || resume.contains("springboot");
        }

        if (normalizedSkill.equals("spring security")) {
            return resume.contains("spring security")
                    || resume.contains("springsecurity");
        }

        if (normalizedSkill.equals("mysql")) {
            return resume.contains("mysql")
                    || resume.contains("my sql");
        }

        return resume.contains(
                normalizedSkill
        );
    }
    private void deactivateExpiredJobs() {

    LocalDate today = LocalDate.now();

    List<Job> expiredJobs = jobRepository.findAll()
            .stream()
            .filter(Job::isActive)
            .filter(job ->
                    job.getApplicationDeadline() != null
                    && job.getApplicationDeadline().isBefore(today)
            )
            .toList();

    for (Job job : expiredJobs) {
        job.setActive(false);
    }

    if (!expiredJobs.isEmpty()) {
        jobRepository.saveAll(expiredJobs);
    }
}

private String normalizeDuplicateValue(String value) {
    if (value == null) {
        return "";
    }

    return value
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^\\p{L}\\p{N}+#]+", " ")
            .trim()
            .replaceAll("\\s+", " ");
}
}