package com.placement.preparation.ats.controller;

import com.placement.preparation.ats.service.EmailService;
import com.placement.preparation.ats.service.LLMService;
import com.placement.preparation.dto.LLMCareerGuidanceResponse;
import com.placement.preparation.entity.ATSAnalysis;
import com.placement.preparation.entity.CareerGuidance;
import com.placement.preparation.entity.Student;
import com.placement.preparation.repository.ATSAnalysisRepository;
import com.placement.preparation.repository.CareerGuidanceRepository;
import com.placement.preparation.repository.StudentRepository;
import com.placement.preparation.resume.Resume;
import com.placement.preparation.resume.repository.ResumeRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/career-guidance")
public class CareerGuidanceController {

    private final LLMService llmService;
    private final EmailService emailService;
    private final StudentRepository studentRepository;
    private final ATSAnalysisRepository atsAnalysisRepository;
    private final ResumeRepository resumeRepository;
    private final CareerGuidanceRepository careerGuidanceRepository;

    public CareerGuidanceController(
            LLMService llmService,
            EmailService emailService,
            StudentRepository studentRepository,
            ATSAnalysisRepository atsAnalysisRepository,
            ResumeRepository resumeRepository,
            CareerGuidanceRepository careerGuidanceRepository) {

        this.llmService = llmService;
        this.emailService = emailService;
        this.studentRepository = studentRepository;
        this.atsAnalysisRepository = atsAnalysisRepository;
        this.resumeRepository = resumeRepository;
        this.careerGuidanceRepository = careerGuidanceRepository;
    }

    @GetMapping("/ai")
    public ResponseEntity<LLMCareerGuidanceResponse> getAICareerGuidance(
            Authentication authentication,
            @RequestParam(
                    name = "jobDescription",
                    required = false
            ) String selectedJobDescription) {

        String email = authentication.getName();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        Resume resume = resumeRepository
                .findFirstByStudentIdOrderByUploadedAtDesc(student.getId())
                .orElseThrow(() ->
                        new RuntimeException("No resume found"));

        List<ATSAnalysis> analyses =
                atsAnalysisRepository
                        .findByStudentIdOrderByAnalyzedAtDesc(
                                student.getId()
                        );

        if (analyses.isEmpty()) {
            throw new RuntimeException("No ATS analysis found");
        }

        ATSAnalysis latestAnalysis = analyses.get(0);

        /*
         * Use the currently selected job profile when supplied.
         * Otherwise fall back to the latest saved ATS analysis.
         */
        String jobDescriptionForGuidance =
                selectedJobDescription != null
                        && !selectedJobDescription.isBlank()
                ? selectedJobDescription
                : latestAnalysis.getJobDescription();

        /*
         * Identify skills explicitly detected in the uploaded resume.
         */
        List<String> currentSkills =
                detectResumeSkills(resume.getExtractedText());

        /*
         * Detect known skill keywords in the target job description.
         * Compare these against the skills detected in the resume.
         */
        List<String> targetSkills =
                detectResumeSkills(jobDescriptionForGuidance);

        List<String> skillGaps;

        if (!targetSkills.isEmpty()) {

            skillGaps = targetSkills.stream()
                    .filter(targetSkill ->
                            currentSkills.stream()
                                    .noneMatch(currentSkill ->
                                            skillsEquivalent(
                                                    currentSkill,
                                                    targetSkill
                                            )
                                    )
                    )
                    .distinct()
                    .toList();

        } else {

            /*
             * Fall back to the latest ATS skill-gap data if the target
             * description contains no recognized skills.
             */
            skillGaps = parseSkills(
                    latestAnalysis.getMissingSkills()
            ).stream()
                    .filter(skill ->
                            currentSkills.stream()
                                    .noneMatch(currentSkill ->
                                            skillsEquivalent(
                                                    currentSkill,
                                                    skill
                                            )
                                    )
                    )
                    .toList();
        }

        System.out.println(
                "CAREER GUIDANCE CURRENT SKILLS: " + currentSkills
        );

        System.out.println(
                "CAREER GUIDANCE TARGET DESCRIPTION: "
                        + jobDescriptionForGuidance
        );

        System.out.println(
                "CAREER GUIDANCE SKILL GAPS: " + skillGaps
        );

        /*
         * Generate the narrative guidance using the actual resume,
         * selected target description, detected skills, and skill gaps.
         */
        String guidance =
                llmService.generateCareerGuidance(
                        resume.getExtractedText(),
                        currentSkills,
                        skillGaps,
                        jobDescriptionForGuidance
                );

        /*
         * Correct generic model output deterministically where possible.
         */
        String recommendedRole =
                detectTargetRole(jobDescriptionForGuidance);

        guidance = replaceRolePlaceholder(
                guidance,
                recommendedRole
        );

        guidance = replaceGuidanceSection(
                guidance,
                "Current Skills",
                currentSkills,
                "No verified skills were detected in the resume."
        );

        guidance = replaceGuidanceSection(
                guidance,
                "Skill Gaps",
                skillGaps,
                "No specific skill gaps were detected for this selected job profile."
        );

        guidance = replaceGuidanceSection(
                guidance,
                "Skills to Learn",
                skillGaps,
                "No specific skills to learn were identified for this selected job profile."
        );

        /*
         * Preserve existing database storage.
         */
        CareerGuidance careerGuidance = new CareerGuidance();

        careerGuidance.setStudentId(student.getId());
        careerGuidance.setResumeId(resume.getId());
        careerGuidance.setAtsAnalysisId(latestAnalysis.getId());
        careerGuidance.setGuidance(guidance);
        careerGuidance.setGeneratedAt(LocalDateTime.now());

        careerGuidanceRepository.save(careerGuidance);

        /*
         * Preserve existing email behavior.
         */
        try {
            emailService.sendCareerGuidanceEmail(
                    student.getEmail(),
                    guidance
            );
        } catch (RuntimeException e) {
            System.out.println(
                    "Career guidance email skipped: " + e.getMessage()
            );
        }

        LLMCareerGuidanceResponse response =
                new LLMCareerGuidanceResponse();

        response.setGuidance(guidance);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<List<CareerGuidance>> getCareerGuidanceHistory(
            Authentication authentication) {

        String email = authentication.getName();

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        List<CareerGuidance> history =
                careerGuidanceRepository
                        .findByStudentIdOrderByGeneratedAtDesc(
                                student.getId()
                        );

        return ResponseEntity.ok(history);
    }

    /*
     * Detect the target role using the selected job description.
     */
    private String detectTargetRole(String jobDescription) {

        if (jobDescription == null || jobDescription.isBlank()) {
            return "Career Role Based on Job Description";
        }

        String text = jobDescription.toLowerCase(Locale.ROOT);

        String[][] roleRules = {
                {"electronics engineer", "Electronics Engineer"},
                {"embedded systems engineer", "Embedded Systems Engineer"},
                {"electrical engineer", "Electrical Engineer"},
                {"mechanical design engineer", "Mechanical Design Engineer"},
                {"mechanical engineer", "Mechanical Engineer"},
                {"civil site engineer", "Civil Site Engineer"},
                {"civil engineer", "Civil Engineer"},
                {"production engineer", "Production Engineer"},
                {"accountant", "Accountant"},
                {"hr executive", "HR Executive"},
                {"human resources executive", "HR Executive"},
                {"digital marketing executive", "Digital Marketing Executive"},
                {"business development executive", "Business Development Executive"},
                {"business analyst", "Business Analyst"},
                {"supply chain executive", "Supply Chain Executive"},
                {"data analyst", "Data Analyst"},
                {"data scientist", "Data Scientist"},
                {"machine learning engineer", "Machine Learning Engineer"},
                {"ai/ml engineer", "AI/ML Engineer"},
                {"java full stack developer", "Java Full Stack Developer"},
                {"junior full stack developer", "Junior Full Stack Developer"},
                {"full stack developer", "Full Stack Developer"},
                {"full-stack developer", "Full Stack Developer"},
                {"frontend developer", "Frontend Developer"},
                {"front-end developer", "Frontend Developer"},
                {"node.js backend developer", "Node.js Backend Developer"},
                {"spring boot backend developer", "Spring Boot Backend Developer"},
                {"backend developer", "Backend Developer"},
                {"back-end developer", "Backend Developer"},
                {"java developer", "Java Developer"},
                {"python developer", "Python Developer"},
                {"graduate software engineer", "Graduate Software Engineer"},
                {"software engineer", "Software Engineer"},
                {"software developer", "Software Developer"}
        };

        for (String[] rule : roleRules) {
            if (text.contains(rule[0])) {
                return rule[1];
            }
        }

        for (String line : jobDescription.split("\\R")) {

            String trimmed = line.trim();
            String lower = trimmed.toLowerCase(Locale.ROOT);

            if (lower.startsWith("job title:")
                    || lower.startsWith("role:")) {

                String role =
                        trimmed.substring(trimmed.indexOf(':') + 1).trim();

                if (!role.isBlank()) {
                    return role;
                }
            }
        }

        return "Career Role Based on Job Description";
    }

    /*
     * Replace generic role wording returned by the language model.
     */
    private String replaceRolePlaceholder(
            String guidance,
            String recommendedRole) {

        if (guidance == null || guidance.isBlank()) {
            return guidance;
        }

        return guidance.replaceAll(
                "(?i)Role Based on Selected Job Description",
                Matcher.quoteReplacement(recommendedRole)
        );
    }

    /*
     * Replace selected Markdown sections with the actual lists calculated
     * by Java, avoiding contradictory model-generated skill lists.
     */
    private String replaceGuidanceSection(
            String guidance,
            String heading,
            List<String> skills,
            String emptyMessage) {

        if (guidance == null || guidance.isBlank()) {
            return guidance;
        }

        String body = skills == null || skills.isEmpty()
                ? emptyMessage
                : skills.stream()
                        .map(skill -> "- " + skill)
                        .collect(Collectors.joining("\n"));

        String regex =
                "(?is)(###\\s*\\d+\\.?\\s*"
                + Pattern.quote(heading)
                + "\\s*\\R).*?(?=\\R###\\s*\\d+\\.?\\s|\\z)";

        Matcher matcher =
                Pattern.compile(regex).matcher(guidance);

        if (!matcher.find()) {
            return guidance;
        }

        return matcher.replaceFirst(
                Matcher.quoteReplacement(
                        matcher.group(1) + body + "\n"
                )
        );
    }

    /*
     * Normalize a small set of common skill aliases for comparison.
     */
    private boolean skillsEquivalent(
            String first,
            String second) {

        String a = normalizeSkill(first);
        String b = normalizeSkill(second);

        if (a.equals(b)) {
            return true;
        }

        boolean aRest = a.equals("restapi")
                || a.equals("restapis")
                || a.equals("restfulapi")
                || a.equals("restfulapis");

        boolean bRest = b.equals("restapi")
                || b.equals("restapis")
                || b.equals("restfulapi")
                || b.equals("restfulapis");

        if (aRest && bRest) {
            return true;
        }

        if ((a.equals("mysql") && b.equals("sql"))
                || (a.equals("sql") && b.equals("mysql"))) {
            return true;
        }

        return (a.equals("react") || a.equals("reactjs"))
                && (b.equals("react") || b.equals("reactjs"));
    }

    private String normalizeSkill(String skill) {
        return skill == null
                ? ""
                : skill.toLowerCase(Locale.ROOT)
                        .replaceAll("[^a-z0-9+#]", "");
    }

    /*
     * Detect skills in resume text and known job-description keywords.
     */
    private List<String> detectResumeSkills(String resumeText) {

        List<String> commonSkills = List.of(
                "Java",
                "Python",
                "C",
                "C++",
                "JavaScript",
                "TypeScript",
                "HTML",
                "CSS",
                "React",
                "Angular",
                "Node.js",
                "Express",
                "Spring Boot",
                "Spring Security",
                "MySQL",
                "PostgreSQL",
                "MongoDB",
                "Git",
                "GitHub",
                "Docker",
                "Kubernetes",
                "AWS",
                "Azure",
                "Google Cloud",
                "REST API",
                "Microservices",
                "Machine Learning",
                "Deep Learning",
                "NLP",
                "LLM",
                "SBERT",
                "Data Science",

                // Electronics and Electrical Engineering
                "Electronics",
                "Analog Electronics",
                "Digital Electronics",
                "Circuit Analysis",
                "Electronic Circuits",
                "Electronic Components",
                "Circuit Testing",
                "PCB Design",
                "Embedded Systems",
                "Microcontrollers",
                "Firmware",
                "Signal Processing",
                "Communication Systems",
                "VLSI",
                "Verilog",
                "VHDL",
                "FPGA",
                "Instrumentation",
                "Electrical Engineering",
                "Electrical Circuits",
                "Electrical Machines",
                "Power Systems",
                "Electrical Measurements",
                "Power Distribution",
                "Motor Control",
                "PLC",
                "Industrial Automation",
                "Control Systems",

                // Mechanical and Civil Engineering
                "Mechanical Engineering",
                "Engineering Drawing",
                "CAD",
                "Machine Design",
                "Manufacturing Processes",
                "Materials Science",
                "Thermodynamics",
                "Fluid Mechanics",
                "SolidWorks",
                "CATIA",
                "ANSYS",
                "Finite Element Analysis",
                "Civil Engineering",
                "Construction Methods",
                "Building Materials",
                "Structural Analysis",
                "Surveying",
                "Quantity Estimation",
                "Site Supervision",
                "Construction Safety",
                "AutoCAD",
                "Revit",

                // Business and Professional Departments
                "Accounting",
                "General Ledger",
                "Accounts Payable",
                "Accounts Receivable",
                "Bank Reconciliation",
                "Financial Reporting",
                "Bookkeeping",
                "Auditing",
                "Taxation",
                "Excel",
                "Attention to Detail",
                "Human Resources",
                "Recruitment",
                "Talent Acquisition",
                "Employee Engagement",
                "Onboarding",
                "Interview Scheduling",
                "Digital Marketing",
                "SEO",
                "Social Media Marketing",
                "Content Writing",
                "Keyword Research",
                "Google Analytics",
                "Google Ads",
                "Campaign Management",
                "Business Analysis",
                "Requirements Gathering",
                "Stakeholder Management",
                "Supply Chain Management",
                "Inventory Management",
                "Procurement",
                "Logistics",
                "Operations Management",
                "Reporting",
                "Communication",
                "Teamwork",
                "Documentation",
                "Problem Solving",
                "Troubleshooting",
                "Safety"
        );

        List<String> skills = new ArrayList<>();

        if (resumeText == null || resumeText.isBlank()) {
            return skills;
        }

        String text = resumeText.toLowerCase(Locale.ROOT);

        for (String skill : commonSkills) {

            String normalizedSkill = skill.toLowerCase(Locale.ROOT);

            String regex = "(?<![a-z0-9])"
                    + Pattern.quote(normalizedSkill)
                    + "(?![a-z0-9])";

            if (Pattern.compile(regex)
                    .matcher(text)
                    .find()
                    && skills.stream().noneMatch(existing ->
                            existing.equalsIgnoreCase(skill))) {

                skills.add(skill);
            }
        }

        return skills;
    }

    private List<String> parseSkills(String skillsText) {

        if (skillsText == null || skillsText.isBlank()) {
            return Collections.emptyList();
        }

        return Arrays.stream(skillsText.split(","))
                .map(String::trim)
                .filter(skill -> !skill.isBlank())
                .toList();
    }
}