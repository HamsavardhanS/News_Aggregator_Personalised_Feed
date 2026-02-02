# Neo-Hack News Aggregator

A next-generation news aggregation platform that helps users consume news intelligently. Not only does it aggregate headlines, but it also analyzes them for sentiment, bias, and credibility to provide a holistic view of the information landscape.

## 🚀 Features

- **Smart Aggregation**: Collects news from multiple sources (NewsAPI, The Guardian, RSS Feeds).
- **Sentiment Analysis**: Evaluates articles to determine if the tone is positive, negative, or neutral.
- **Bias Detection**: Highlights potential bias in articles based on sensationalism and loaded language.
- **Trending Intelligence**: Identifies breaking, sustained, and emerging trends using real-time momentum scoring.
- **Personalized Feed**: Delivers content tailored to user preferences and reading history.
- **Multi-Language Support**: Frontend supports internationalization (i18n).

## 🛠️ Tech Stack

### Frontend
- **Framework**: React 19 + Vite
- **Styling**: Tailwind CSS
- **Visualization**: Recharts
- **Icons**: Lucide React
- **Internationalization**: i18next

### Backend
- **Framework**: Spring Boot 3.2.2 (Java 17)
- **Database**: MySQL (Production) / H2 (Dev/Runtime)
- **ORM**: Spring Data JPA
- **NLP/Analysis**: Apache Tika (Language Detection), Custom Algorithms
- **API Documentation**: ROME (RSS), Swagger UI

## 📋 Prerequisites

- **Node.js** (v18+)
- **Java** (JDK 17)
- **Maven**
- **MySQL Database**

## ⚙️ Configuration

### Backend
The backend runs on port **8081**.
You need to configure your database and API keys in `backend/src/main/resources/application.properties` or via environment variables.

**Environment Variables:**
- `NEWS_API_KEY`: Key for [NewsAPI.org](https://newsapi.org/)
- `GUARDIAN_API_KEY`: Key for [The Guardian Open Platform](https://open-platform.theguardian.com/)
- Database credentials can be updated in `application.properties` (Default: `root`/`Hamsa`).

## 🏃‍♂️ Getting Started

### 1. Setup Backend

Navigate to the backend directory:
```bash
cd backend
```

Build and run the application:
```bash
mvn spring-boot:run
```
The server will start at `http://localhost:8081`. 
API Documentation available at: `http://localhost:8081/swagger-ui.html`

### 2. Setup Frontend

Navigate to the frontend directory:
```bash
cd frontend
```

Install dependencies:
```bash
npm install
```

Start the development server:
```bash
npm run dev
```
The application will be accessible at `http://localhost:5173` (default Vite port).

## 🧠 algorithmic Insight

- **Sentiment Score**: Calculated based on weighted positive/negative words in title vs content.
- **Credibility Score**: A composite metric derived from accuracy, neutrality, and lack of sensationalism.
- **Trending Momentum**: Uses decaying time buckets (1h, 6h, 24h) to identify viral content.

## 📄 License
This project is part of the Neo-Hack Sprint.
