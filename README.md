<div align="center">

<br />

<h1>FinPrint</h1>

<p>
  <strong>Credit Card MITC Intelligence &amp; Deterministic Debt-Trap Engine</strong>
</p>

<p>
  <em>GenAI reads the fine print. Java <code>BigDecimal</code> exposes the true cost.</em>
</p>

<p>
  <a href="https://main.d2po16ma5hrrb6.amplifyapp.com/">
    <img src="https://img.shields.io/badge/Live_Demo-AWS_Amplify-D9552B?style=for-the-badge&logo=amazonaws&logoColor=white" alt="Live Demo on AWS Amplify" />
  </a>
</p>

<p>
  <img src="https://img.shields.io/badge/Java-21-15171F?style=flat-square&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.4.1-15171F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot 3.4.1" />
  <img src="https://img.shields.io/badge/React_+_TypeScript-Vite_6-5D7DB3?style=flat-square&logo=vite&logoColor=white" alt="React TypeScript Vite 6" />
  <img src="https://img.shields.io/badge/AI-Google_Gemini-D9552B?style=flat-square&logo=googlegemini&logoColor=white" alt="Google Gemini" />
  <img src="https://img.shields.io/badge/Cloud-AWS_SAM_%7C_Amplify-15171F?style=flat-square&logo=amazonaws&logoColor=white" alt="AWS Serverless" />
</p>

<p>
  <a href="https://main.d2po16ma5hrrb6.amplifyapp.com/"><strong>Live App</strong></a> &nbsp;·&nbsp;
  <a href="#preview">Preview</a> &nbsp;·&nbsp;
  <a href="#the-problem">Why FinPrint</a> &nbsp;·&nbsp;
  <a href="#capabilities">Capabilities</a> &nbsp;·&nbsp;
  <a href="#architecture">Architecture</a> &nbsp;·&nbsp;
  <a href="#engineering-decisions">Engineering Decisions</a> &nbsp;·&nbsp;
  <a href="#quickstart">Quickstart</a> &nbsp;·&nbsp;
  <a href="#deployment">AWS Deployment</a>
</p>

<br />

<img src="docs/01-hero-analysis.png" alt="FinPrint Debt Trap Analysis and MITC PDF Extraction" width="100%" />

</div>

---

## Preview

<table>
  <tr>
    <td width="50%" valign="top">
      <img src="docs/02-traps-breakdown.png" alt="Predatory Traps, Escape Simulator and Cost Breakdown" width="100%" />
      <p align="center"><em>Predatory MITC traps, verified source clauses, and interactive payoff simulator</em></p>
    </td>
    <td width="50%" valign="top">
      <img src="docs/03-cost-charts.png" alt="Monthly Interest, Fees, Tax Breakdown and Total Spend Comparison" width="100%" />
      <p align="center"><em>Monthly interest, fees, and 18% GST trajectory vs. total spend comparison</em></p>
    </td>
  </tr>
</table>

---

## Live Deployment

* **Production Web App (AWS Amplify):** https://main.d2po16ma5hrrb6.amplifyapp.com/
* **Serverless Backend:** Java 21 Spring Boot 3.4.1 on AWS Lambda (ARM64 + AWS Lambda Web Adapter) with HTTPS Function URL and Amazon DynamoDB persistence in `ap-southeast-2`.

---

## The Problem

Credit card issuers bury their most expensive mechanics inside 15-page **Most Important Terms & Conditions (MITC)** PDFs—45% compounding APRs, retroactive grace-period forfeiture on partial payments, steep forex markups, 18% GST on interest charges, and minimum-due schedules engineered to stretch a `₹50,000` balance across years.

Most borrowers rarely calculate what *"Minimum Amount Due"* actually costs until they are locked into revolving debt.

**FinPrint surfaces the full cost.** Upload any MITC PDF or paste raw fee clauses, and FinPrint pairs **structured LLM extraction** with **exact financial arithmetic** to highlight costly clauses, plot the balance trajectory of the minimum-due trap against a disciplined payoff plan, and turn fine print into an interactive decision model.

---

## Capabilities

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>MITC Document Intelligence</h3>
      <p>
        Upload a credit card MITC PDF (up to 5 MB) or paste raw fee/APR disclosures. <code>GeminiTermExtractor</code> parses unstructured legal prose into strongly typed terms—APR, fees, and grace-period rules—anchored to expandable <strong>Verified MITC source clauses</strong>.
      </p>
    </td>
    <td width="50%" valign="top">
      <h3>Predatory Trap Detection</h3>
      <p>
        Automatically surfaces hidden cost multipliers as scannable risk signals: <strong>High APR Traps</strong> (e.g., 45%/yr), <strong>Grace Period Forfeiture</strong> on partial payments, and <strong>Steep Forex Markups</strong> (e.g., 3.5% + tax), preventing silent compounding surprises.
      </p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>Deterministic Debt-Shock Engine</h3>
      <p>
        Simulates month-by-month amortization strictly in Java <code>BigDecimal</code>—avoiding floating-point drift, including 18% GST on interest. Quantifies total interest, extra cost paid, and exact months saved between the <strong>Min-due trap</strong> and your <strong>Smart plan</strong>.
      </p>
    </td>
    <td width="50%" valign="top">
      <h3>Interactive Escape Simulator</h3>
      <p>
        Adjust card spend (<code>₹5,000</code>–<code>₹2,00,000</code>), customize monthly repayments (<code>₹1,000</code>–<code>₹50,000</code>), or toggle a <strong>Month 2 missed payment</strong> with late fees to watch payoff timelines, cumulative interest, and total-cost bars respond in real time.
      </p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>Built-In Card Presets</h3>
      <p>
        Benchmark instantly against pre-loaded profiles—<strong>Standard Rewards Card (43.2% APR)</strong>, <strong>BNPL Flexi Pay-in-3 (36% APR)</strong>, and <strong>Low-APR Travel Card (24% APR)</strong>—before uploading your own MITC document.
      </p>
    </td>
    <td width="50%" valign="top">
      <h3>Shareable Audit Permalinks</h3>
      <p>
        Persist any simulation state—extracted terms, spend, payment plan, and missed-payment toggle—into a clean shareable report link (<code>/?report=&lt;id&gt;</code>) backed by DynamoDB for side-by-side reviews.
      </p>
    </td>
  </tr>
</table>

---

## Architecture

FinPrint enforces a clear separation between **probabilistic document extraction** and **deterministic financial computation**.

```mermaid
flowchart LR
    subgraph Client ["Frontend · AWS Amplify (React + TypeScript + Vite 6)"]
        UI["Bento Dashboard & Sliders"]
        ZOD["Zod Input Validation"]
        VIZ["Recharts Payoff & Cost Views"]
    end

    subgraph API ["Backend · AWS Lambda ARM64 (Java 21 + Spring Boot 3.4.1)"]
        GW["Lambda Function URL & REST Controllers"]
        AI["GeminiTermExtractor"]
        ENG["BigDecimal Amortization Engine"]
        REP["Report Service"]
    end

    subgraph Cloud ["External & AWS Services"]
        GEM["Google Gemini API"]
        DDB[("Amazon DynamoDB")]
    end

    UI --> ZOD --> GW
    GW -->|"MITC PDF / Raw Text"| AI --> GEM
    GEM -->|"Structured Terms + Source Clauses"| AI --> GW
    GW -->|"Spend, Payment, Missed Month"| ENG -->|"Exact Trajectories & Debt Shock"| VIZ
    GW <--> REP <--> DDB
```

---

## Engineering Decisions

| Principle | Implementation | Why It Matters |
| :--- | :--- | :--- |
| **LLMs Read. Java Calculates.** | Gemini extracts structured terms and citations; Java 21 `BigDecimal` owns the amortization math and 18% GST calculations. | LLMs frequently miscalculate compound interest. Financial software requires exact, repeatable arithmetic down to the paisa. |
| **Credential Boundary** | `GEMINI_API_KEY` lives strictly in gitignored `.env` locally and Lambda runtime environment variables in production—not prefixed with `VITE_`. | Prevents API key exposure in compiled browser bundles while keeping the public repository audit-clean. |
| **Dual-Layer Contract Safety** | Zod validates user inputs on the client prior to dispatch; Spring Boot enforces typed request boundaries on the server. | Catches invalid simulation states (e.g., negative spend) before network round-trips occur. |
| **Serverless-First Economics** | Packaged via AWS SAM (`template.yaml`) for Lambda (ARM64 + Web Adapter) + DynamoDB alongside AWS Amplify (`amplify.yml`). | Scales cleanly to zero idle cost on AWS Free Tier without maintaining always-on virtual machines. |
| **Calm, High-Signal Data Design** | Custom Bento layout built over Bootstrap 5 primitives using semantic contrast: `#D9552B` (debt trap) vs. `#7E9BC9` (smart plan). | Financial tools should reduce cognitive load—directing attention immediately to extra interest paid and months saved. |

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend Core** | Java 21, Spring Boot 3.4.1, Maven, `BigDecimal`, JUnit 5, JaCoCo |
| **AI Extraction** | Google Gemini API (`GeminiTermExtractor`) |
| **Frontend** | React, TypeScript, Vite 6, React-Bootstrap / Bootstrap 5, Custom CSS |
| **Visualization & Validation** | Recharts, Zod, Vitest, React Testing Library |
| **Infrastructure & CI/CD** | AWS SAM (Lambda ARM64, Function URL, DynamoDB), AWS Amplify |

---

## Repository Blueprint

```text
Finprint/
├── docs/                                 # Live dashboard preview screenshots
│   ├── 01-hero-analysis.png
│   ├── 02-traps-breakdown.png
│   └── 03-cost-charts.png
├── finprint-api/                         # Java 21 + Spring Boot 3.4.1 backend
│   ├── src/main/java/com/finprint/
│   │   ├── ai/GeminiTermExtractor.java   # Gemini MITC PDF & clause extraction
│   │   └── ...                           # BigDecimal simulator, controllers, models
│   ├── src/main/resources/
│   │   └── application.properties        # Env-driven runtime configuration
│   └── pom.xml                           # Maven dependencies + JaCoCo coverage
├── finprint-web/                         # React + TypeScript + Vite 6 frontend
│   └── src/
│       ├── api/finprint.ts               # Typed API client & Zod schemas
│       ├── components/
│       │   ├── DebtShockSummary.tsx      # Hero card, trap badges & breakdown
│       │   ├── PayoffChart.tsx           # Balance line, cost area & bar charts
│       │   └── ui.tsx                    # Shared typographic & legend primitives
│       ├── lib/format.ts                 # INR currency & duration formatters
│       ├── tests/App.test.tsx            # Vitest + Testing Library test suite
│       ├── App.tsx                       # Bento workspace & interactive controls
│       └── index.css                     # Custom editorial theme & tokens
├── template.yaml                         # AWS SAM infrastructure blueprint
└── amplify.yml                           # AWS Amplify frontend build pipeline
```

---

## Quickstart

### Prerequisites

- **Java 21** (`brew install openjdk@21`)
- **Maven 3.9+** (`brew install maven`)
- **Node.js 20+** and `npm`
- **Google Gemini API Key**

### 1. Clone & Configure Environment

```bash
git clone [https://github.com/raghuvendra34/Finprint.git](https://github.com/raghuvendra34/Finprint.git)
cd Finprint
echo 'GEMINI_API_KEY=your_gemini_api_key_here' > .env
```

> `.env` is excluded by `.gitignore`. Do not commit API keys or place secrets inside `finprint-web/`.

### 2. Install Frontend Dependencies

```bash
npm --prefix finprint-web install
```

### 3. Run API & Web App Concurrently

```bash
set -a && source .env && set +a \
  && export JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home" \
  && export PATH="$(brew --prefix openjdk@21)/bin:$PATH" \
  && npx -y concurrently -n api,web -c blue,green \
       "mvn -f finprint-api/pom.xml spring-boot:run" \
       "npm --prefix finprint-web run dev"
```

| Service | Local Endpoint |
| :--- | :--- |
| **Web Dashboard** | `http://localhost:5173` |
| **Spring Boot API** | `http://localhost:8080` |

---

## Quality & Verification

<details>
<summary><strong>Run backend and frontend verification suites</strong></summary>

<br />

**Backend Unit Tests & JaCoCo Coverage**

```bash
mvn -f finprint-api/pom.xml test
```

**Frontend Vitest Suite & Production Type-Check / Bundle**

```bash
npm --prefix finprint-web test && npm --prefix finprint-web run build
```

</details>

---

## Deployment

### Backend — AWS SAM (Lambda Function URL + DynamoDB)

```bash
sam build && sam deploy --guided
```

Provide `GeminiApiKey` during deployment and lock `FINPRINT_CORS_ORIGINS` to your production frontend domain (`https://main.d2po16ma5hrrb6.amplifyapp.com`).

### Frontend — AWS Amplify

1. Connect the `Finprint` GitHub repository inside **AWS Amplify**.
2. Amplify automatically resolves `amplify.yml` from the repository root.
3. Add your deployed Lambda Function URL as **`VITE_API_URL`** in Amplify Environment Variables.

---

<div align="center">

<br />

Live at **[main.d2po16ma5hrrb6.amplifyapp.com](https://main.d2po16ma5hrrb6.amplifyapp.com/)** · Built by **[Raghuvendra Kumar](https://github.com/raghuvendra34)**

</div>
