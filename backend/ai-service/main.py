from fastapi import FastAPI
from pydantic import BaseModel
from sentence_transformers import SentenceTransformer
import requests
import json
import re
import random


app = FastAPI()


model = SentenceTransformer(
    "sentence-transformers/all-MiniLM-L6-v2"
)


class SimilarityRequest(BaseModel):
    resume_text: str
    job_description: str


class CareerGuidanceRequest(BaseModel):
    resume_text: str
    current_skills: list[str]
    skill_gaps: list[str]
    job_description: str


class AptitudeGenerationRequest(BaseModel):
    resume_text: str
    skills: list[str]
    domain: str
    count: int
    previous_questions: list[str] = []


@app.get("/")
def home():
    return {
        "message": "SBERT AI Service is running"
    }


def clean_skills(skills):

    cleaned = []
    seen = set()

    for skill in skills:

        if not skill:
            continue

        skill = skill.strip()

        if not skill:
            continue

        if skill.lower() in ["c", "c++", "c/c++"]:
            normalized = "C/C++"
        else:
            normalized = skill

        key = normalized.lower()

        if key not in seen:
            seen.add(key)
            cleaned.append(normalized)

    return cleaned


@app.post("/similarity")
def calculate_similarity(
        request: SimilarityRequest
):

    resume_embedding = model.encode(
        request.resume_text
    )

    job_embedding = model.encode(
        request.job_description
    )

    similarity = model.similarity(
        resume_embedding,
        job_embedding
    )

    score = float(
        similarity.item()
    )

    return {
        "similarity": score
    }


# ==========================================================
# APTITUDE GENERATION
# ==========================================================

@app.post("/generate-aptitude")
def generate_aptitude(
        request: AptitudeGenerationRequest
):

    # Frontend/backend currently support only 5 or 10.
    count = max(
        1,
        min(
            request.count,
            10
        )
    )

    skills = clean_skills(
        request.skills
    )

    previous_questions = {
        normalize_question(question)
        for question in request.previous_questions
        if question
    }

    skills_text = ", ".join(skills)

    if not skills_text:
        skills_text = (
            request.domain
            or "General aptitude"
        )

    all_generated_questions = []

    remaining = count

    while remaining > 0:

        batch_size = min(
            5,
            remaining
        )

        prompt = f"""
You are a professional college placement aptitude
question generator.

Generate exactly {batch_size} high-quality multiple-choice
questions.

STUDENT DOMAIN:
{request.domain}

STUDENT SKILLS:
{skills_text}

RESUME INFORMATION:
{request.resume_text[:3000]}

PREVIOUSLY ATTEMPTED QUESTIONS:
{json.dumps(
    list(previous_questions)[-20:],
    ensure_ascii=False
)}

QUESTIONS ALREADY GENERATED IN THIS ASSESSMENT:
{json.dumps(
    [
        question.get("q", "")
        for question in all_generated_questions
    ],
    ensure_ascii=False
)}

==================================================
QUESTION REQUIREMENTS
==================================================

1. Generate placement-test quality questions.

2. Questions must test understanding, reasoning,
   programming knowledge, problem solving, or
   quantitative/logical ability.

3. Questions must be suitable for a college student
   preparing for technical placements.

4. Questions should be EASY to MODERATE difficulty.

5. Personalize technical questions using the student's
   actual domain and skills.

6. Do not force every question to be technical.

7. Use an appropriate mixture of:
   - quantitative aptitude
   - logical reasoning
   - programming fundamentals
   - data structures
   - database concepts
   - web development
   - technical fundamentals

8. Do not repeat the same category or concept unnecessarily
   within the same batch.

==================================================
STRICT CORRECTNESS RULES
==================================================

9. Every question MUST have exactly 4 options.

10. ALL FOUR OPTIONS MUST BE DIFFERENT.

11. Exactly ONE option must be correct.

12. The answer MUST exactly match one of the four options.

13. Verify the answer before returning the question.

14. NEVER guess an answer.

15. NEVER return an answer that you are uncertain about.

16. For numerical questions, calculate the result carefully.

17. For sequence questions, calculate the next value correctly.

18. For programming questions, mentally execute the code
    before selecting the answer.

19. For SQL/database questions, ensure the SQL behavior
    is technically correct.

20. For Java, JavaScript, C/C++, React, HTML, CSS,
    MySQL, or other technical questions, use established
    factual behavior only.

21. Do not create ambiguous questions.

22. Do not create questions where multiple options could
    reasonably be correct.

23. Do not use duplicate options.

24. Do not use options that differ only by capitalization.

25. Do not use "All of the above".

26. Do not use "None of the above".

==================================================
AVOID TRIVIAL QUESTIONS
==================================================

Do NOT generate basic questions such as:

- What is the Java import keyword?
- How do you declare a JavaScript variable?
- What type stores true/false in JavaScript?
- What is the default int value in Java?
- What is the basic syntax to create a Java object?

Instead, test actual understanding.

For example, prefer:

- code output questions
- debugging questions
- data structure behavior
- SQL query reasoning
- algorithm complexity
- Java OOP concepts
- JavaScript behavior
- React concepts
- database reasoning
- logical reasoning
- numerical reasoning

==================================================
NO REPETITION
==================================================

Do NOT repeat any previously attempted question.

Do NOT create a question that is substantially similar
to a previous question.

Do NOT repeat questions already generated in this
assessment.

Do NOT generate multiple questions testing exactly the
same fact.

==================================================
FINAL SELF-CHECK
==================================================

Before returning every question, verify:

- Question is meaningful.
- Question is placement-test appropriate.
- Exactly 4 options exist.
- All 4 options are different.
- Exactly one option is correct.
- Answer exists in the options.
- Answer is factually correct.
- Question is not trivial.
- Question is not repeated.
- Question is not substantially similar to a previous
  question.

If you cannot confidently verify a question,
DO NOT RETURN IT.

Return ONLY valid JSON.

Use exactly this structure:

{{
  "questions": [
    {{
      "q": "Question text",
      "options": [
        "Option A",
        "Option B",
        "Option C",
        "Option D"
      ],
      "answer": "Correct option text"
    }}
  ]
}}
"""

        payload = {
            "model": "qwen2.5:1.5b",
            "messages": [
                {
                    "role": "system",
                    "content": (
                        "You are a reliable professional "
                        "placement aptitude question generator. "
                        "Accuracy is more important than quantity. "
                        "Return only valid JSON."
                    )
                },
                {
                    "role": "user",
                    "content": prompt
                }
            ],
            "stream": False,
            "format": "json",
            "options": {
                "temperature": 0.5,
                "top_p": 0.85,
                "num_predict": 700
            }
        }

        try:

            response = requests.post(
                "http://127.0.0.1:11434/api/chat",
                json=payload,
                timeout=45
            )

            response.raise_for_status()

            result = response.json()

            raw_content = (
                result
                .get("message", {})
                .get("content", "")
            )

            print(
                "OLLAMA RAW APTITUDE RESPONSE:",
                raw_content
            )

            generated = parse_json_response(
                raw_content
            )

        except requests.exceptions.RequestException:
            break

        except Exception:
            continue

        generated_questions = []

        if isinstance(generated, dict):

            generated_questions = (
                generated.get(
                    "questions",
                    []
                )
            )

        if not isinstance(
                generated_questions,
                list
        ):
            generated_questions = []

        random.shuffle(
            generated_questions
        )

        existing_questions = (
            set(previous_questions)
            |
            {
                normalize_question(
                    question.get("q", "")
                )
                for question
                in all_generated_questions
            }
        )

        batch_added = 0

        for question in generated_questions:

            if not isinstance(
                    question,
                    dict
            ):
                continue

            question_text = str(
                question.get(
                    "q",
                    ""
                )
            ).strip()

            options = question.get(
                "options",
                []
            )

            answer = str(
                question.get(
                    "answer",
                    ""
                )
            ).strip()

            if not question_text:
                continue

            if not isinstance(
                    options,
                    list
            ):
                continue

            if len(options) != 4:
                continue

            # Convert every option to clean text.
            options = [
                str(option).strip()
                for option in options
            ]

            # Remove accidental A/B/C/D labels.
            cleaned_options = []

            for option in options:

                cleaned = option.strip()

                cleaned = re.sub(
                    r"^\s*[a-dA-D][\.\):\-]\s*",
                    "",
                    cleaned
                )

                cleaned_options.append(
                    cleaned.strip()
                )

            options = cleaned_options

            # All options must contain text.
            if any(
                not option
                for option in options
            ):
                continue

            # Normalize options for duplicate detection.
            normalized_options = [
                normalize_option(option)
                for option in options
            ]

            # Reject duplicate options.
            if len(
                set(normalized_options)
            ) != 4:
                continue

            if not answer:
                continue

            # Clean accidental answer label.
            answer = re.sub(
                r"^\s*[a-dA-D][\.\):\-]\s*",
                "",
                answer
            ).strip()

            # Make sure answer exactly matches one option.
            answer_index = -1

            for index, option in enumerate(
                    options
            ):

                if (
                    normalize_option(option)
                    ==
                    normalize_option(answer)
                ):
                    answer_index = index
                    break

            if answer_index < 0:
                continue

            normalized_question = (
                normalize_question(
                    question_text
                )
            )

            # Reject duplicate questions.
            if normalized_question in existing_questions:
                continue

            # Reject very short questions.
            if len(question_text) < 15:
                continue

            # Reject repeated trivial question patterns.
            blocked_patterns = [
                r"\bwhat is the java import\b",
                r"\bjava import keyword\b",
                r"\bjavascript variable\b",
                r"\btrue or false values in javascript\b",
                r"\bdefault value of an instance variable\b",
                r"\bcreate an instance of a class in java\b",
                r"\bcorrect syntax.*variable\b"
            ]

            is_trivial = any(
                re.search(
                    pattern,
                    question_text.lower()
                )
                for pattern in blocked_patterns
            )

            if is_trivial:
                continue

            existing_questions.add(
                normalized_question
            )

            all_generated_questions.append(
                {
                    "q": question_text,
                    "options": options,
                    "answer": options[answer_index]
                }
            )

            batch_added += 1

            if len(
                    all_generated_questions
            ) >= count:
                break

        if len(
                all_generated_questions
        ) >= count:
            break

        if batch_added == 0:
            break

        remaining = (
            count
            -
            len(all_generated_questions)
        )

    random.shuffle(
        all_generated_questions
    )

    return {
        "domain": request.domain,
        "skills": skills,
        "questions": (
            all_generated_questions[:count]
        )
    }


# ==========================================================
# NORMALIZATION HELPERS
# ==========================================================

def normalize_question(question):

    value = str(
        question
    ).lower().strip()

    value = re.sub(
        r"\s+",
        " ",
        value
    )

    value = re.sub(
        r"[^\w\s]",
        "",
        value
    )

    return value


def normalize_option(option):

    value = str(
        option
    ).lower().strip()

    value = re.sub(
        r"\s+",
        " ",
        value
    )

    return value


def parse_json_response(content):

    if not content:
        return {}

    content = content.strip()

    try:

        return json.loads(
            content
        )

    except json.JSONDecodeError:
        pass

    match = re.search(
        r"\{.*\}",
        content,
        re.DOTALL
    )

    if match:

        try:

            return json.loads(
                match.group(0)
            )

        except json.JSONDecodeError:
            return {}

    return {}


# ==========================================================
# CAREER GUIDANCE
# ==========================================================

@app.post("/career-guidance")
def career_guidance(
        request: CareerGuidanceRequest
):

    # ==================================================
    # STEP 1: CLEAN CURRENT SKILLS
    # ==================================================

    current_skills = clean_skills(
        request.current_skills
    )


    # ==================================================
    # STEP 2: CLEAN SKILL GAPS
    # ==================================================

    skill_gaps = clean_skills(
        request.skill_gaps
    )


    # ==================================================
    # STEP 3: REMOVE CURRENT SKILLS FROM GAPS
    # ==================================================

    current_skills_lower = {
        skill.lower()
        for skill in current_skills
    }

    skill_gaps = [
        skill
        for skill in skill_gaps
        if skill.lower()
        not in current_skills_lower
    ]


    # ==================================================
    # STEP 4: SKILLS TO LEARN = SKILL GAPS
    # ==================================================

    skills_to_learn = skill_gaps.copy()
        # Format skill names for professional display
    skill_display_names = {
        "rest api": "REST APIs",
        "rest apis": "REST APIs",
        "postman": "Postman",
        "api testing": "API Testing",
        "database management": "Database Management",
        "authorization": "Authorization",
        "communication": "Communication",
        "java": "Java",
        "spring boot": "Spring Boot",
        "spring": "Spring Framework",
        "spring security": "Spring Security",
        "unit testing": "Unit Testing"
    }

    current_skills = [
        skill_display_names.get(skill.lower(), skill)
        for skill in current_skills
    ]

    skill_gaps = [
        skill_display_names.get(skill.lower(), skill)
        for skill in skill_gaps
    ]

    skills_to_learn = [
        skill_display_names.get(skill.lower(), skill)
        for skill in skills_to_learn
    ]



    print(
        "AI CURRENT SKILLS:",
        current_skills
    )


    print(
        "AI SKILL GAPS:",
        skill_gaps
    )


    print(
        "AI SKILLS TO LEARN:",
        skills_to_learn
    )

    # Detect the target role from the selected job description.
    job_description_lower = (
        request.job_description or ""
    ).lower()

    role_rules = [
        ("electronics engineer", "Electronics Engineer"),
        ("embedded systems engineer", "Embedded Systems Engineer"),
        ("electrical engineer", "Electrical Engineer"),
        ("mechanical design engineer", "Mechanical Design Engineer"),
        ("mechanical engineer", "Mechanical Engineer"),
        ("civil site engineer", "Civil Site Engineer"),
        ("civil engineer", "Civil Engineer"),
        ("production engineer", "Production Engineer"),
        ("supply chain executive", "Supply Chain Executive"),
        ("accountant", "Accountant"),
        ("hr executive", "HR Executive"),
        ("human resources executive", "HR Executive"),
        ("digital marketing executive", "Digital Marketing Executive"),
        ("business development executive", "Business Development Executive"),
        ("business analyst", "Business Analyst"),
        ("data analyst", "Data Analyst"),
        ("data scientist", "Data Scientist"),
        ("machine learning engineer", "Machine Learning Engineer"),
        ("ai/ml engineer", "AI/ML Engineer"),
        ("frontend developer", "Frontend Developer"),
        ("front-end developer", "Frontend Developer"),
        ("node.js backend developer", "Node.js Backend Developer"),
        ("backend developer", "Backend Developer"),
        ("back-end developer", "Backend Developer"),
        ("java full stack", "Java Full Stack Developer"),
        ("junior full stack", "Junior Full Stack Developer"),
        ("full stack developer", "Full Stack Developer"),
        ("full-stack developer", "Full Stack Developer"),
        ("spring boot backend", "Spring Boot Backend Developer"),
        ("java developer", "Java Developer"),
        ("python developer", "Python Developer"),
        ("graduate software engineer", "Graduate Software Engineer"),
        ("software engineer", "Software Engineer"),
        ("software developer", "Software Developer"),
    ]

    recommended_job_role = None

    for keyword, role_name in role_rules:
        if keyword in job_description_lower:
            recommended_job_role = role_name
            break

    # Use the job title from the description if no rule matched.
    if not recommended_job_role:
        for line in (request.job_description or "").splitlines():
            line = line.strip()

            if line.lower().startswith(("job title:", "role:")):
                extracted_role = line.split(":", 1)[1].strip()

                if extracted_role:
                    recommended_job_role = extracted_role
                    break

    if not recommended_job_role:
        recommended_job_role = "Career Role Based on Job Description"


    # ==================================================
    # STEP 5: AI PROMPT
    # ==================================================

    prompt = f"""
You are an AI career guidance assistant for a
college placement preparation system.

Use only the information provided below.

RESUME:
{request.resume_text}

CURRENT SKILLS:
{", ".join(current_skills)}

SKILL GAPS:
{", ".join(skill_gaps)}

SKILLS TO LEARN:
{", ".join(skills_to_learn)}

JOB DESCRIPTION:
{request.job_description}

TARGET JOB ROLE:
{recommended_job_role}

IMPORTANT PERSONALIZATION RULES:
- In Section 1, use the exact target job role above.
- Never write "Role Based on Selected Job Description"
  when a target role has been identified.
- Use the supplied current skills and skill gaps to
  personalize the guidance.
- Do not invent skills, qualifications, or experience.
- Recommend projects relevant to the target job role.
- If no skill gaps are supplied, say so honestly and
  do not invent missing skills.

IMPORTANT RULES:

1. Current Skills are authoritative.
2. Skill Gaps are authoritative.
3. Skills to Learn are exactly the Skill Gaps.
4. Do not add technologies that are not in the supplied
   Current Skills or Skill Gaps.
5. Do not move a current skill into Skill Gaps.
6. Do not move a current skill into Skills to Learn.
7. Recommended projects may use only Current Skills
   and Skill Gaps.
8. Recommended projects must be realistic for a
   college student.
9. Recommend no more than 3 projects.
10. Do not recommend generic projects such as Weather App,
    Calculator, or To-Do App.
11. Do not invent completed projects.
12. Do not invent experience, certifications, awards,
    qualifications, or achievements.
13. Resume suggestions must be based on the actual
    resume information.
14. Resume suggestions must be concise and actionable.
15. Do not introduce Node.js, PostgreSQL, MongoDB,
    Angular, Docker, Cognos Analytics, or any other
    technology unless it appears in Current Skills
    or Skill Gaps.
16. If Spring Boot is a Skill Gap, describe it as
    something to learn rather than existing expertise.
17. If JavaScript is a Skill Gap, describe it as
    something to learn rather than existing expertise.
    18. Never claim that a recommended project has already been
    developed or completed. Describe projects as suggestions
    using "Build", "Create", or "Implement".
19. Recommend exactly 3 projects at most.
20. Do not invent current skills from the job description.
21. Do not claim that the student knows a skill unless it
    appears in the supplied Current Skills list.
22. Do not add extra sections or repeat the same skills.
23. If the resume does not provide enough information for
    a specific suggestion, give general advice without
    inventing personal details.

The final response must contain exactly these sections:

### 1. Recommended Job Role
### 2. Current Skills
### 3. Skill Gaps
### 4. Skills to Learn
### 5. Recommended Projects
### 6. Learning Roadmap
### 7. Resume Improvement Suggestions
### 8. PERSONALIZED CAREER ROADMAP

Keep the response concise.
"""


    # ==================================================
    # STEP 6: CALL OLLAMA
    # ==================================================

    payload = {
        "model": "qwen2.5:1.5b",
        "messages": [
            {
                "role": "user",
                "content": prompt
            }
        ],
        "stream": False
    }


    response = requests.post(
        "http://127.0.0.1:11434/api/chat",
        json=payload,
        timeout=300
    )


    response.raise_for_status()


    result = response.json()


    guidance = result[
        "message"
    ][
        "content"
    ]


        # ==================================================
    # STEP 7: CONTROLLED PROJECTS
    # ==================================================

    recommended_projects = [
        "### 5. Recommended Projects",
        "",
        "Build these projects as you develop your skills. "
        "These are suggestions, not completed projects.",
        ""
    ]

    current_skills_lower = {
        skill.lower() for skill in current_skills
    }

    available_skills = ", ".join(current_skills) or "No verified skills provided"
    learning_skills = ", ".join(skills_to_learn) or "No specific skill gaps provided"

    role_lower = (
        recommended_job_role or ""
    ).strip().lower()

    if "embedded" in role_lower:
        project_ideas = [
            (
                "Microcontroller-Based Sensor Monitoring",
                "Build a prototype that collects sensor readings "
                "through a microcontroller and displays the results."
            ),
            (
                "Embedded Data Logger",
                "Create a system that records sensor measurements "
                "over time and supports reviewing collected data."
            ),
            (
                "Embedded Device Testing Record",
                "Develop a structured way to record device tests, "
                "observed results, and troubleshooting notes."
            )
        ]

    elif "electronics" in role_lower:
        project_ideas = [
            (
                "Electronic Circuit Design and Testing",
                "Design a basic electronic circuit, document its "
                "components, and compare expected with measured results."
            ),
            (
                "PCB Design Documentation Project",
                "Create a circuit schematic and PCB layout, then "
                "document component selection and design decisions."
            ),
            (
                "Electronic Component Testing Log",
                "Build a record of component specifications, test "
                "measurements, and troubleshooting observations."
            )
        ]

    elif "electrical" in role_lower:
        project_ideas = [
            (
                "Electrical Load Monitoring",
                "Record electrical load measurements and summarize "
                "consumption patterns using tables and charts."
            ),
            (
                "Electrical Equipment Maintenance Tracker",
                "Track equipment inspections, maintenance dates, "
                "faults, and corrective actions."
            ),
            (
                "Basic Power System Analysis",
                "Document a basic power-system model and analyze "
                "voltage, current, and calculated power values."
            )
        ]

    elif "mechanical" in role_lower:
        project_ideas = [
            (
                "Mechanical Component CAD Portfolio",
                "Create and document 3D models of mechanical "
                "components, including dimensions and design choices."
            ),
            (
                "Machine Maintenance Tracker",
                "Track machine inspections, maintenance schedules, "
                "fault reports, and repair history."
            ),
            (
                "Mechanical Design Comparison",
                "Compare alternative component designs using "
                "dimensions, material properties, and design criteria."
            )
        ]

    elif "civil" in role_lower:
        project_ideas = [
            (
                "Construction Progress Tracker",
                "Track construction activities, completion status, "
                "materials, and project milestones."
            ),
            (
                "Building Quantity Estimation",
                "Prepare a sample quantity estimate for a building "
                "using documented dimensions and calculations."
            ),
            (
                "Site Inspection Report System",
                "Organize site inspection records, observed issues, "
                "safety checks, and corrective actions."
            )
        ]

    elif "data analyst" in role_lower or "business analyst" in role_lower:
        project_ideas = [
            (
                "Business Data Analysis Dashboard",
                "Analyze a public or sample dataset and present "
                "important trends and findings using charts."
            ),
            (
                "Sales Performance Analysis",
                "Study sample sales records to compare products, "
                "regions, and monthly performance."
            ),
            (
                "Data Cleaning and Reporting Project",
                "Clean a sample dataset, document data-quality issues, "
                "and prepare a clear summary report."
            )
        ]

    elif "java" in role_lower or "backend" in role_lower:
        project_ideas = [
            (
                "REST API for Asset Management",
                "Build a backend service to create, view, update, "
                "and delete asset records."
            ),
            (
                "Employee Leave Management API",
                "Create a service to manage leave requests, approval "
                "status, and employee records."
            ),
            (
                "Database-Backed Service Application",
                "Build a backend application with persistent records, "
                "input validation, and error handling."
            )
        ]

    elif (
        "full stack" in role_lower
        or "web developer" in role_lower
        or "software developer" in role_lower
    ):
        project_ideas = [
            (
                "Job Application Tracking Portal",
                "Build a web application to track job applications, "
                "application status, and interview dates."
            ),
            (
                "Personal Portfolio and Project Showcase",
                "Create a responsive portfolio that presents projects, "
                "technical skills, and contact information."
            ),
            (
                "Service Request Management System",
                "Build an application for submitting service requests, "
                "tracking progress, and managing request records."
            )
        ]

    elif "human resources" in role_lower or "hr " in role_lower or role_lower == "hr":
        project_ideas = [
            (
                "Recruitment Pipeline Tracker",
                "Track candidate applications, recruitment stages, "
                "and interview scheduling."
            ),
            (
                "Employee Onboarding Checklist",
                "Organize onboarding tasks, completion status, "
                "and required documentation."
            ),
            (
                "Training and Attendance Report",
                "Maintain sample training attendance records and "
                "summarize participation."
            )
        ]

    elif "marketing" in role_lower:
        project_ideas = [
            (
                "Marketing Campaign Performance Report",
                "Analyze sample campaign data and summarize reach, "
                "engagement, conversions, and costs."
            ),
            (
                "Content Calendar Planner",
                "Organize planned content, publication dates, "
                "channels, and publishing status."
            ),
            (
                "Customer Feedback Analysis",
                "Categorize sample customer feedback and identify "
                "frequent themes and improvement opportunities."
            )
        ]

    elif "accountant" in role_lower or "accounting" in role_lower:
        project_ideas = [
            (
                "Expense and Income Register",
                "Organize sample income and expense transactions "
                "and produce monthly summaries."
            ),
            (
                "Invoice and Payment Tracker",
                "Track sample invoices, due dates, payment statuses, "
                "and outstanding balances."
            ),
            (
                "Basic Financial Reporting Workbook",
                "Prepare sample financial summaries and document "
                "the calculations used in each report."
            )
        ]

    elif "supply chain" in role_lower:
        project_ideas = [
            (
                "Inventory and Reorder Tracker",
                "Track stock levels, product movements, and "
                "items that need replenishment."
            ),
            (
                "Order Fulfilment Dashboard",
                "Track sample orders from placement to delivery "
                "and summarize delays and completion rates."
            ),
            (
                "Supplier Performance Report",
                "Compare sample suppliers using delivery timelines, "
                "order accuracy, and recorded costs."
            )
        ]

    else:
        project_ideas = [
            (
                f"{recommended_job_role} Practical Portfolio Project",
                f"Complete a practical project related to "
                f"{recommended_job_role}, documenting the task, "
                "approach, results, and lessons learned."
            ),
            (
                f"{recommended_job_role} Workflow Tracker",
                f"Create a structured way to track routine tasks, "
                f"progress, and outcomes relevant to {recommended_job_role}."
            ),
            (
                f"{recommended_job_role} Case Study",
                f"Analyze a realistic example related to "
                f"{recommended_job_role} and present your approach "
                "and recommendations."
            )
        ]

    for index, (project_name, description) in enumerate(
        project_ideas, start=1
    ):
        recommended_projects.extend([
            f"#### Project {index}: {project_name}",
            "",
            f"**Description**: {description}",
            "",
            f"- **Verified Current Skills**: {available_skills}",
            f"- **Skills to Learn**: {learning_skills}",
            ""
        ])
       # ==================================================
    # STEP 8: CONTROLLED LEARNING ROADMAP
    # ==================================================

    learning_roadmap = [
        "### 6. Learning Roadmap",
        ""
    ]

    if skills_to_learn:
        for index, skill in enumerate(skills_to_learn, start=1):
            learning_roadmap.extend([
                f"{index}. **Learn {skill}**",
                f"   - Study the fundamentals of {skill}.",
                f"   - Practise {skill} with a small, relevant exercise.",
                f"   - Apply {skill} in a project when ready.",
                ""
            ])
    else:
        learning_roadmap.extend([
            "No specific skill gaps were identified.",
            "Continue practising your current skills and build projects.",
            ""
        ])

    learning_roadmap.extend([
        "Next, build a project using your verified current skills.",
        "Practise aptitude and problem-solving regularly.",
        "Review your progress and update your learning plan.",
        ""
    ])

    # ==================================================
    # STEP 9: CONTROLLED RESUME SUGGESTIONS
    # ==================================================

    resume_suggestions = [

        "### 7. Resume Improvement Suggestions",
        "",

        f"1. **Improve the Professional Summary**: Clearly target the {recommended_job_role} role and highlight your strongest actual technologies.",

        "2. **Keep Technical Skills Accurate**: List only technologies that are actually present in your resume.",

        "3. **Strengthen Project Descriptions**: Clearly explain your contribution, technologies used, key features, and results.",

        "4. **Keep Education and Certifications Accurate**: Do not add qualifications, experience, or certifications that you have not completed.",

        "5. **Add Professional Profile Links**: Include GitHub and LinkedIn links if they are available and relevant.",

                "6. **Tailor the Resume**: Highlight verified skills relevant to the target job role, and identify skill gaps separately as areas for improvement.",

        ""
    ]


       # ==================================================
    # STEP 10: CONTROLLED CAREER ROADMAP
    # ==================================================

    career_roadmap = [
        "### 8. PERSONALIZED CAREER ROADMAP",
        "",
        "1. **Strengthen Verified Skills**",
        "   - Continue practising: "
        + (", ".join(current_skills) if current_skills else "your existing skills"),
        "   - Build practical examples using these skills.",
        ""
    ]

    if skills_to_learn:
        career_roadmap.extend([
            "2. **Address Skill Gaps**",
            "   - Prioritize learning: " + ", ".join(skills_to_learn),
            "   - Practise each skill and apply it in a suitable project.",
            ""
        ])
    else:
        career_roadmap.extend([
            "2. **Continue Skill Development**",
            "   - Explore more advanced applications of your current skills.",
            ""
        ])

    career_roadmap.extend([
        "3. **Build and Document Projects**",
        "   - Document only projects you have actually completed.",
        "   - Record your own contribution and technologies used.",
        "",
        "4. **Prepare for Placements**",
        "   - Practise aptitude, problem-solving, and technical questions.",
        "   - Review your progress regularly and update your resume accurately.",
        ""
    ])

    # ==================================================
    # STEP 11: BUILD FINAL RESPONSE
    # ==================================================

    final_guidance = [
        "### 1. Recommended Job Role",
        "",
        recommended_job_role,
        "",
        "### 2. Current Skills",
        ""
    ]


    # Current Skills

    for skill in current_skills:

        final_guidance.append(
            f"- {skill}"
        )


    final_guidance.extend([

        "",
        "### 3. Skill Gaps",
        ""
    ])


    # Skill Gaps

    for skill in skill_gaps:

        final_guidance.append(
            f"- {skill}"
        )


    final_guidance.extend([

        "",
        "### 4. Skills to Learn",
        ""
    ])


    # Skills to Learn

    for skill in skills_to_learn:

        final_guidance.append(
            f"- {skill}"
        )


    final_guidance.append("")


    # Recommended Projects

    final_guidance.extend(
        recommended_projects
    )


    # Learning Roadmap

    final_guidance.extend(
        learning_roadmap
    )


    # Resume Suggestions

    final_guidance.extend(
        resume_suggestions
    )


    # Career Roadmap

    final_guidance.extend(
        career_roadmap
    )


    # ==================================================
    # STEP 12: FINAL RESPONSE
    # ==================================================

    return {
        "guidance": "\n".join(final_guidance)
    }