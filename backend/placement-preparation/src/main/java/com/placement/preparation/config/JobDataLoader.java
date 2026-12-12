package com.placement.preparation.config;

import com.placement.preparation.entity.Job;
import com.placement.preparation.repository.JobRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JobDataLoader {

    @Bean
    CommandLineRunner loadJobs(JobRepository jobRepository) {
        return args -> {


            // 1. Java Backend Developer - Bengaluru
            saveJobIfMissing(jobRepository, new Job(
                "Java Backend Developer",
                "Infosys",
                "Bengaluru, Karnataka, India",
                "Develop backend applications using Java, Spring Boot, REST APIs and SQL. Work with databases, debugging, testing and software development practices.",
                "Java, Spring Boot, REST APIs, SQL, MySQL, Git, OOP, Data Structures",
                "https://career.infosys.com/",
                "Infosys Careers"
            ));

            // 2. Java Full Stack Developer - Pune
            saveJobIfMissing(jobRepository, new Job(
                "Java Full Stack Developer",
                "Wipro",
                "Pune, Maharashtra, India",
                "Develop full stack applications using Java, Spring Boot, ReactJS, JavaScript, HTML, CSS, SQL and Git.",
                "Java, Spring Boot, ReactJS, JavaScript, HTML5, CSS3, SQL, Git, REST APIs",
                "https://careers.wipro.com/",
                "Wipro Careers"
            ));

            // 3. Software Engineer - Hyderabad
            saveJobIfMissing(jobRepository, new Job(
                "Software Engineer",
                "Accenture",
                "Hyderabad, Telangana, India",
                "Design, develop and test software applications using programming fundamentals, Java, SQL, APIs and modern software engineering practices.",
                "Java, SQL, REST APIs, Git, OOP, Data Structures, Algorithms",
                "https://www.accenture.com/in-en/careers",
                "Accenture Careers"
            ));

            // 4. Java Developer - Chennai
            saveJobIfMissing(jobRepository, new Job(
                "Java Developer",
                "Cognizant",
                "Chennai, Tamil Nadu, India",
                "Design and implement enterprise applications using Java and Spring Boot. Work with SQL, MySQL, APIs and object-oriented programming.",
                "Java, Spring Boot, SQL, MySQL, REST APIs, OOP, Data Structures",
                "https://careers.cognizant.com/india-en/",
                "Cognizant Careers"
            ));

            // 5. Java Microservices Developer - Noida
            saveJobIfMissing(jobRepository, new Job(
                "Java Microservices Developer",
                "HCLTech",
                "Noida, Uttar Pradesh, India",
                "Build scalable backend services using Java, Spring Boot and microservices. Develop APIs and integrate enterprise applications.",
                "Java, Spring Boot, Microservices, REST APIs, SQL, Docker, Git, OOP",
                "https://www.hcltech.com/careers",
                "HCLTech Careers"
            ));

            // 6. Frontend Developer - Bengaluru
            saveJobIfMissing(jobRepository, new Job(
                "Frontend Developer",
                "TCS",
                "Bengaluru, Karnataka, India",
                "Build responsive web applications using HTML, CSS, JavaScript and React. Work with APIs, Git and modern frontend development practices.",
                "HTML5, CSS3, JavaScript, ReactJS, REST APIs, Git, UI Development",
                "https://www.tcs.com/careers",
                "TCS Careers"
            ));

            // 7. React Developer - Hyderabad
            saveJobIfMissing(jobRepository, new Job(
                "React.js Developer",
                "Tech Mahindra",
                "Hyderabad, Telangana, India",
                "Develop interactive web applications using React.js and JavaScript. Integrate REST APIs and build reusable frontend components.",
                "React.js, JavaScript, HTML5, CSS3, REST APIs, Git, TypeScript",
                "https://careers.techmahindra.com/",
                "Tech Mahindra Careers"
            ));

            // 8. Python Developer - Pune
            saveJobIfMissing(jobRepository, new Job(
                "Python Developer",
                "Capgemini",
                "Pune, Maharashtra, India",
                "Develop Python applications and backend services. Work with APIs, SQL databases, Git and software testing.",
                "Python, SQL, REST APIs, Git, OOP, Data Structures",
                "https://www.capgemini.com/in-en/careers/",
                "Capgemini Careers"
            ));

            // 9. Data Analyst - Mumbai
            saveJobIfMissing(jobRepository, new Job(
                "Data Analyst",
                "Deloitte",
                "Mumbai, Maharashtra, India",
                "Analyze business data and create meaningful reports. Work with SQL, Python, Excel and data visualization techniques.",
                "Python, SQL, Excel, Data Analysis, Statistics, Power BI",
                "https://www.deloitte.com/in/en/careers.html",
                "Deloitte Careers"
            ));

            // 10. Machine Learning Engineer - Bengaluru
            saveJobIfMissing(jobRepository, new Job(
                "Machine Learning Engineer",
                "IBM",
                "Bengaluru, Karnataka, India",
                "Develop machine learning solutions using Python and machine learning libraries. Work with data preprocessing, model development and evaluation.",
                "Python, Machine Learning, Pandas, NumPy, Scikit-learn, SQL, Statistics",
                "https://www.ibm.com/careers",
                "IBM Careers"
            ));

            // 11. AI/ML Engineer - Hyderabad
            saveJobIfMissing(jobRepository, new Job(
                "AI/ML Engineer",
                "LTIMindtree",
                "Hyderabad, Telangana, India",
                "Develop AI and machine learning applications using Python, NLP and machine learning techniques.",
                "Python, Machine Learning, NLP, Pandas, NumPy, Scikit-learn, SQL",
                "https://www.ltimindtree.com/careers/",
                "LTIMindtree Careers"
            ));

            // 12. Data Scientist - Gurugram
            saveJobIfMissing(jobRepository, new Job(
                "Data Scientist",
                "EY",
                "Gurugram, Haryana, India",
                "Analyze large datasets and develop predictive models using Python, machine learning and statistical techniques.",
                "Python, Machine Learning, Statistics, Pandas, NumPy, SQL, Data Analysis",
                "https://www.ey.com/en_in/careers",
                "EY Careers"
            ));

            // 13. Node.js Backend Developer - Bengaluru
            saveJobIfMissing(jobRepository, new Job(
                "Node.js Backend Developer",
                "Mphasis",
                "Bengaluru, Karnataka, India",
                "Develop scalable backend services using Node.js and Express. Build REST APIs, work with databases and integrate frontend applications.",
                "Node.js, Express.js, JavaScript, REST APIs, MongoDB, SQL, Git",
                "https://www.mphasis.com/home/careers.html",
                "Mphasis Careers"
            ));

            // 14. Full Stack Developer - Hyderabad
            saveJobIfMissing(jobRepository, new Job(
                "Full Stack Developer",
                "Persistent Systems",
                "Hyderabad, Telangana, India",
                "Develop full stack web applications using JavaScript, React, Node.js, REST APIs and databases.",
                "JavaScript, ReactJS, Node.js, Express.js, REST APIs, SQL, MongoDB, Git",
                "https://www.persistent.com/careers/",
                "Persistent Systems Careers"
            ));

            // 15. Cloud Engineer - Bengaluru
            saveJobIfMissing(jobRepository, new Job(
                "Cloud Engineer",
                "Oracle",
                "Bengaluru, Karnataka, India",
                "Work with cloud infrastructure, application deployment and cloud-based services. Support scalable and secure cloud environments.",
                "Cloud, AWS, Azure, Linux, Docker, Kubernetes, Git, Networking",
                "https://www.oracle.com/in/careers/",
                "Oracle Careers"
            ));

            // 16. DevOps Engineer - Pune
            saveJobIfMissing(jobRepository, new Job(
                "DevOps Engineer",
                "Coforge",
                "Pune, Maharashtra, India",
                "Automate software delivery and infrastructure processes using CI/CD, Docker, Kubernetes and cloud platforms.",
                "DevOps, Docker, Kubernetes, CI/CD, AWS, Linux, Git, Jenkins",
                "https://www.coforge.com/careers",
                "Coforge Careers"
            ));

            // 17. Software Developer - Kolkata
            saveJobIfMissing(jobRepository, new Job(
                "Software Developer",
                "Cognizant",
                "Kolkata, West Bengal, India",
                "Develop and maintain software applications using programming fundamentals, Java, SQL and software engineering practices.",
                "Java, SQL, OOP, Data Structures, Algorithms, Git",
                "https://careers.cognizant.com/india-en/",
                "Cognizant Careers"
            ));

            // 18. Associate Software Engineer - Coimbatore
            saveJobIfMissing(jobRepository, new Job(
                "Associate Software Engineer",
                "Zoho",
                "Coimbatore, Tamil Nadu, India",
                "Develop software applications and solve programming problems using Java, Python or related technologies.",
                "Java, Python, OOP, Data Structures, Algorithms, SQL",
                "https://www.zoho.com/careers/",
                "Zoho Careers"
            ));

            // 19. Python Data Engineer - Chennai
            saveJobIfMissing(jobRepository, new Job(
                "Python Data Engineer",
                "Freshworks",
                "Chennai, Tamil Nadu, India",
                "Develop data processing applications using Python and SQL. Work with APIs, databases and data engineering workflows.",
                "Python, SQL, REST APIs, Git, Data Structures, ETL",
                "https://www.freshworks.com/company/careers/",
                "Freshworks Careers"
            ));

            // 20. Graduate Software Engineer - Bengaluru
            saveJobIfMissing(jobRepository, new Job(
                "Graduate Software Engineer",
                "Myntra",
                "Bengaluru, Karnataka, India",
                "Work on software development projects involving programming, databases, APIs and problem solving.",
                "Java, Python, SQL, OOP, Data Structures, Algorithms, Git",
                "https://careers.myntra.com/",
                "Myntra Careers"
            ));
            // Non-CSE sample catalog entries

saveJobIfMissing(jobRepository, new Job(
    "Electronics Engineer",
    "Tata Elxsi",
    "Bengaluru, Karnataka, India",
    "Assist in electronic circuit design, testing, embedded systems development, PCB validation and hardware troubleshooting.",
    "Electronics, Analog Electronics, Digital Electronics, Circuit Analysis, PCB Design, Embedded Systems, Microcontrollers, Circuit Testing, Documentation",
    "https://www.tataelxsi.com/careers",
    "Tata Elxsi Careers"
));

saveJobIfMissing(jobRepository, new Job(
    "Embedded Systems Engineer",
    "Bosch Group",
    "Bengaluru, Karnataka, India",
    "Support embedded software and hardware integration, microcontroller programming, firmware testing and electronic system validation.",
    "Embedded Systems, C, C++, Microcontrollers, Firmware, Electronics, Hardware Debugging, Testing",
    "https://www.bosch.in/careers/",
    "Bosch Careers"
));

saveJobIfMissing(jobRepository, new Job(
    "Electrical Engineer",
    "Siemens",
    "Chennai, Tamil Nadu, India",
    "Assist with electrical systems, control panels, electrical measurements, equipment testing and industrial maintenance.",
    "Electrical Engineering, Electrical Circuits, Electrical Machines, Power Systems, Electrical Measurements, Control Systems, PLC, Troubleshooting, Safety",
    "https://www.siemens.com/in/en/company/jobs.html",
    "Siemens Careers"
));

saveJobIfMissing(jobRepository, new Job(
    "Mechanical Design Engineer",
    "Bosch Group",
    "Coimbatore, Tamil Nadu, India",
    "Support mechanical component design, engineering drawings, CAD modelling, prototype validation and manufacturing documentation.",
    "Mechanical Engineering, Engineering Drawing, CAD, Machine Design, Manufacturing Processes, SolidWorks, Materials Science, GD&T, Quality Control",
    "https://www.bosch.in/careers/",
    "Bosch Careers"
));

saveJobIfMissing(jobRepository, new Job(
    "Production Engineer",
    "Ashok Leyland",
    "Chennai, Tamil Nadu, India",
    "Support production planning, manufacturing operations, quality inspection, equipment maintenance and process improvement.",
    "Production Engineering, Manufacturing Processes, Quality Control, Production Planning, Industrial Engineering, Troubleshooting, Safety, Documentation",
    "https://www.ashokleyland.com/en/careers",
    "Ashok Leyland Careers"
));

saveJobIfMissing(jobRepository, new Job(
    "Civil Site Engineer",
    "Larsen & Toubro",
    "Chennai, Tamil Nadu, India",
    "Support construction site activities, drawing interpretation, quality inspection, quantity estimation and project progress reporting.",
    "Civil Engineering, Construction Methods, Building Materials, Engineering Drawing, Structural Analysis, Surveying, Quantity Estimation, Site Supervision, Construction Safety",
    "https://www.larsentoubro.com/careers/",
    "L&T Careers"
));

saveJobIfMissing(jobRepository, new Job(
    "Accountant",
    "Deloitte",
    "Hyderabad, Telangana, India",
    "Assist with accounting records, account reconciliation, invoices, financial reports, expense statements and documentation.",
    "Accounting, General Ledger, Accounts Payable, Accounts Receivable, Bank Reconciliation, Financial Reporting, Excel, Attention to Detail",
    "https://www.deloitte.com/in/en/careers.html",
    "Deloitte Careers"
));

saveJobIfMissing(jobRepository, new Job(
    "HR Executive",
    "TCS",
    "Chennai, Tamil Nadu, India",
    "Support recruitment coordination, interview scheduling, onboarding, employee records and HR reporting.",
    "Human Resources, Recruitment, Talent Acquisition, Interview Scheduling, Employee Engagement, Onboarding, Excel, Communication",
    "https://www.tcs.com/careers",
    "TCS Careers"
));

saveJobIfMissing(jobRepository, new Job(
    "Digital Marketing Executive",
    "Freshworks",
    "Chennai, Tamil Nadu, India",
    "Support digital marketing campaigns, keyword research, content creation, social media activities and marketing performance reporting.",
    "Digital Marketing, SEO, Social Media Marketing, Content Writing, Keyword Research, Google Analytics, Google Ads, Campaign Management",
    "https://www.freshworks.com/company/careers/",
    "Freshworks Careers"
));

saveJobIfMissing(jobRepository, new Job(
    "Supply Chain Executive",
    "TVS Supply Chain Solutions",
    "Chennai, Tamil Nadu, India",
    "Support procurement coordination, inventory control, logistics operations, supplier communication and delivery reporting.",
    "Supply Chain Management, Inventory Management, Procurement, Logistics, Excel, Operations Management, Reporting, Communication",
    "https://www.tvsscs.com/careers/",
    "TVS Supply Chain Solutions Careers"
));

            System.out.println("India-wide job catalog inserted successfully.");
        };
    }
    private void saveJobIfMissing(
        JobRepository jobRepository,
        Job candidate) {

    boolean exists = jobRepository.findAll()
            .stream()
            .anyMatch(existing ->
                    existing.getJobTitle() != null
                    && candidate.getJobTitle() != null
                    && existing.getCompany() != null
                    && candidate.getCompany() != null
                    && existing.getJobTitle()
                            .equalsIgnoreCase(candidate.getJobTitle())
                    && existing.getCompany()
                            .equalsIgnoreCase(candidate.getCompany())
            );

    if (!exists) {
        jobRepository.save(candidate);

        System.out.println(
                "Added job: "
                + candidate.getJobTitle()
                + " - "
                + candidate.getCompany()
        );
    }
}
}