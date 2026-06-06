# 🤖 AI Resume Analyzer

An intelligent resume analysis web application built with **Spring Boot** and **Claude AI** (Anthropic). Upload any resume (PDF, DOCX, TXT), optionally paste a job description, and get a detailed AI-powered analysis with a score, skill gaps, and actionable recommendations.

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen?style=flat-square)
![Claude AI](https://img.shields.io/badge/Claude-claude--sonnet--4-blue?style=flat-square)
![License](https://img.shields.io/badge/license-MIT-lightgrey?style=flat-square)

---

## ✨ Features

- 📄 **Multi-format support** — Upload PDF, DOCX, or TXT resumes
- 🎯 **Job-targeted analysis** — Paste a job description for tailored feedback
- 📊 **Scored feedback** — 0–100 score with visual ring indicator
- 🔍 **Skill match breakdown** — See keyword alignment with progress bars
- ⚠️ **Gap detection** — Identifies missing elements with specific fixes
- 💡 **Top recommendations** — Prioritized, actionable improvement steps
- 🗂️ **History page** — All past analyses stored in the database
- 🌙 **Clean UI** — Responsive Thymeleaf frontend with drag-and-drop

---

## 🏗️ Architecture

```
AI-Resume-Analyzer/
├── controller/
│   ├── ResumeController.java     ← REST API: POST /api/analyze, GET /api/history
│   └── PageController.java       ← Serves Thymeleaf pages
├── service/
│   ├── ResumeAnalysisService.java ← Orchestrates parse → analyze → save
│   └── ClaudeApiService.java      ← Anthropic API integration
├── repository/
│   └── AnalysisResultRepository.java ← JPA repository
├── model/
│   └── AnalysisResult.java        ← JPA entity
├── dto/
│   ├── AnalysisRequest.java
│   └── AnalysisResponse.java      ← Structured Claude output
├── config/
│   ├── AnthropicConfig.java       ← API key + model config
│   └── AppConfig.java             ← Spring beans
└── util/
    └── ResumeParserUtil.java      ← PDF/DOCX/TXT text extraction
```

---

## 🚀 Getting Started

### Prerequisites

- Java 21+
- Maven 3.9+
- An Anthropic API key — [get one here](https://console.anthropic.com/)

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/AI-Resume-Analyzer.git
cd AI-Resume-Analyzer
```

### 2. Set your Anthropic API key

**Option A — Environment variable (recommended):**
```bash
export ANTHROPIC_API_KEY=sk-ant-your-key-here
```

**Option B — Edit `application.properties`:**
```properties
anthropic.api-key=sk-ant-your-key-here
```

### 3. Run the application

```bash
mvn spring-boot:run
```

The app will start at **http://localhost:8080**

### 4. Open in browser

Navigate to [http://localhost:8080](http://localhost:8080) and start analyzing resumes!

---

## 🔌 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/analyze` | Upload resume + optional job description |
| `GET` | `/api/history` | Retrieve all past analyses |
| `GET` | `/api/history/{id}` | Get a single analysis by ID |

### Example request (cURL)

```bash
curl -X POST http://localhost:8080/api/analyze \
  -F "file=@my-resume.pdf" \
  -F "jobDescription=Senior Java Developer at a fintech startup"
```

### Example response

```json
{
  "id": 1,
  "score": 82,
  "label": "Strong candidate",
  "summary": "Your resume shows solid technical depth...",
  "tags": ["ATS-friendly", "Needs metrics", "Good structure"],
  "tagTypes": ["green", "red", "green"],
  "skills": [
    { "name": "Java / Spring", "pct": 91 },
    { "name": "SQL & JPA", "pct": 78 }
  ],
  "gaps": [
    { "text": "No quantified achievements", "hint": "Add numbers: 'reduced load time by 40%'" }
  ],
  "suggestions": [
    "Add measurable impact metrics to every bullet point",
    "Include a tailored professional summary"
  ],
  "success": true
}
```

---

## 🗄️ Database

By default, the app uses an **H2 in-memory database** (no setup needed).

To switch to **MySQL** or **PostgreSQL**, update `application.properties`:

```properties
# MySQL example
spring.datasource.url=jdbc:mysql://localhost:3306/resumedb
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

H2 console is available at [http://localhost:8080/h2-console](http://localhost:8080/h2-console) in dev mode.

---

## 🧪 Running Tests

```bash
mvn test
```

---

## ⚙️ Configuration Reference

| Property | Default | Description |
|----------|---------|-------------|
| `anthropic.api-key` | *(required)* | Your Anthropic API key |
| `anthropic.model` | `claude-sonnet-4-20250514` | Claude model to use |
| `anthropic.max-tokens` | `1500` | Max response tokens |
| `server.port` | `8080` | Application port |
| `spring.servlet.multipart.max-file-size` | `10MB` | Max upload size |

---

## 📄 License

MIT License — see [LICENSE](LICENSE) for details.

---

## 🙏 Acknowledgments

- [Anthropic Claude](https://anthropic.com) for the AI backbone
- [Spring Boot](https://spring.io/projects/spring-boot) for the web framework
- [Apache PDFBox](https://pdfbox.apache.org/) for PDF parsing
- [Apache POI](https://poi.apache.org/) for DOCX parsing
