-- CareerCompass - Seed Data for Job Postings (PostgreSQL)
-- This will add 20 diverse job postings

INSERT INTO jobs (title, company, description, location, salary_range, job_type, required_skills, experience_required, status, created_at) VALUES

-- Frontend Roles
('Senior React Developer', 'TechCorp Solutions', 'Join our frontend team to build cutting-edge web applications using React, TypeScript, and modern JavaScript frameworks. You will work on scalable, high-performance applications serving millions of users.', 'San Francisco, CA', '$120,000 - $160,000', 'FULL_TIME', 'React, TypeScript, JavaScript, Redux, CSS, HTML, REST API, Git', 5, 'ACTIVE', NOW()),

('Vue.js Frontend Engineer', 'StartupHub Inc', 'We are looking for a passionate Vue.js developer to help us build our next-generation SaaS platform. Experience with Vue 3, Composition API, and modern build tools required.', 'Remote', '$90,000 - $130,000', 'REMOTE', 'Vue.js, JavaScript, Vuex, HTML, CSS, Webpack, Git, REST API', 3, 'ACTIVE', NOW()),

('Junior Frontend Developer', 'WebWorks Agency', 'Entry-level position perfect for recent graduates or bootcamp alumni. Learn from experienced mentors while building responsive websites and web applications using HTML, CSS, and JavaScript.', 'Austin, TX', '$60,000 - $80,000', 'FULL_TIME', 'HTML, CSS, JavaScript, Bootstrap, Git, Responsive Design', 0, 'ACTIVE', NOW()),

-- Backend Roles
('Java Spring Boot Developer', 'Enterprise Systems LLC', 'Develop and maintain microservices architecture using Java Spring Boot. Work with cloud technologies, Docker, and Kubernetes. Strong OOP and design patterns knowledge required.', 'New York, NY', '$110,000 - $150,000', 'FULL_TIME', 'Java, Spring Boot, Microservices, Docker, Kubernetes, PostgreSQL, REST API, Git', 4, 'ACTIVE', NOW()),

('Python Backend Engineer', 'DataFlow Technologies', 'Build scalable backend systems and APIs using Python, Django, and FastAPI. Work with large-scale data processing pipelines and cloud infrastructure.', 'Seattle, WA', '$105,000 - $145,000', 'FULL_TIME', 'Python, Django, FastAPI, PostgreSQL, Redis, AWS, Docker, Git', 3, 'ACTIVE', NOW()),

('Node.js API Developer', 'CloudFirst Solutions', 'Remote-first company seeking Node.js developer to build RESTful APIs and real-time systems. Experience with Express, MongoDB, and WebSockets preferred.', 'Remote', '$95,000 - $135,000', 'REMOTE', 'Node.js, Express, MongoDB, JavaScript, REST API, WebSocket, Git, Docker', 3, 'ACTIVE', NOW()),

-- Full Stack Roles
('Full Stack Developer (MERN)', 'InnovateTech', 'Join our agile team to build full-stack applications using MongoDB, Express, React, and Node.js. Opportunity to work on interesting projects from conception to deployment.', 'Boston, MA', '$100,000 - $140,000', 'FULL_TIME', 'React, Node.js, Express, MongoDB, JavaScript, TypeScript, REST API, Git, AWS', 3, 'ACTIVE', NOW()),

('Full Stack Engineer (Java/Angular)', 'FinTech Pro', 'Work on financial technology applications using Java backend and Angular frontend. Experience with banking systems is a plus. Hybrid work model available.', 'Chicago, IL', '$115,000 - $155,000', 'HYBRID', 'Java, Spring Boot, Angular, TypeScript, PostgreSQL, REST API, Git, Jenkins', 4, 'ACTIVE', NOW()),

('Junior Full Stack Developer', 'GrowthLab', 'Perfect for developers looking to grow their career! Work with mentors on full-stack projects using modern technologies. Training provided for the right candidate.', 'Denver, CO', '$65,000 - $85,000', 'FULL_TIME', 'JavaScript, React, Node.js, SQL, HTML, CSS, Git', 1, 'ACTIVE', NOW()),

-- DevOps & Cloud
('DevOps Engineer', 'CloudScale Systems', 'Manage CI/CD pipelines, cloud infrastructure, and container orchestration. Experience with AWS, Docker, Kubernetes, and Infrastructure as Code required.', 'Remote', '$120,000 - $160,000', 'REMOTE', 'AWS, Docker, Kubernetes, Terraform, Jenkins, Python, Bash, Git, CI/CD', 4, 'ACTIVE', NOW()),

('Cloud Solutions Architect', 'MegaCorp Industries', 'Design and implement cloud solutions on AWS/Azure. Lead cloud migration projects and mentor junior team members. Certifications preferred.', 'Los Angeles, CA', '$140,000 - $180,000', 'FULL_TIME', 'AWS, Azure, Terraform, Kubernetes, Docker, Python, Microservices, Architecture Design', 6, 'ACTIVE', NOW()),

-- Mobile Development
('iOS Developer (Swift)', 'AppMakers Studio', 'Build beautiful iOS applications using Swift and SwiftUI. Work on consumer-facing apps with millions of downloads. Remote-friendly team culture.', 'Remote', '$100,000 - $145,000', 'REMOTE', 'Swift, SwiftUI, iOS, Xcode, Git, REST API, Core Data', 3, 'ACTIVE', NOW()),

('React Native Developer', 'MobileTech Solutions', 'Develop cross-platform mobile applications using React Native. Experience with both iOS and Android deployment. Fast-paced startup environment.', 'San Diego, CA', '$95,000 - $130,000', 'FULL_TIME', 'React Native, JavaScript, TypeScript, iOS, Android, Redux, Git, REST API', 2, 'ACTIVE', NOW()),

-- Data & AI
('Data Engineer', 'BigData Analytics', 'Build and maintain data pipelines, ETL processes, and data warehouses. Work with large-scale distributed systems and modern data stack.', 'Atlanta, GA', '$110,000 - $150,000', 'FULL_TIME', 'Python, Spark, Airflow, SQL, AWS, Kafka, ETL, Data Warehousing, Git', 4, 'ACTIVE', NOW()),

('Machine Learning Engineer', 'AI Innovations Lab', 'Develop and deploy machine learning models for production systems. Experience with TensorFlow, PyTorch, and MLOps practices required.', 'San Francisco, CA', '$130,000 - $175,000', 'FULL_TIME', 'Python, TensorFlow, PyTorch, Scikit-learn, ML, Deep Learning, Docker, Kubernetes, Git', 4, 'ACTIVE', NOW()),

-- UI/UX & Design
('UI/UX Designer with Frontend Skills', 'DesignFirst Co', 'Hybrid role combining design and frontend development. Create beautiful user interfaces and implement them using HTML, CSS, and JavaScript frameworks.', 'Portland, OR', '$85,000 - $120,000', 'HYBRID', 'Figma, Adobe XD, HTML, CSS, JavaScript, React, UI/UX Design, Responsive Design', 3, 'ACTIVE', NOW()),

-- Database & Systems
('Database Administrator (PostgreSQL)', 'DataSafe Corp', 'Manage and optimize PostgreSQL databases at scale. Implement backup strategies, performance tuning, and high availability solutions.', 'Dallas, TX', '$95,000 - $130,000', 'FULL_TIME', 'PostgreSQL, SQL, Database Administration, Performance Tuning, Linux, Backup & Recovery', 4, 'ACTIVE', NOW()),

-- QA & Testing
('QA Automation Engineer', 'QualityFirst Software', 'Build automated test frameworks and ensure software quality. Experience with Selenium, Cypress, or similar tools. Work closely with development teams.', 'Remote', '$85,000 - $115,000', 'REMOTE', 'Selenium, Cypress, JavaScript, Python, Test Automation, CI/CD, Git, REST API', 3, 'ACTIVE', NOW()),

-- Security
('Security Engineer', 'SecureNet Solutions', 'Implement security best practices, conduct security audits, and protect our infrastructure. Experience with penetration testing and security tools required.', 'Washington, DC', '$115,000 - $155,000', 'FULL_TIME', 'Cybersecurity, Penetration Testing, Network Security, Python, Linux, Security Tools, OWASP', 4, 'ACTIVE', NOW()),

-- Product & Tech Lead
('Technical Lead (Full Stack)', 'ProductHub Technologies', 'Lead a team of developers building our flagship product. Hands-on role requiring strong technical skills and leadership experience. Competitive compensation package.', 'New York, NY', '$150,000 - $190,000', 'HYBRID', 'JavaScript, React, Node.js, Python, System Design, Leadership, Agile, Architecture, Git', 7, 'ACTIVE', NOW());

-- Verify insertion
SELECT COUNT(*) as total_jobs FROM jobs;
