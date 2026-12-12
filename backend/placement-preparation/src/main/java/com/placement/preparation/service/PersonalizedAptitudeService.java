package com.placement.preparation.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.preparation.entity.ATSAnalysis;
import com.placement.preparation.entity.AptitudeQuestionAttempt;
import com.placement.preparation.entity.Student;
import com.placement.preparation.repository.ATSAnalysisRepository;
import com.placement.preparation.repository.AptitudeQuestionAttemptRepository;
import com.placement.preparation.repository.StudentRepository;
import com.placement.preparation.resume.Resume;
import com.placement.preparation.resume.repository.ResumeRepository;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PersonalizedAptitudeService {

    private final StudentRepository studentRepository;
    private final ATSAnalysisRepository atsAnalysisRepository;
    private final AptitudeQuestionAttemptRepository
            aptitudeQuestionAttemptRepository;
    private final ResumeRepository resumeRepository;
    private final ObjectMapper objectMapper =
        new ObjectMapper();
    private final HttpClient httpClient;

    public PersonalizedAptitudeService(
            StudentRepository studentRepository,
            ATSAnalysisRepository atsAnalysisRepository,
            AptitudeQuestionAttemptRepository
                    aptitudeQuestionAttemptRepository,
            ResumeRepository resumeRepository) {

        this.studentRepository = studentRepository;
        this.atsAnalysisRepository = atsAnalysisRepository;
        this.aptitudeQuestionAttemptRepository =
                aptitudeQuestionAttemptRepository;
        this.resumeRepository = resumeRepository;
        this.httpClient = HttpClient.newHttpClient();
    }

    public Map<String, Object> generateQuestions(
            String email,
            int limit) {

        Student student =
                studentRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Student not found"
                                )
                        );

        Resume latestResume =
        resumeRepository
                .findFirstByStudentIdOrderByUploadedAtDesc(
                        student.getId()
                )
                .orElse(null);

String resumeText = "";

if (latestResume != null) {
    resumeText =
            safe(latestResume.getExtractedText());
}

        List<ATSAnalysis> analyses =
        atsAnalysisRepository
                .findByStudentIdOrderByAnalyzedAtDesc(
                        student.getId()
                );

System.out.println(
        "ATS analyses found for student "
                + student.getId()
                + ": "
                + analyses.size()
);

String matchedSkills = "";
String jobTitle = "";
String jobDescription = "";

if (!analyses.isEmpty()) {

    ATSAnalysis latestAnalysis =
            analyses.get(0);

    matchedSkills =
            safe(latestAnalysis.getMatchedSkills());

    jobTitle =
            safe(latestAnalysis.getJobTitle());

    jobDescription =
            safe(latestAnalysis.getJobDescription());
}

        Set<String> skills =
                extractSkills(
                        resumeText,
                        matchedSkills,
                        jobTitle,
                        jobDescription
                );

        String domain =
                detectDomain(
                        skills,
                        jobTitle,
                        jobDescription
                );

        /*
         * ==================================================
         * BUILD EXISTING PERSONALIZED QUESTIONS
         * ==================================================
         */

        List<Map<String, Object>> questions =
                buildQuestions(
                        domain,
                        skills
                );

                System.out.println(
        "Aptitude base questions generated: "
                + questions.size()
                + " | Domain: "
                + domain
                + " | Skills: "
                + skills
);

        /*
         * ==================================================
         * GET PREVIOUSLY ATTEMPTED QUESTIONS
         * ==================================================
         */

        List<AptitudeQuestionAttempt> previousAttempts =
        aptitudeQuestionAttemptRepository
                .findByStudentIdOrderByAttemptedAtDesc(
                        student.getId()
                );

        Set<String> previousQuestions =
        previousAttempts.stream()
                .map(
                        AptitudeQuestionAttempt::getQuestion
                )
                .filter(
                        Objects::nonNull
                )
                .map(
                        String::trim
                )
                .collect(
                        Collectors.toCollection(
                                LinkedHashSet::new
                        )
                );

        /*
         * ==================================================
         * REMOVE PREVIOUS QUESTIONS
         * ==================================================
         */

        questions.removeIf(question ->
                previousQuestions.contains(
                        String.valueOf(
                                question.get("q")
                        ).trim()
                )
        );
        System.out.println(
        "Questions remaining after previous-attempt filter: "
                + questions.size()
                + " | Previous attempts: "
                + previousQuestions.size()
);

        /*
         * ==================================================
         * SHUFFLE EXISTING QUESTIONS
         * ==================================================
         */

        Collections.shuffle(questions);

        /*
         * ==================================================
         * TAKE AS MANY EXISTING QUESTIONS AS AVAILABLE
         * ==================================================
         */

        List<Map<String, Object>> finalQuestions =
                new ArrayList<>();

        int fixedCount =
                Math.min(
                        limit,
                        questions.size()
                );

        finalQuestions.addAll(
                questions.subList(
                        0,
                        fixedCount
                )
        );

        /*
         * ==================================================
         * GENERATE EXTRA QUESTIONS WITH AI
         * ==================================================
         */

        int remaining =
                limit - finalQuestions.size();

        if (remaining > 0) {

            Set<String> questionsToAvoid =
                    new HashSet<>(
                            previousQuestions
                    );

            for (Map<String, Object> question
                    : finalQuestions) {

                String questionText =
                        String.valueOf(
                                question.get("q")
                        ).trim();

                if (!questionText.isEmpty()) {
                    questionsToAvoid.add(
                            questionText
                    );
                }
            }

            int aiAttempts = 0;

while (finalQuestions.size() < limit &&
        aiAttempts < 4) {

    aiAttempts++;

    int needed =
            limit - finalQuestions.size();

    int batchSize =
            Math.min(5, needed);

    System.out.println(
            "AI aptitude batch attempt "
                    + aiAttempts
                    + " | Need: "
                    + needed
                    + " | Requesting: "
                    + batchSize
    );

    List<Map<String, Object>> aiQuestions =
            generateAIQuestions(
                    resumeText,
                    skills,
                    domain,
                    batchSize,
                    questionsToAvoid
            );

    System.out.println(
            "AI aptitude questions returned: "
                    + aiQuestions.size()
                    + " | Requested: "
                    + batchSize
    );

if (aiQuestions.isEmpty()) {
    System.out.println(
            "AI returned no valid questions. Retrying next batch."
    );
    continue;
}

    int addedThisBatch = 0;

    for (Map<String, Object> aiQuestion
            : aiQuestions) {

        if (finalQuestions.size() >= limit) {
            break;
        }

        String questionText =
                String.valueOf(
                        aiQuestion.get("q")
                ).trim();

        if (questionText.isEmpty()) {
            continue;
        }

        boolean duplicate =
                questionsToAvoid.stream()
                        .anyMatch(existing ->
                                existing
                                        .trim()
                                        .equalsIgnoreCase(
                                                questionText
                                        )
                        );

        if (duplicate) {
            continue;
        }

        finalQuestions.add(
                aiQuestion
        );

        questionsToAvoid.add(
                questionText
        );

        addedThisBatch++;
    }

    System.out.println(
            "AI batch added: "
                    + addedThisBatch
                    + " | Total questions now: "
                    + finalQuestions.size()
                    + " / "
                    + limit
    );
    if (addedThisBatch == 0) {
    System.out.println(
            "No new unique questions were added. Stopping AI generation."
    );
    break;
}
}
    

        /*
         * ==================================================
         * FINAL SHUFFLE
         * ==================================================
         */

        Collections.shuffle(
                finalQuestions
        );
}

        /*
         * ==================================================
         * BUILD RESPONSE
         * ==================================================
         */

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "domain",
                domain
        );

        response.put(
                "skills",
                new ArrayList<>(skills)
        );

        response.put(
                "questions",
                finalQuestions
        ); 
        return response ;
        }

    private List<Map<String, Object>> generateAIQuestions(
            String resumeText,
            Set<String> skills,
            String domain,
            int count,
            Set<String> previousQuestions) {

        if (count <= 0) {
            return new ArrayList<>();
        }

        try {

            Map<String, Object> requestBody =
                    new LinkedHashMap<>();

            requestBody.put(
                    "resume_text",
                    resumeText
            );

            requestBody.put(
                    "skills",
                    new ArrayList<>(skills)
            );

            requestBody.put(
                    "domain",
                    domain
            );

            requestBody.put(
                    "count",
                    Math.min(
                            count + 5,
                            20
                    )
            );

           List<String> recentPreviousQuestions =
        previousQuestions.stream()
                .limit(20)
                .collect(Collectors.toList());

requestBody.put(
        "previous_questions",
        recentPreviousQuestions
);

            String json =
                    objectMapper.writeValueAsString(
                            requestBody
                    );

            HttpRequest request =
                    HttpRequest.newBuilder()
                            .uri(
                                    URI.create(
                                            "http://127.0.0.1:8000/generate-aptitude"
                                    )
                            )
                            .header(
                                    "Content-Type",
                                    "application/json"
                            )
                            .POST(
                                    HttpRequest.BodyPublishers
                                            .ofString(json)
                            )
                            .build();

            HttpResponse<String> response =
                    httpClient.send(
                            request,
                            HttpResponse.BodyHandlers
                                    .ofString()
                    );

                    System.out.println(
        "Calling AI aptitude service for "
                + count
                + " new questions..."
);

            if (response.statusCode() != 200) {

                System.out.println(
                        "AI aptitude service returned status: "
                                + response.statusCode()
                );

                return new ArrayList<>();
            }

            Map<String, Object> result =
                    objectMapper.readValue(
                            response.body(),
                            Map.class
                    );

            Object questionsObject =
                    result.get("questions");

            if (!(questionsObject instanceof List<?>)) {
                return new ArrayList<>();
            }

            List<Map<String, Object>> aiQuestions =
                    new ArrayList<>();

            for (Object item
                    : (List<?>) questionsObject) {

                if (!(item instanceof Map<?, ?>)) {
                    continue;
                }

                Map<?, ?> rawQuestion =
                        (Map<?, ?>) item;

                Object questionTextObject =
                        rawQuestion.get("q");

                Object optionsObject =
                        rawQuestion.get("options");

                Object answerObject =
                        rawQuestion.get("answer");

                if (questionTextObject == null ||
                        optionsObject == null ||
                        answerObject == null) {
                    continue;
                }

                String questionText =
                        String.valueOf(
                                questionTextObject
                        ).trim();

                String answerText =
                        String.valueOf(
                                answerObject
                        ).trim();

                if (questionText.isEmpty() ||
                        answerText.isEmpty()) {
                    continue;
                }

                if (!(optionsObject instanceof List<?>)) {
                    continue;
                }

                List<?> rawOptions =
                        (List<?>) optionsObject;

                if (rawOptions.size() != 4) {
                    continue;
                }

                List<String> options =
                        rawOptions.stream()
                                .map(String::valueOf)
                                .map(String::trim)
                                .collect(
                                        Collectors.toList()
                                );

                if (options.stream()
                        .anyMatch(String::isEmpty)) {
                    continue;
                }

                /*
                 * ==========================================
                 * FIND ANSWER INDEX
                 * ==========================================
                 */

                int answerIndex = -1;

                for (int i = 0;
                     i < options.size();
                     i++) {

                    if (options.get(i)
                            .equalsIgnoreCase(
                                    answerText
                            )) {

                        answerIndex = i;
                        break;
                    }
                }

                if (answerIndex < 0) {
                    continue;
                }

                /*
                 * ==========================================
                 * REMOVE PREVIOUS QUESTIONS
                 * ==========================================
                 */

                boolean previouslyAttempted =
                        previousQuestions.stream()
                                .anyMatch(previous ->
                                        previous
                                                .trim()
                                                .equalsIgnoreCase(
                                                        questionText
                                                )
                                );

                if (previouslyAttempted) {
                    continue;
                }

                /*
                 * ==========================================
                 * BUILD QUESTION IN SAME FORMAT AS
                 * EXISTING QUESTIONS
                 * ==========================================
                 */

                Map<String, Object> question =
                        new LinkedHashMap<>();

                question.put(
                        "section",
                        "AI Generated"
                );

                question.put(
                        "q",
                        questionText
                );

                question.put(
                        "options",
                        options
                );

                question.put(
                        "answer",
                        answerIndex
                );

                aiQuestions.add(
                        question
                );
            }

            /*
             * Remove duplicates inside AI response.
             */

            List<Map<String, Object>> uniqueQuestions =
                    new ArrayList<>();

            Set<String> seen =
                    new HashSet<>();

            for (Map<String, Object> question
                    : aiQuestions) {

                String questionText =
                        String.valueOf(
                                question.get("q")
                        )
                                .trim()
                                .toLowerCase();

                if (seen.add(questionText)) {
                    uniqueQuestions.add(
                            question
                    );
                }
            }

            Collections.shuffle(
                    uniqueQuestions
            );

            if (uniqueQuestions.size() > count) {

                return new ArrayList<>(
                        uniqueQuestions.subList(
                                0,
                                count
                        )
                );
            }

            return uniqueQuestions;

        } catch (Exception e) {

            System.out.println(
                    "AI aptitude generation failed: "
                            + e.getMessage()
            );

            return new ArrayList<>();
        }
    }

    private boolean containsSkill(
            String text,
            String skill) {

        String normalizedSkill =
                skill.toLowerCase().trim();

        if (normalizedSkill.equals("c")) {
            return text.matches(
                    ".*\\bc\\b.*"
            );
        }

        if (normalizedSkill.equals("c++")) {
            return text.contains("c++");
        }

        String pattern =
                ".*\\b" +
                        java.util.regex.Pattern.quote(
                                normalizedSkill
                        ) +
                        "\\b.*";

        return text.matches(pattern);
    }

    private Set<String> extractSkills(
            String resumeText,
            String matchedSkills,
            String jobTitle,
            String jobDescription) {

        String combined = (
                safe(resumeText) + " " +
                safe(matchedSkills) + " " +
                safe(jobTitle) + " " +
                safe(jobDescription)
        ).toLowerCase();

        Set<String> skills =
                new LinkedHashSet<>();

        String[] knownSkills = {
                "java",
                "python",
                "c++",
                "c",
                "javascript",
                "typescript",
                "html",
                "css",
                "react",
                "angular",
                "node.js",
                "node",
                "express",
                "spring boot",
                "spring security",
                "spring",
                "mysql",
                "postgresql",
                "mongodb",
                "sql",
                "git",
                "docker",
                "kubernetes",
                "aws",
                "azure",
                "google cloud",
                "machine learning",
                "deep learning",
                "nlp",
                "llm",
                "data science",
                "data analysis",
                "excel",
                "accounting",
                "finance",
                "marketing",
                "management",
                "sales",
                "autocad",
                "solidworks",
                "manufacturing",
                "thermodynamics",
                "mechanical design",
                "structural engineering",
                "surveying",
                "construction",
                "civil engineering",
                "electronics",
                "embedded systems",
                "microcontrollers",
                "digital electronics",
                "communication systems",
                "electrical circuits",
                "power systems",
                "oop",
                "object oriented programming",
                "data structures",
                "algorithms",
                "problem solving",
                "rest api",
                "rest apis",
                "control systems"
        };

        for (String skill : knownSkills) {

            if (skill.equals("c++")) {

                if (combined.contains("c++")) {
                    skills.add("c++");
                }

                continue;
            }

            if (skill.equals("c")) {

                if (combined.matches(
                        ".*\\bc\\b.*"
                )) {
                    skills.add("c");
                }

                continue;
            }

            if (combined.contains(skill)) {
                skills.add(skill);
            }
        }

        return skills;
    }

    private String detectDomain(
            Set<String> skills,
            String jobTitle,
            String jobDescription) {

        String combined = (
                safe(jobTitle) + " " +
                safe(jobDescription) + " " +
                String.join(" ", skills)
        ).toLowerCase();

        if (containsAny(
                combined,
                "java",
                "python",
                "programming",
                "software",
                "spring boot",
                "react",
                "node",
                "developer",
                "machine learning",
                "data science",
                "sql"
        )) {

            return "Computer Science / IT";
        }

        if (containsAny(
                combined,
                "autocad",
                "solidworks",
                "manufacturing",
                "thermodynamics",
                "mechanical design",
                "mechanical engineering"
        )) {

            return "Mechanical Engineering";
        }

        if (containsAny(
                combined,
                "structural engineering",
                "surveying",
                "construction",
                "civil engineering"
        )) {

            return "Civil Engineering";
        }

        if (containsAny(
                combined,
                "electronics",
                "embedded systems",
                "microcontrollers",
                "digital electronics",
                "communication systems"
        )) {

            return "Electronics / Communication";
        }

        if (containsAny(
                combined,
                "electrical circuits",
                "power systems",
                "control systems",
                "electrical engineering"
        )) {

            return "Electrical Engineering";
        }

        if (containsAny(
                combined,
                "finance",
                "accounting",
                "commerce"
        )) {

            return "Finance / Commerce";
        }

        if (containsAny(
                combined,
                "marketing",
                "sales",
                "management",
                "mba"
        )) {

            return "Management / Business";
        }

        return "General / Mixed";
    }

    private List<Map<String, Object>> buildQuestions(
            String domain,
            Set<String> skills) {

        List<Map<String, Object>> questions =
                new ArrayList<>();

        addGeneralQuestions(
                questions
        );

        questions.addAll(
                buildSkillBasedQuestions(
                        skills
                )
        );

        switch (domain) {

            case "Computer Science / IT":
                addComputerQuestions(
                        questions,
                        skills
                );
                break;

            case "Mechanical Engineering":
                addMechanicalQuestions(
                        questions
                );
                break;

            case "Civil Engineering":
                addCivilQuestions(
                        questions
                );
                break;

            case "Electronics / Communication":
                addElectronicsQuestions(
                        questions
                );
                break;

            case "Electrical Engineering":
                addElectricalQuestions(
                        questions
                );
                break;

            case "Finance / Commerce":
                addFinanceQuestions(
                        questions
                );
                break;

            case "Management / Business":
                addManagementQuestions(
                        questions
                );
                break;

            default:
                break;
        }

        return questions;
    }

    private void addGeneralQuestions(
            List<Map<String, Object>> questions) {

        questions.add(question(
                "Quantitative",
                "A train travels 120 km in 2 hours. What is its speed?",
                List.of(
                        "40 km/h",
                        "50 km/h",
                        "60 km/h",
                        "80 km/h"
                ),
                2
        ));

        questions.add(question(
                "Quantitative",
                "If 20% of a number is 50, what is the number?",
                List.of(
                        "200",
                        "250",
                        "300",
                        "350"
                ),
                1
        ));

        questions.add(question(
                "Logical Reasoning",
                "Find the next number: 2, 6, 12, 20, 30, ?",
                List.of(
                        "36",
                        "40",
                        "42",
                        "44"
                ),
                2
        ));

        questions.add(question(
                "Logical Reasoning",
                "Book is to Reading as Fork is to:",
                List.of(
                        "Writing",
                        "Eating",
                        "Cooking",
                        "Drawing"
                ),
                1
        ));

        questions.add(question(
                "Verbal",
                "Choose the closest meaning of 'adapt'.",
                List.of(
                        "Reject",
                        "Adjust",
                        "Delay",
                        "Divide"
                ),
                1
        ));

        questions.add(question(
                "Verbal",
                "Choose the correctly spelled word.",
                List.of(
                        "Occassion",
                        "Ocassion",
                        "Occasion",
                        "Occaision"
                ),
                2
        ));
    }

    private void addComputerQuestions(
            List<Map<String, Object>> questions,
            Set<String> skills) {

        if (skills.contains("java") ||
                skills.contains("spring boot")) {

            questions.add(question(
                    "Technical - Java",
                    "Which keyword is used to inherit a class in Java?",
                    List.of(
                            "implements",
                            "extends",
                            "inherits",
                            "super"
                    ),
                    1
            ));

            questions.add(question(
                    "Technical - Java",
                    "Which collection does not allow duplicate elements?",
                    List.of(
                            "List",
                            "Set",
                            "ArrayList",
                            "LinkedList"
                    ),
                    1
            ));
        }

        if (skills.contains("python")) {

            questions.add(question(
                    "Technical - Python",
                    "Which keyword defines a function in Python?",
                    List.of(
                            "function",
                            "define",
                            "def",
                            "fun"
                    ),
                    2
            ));

            questions.add(question(
                    "Technical - Python",
                    "Which data type stores key-value pairs in Python?",
                    List.of(
                            "List",
                            "Tuple",
                            "Dictionary",
                            "Set"
                    ),
                    2
            ));
        }

        if (skills.contains("sql") ||
                skills.contains("mysql") ||
                skills.contains("postgresql")) {

            questions.add(question(
                    "Technical - SQL",
                    "Which SQL command is used to retrieve data?",
                    List.of(
                            "SELECT",
                            "GET",
                            "FETCH",
                            "READ"
                    ),
                    0
            ));
        }

        if (skills.contains("react") ||
                skills.contains("javascript")) {

            questions.add(question(
                    "Technical - Web",
                    "Which language is primarily used to add behavior to web pages?",
                    List.of(
                            "HTML",
                            "CSS",
                            "JavaScript",
                            "SQL"
                    ),
                    2
            ));
        }

        if (skills.contains("machine learning") ||
                skills.contains("data science")) {

            questions.add(question(
                    "Technical - AI",
                    "Which type of learning uses labelled training data?",
                    List.of(
                            "Unsupervised learning",
                            "Supervised learning",
                            "Reinforcement learning",
                            "Random learning"
                    ),
                    1
            ));
        }
    }

    private void addMechanicalQuestions(
            List<Map<String, Object>> questions) {

        questions.add(question(
                "Technical - Mechanical",
                "Which law relates pressure and volume of a gas at constant temperature?",
                List.of(
                        "Boyle's Law",
                        "Newton's Law",
                        "Ohm's Law",
                        "Faraday's Law"
                ),
                0
        ));

        questions.add(question(
                "Technical - Mechanical",
                "Which software is commonly used for mechanical CAD design?",
                List.of(
                        "AutoCAD",
                        "Excel",
                        "MySQL",
                        "Photoshop"
                ),
                0
        ));

        questions.add(question(
                "Technical - Mechanical",
                "Which process removes material using a rotating cutting tool?",
                List.of(
                        "Milling",
                        "Casting",
                        "Forging",
                        "Welding"
                ),
                0
        ));
    }

    private void addCivilQuestions(
            List<Map<String, Object>> questions) {

        questions.add(question(
                "Technical - Civil",
                "Which instrument is commonly used for measuring horizontal and vertical angles?",
                List.of(
                        "Theodolite",
                        "Thermometer",
                        "Barometer",
                        "Ammeter"
                ),
                0
        ));

        questions.add(question(
                "Technical - Civil",
                "Which material is commonly used as reinforcement in reinforced concrete?",
                List.of(
                        "Steel",
                        "Glass",
                        "Wood",
                        "Plastic"
                ),
                0
        ));

        questions.add(question(
                "Technical - Civil",
                "What does CAD commonly stand for?",
                List.of(
                        "Computer-Aided Design",
                        "Computer Automatic Drawing",
                        "Construction Analysis Design",
                        "Civil Architecture Database"
                ),
                0
        ));
    }

    private void addElectronicsQuestions(
            List<Map<String, Object>> questions) {

        questions.add(question(
                "Technical - Electronics",
                "Which component is commonly used to store electrical charge?",
                List.of(
                        "Capacitor",
                        "Resistor",
                        "Diode",
                        "Transistor"
                ),
                0
        ));

        questions.add(question(
                "Technical - Electronics",
                "Which device is commonly used as an electronic switch?",
                List.of(
                        "Transistor",
                        "Capacitor",
                        "Transformer",
                        "Fuse"
                ),
                0
        ));

        questions.add(question(
                "Technical - Electronics",
                "What does ADC stand for?",
                List.of(
                        "Analog-to-Digital Converter",
                        "Automatic Digital Controller",
                        "Analog Data Circuit",
                        "Advanced Digital Communication"
                ),
                0
        ));
    }

    private void addElectricalQuestions(
            List<Map<String, Object>> questions) {

        questions.add(question(
                "Technical - Electrical",
                "Which law states V = IR?",
                List.of(
                        "Ohm's Law",
                        "Faraday's Law",
                        "Kirchhoff's Law",
                        "Lenz's Law"
                ),
                0
        ));

        questions.add(question(
                "Technical - Electrical",
                "Which machine converts electrical energy into mechanical energy?",
                List.of(
                        "Motor",
                        "Transformer",
                        "Generator",
                        "Rectifier"
                ),
                0
        ));

        questions.add(question(
                "Technical - Electrical",
                "Which device protects a circuit from excessive current?",
                List.of(
                        "Fuse",
                        "Capacitor",
                        "Inductor",
                        "Diode"
                ),
                0
        ));
    }

    private void addFinanceQuestions(
            List<Map<String, Object>> questions) {

        questions.add(question(
                "Technical - Finance",
                "Which financial statement shows a company's assets and liabilities?",
                List.of(
                        "Balance Sheet",
                        "Income Statement",
                        "Cash Book",
                        "Sales Report"
                ),
                0
        ));

        questions.add(question(
                "Technical - Finance",
                "What is the basic accounting equation?",
                List.of(
                        "Assets = Liabilities + Equity",
                        "Assets = Revenue - Expense",
                        "Profit = Assets + Sales",
                        "Equity = Revenue + Expense"
                ),
                0
        ));

        questions.add(question(
                "Technical - Finance",
                "Which term represents money earned by a business?",
                List.of(
                        "Revenue",
                        "Liability",
                        "Asset",
                        "Expense"
                ),
                0
        ));
    }

    private void addManagementQuestions(
            List<Map<String, Object>> questions) {

        questions.add(question(
                "Business",
                "Which activity focuses on understanding customer needs?",
                List.of(
                        "Marketing",
                        "Accounting",
                        "Auditing",
                        "Manufacturing"
                ),
                0
        ));

        questions.add(question(
                "Business",
                "Which leadership style involves employees in decision making?",
                List.of(
                        "Democratic",
                        "Autocratic",
                        "Laissez-faire",
                        "Bureaucratic"
                ),
                0
        ));

        questions.add(question(
                "Business",
                "What is the primary purpose of market research?",
                List.of(
                        "Understand the market and customers",
                        "Increase electricity usage",
                        "Reduce office space",
                        "Create source code"
                ),
                0
        ));
    }

    private Map<String, Object> question(
            String section,
            String q,
            List<String> options,
            int answer) {

        Map<String, Object> item =
                new LinkedHashMap<>();

        item.put(
                "section",
                section
        );

        item.put(
                "q",
                q
        );

        item.put(
                "options",
                options
        );

        item.put(
                "answer",
                answer
        );

        return item;
    }

    private boolean containsAny(
            String text,
            String... values) {

        for (String value : values) {

            if (text.contains(value)) {
                return true;
            }
        }

        return false;
    }

    private String safe(String value) {
        return value == null
                ? ""
                : value;
    }

    private List<Map<String, Object>> buildSkillBasedQuestions(
            Set<String> skills) {

        List<List<Map<String, Object>>> banks =
                new ArrayList<>();

        /*
         * Java / Spring
         */

        if (skills.contains("java")
                || skills.contains("spring")
                || skills.contains("spring boot")
                || skills.contains("spring security")) {

            List<Map<String, Object>> bank =
                    new ArrayList<>();

            addJavaQuestions(bank);

            Collections.shuffle(bank);

            banks.add(bank);
        }

        /*
         * C++
         */

        if (skills.contains("c++")) {

            List<Map<String, Object>> bank =
                    new ArrayList<>();

            addCppQuestions(bank);

            Collections.shuffle(bank);

            banks.add(bank);
        }

        /*
         * Python
         */

        if (skills.contains("python")) {

            List<Map<String, Object>> bank =
                    new ArrayList<>();

            addPythonQuestions(bank);

            Collections.shuffle(bank);

            banks.add(bank);
        }

        /*
         * SQL / MySQL / PostgreSQL
         */

        if (skills.contains("sql")
                || skills.contains("mysql")
                || skills.contains("postgresql")) {

            List<Map<String, Object>> bank =
                    new ArrayList<>();

            addSqlQuestions(bank);

            Collections.shuffle(bank);

            banks.add(bank);
        }

        /*
         * Web / JavaScript / React
         */

        if (skills.contains("javascript")
                || skills.contains("typescript")
                || skills.contains("html")
                || skills.contains("css")
                || skills.contains("react")
                || skills.contains("angular")
                || skills.contains("node")
                || skills.contains("node.js")
                || skills.contains("express")) {

            List<Map<String, Object>> bank =
                    new ArrayList<>();

            addWebQuestions(bank);

            Collections.shuffle(bank);

            banks.add(bank);
        }

        /*
         * DSA
         */

        if (skills.contains("data structures")
                || skills.contains("algorithms")
                || skills.contains("problem solving")) {

            List<Map<String, Object>> bank =
                    new ArrayList<>();

            addDsaQuestions(bank);

            Collections.shuffle(bank);

            banks.add(bank);
        }

        /*
         * AI / ML
         */

        if (skills.contains("machine learning")
                || skills.contains("deep learning")
                || skills.contains("nlp")
                || skills.contains("llm")
                || skills.contains("data science")) {

            List<Map<String, Object>> bank =
                    new ArrayList<>();

            addAiQuestions(bank);

            Collections.shuffle(bank);

            banks.add(bank);
        }

        /*
         * Select questions fairly from each skill group.
         */

        List<Map<String, Object>> selected =
                new ArrayList<>();

        int target = 100;

        int round = 0;

        while (selected.size() < target
                && !banks.isEmpty()) {

            boolean added = false;

            for (List<Map<String, Object>> bank
                    : banks) {

                if (round < bank.size()
                        && selected.size() < target) {

                    selected.add(
                            bank.get(round)
                    );

                    added = true;
                }
            }

            if (!added) {
                break;
            }

            round++;
        }

        Collections.shuffle(
                selected
        );

        return selected;
    }

    private void addJavaQuestions(
            List<Map<String, Object>> questions) {

        questions.add(question(
                "Java",
                "Which keyword is used to inherit a class in Java?",
                List.of(
                        "this",
                        "extends",
                        "implements",
                        "super"
                ),
                1
        ));

        questions.add(question(
                "Java",
                "Which collection does not allow duplicate elements?",
                List.of(
                        "List",
                        "Set",
                        "Map",
                        "ArrayList"
                ),
                1
        ));

        questions.add(question(
                "Java",
                "Which method is the entry point of a Java application?",
                List.of(
                        "start()",
                        "run()",
                        "main()",
                        "init()"
                ),
                2
        ));

        questions.add(question(
                "Java",
                "Which access modifier allows access from any class?",
                List.of(
                        "private",
                        "protected",
                        "default",
                        "public"
                ),
                3
        ));

        questions.add(question(
                "Java",
                "Which keyword is used to create an object in Java?",
                List.of(
                        "class",
                        "new",
                        "object",
                        "create"
                ),
                1
        ));

        questions.add(question(
                "Java",
                "Which concept allows the same method name with different parameters?",
                List.of(
                        "Inheritance",
                        "Encapsulation",
                        "Method overloading",
                        "Abstraction"
                ),
                2
        ));

        questions.add(question(
                "Java",
                "Which type is used to store true or false values?",
                List.of(
                        "int",
                        "boolean",
                        "char",
                        "String"
                ),
                1
        ));

        questions.add(question(
                "Java",
                "Which keyword prevents a class from being inherited?",
                List.of(
                        "static",
                        "final",
                        "private",
                        "sealed"
                ),
                1
        ));

        questions.add(question(
                "Java",
                "Which interface is commonly used to define a natural ordering of objects?",
                List.of(
                        "Runnable",
                        "Serializable",
                        "Comparable",
                        "Cloneable"
                ),
                2
        ));

        questions.add(question(
                "Java",
                "What is the default value of an instance variable of type int?",
                List.of(
                        "null",
                        "0",
                        "1",
                        "-1"
                ),
                1
        ));
    }

    private void addCppQuestions(
            List<Map<String, Object>> questions) {

        questions.add(question(
                "C++",
                "Which symbol is used to access a member of an object through a pointer?",
                List.of(
                        ".",
                        "->",
                        "::",
                        "*"
                ),
                1
        ));

        questions.add(question(
                "C++",
                "Which feature allows the same function name to have different parameter lists?",
                List.of(
                        "Inheritance",
                        "Function overloading",
                        "Encapsulation",
                        "Abstraction"
                ),
                1
        ));

        questions.add(question(
                "C++",
                "Which keyword is used to dynamically allocate memory?",
                List.of(
                        "alloc",
                        "malloc",
                        "new",
                        "create"
                ),
                2
        ));

        questions.add(question(
                "C++",
                "Which operator is used to deallocate memory created with new?",
                List.of(
                        "delete",
                        "free",
                        "remove",
                        "clear"
                ),
                0
        ));

        questions.add(question(
                "C++",
                "Which concept allows a derived class to provide its own implementation of a base-class virtual function?",
                List.of(
                        "Encapsulation",
                        "Function overriding",
                        "Compilation",
                        "Namespace"
                ),
                1
        ));

        questions.add(question(
                "C++",
                "Which container stores elements in contiguous memory and supports dynamic resizing?",
                List.of(
                        "std::vector",
                        "std::stack",
                        "std::queue",
                        "std::set"
                ),
                0
        ));

        questions.add(question(
                "C++",
                "Which keyword is used to declare a constant variable?",
                List.of(
                        "constant",
                        "final",
                        "const",
                        "readonly"
                ),
                2
        ));

        questions.add(question(
                "C++",
                "Which operator is used for scope resolution in C++?",
                List.of(
                        ".",
                        "->",
                        "::",
                        ":"
                ),
                2
        ));

        questions.add(question(
                "C++",
                "Which header provides std::cout and std::cin?",
                List.of(
                        "<stdio.h>",
                        "<iostream>",
                        "<string>",
                        "<fstream>"
                ),
                1
        ));

        questions.add(question(
                "C++",
                "Which data structure follows the Last In, First Out principle?",
                List.of(
                        "Queue",
                        "Stack",
                        "Linked List",
                        "Priority Queue"
                ),
                1
        ));
    }

    private void addPythonQuestions(
            List<Map<String, Object>> questions) {

        questions.add(question(
                "Python",
                "Which keyword is used to define a function in Python?",
                List.of(
                        "function",
                        "def",
                        "define",
                        "func"
                ),
                1
        ));

        questions.add(question(
                "Python",
                "Which data type stores key-value pairs in Python?",
                List.of(
                        "List",
                        "Tuple",
                        "Dictionary",
                        "Set"
                ),
                2
        ));

        questions.add(question(
                "Python",
                "Which symbol is used to start a comment in Python?",
                List.of(
                        "//",
                        "#",
                        "/*",
                        "--"
                ),
                1
        ));

        questions.add(question(
                "Python",
                "Which keyword is used to handle exceptions in Python?",
                List.of(
                        "catch",
                        "except",
                        "error",
                        "handle"
                ),
                1
        ));

        questions.add(question(
                "Python",
                "Which function returns the number of items in a Python collection?",
                List.of(
                        "count()",
                        "size()",
                        "length()",
                        "len()"
                ),
                3
        ));

        questions.add(question(
                "Python",
                "Which of the following is immutable?",
                List.of(
                        "List",
                        "Dictionary",
                        "Set",
                        "Tuple"
                ),
                3
        ));

        questions.add(question(
                "Python",
                "Which keyword is used to create a class in Python?",
                List.of(
                        "class",
                        "struct",
                        "object",
                        "define"
                ),
                0
        ));

        questions.add(question(
                "Python",
                "What does the range() function commonly produce?",
                List.of(
                        "A sequence of numbers",
                        "A dictionary",
                        "A string",
                        "A Boolean value"
                ),
                0
        ));

        questions.add(question(
                "Python",
                "Which operator is used for exponentiation in Python?",
                List.of(
                        "+",
                        "^",
                        "**",
                        "//"
                ),
                2
        ));

        questions.add(question(
                "Python",
                "Which value represents the absence of a value in Python?",
                List.of(
                        "empty",
                        "None",
                        "null",
                        "void"
                ),
                1
        ));
    }

    private void addSqlQuestions(
            List<Map<String, Object>> questions) {

        questions.add(question(
                "SQL",
                "Which SQL statement is used to retrieve data from a table?",
                List.of(
                        "GET",
                        "SELECT",
                        "FETCH",
                        "READ"
                ),
                1
        ));

        questions.add(question(
                "SQL",
                "Which clause is used to filter rows in an SQL query?",
                List.of(
                        "ORDER BY",
                        "GROUP BY",
                        "WHERE",
                        "HAVING"
                ),
                2
        ));

        questions.add(question(
                "SQL",
                "Which SQL command is used to add a new row to a table?",
                List.of(
                        "INSERT",
                        "ADD",
                        "CREATE",
                        "UPDATE"
                ),
                0
        ));

        questions.add(question(
                "SQL",
                "Which SQL command is used to modify existing data?",
                List.of(
                        "CHANGE",
                        "MODIFY",
                        "UPDATE",
                        "ALTER"
                ),
                2
        ));

        questions.add(question(
                "SQL",
                "Which SQL command removes rows from a table?",
                List.of(
                        "REMOVE",
                        "DELETE",
                        "DROP",
                        "CLEAR"
                ),
                1
        ));

        questions.add(question(
                "SQL",
                "Which keyword removes duplicate rows from a SELECT result?",
                List.of(
                        "UNIQUE",
                        "DISTINCT",
                        "DIFFERENT",
                        "SINGLE"
                ),
                1
        ));

        questions.add(question(
                "SQL",
                "Which clause is used to sort query results?",
                List.of(
                        "SORT BY",
                        "ORDER BY",
                        "GROUP BY",
                        "ARRANGE BY"
                ),
                1
        ));

        questions.add(question(
                "SQL",
                "Which function returns the number of rows?",
                List.of(
                        "SUM()",
                        "COUNT()",
                        "TOTAL()",
                        "ROWS()"
                ),
                1
        ));

        questions.add(question(
                "SQL",
                "Which key uniquely identifies a row in a relational table?",
                List.of(
                        "Foreign key",
                        "Primary key",
                        "Candidate value",
                        "Index key"
                ),
                1
        ));

        questions.add(question(
                "SQL",
                "Which SQL operation combines rows from related tables?",
                List.of(
                        "JOIN",
                        "MERGE",
                        "CONNECT",
                        "UNION ALL"
                ),
                0
        ));
    }

    private void addWebQuestions(
            List<Map<String, Object>> questions) {

        questions.add(question(
                "Web Development",
                "Which language is primarily used to add behavior and interactivity to web pages?",
                List.of(
                        "HTML",
                        "CSS",
                        "JavaScript",
                        "SQL"
                ),
                2
        ));

        questions.add(question(
                "Web Development",
                "Which HTML element is used to create a hyperlink?",
                List.of(
                        "<link>",
                        "<a>",
                        "<href>",
                        "<url>"
                ),
                1
        ));

        questions.add(question(
                "Web Development",
                "Which CSS property is used to change the text color?",
                List.of(
                        "font-color",
                        "text-color",
                        "color",
                        "foreground"
                ),
                2
        ));

        questions.add(question(
                "JavaScript",
                "Which keyword declares a block-scoped variable that can be reassigned?",
                List.of(
                        "const",
                        "let",
                        "static",
                        "define"
                ),
                1
        ));

        questions.add(question(
                "JavaScript",
                "Which method converts a JSON string into a JavaScript object?",
                List.of(
                        "JSON.parse()",
                        "JSON.stringify()",
                        "JSON.convert()",
                        "JSON.object()"
                ),
                0
        ));

        questions.add(question(
                "JavaScript",
                "Which operator checks both value and type equality?",
                List.of(
                        "==",
                        "=",
                        "===",
                        "!="
                ),
                2
        ));

        questions.add(question(
                "React",
                "Which hook is commonly used to manage state in a React function component?",
                List.of(
                        "useState",
                        "useRoute",
                        "useClass",
                        "useValue"
                ),
                0
        ));

        questions.add(question(
                "React",
                "What is JSX primarily used for in React?",
                List.of(
                        "Writing SQL queries",
                        "Describing UI structure in JavaScript",
                        "Managing databases",
                        "Creating CSS files"
                ),
                1
        ));

        questions.add(question(
                "Node.js",
                "What is Node.js primarily used for?",
                List.of(
                        "Running JavaScript outside the browser",
                        "Styling web pages",
                        "Creating HTML elements",
                        "Managing CSS animations"
                ),
                0
        ));

        questions.add(question(
                "Web Development",
                "Which HTTP method is commonly used to retrieve a resource?",
                List.of(
                        "POST",
                        "GET",
                        "PATCH",
                        "DELETE"
                ),
                1
        ));
    }

    private void addDsaQuestions(
            List<Map<String, Object>> questions) {

        questions.add(question(
                "Data Structures",
                "Which data structure follows the Last In, First Out principle?",
                List.of(
                        "Queue",
                        "Stack",
                        "Linked List",
                        "Tree"
                ),
                1
        ));

        questions.add(question(
                "Data Structures",
                "Which data structure follows the First In, First Out principle?",
                List.of(
                        "Stack",
                        "Queue",
                        "Tree",
                        "Graph"
                ),
                1
        ));

        questions.add(question(
                "Data Structures",
                "What is the average time complexity of searching for a key in a hash table?",
                List.of(
                        "O(n)",
                        "O(log n)",
                        "O(1)",
                        "O(n log n)"
                ),
                2
        ));

        questions.add(question(
                "Algorithms",
                "Which algorithm is commonly used to find the shortest path in a graph with non-negative edge weights?",
                List.of(
                        "Binary Search",
                        "Dijkstra's Algorithm",
                        "Merge Sort",
                        "DFS"
                ),
                1
        ));

        questions.add(question(
                "Algorithms",
                "What is the worst-case time complexity of binary search on a sorted array?",
                List.of(
                        "O(1)",
                        "O(n)",
                        "O(log n)",
                        "O(n²)"
                ),
                2
        ));

        questions.add(question(
                "Algorithms",
                "Which sorting algorithm uses the divide-and-conquer approach?",
                List.of(
                        "Bubble Sort",
                        "Merge Sort",
                        "Linear Search",
                        "Counting"
                ),
                1
        ));

        questions.add(question(
                "Data Structures",
                "Which data structure is commonly used to implement a priority queue?",
                List.of(
                        "Heap",
                        "Stack",
                        "Array",
                        "Linked List"
                ),
                0
        ));

        questions.add(question(
                "Algorithms",
                "Which traversal visits a tree's root before its subtrees?",
                List.of(
                        "Inorder",
                        "Postorder",
                        "Preorder",
                        "Level-order only"
                ),
                2
        ));

        questions.add(question(
                "Data Structures",
                "Which data structure is most suitable for representing hierarchical relationships?",
                List.of(
                        "Stack",
                        "Queue",
                        "Tree",
                        "Hash Table"
                ),
                2
        ));

        questions.add(question(
                "Algorithms",
                "What is the typical time complexity of accessing an element by index in an array?",
                List.of(
                        "O(1)",
                        "O(log n)",
                        "O(n)",
                        "O(n²)"
                ),
                0
        ));
    }

    private void addAiQuestions(
            List<Map<String, Object>> questions) {

        questions.add(question(
                "Artificial Intelligence",
                "Which type of machine learning uses labeled training data?",
                List.of(
                        "Supervised learning",
                        "Unsupervised learning",
                        "Reinforcement learning",
                        "Random learning"
                ),
                0
        ));

        questions.add(question(
                "Machine Learning",
                "Which algorithm is commonly used for binary classification?",
                List.of(
                        "Linear Regression",
                        "Logistic Regression",
                        "K-Means",
                        "PCA"
                ),
                1
        ));

        questions.add(question(
                "Machine Learning",
                "What is the purpose of a training dataset?",
                List.of(
                        "To train a machine learning model",
                        "To store passwords",
                        "To deploy an application",
                        "To configure a database"
                ),
                0
        ));

        questions.add(question(
                "Machine Learning",
                "Which metric is commonly used to evaluate classification accuracy?",
                List.of(
                        "Accuracy",
                        "Mean Squared Error",
                        "R-squared",
                        "Mean Absolute Error"
                ),
                0
        ));

        questions.add(question(
                "Machine Learning",
                "What is overfitting?",
                List.of(
                        "A model performs well on training data but poorly on unseen data",
                        "A model cannot learn any patterns",
                        "A dataset contains no features",
                        "A model always predicts the same class"
                ),
                0
        ));

        questions.add(question(
                "Machine Learning",
                "Which technique can help reduce the number of input features?",
                List.of(
                        "PCA",
                        "HTTP",
                        "SQL JOIN",
                        "DNS"
                ),
                0
        ));

        questions.add(question(
                "Natural Language Processing",
                "What does NLP primarily deal with?",
                List.of(
                        "Human language and text",
                        "Computer hardware",
                        "Network routing",
                        "Database indexing"
                ),
                0
        ));

        questions.add(question(
                "Data Science",
                "Which Python library is widely used for data manipulation with tabular data?",
                List.of(
                        "Pandas",
                        "Flask",
                        "Requests",
                        "Tkinter"
                ),
                0
        ));

        questions.add(question(
                "Machine Learning",
                "What is a feature in a machine learning dataset?",
                List.of(
                        "An input variable used by the model",
                        "The final prediction only",
                        "The model file",
                        "The database password"
                ),
                0
        ));

        questions.add(question(
                "Machine Learning",
                "Why is a test dataset used?",
                List.of(
                        "To evaluate performance on unseen data",
                        "To train the model repeatedly",
                        "To store application logs",
                        "To create database tables"
                ),
                0
        ));
    }
}