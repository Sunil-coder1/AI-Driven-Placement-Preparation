package com.placement.preparation.ats.service;

import com.placement.preparation.dto.ATSAnalysisResponse;
import com.placement.preparation.entity.ATSAnalysis;
import com.placement.preparation.repository.ATSAnalysisRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class ATSAnalysisService {

    private final ATSAnalysisRepository atsAnalysisRepository;
    private final NLPTextProcessor nlpTextProcessor;
    private final SBERTService sbertService;

    public ATSAnalysisService(
            ATSAnalysisRepository atsAnalysisRepository,
            NLPTextProcessor nlpTextProcessor,
            SBERTService sbertService) {

        this.atsAnalysisRepository = atsAnalysisRepository;
        this.nlpTextProcessor = nlpTextProcessor;
        this.sbertService = sbertService;
    }

    /*
     * Technical skills supported by the ATS.
     *
     * Include common framework names and their aliases so
     * different resumes can be analyzed across career fields.
     */

    private static final List<String> COMMON_TECHNICAL_SKILLS =
        Arrays.asList(
                // Programming languages
                "javascript",
                "typescript",
                "java",
                "python",
                "c++",
                "c#",
                "c",
                "php",
                "ruby",
                "go",
                "rust",
                "kotlin",
                "swift",
                "r programming",
                "matlab",
                "scala",
                "perl",

                // Frontend development
                "react.js",
                "react",
                "next.js",
                "angular",
                "vue.js",
                "html5",
                "html",
                "css3",
                "css",
                "bootstrap",
                "tailwind css",
                "responsive design",
                "web accessibility",

                // Backend development
                "node.js",
                "express.js",
                "express",
                "spring boot",
                "spring security",
                "spring",
                "hibernate",
                "django",
                "flask",
                "fastapi",
                "laravel",
                "asp.net",
                ".net",
                "rest api",
                "rest apis",
                "graphql",
                "microservices",
                "api development",
                "authentication",
                "authorization",

                // Databases and data engineering
                "mongodb",
                "mysql",
                "postgresql",
                "oracle",
                "sql server",
                "sql",
                "sqlite",
                "redis",
                "cassandra",
                "database management",
                "data modeling",
                "data engineering",
                "etl",
                "data warehousing",
                "apache spark",
                "hadoop",
                "kafka",
                "airflow",

                // Data analysis and business intelligence
                "data analysis",
                "data analytics",
                "data science",
                "statistics",
                "probability",
                "excel",
                "advanced excel",
                "power bi",
                "tableau",
                "looker",
                "google sheets",
                "pivot tables",
                "vlookup",
                "data cleaning",
                "data visualization",
                "reporting",
                "dashboard development",
                "business intelligence",
                "key performance indicators",
                "kpi analysis",

                // AI and machine learning
                "machine learning",
                "deep learning",
                "artificial intelligence",
                "generative ai",
                "natural language processing",
                "nlp",
                "large language models",
                "llm",
                "prompt engineering",
                "computer vision",
                "neural networks",
                "tensorflow",
                "pytorch",
                "scikit-learn",
                "pandas",
                "numpy",
                "matplotlib",
                "seaborn",
                "opencv",
                "mediapipe",
                "sbert",
                "hugging face",

                // Cloud and DevOps
                "aws",
                "azure",
                "google cloud",
                "firebase",
                "docker",
                "kubernetes",
                "jenkins",
                "git",
                "github",
                "gitlab",
                "ci/cd",
                "terraform",
                "ansible",
                "linux",
                "bash scripting",
                "cloud computing",
                "cloud security",
                "deployment",
                "monitoring",

                // Testing and software quality
                "software testing",
                "manual testing",
                "automation testing",
                "selenium",
                "cypress",
                "playwright",
                "junit",
                "pytest",
                "postman",
                "api testing",
                "unit testing",
                "integration testing",
                "test automation",
                "quality assurance",
                "debugging",

                // Cybersecurity and networking
                "cybersecurity",
                "network security",
                "penetration testing",
                "ethical hacking",
                "vulnerability assessment",
                "incident response",
                "siem",
                "networking",
                "tcp/ip",
                "firewalls",
                "identity and access management",

                // UI/UX and graphic design
                "figma",
                "ui/ux",
                "ui design",
                "ux design",
                "wireframing",
                "prototyping",
                "user research",
                "usability testing",
                "adobe photoshop",
                "adobe illustrator",
                "adobe xd",
                "graphic design",
                "visual design",
                "interaction design",

                // Marketing and content
                "digital marketing",
                "seo",
                "search engine optimization",
                "sem",
                "social media marketing",
                "content marketing",
                "content writing",
                "copywriting",
                "email marketing",
                "google analytics",
                "google ads",
                "meta ads",
                "campaign management",
                "market research",
                "brand management",
                "lead generation",
                "marketing automation",

                // Business and management
                "business analysis",
                "business intelligence",
                "project management",
                "product management",
                "program management",
                "agile",
                "scrum",
                "stakeholder management",
                "requirements gathering",
                "process improvement",
                "strategic planning",
                "risk management",
                "operations management",
                "supply chain management",
                "inventory management",
                "customer relationship management",
                "crm",
                "salesforce",
                "sales",
                "customer service",
                "customer support",

                // Finance and accounting
                "accounting",
                "financial analysis",
                "financial modeling",
                "financial reporting",
                "bookkeeping",
                "auditing",
                "taxation",
                "budgeting",
                "forecasting",
                "cost analysis",
                "accounts payable",
                "accounts receivable",
                "reconciliation",
                "payroll",
                "quickbooks",
                "tally",
                "sap",

                // Human resources and recruiting
                "human resources",
                "hr",
                "talent acquisition",
                "recruitment",
                "employee engagement",
                "performance management",
                "onboarding",
                "workforce planning",
                "learning and development",
                "hr analytics",
                "applicant tracking systems",

                // Electronics and Communication Engineering
                "electronics",
                "analog electronics",
                "digital electronics",
                "circuit analysis",
                "electronic circuits",
                "electronic components",
                "circuit testing",
                "pcb design",
                "printed circuit board",
                "embedded systems",
                "microcontrollers",
                "oscilloscope",
                "oscilloscopes",
                "multimeter",
                "multimeters",
                "signal processing",
                "communication systems",
                "vlsi",
                "verilog",
                "vhdl",
                "fpga",
                "firmware",
                "hardware debugging",
                "instrumentation",
                "semiconductor devices",
                "power electronics",
                "wireless communication",
                "troubleshooting",

                // Electrical Engineering
                "electrical engineering",
                "electrical circuits",
                "electrical machines",
                "power systems",
                "electrical measurements",
                "electrical wiring",
                "electrical panels",
                "power distribution",
                "motor control",
                "plc",
                "industrial automation",
                "electrical maintenance",
                "electrical safety",
                "transformers",
                "generators",
                "relays",
                "circuit breakers",
                "control systems",
                "protection systems",

                // Mechanical Engineering
                "mechanical engineering",
                "engineering drawing",
                "cad",
                "computer-aided design",
                "machine design",
                "manufacturing processes",
                "materials science",
                "thermodynamics",
                "fluid mechanics",
                "strength of materials",
                "mechanics of materials",
                "gd&t",
                "solidworks",
                "catia",
                "ansys",
                "finite element analysis",
                "3d modeling",
                "3d modelling",
                "product design",
                "cnc machining",
                "metrology",
                "quality control",
                "lean manufacturing",
                "six sigma",

                // Civil Engineering
                "civil engineering",
                "construction methods",
                "building materials",
                "structural analysis",
                "surveying",
                "quantity estimation",
                "estimation and costing",
                "site supervision",
                "construction safety",
                "geotechnical engineering",
                "transportation engineering",
                "environmental engineering",
                "reinforced concrete",
                "rcc",
                "staad pro",
                "revit",
                "project scheduling",
                "boq",
                "construction management",
                "autocad",

                // Other Engineering and Manufacturing Skills
                "process engineering",
                "production planning",
                "production engineering",
                "maintenance planning",
                "laboratory testing",
                "analytical chemistry",
                "chemical engineering",
                "chemical processes",
                "industrial engineering",

                // Office and productivity tools
                "microsoft office",
                "microsoft word",
                "powerpoint",
                "outlook",
                "google workspace",
                "documentation",
                "presentation skills",

                // General professional skills
                "communication",
                "written communication",
                "verbal communication",
                "problem solving",
                "critical thinking",
                "analytical thinking",
                "teamwork",
                "leadership",
                "time management",
                "adaptability",
                "attention to detail",
                "decision making",
                "conflict resolution",
                "negotiation",
                "public speaking"
        );

    /*
     * Analyze a resume.
     *
     * If a job description is provided:
     *     Perform job-specific ATS matching.
     *
     * If no job description is provided:
     *     Evaluate resume skills, completeness and quality.
     *     Do not invent job-specific skill gaps.
     */

    public ATSAnalysisResponse analyzeResume(
            String resumeText,
            String jobDescription) {

        if (resumeText == null || resumeText.isBlank()) {
            throw new IllegalArgumentException(
                    "Resume text is required."
            );
        }

        String effectiveJobDescription =
                jobDescription == null
                        ? ""
                        : jobDescription.trim();

        boolean hasJobDescription =
                !effectiveJobDescription.isBlank();

        String normalizedResume =
                nlpTextProcessor.preprocess(resumeText);

        if (normalizedResume == null
                || normalizedResume.isBlank()) {

            normalizedResume = resumeText.toLowerCase(
                    Locale.ROOT
            );
        }

        String normalizedJobDescription = "";

        if (hasJobDescription) {

            normalizedJobDescription =
                    nlpTextProcessor.preprocess(
                            effectiveJobDescription
                    );

            if (normalizedJobDescription == null) {
                normalizedJobDescription = "";
            }
        }

        /*
         * 1. Detect skills actually present in the resume.
         *
         * Use the original resume text for skill detection
         * so punctuation in names such as React.js and Node.js
         * is not lost during preprocessing.
         */

        String resumeForSkillDetection =
                resumeText.toLowerCase(Locale.ROOT);


        List<String> resumeSkills =
                new ArrayList<>();

        for (String skill : COMMON_TECHNICAL_SKILLS) {

            if (containsSkill(
                    resumeForSkillDetection,
                    skill)) {

                addUniqueSkill(
                        resumeSkills,
                        skill
                );
            }
        }
        


        /*
 * 2. Detect required skills.
 *
 * Skills mentioned only in preferred or optional
 * sentences are not treated as mandatory requirements.
 */

List<String> requiredSkills = new ArrayList<>();

if (hasJobDescription) {

    String jobForSkillDetection =
            effectiveJobDescription.toLowerCase(Locale.ROOT);

    StringBuilder requiredJobText = new StringBuilder();

    /*
     * Prefer an explicitly labelled required-skills section.
     */
    java.util.regex.Matcher requiredSectionMatcher =
            Pattern.compile(
                    "(?is)required\\s+skills\\s*:\\s*(.*?)(?=\\n\\s*(?:preferred\\s+skills|nice\\s+to\\s+have|optional\\s+skills|responsibilities|qualifications|experience|job\\s+description)\\s*:|$)"
            ).matcher(jobForSkillDetection);

    if (requiredSectionMatcher.find()) {

    String requiredSection =
            requiredSectionMatcher.group(1);

    /*
     * Remove sentences explicitly marked as optional
     * before detecting mandatory skills.
     */
    String[] requiredSentences = requiredSection.split(
            "(?<=[.!?;\\n])\\s*"
    );

    for (String sentence : requiredSentences) {

        String normalizedSentence = sentence.trim();

        if (normalizedSentence.isEmpty()) {
            continue;
        }

        boolean preferredSentence =
                normalizedSentence.contains("preferred")
                || normalizedSentence.contains("nice to have")
                || normalizedSentence.contains("nice-to-have")
                || normalizedSentence.contains("optional")
                || normalizedSentence.contains("bonus")
                || normalizedSentence.contains("desirable")
                || normalizedSentence.contains("ideally")
                || normalizedSentence.contains("a plus");

        if (!preferredSentence) {
            requiredJobText
                    .append(normalizedSentence)
                    .append(" ");
        }
    }

} else {

        /*
         * If no labelled section exists, use the job description
         * while excluding sentences explicitly marked optional.
         */
        String[] jobSentences = jobForSkillDetection.split(
                "(?<=[.!?;\\n])\\s*"
        );

        for (String sentence : jobSentences) {

            String normalizedSentence = sentence.trim();

            if (normalizedSentence.isEmpty()) {
                continue;
            }

            boolean preferredSentence =
                    normalizedSentence.contains("preferred")
                    || normalizedSentence.contains("nice to have")
                    || normalizedSentence.contains("nice-to-have")
                    || normalizedSentence.contains("optional")
                    || normalizedSentence.contains("bonus")
                    || normalizedSentence.contains("desirable")
                    || normalizedSentence.contains("ideally")
                    || normalizedSentence.contains("a plus");

            if (!preferredSentence) {
                requiredJobText
                        .append(normalizedSentence)
                        .append(" ");
            }
        }
    }

    String requiredJobTextLower =
        requiredJobText.toString()
                .replaceAll("\\s*\\.\\s*", ".")
                .replaceAll("\\s+", " ")
                .trim();
                

    for (String skill : COMMON_TECHNICAL_SKILLS) {

        if (containsSkill(
                requiredJobTextLower,
                skill)) {

            addUniqueSkill(
                    requiredSkills,
                    skill
            );
        }
    }
}
        /*
         * 3. Calculate matched skills and missing skills.
         */

       
List<String> matchedSkills = new ArrayList<>();
List<String> missingSkills = new ArrayList<>();

if (hasJobDescription) {

    for (String requiredSkill : requiredSkills) {

        boolean skillMatched = containsSkill(
                resumeForSkillDetection,
                requiredSkill
        );

        // Support common aliases without changing the
        // original skill names displayed in the response.
         if (!skillMatched) {
            String normalizedSkill = requiredSkill
                    .toLowerCase(Locale.ROOT)
                    .trim();

            if (normalizedSkill.equals("rest api")
                    || normalizedSkill.equals("rest apis")) {

                skillMatched =
                        containsSkill(resumeForSkillDetection, "rest api")
                        || containsSkill(resumeForSkillDetection, "rest apis");

            } else if (normalizedSkill.equals("sql")) {

                skillMatched =
                        containsSkill(resumeForSkillDetection, "sql")
                        || containsSkill(resumeForSkillDetection, "mysql");
            }
        }

        if (skillMatched) {
            addUniqueSkill(matchedSkills, requiredSkill);
        } else {
            addUniqueSkill(missingSkills, requiredSkill);
        }
    }

} else {

    /*
     * No target job exists in resume-only mode.
     * Return detected resume skills through the existing
     * response field for compatibility.
     */
    matchedSkills.addAll(resumeSkills);
}

        /*
         * 4. Calculate semantic similarity.
         *
         * Semantic similarity is meaningful for job matching.
         * Do not compare a resume with an invented job.
         */

        int semanticScore = 0;

        if (hasJobDescription) {

            double semanticSimilarity =
                    sbertService.calculateSimilarity(
                            resumeText,
                            effectiveJobDescription
                    );

            semanticSimilarity = Math.max(
                    0.0,
                    Math.min(1.0, semanticSimilarity)
            );

            semanticScore = (int) Math.round(
                    semanticSimilarity * 100
            );
        }

        /*
         * 5. Calculate resume completeness and quality.
         */

        int sectionScore =
                calculateSectionScore(
                        normalizedResume
                );

        int qualityScore =
                calculateQualityScore(
                        normalizedResume,
                        resumeText
                );
        /*
         * 6. Calculate the final score.
         *
         * Job-specific mode:
         * 35% skill match
         * 30% semantic similarity
         * 20% section completeness
         * 15% resume quality
         *
         * Resume-only mode:
         * 60% section completeness
         * 40% resume quality
         *
         * The resume-only score is not presented as a
         * job-match score.
         */

        int atsScore;

        if (hasJobDescription) {

            int skillScore = calculateScore(
                    matchedSkills.size(),
                    requiredSkills.size()
            );

            atsScore = (int) Math.round(
                    (skillScore * 0.35)
                            + (semanticScore * 0.30)
                            + (sectionScore * 0.20)
                            + (qualityScore * 0.15)
            );

        } else {

            atsScore = (int) Math.round(
                    (sectionScore * 0.60)
                            + (qualityScore * 0.40)
            );
        }

        atsScore = Math.max(
                0,
                Math.min(100, atsScore)
        );

        /*
         * 7. Generate strengths based on the analysis mode.
         */

        List<String> strengths =
                generateStrengths(
                        resumeSkills,
                        matchedSkills,
                        requiredSkills,
                        sectionScore,
                        qualityScore,
                        semanticScore,
                        hasJobDescription
                );

        /*
         * 8. Generate relevant improvements.
         */

        List<String> improvements =
                generateImprovements(
                        normalizedResume,
                        resumeText,
                        missingSkills,
                        sectionScore,
                        qualityScore,
                        semanticScore,
                        hasJobDescription
                );

        /*
         * Preserve the existing suggestions field.
         */

        
List<String> suggestions =
        new ArrayList<>(improvements);

ATSAnalysisResponse response = new ATSAnalysisResponse(
        atsScore,
        matchedSkills,
        missingSkills,
        strengths,
        improvements,
        suggestions
);

// Populate the score breakdown.
if (hasJobDescription) {
    response.setSkillScore(calculateScore(
            matchedSkills.size(),
            requiredSkills.size()
    ));

    response.setSemanticScore(semanticScore);
    response.setSectionScore(sectionScore);
    response.setQualityScore(qualityScore);
} else {
    response.setSkillScore(0);
    response.setSemanticScore(0);
    response.setSectionScore(sectionScore);
    response.setQualityScore(qualityScore);
}

return response;

    }

    /*
     * Skill detection with word boundaries.
     */

    private boolean containsSkill(
        String text,
        String skill) {

    if (text == null || text.isBlank()
            || skill == null || skill.isBlank()) {
        return false;
    }

    String normalizedText = text
            .toLowerCase(Locale.ROOT)
            .replaceAll("\\s+", " ")
            .trim();

    String normalizedSkill = skill
            .toLowerCase(Locale.ROOT)
            .replaceAll("\\s+", " ")
            .trim();

    String escapedSkill = Pattern.quote(normalizedSkill);

    String regex =
            "(?<![a-z0-9])"
                    + escapedSkill
                    + "(?![a-z0-9])";

    return Pattern.compile(regex)
            .matcher(normalizedText)
            .find();
}
    /*
     * Add a skill only once.
     */

   
private void addUniqueSkill(
        List<String> skills,
        String skill) {

    String normalizedSkill = skill
            .toLowerCase(Locale.ROOT)
            .trim();

    boolean alreadyExists =
            skills.stream().anyMatch(existing -> {

                String normalizedExisting = existing
                        .toLowerCase(Locale.ROOT)
                        .trim();

                if (normalizedExisting.equals(normalizedSkill)) {
                    return true;
                }

                // Treat common technology aliases as equivalent.
                if ((normalizedExisting.equals("react.js")
                        || normalizedExisting.equals("react"))
                        && (normalizedSkill.equals("react.js")
                        || normalizedSkill.equals("react"))) {
                    return true;
                }

                if ((normalizedExisting.equals("express.js")
                        || normalizedExisting.equals("express"))
                        && (normalizedSkill.equals("express.js")
                        || normalizedSkill.equals("express"))) {
                    return true;
                }

                if ((normalizedExisting.equals("html5")
                        || normalizedExisting.equals("html"))
                        && (normalizedSkill.equals("html5")
                        || normalizedSkill.equals("html"))) {
                    return true;
                }

                if ((normalizedExisting.equals("css3")
                        || normalizedExisting.equals("css"))
                        && (normalizedSkill.equals("css3")
                        || normalizedSkill.equals("css"))) {
                    return true;
                }

                if ((normalizedExisting.equals("rest api")
                        || normalizedExisting.equals("rest apis"))
                        && (normalizedSkill.equals("rest api")
                        || normalizedSkill.equals("rest apis"))) {
                    return true;
                }

                return false;
            });

    if (!alreadyExists) {
        skills.add(skill);
    }
}


    /*
     * Calculate technical skill match percentage.
     */

    private int calculateScore(
            int matchedSkillCount,
            int requiredSkillCount) {

        if (requiredSkillCount == 0) {
            return 0;
        }

        return (int) Math.round(
                ((double) matchedSkillCount
                        / requiredSkillCount) * 100
        );
    }

    /*
     * Calculate resume section completeness.
     */

    private int calculateSectionScore(
            String resume) {

        int score = 0;

        if (containsAny(
                resume,
                "education",
                "academic",
                "qualification",
                "degree",
                "bachelor",
                "b.e",
                "b.tech",
                "university"
        )) {
            score += 20;
        }

        if (containsAny(
                resume,
                "skills",
                "technical skills",
                "technologies"
        )) {
            score += 20;
        }

        if (containsAny(
                resume,
                "project",
                "projects",
                "academic project"
        )) {
            score += 20;
        }

        if (containsAny(
                resume,
                "experience",
                "internship",
                "intern",
                "work experience"
        )) {
            score += 15;
        }

        if (containsAny(
                resume,
                "certification",
                "certifications",
                "certificate"
        )) {
            score += 10;
        }

        if (containsAny(
                resume,
                "summary",
                "objective",
                "profile"
        )) {
            score += 10;
        }

        if (containsAny(
                resume,
                "achievement",
                "achievements",
                "award"
        )) {
            score += 5;
        }

        return Math.min(score, 100);
    }

    /*
     * Calculate resume quality indicators.
     */

    private int calculateQualityScore(
            String normalizedResume,
            String originalResume) {

        int score = 0;

        if (Pattern.compile(
                "[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}",
                Pattern.CASE_INSENSITIVE
        ).matcher(originalResume).find()) {

            score += 25;
        }

        if (Pattern.compile(
                "(\\+91[\\s-]?)?[6-9]\\d{9}"
        ).matcher(originalResume).find()) {

            score += 20;
        }

        if (containsAny(
                normalizedResume,
                "linkedin",
                "github"
        )) {
            score += 15;
        }

        if (containsAny(
                normalizedResume,
                "developed",
                "implemented",
                "designed",
                "created",
                "built",
                "integrated",
                "analyzed",
                "managed",
                "automated"
        )) {
            score += 15;
        }

        if (Pattern.compile(
                "\\b\\d+(%|\\+| years?| months?| users?| projects?|days?)\\b",
                Pattern.CASE_INSENSITIVE
        ).matcher(originalResume).find()) {

            score += 15;
        }

        int wordCount =
                originalResume.trim().split("\\s+").length;

        if (wordCount >= 250 && wordCount <= 1500) {
            score += 10;
        }

        return Math.min(score, 100);
    }

    /*
     * Generate strengths for resume-only and job-specific modes.
     */

    private List<String> generateStrengths(
            List<String> resumeSkills,
            List<String> matchedSkills,
            List<String> requiredSkills,
            int sectionScore,
            int qualityScore,
            int semanticScore,
            boolean hasJobDescription) {

        List<String> strengths =
                new ArrayList<>();

        if (!resumeSkills.isEmpty()) {

            strengths.add(
                    "Your resume demonstrates "
                            + resumeSkills.size()
                            + " detected skills: "
                            + String.join(", ", resumeSkills)
                            + "."
            );
        }

        if (hasJobDescription) {

            if (!matchedSkills.isEmpty()) {

                strengths.add(
                        "Your resume matches "
                                + matchedSkills.size()
                                + " of "
                                + requiredSkills.size()
                                + " detected job-required skills: "
                                + String.join(", ", matchedSkills)
                                + "."
                );
            }

        } else {

            strengths.add(
                    "This analysis evaluates your resume content "
                            + "without assuming a particular target job."
            );
        }

        if (sectionScore >= 80) {

            strengths.add(
                    "Your resume contains most of the standard "
                            + "sections expected in a professional resume."
            );

        } else if (sectionScore >= 60) {

            strengths.add(
                    "Your resume contains several useful sections "
                            + "such as education, skills and projects."
            );
        }

        if (qualityScore >= 75) {

            strengths.add(
                    "Your resume contains several useful professional "
                            + "quality indicators."
            );

        } else if (qualityScore >= 50) {

            strengths.add(
                    "Your resume contains some professional "
                            + "resume-quality indicators."
            );
        }

        if (hasJobDescription) {

            if (semanticScore >= 75) {

                strengths.add(
                        "Your resume content is strongly related "
                                + "to the supplied job description."
                );

            } else if (semanticScore >= 55) {

                strengths.add(
                        "Your resume has moderate semantic relevance "
                                + "to the supplied job description."
                );
            }
        }

        if (strengths.isEmpty()) {

            strengths.add(
                    "Your resume has been analyzed for its content, "
                            + "skills and professional presentation."
            );
        }

        return strengths;
    }

    /*
     * Generate improvement suggestions.
     *
     * Job-specific skill gaps and semantic alignment feedback
     * are included only when a job description is provided.
     */

    private List<String> generateImprovements(
            String resume,
            String originalResume,
            List<String> missingSkills,
            int sectionScore,
            int qualityScore,
            int semanticScore,
            boolean hasJobDescription) {

        List<String> improvements =
                new ArrayList<>();

        
if (hasJobDescription && !missingSkills.isEmpty()) {

    improvements.add(
            "The resume does not currently demonstrate "
                    + "these skills detected in the job description: "
                    + String.join(", ", missingSkills)
                    + ". Add them to your resume only if you genuinely "
                    + "know or have used these technologies."
    );

    

for (String missingSkill : missingSkills) {

    String skill = missingSkill
            .toLowerCase(Locale.ROOT)
            .trim();

    // REST APIs
    if (skill.equals("rest api")
            || skill.equals("rest apis")) {

        improvements.add(
                "REST API learning path: Learn HTTP methods "
                        + "(GET, POST, PUT, DELETE), HTTP status codes, "
                        + "JSON requests and responses, CRUD operations, "
                        + "and API testing with Postman. Build a small "
                        + "REST API using Spring Boot or Node.js and Express."
        );

    // MySQL and SQL
    } else if (skill.equals("mysql") || skill.equals("sql")) {

        improvements.add(
                "SQL/MySQL learning path: Practice SELECT queries, "
                        + "WHERE conditions, JOINs, GROUP BY, aggregate "
                        + "functions, INSERT, UPDATE, DELETE, indexes, "
                        + "and query optimization. Build a database project."
        );

    // Database management
    } else if (skill.equals("database management")
            || skill.equals("database management systems")
            || skill.equals("dbms")) {

        improvements.add(
                "Database management learning path: Learn tables, "
                        + "primary and foreign keys, relationships, "
                        + "normalization, constraints, transactions, "
                        + "and indexing. Design a relational database "
                        + "for a small application."
        );

    // Postman
    } else if (skill.equals("postman")) {

        improvements.add(
                "Postman learning path: Learn to send GET, POST, PUT, "
                        + "and DELETE requests; configure headers and "
                        + "JSON request bodies; inspect responses and "
                        + "status codes; use environment variables; "
                        + "and save reusable API requests in collections."
        );

    // API testing
    } else if (skill.equals("api testing")
            || skill.equals("api test")) {

        improvements.add(
                "API testing learning path: Practice validating HTTP "
                        + "status codes, response bodies, headers, "
                        + "input validation, error responses, and "
                        + "authentication. Create positive and negative "
                        + "test cases for CRUD endpoints using Postman."
        );

    // JavaScript
    } else if (skill.equals("javascript") || skill.equals("js")) {

        improvements.add(
                "JavaScript learning path: Practice ES6+ features, "
                        + "arrow functions, array methods, promises, "
                        + "async/await, and error handling. Build an "
                        + "interactive web application."
        );

    // React
    } else if (skill.equals("react")
            || skill.equals("react.js")) {

        improvements.add(
                "React learning path: Learn components, JSX, props, "
                        + "useState, useEffect, event handling, and React "
                        + "Router. Build a multi-page application that "
                        + "fetches and displays API data."
        );

    // Node.js
    } else if (skill.equals("node.js")
            || skill.equals("nodejs")
            || skill.equals("node")) {

        improvements.add(
                "Node.js learning path: Practice modules, npm, "
                        + "asynchronous programming, file handling, "
                        + "environment variables, and error handling. "
                        + "Build a small backend application."
        );

    // Express.js
    } else if (skill.equals("express")
            || skill.equals("express.js")) {

        improvements.add(
                "Express.js learning path: Learn routing, middleware, "
                        + "request and response handling, validation, "
                        + "error-handling middleware, and REST API "
                        + "development. Build CRUD endpoints."
        );

    // MongoDB
    } else if (skill.equals("mongodb")
            || skill.equals("mongo db")) {

        improvements.add(
                "MongoDB learning path: Practice CRUD operations, "
                        + "documents and collections, schema design, "
                        + "filtering, indexes, and aggregation pipelines. "
                        + "Build a database-backed application."
        );

    // Authentication and authorization
    } else if (skill.equals("authentication")
            || skill.equals("jwt")
            || skill.equals("authorization")) {

        improvements.add(
                "Authentication and authorization learning path: "
                        + "Learn authentication versus authorization, "
                        + "password hashing, JWT, token validation, "
                        + "protected routes, and role-based access control. "
                        + "Practice securely protecting application endpoints."
        );

    // HTML
    } else if (skill.equals("html")
            || skill.equals("html5")) {

        improvements.add(
                "HTML learning path: Practice semantic HTML, forms, "
                        + "accessible labels, links, tables, and document "
                        + "structure. Build an accessible web page."
        );

    // CSS
    } else if (skill.equals("css")
            || skill.equals("css3")) {

        improvements.add(
                "CSS learning path: Practice selectors, the box model, "
                        + "Flexbox, CSS Grid, responsive design, and "
                        + "media queries. Build a responsive web page."
        );

    // Communication
    } else if (skill.equals("communication")
            || skill.equals("communication skills")
            || skill.equals("verbal communication")
            || skill.equals("written communication")) {

        improvements.add(
                "Communication learning path: Practice explaining "
                        + "technical concepts in simple language, "
                        + "writing clear project documentation, "
                        + "presenting your projects, and discussing "
                        + "technical decisions. Prepare concise examples "
                        + "of how you collaborated to solve problems."
        );
    }
}
}

        if (!Pattern.compile(
                "[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}",
                Pattern.CASE_INSENSITIVE
        ).matcher(originalResume).find()) {

            improvements.add(
                    "Add a professional email address to the "
                            + "contact section of your resume."
            );
        }

        if (!Pattern.compile(
                "(\\+91[\\s-]?)?[6-9]\\d{9}"
        ).matcher(originalResume).find()) {

            improvements.add(
                    "Add a valid phone number to the contact section "
                            + "if appropriate for your application."
            );
        }

        if (!containsAny(
                resume,
                "linkedin",
                "github"
        )) {

            improvements.add(
                    "Consider adding relevant professional profiles "
                            + "or a portfolio link if you have one."
            );
        }

        if (!containsAny(
                resume,
                "project",
                "projects"
        )) {

            improvements.add(
                    "Consider including relevant academic, personal "
                            + "or professional projects that demonstrate "
                            + "your skills."
            );
        }

        if (!containsAny(
                resume,
                "education",
                "degree",
                "b.e",
                "b.tech",
                "bachelor",
                "university"
        )) {

            improvements.add(
                    "Add a clearly labelled education section "
                            + "with your qualifications."
            );
        }

        if (!containsAny(
                resume,
                "skills",
                "technical skills",
                "technologies"
        )) {

            improvements.add(
                    "Add a clearly labelled skills section listing "
                            + "relevant abilities and technologies."
            );
        }

        if (!containsAny(
                resume,
                "experience",
                "internship",
                "intern",
                "work experience"
        )) {

            improvements.add(
                    "If you have relevant experience, internships, "
                            + "volunteering or practical training, "
                            + "describe your responsibilities and contributions."
            );
        }

        if (!containsAny(
                resume,
                "certification",
                "certifications",
                "certificate"
        )) {

            improvements.add(
                    "If you have relevant certifications, consider "
                            + "including them in a separate section."
            );
        }

        if (!Pattern.compile(
                "\\b\\d+(%|\\+| years?| months?| users?| projects?|days?)\\b",
                Pattern.CASE_INSENSITIVE
        ).matcher(originalResume).find()) {

            improvements.add(
                    "Where possible, strengthen project and experience "
                            + "descriptions with specific outcomes or "
                            + "measurable results."
            );
        }

        if (hasJobDescription) {

            if (semanticScore < 50) {

                
                improvements.add(
                        "The resume content has low semantic alignment "
                                + "with the supplied job description. "
                                + "Read the job description carefully and "
                                + "identify its main responsibilities and "
                                + "technical requirements. Highlight relevant "
                                + "projects, work experience, and technical "
                                + "skills using accurate terminology from "
                                + "the job description where it truthfully "
                                + "describes your experience. Explain what "
                                + "you built, which technologies you used, "
                                + "and what results you achieved. Do not add "
                                + "skills or experience you do not have."
                );


            
} else if (semanticScore < 70) {

    improvements.add(
            "Your resume has moderate semantic alignment with "
                    + "the job description. Improve it by connecting "
                    + "your relevant projects and experience to the "
                    + "role's main responsibilities. Describe the "
                    + "technologies you used, your contributions, and "
                    + "measurable outcomes where available. Use relevant "
                    + "job-description terminology only when it accurately "
                    + "describes your experience."
    );

} else {

    improvements.add(
            "Your resume has good semantic alignment with the "
                    + "job description. Maintain this relevance by "
                    + "highlighting applicable projects, technical "
                    + "skills, and achievements. Support results with "
                    + "specific evidence where possible, and keep "
                    + "all claims accurate."
    );
}
}

        if (sectionScore < 60) {

            improvements.add(
                    "Several standard resume sections may be missing "
                            + "or difficult to detect. Use clear headings "
                            + "and a consistent layout."
            );
        }

        if (qualityScore < 50) {

            improvements.add(
                    "Improve the clarity of your contact information "
                            + "and professional content so important "
                            + "details are easy to extract."
            );
        }

        if (improvements.isEmpty()) {

            improvements.add(
                    "Continue refining your resume with clear descriptions, "
                            + "relevant skills and specific examples of your work."
            );
        }

        return improvements;
    }

    /*
     * Utility method for case-insensitive text checks.
     */

    private boolean containsAny(
            String text,
            String... values) {

        if (text == null || text.isBlank()) {
            return false;
        }

        String lowerText =
                text.toLowerCase(Locale.ROOT);

        for (String value : values) {

            if (lowerText.contains(
                    value.toLowerCase(Locale.ROOT))) {

                return true;
            }
        }

        return false;
    }

    /*
     * Save ATS analysis using the existing database repository.
     */

    public void saveAnalysis(
            Long studentId,
            Long resumeId,
            String jobDescription,
            ATSAnalysisResponse response) {

        ATSAnalysis analysis = new ATSAnalysis();

        analysis.setStudentId(studentId);
        analysis.setResumeId(resumeId);
        analysis.setJobDescription(jobDescription);

        analysis.setAtsScore(
                response.getAtsScore()
        );

        analysis.setMatchedSkills(
                String.join(
                        ", ",
                        response.getMatchedSkills()
                )
        );

        analysis.setMissingSkills(
                String.join(
                        ", ",
                        response.getMissingSkills()
                )
        );

        analysis.setSuggestions(
                String.join(
                        " | ",
                        response.getImprovements()
                )
        );

        analysis.setAnalyzedAt(
                LocalDateTime.now()
        );

        atsAnalysisRepository.save(analysis);
    }
}