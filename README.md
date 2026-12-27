# 🏏 Krikbuzz Live
### AI-Powered Real-Time Cricket Centre

Krikbuzz Live is a full-stack cricket application designed to provide a real-time cricket experience with live match scores, ball-by-ball updates, match predictions, fan interaction, and AI-powered cricket commentary.

The application uses **Spring Boot** for the backend, **React.js** for the frontend, and **MySQL** for persistent data storage. It also integrates external cricket data and Groq AI services.

---

## 🚀 Features

### 1. Live Cricket Scoreboard
- Displays live cricket match information.
- Shows team names, match status, venue, and current innings.
- Displays total runs, wickets, and overs.
- Provides ball-by-ball match history.
- Includes an automatically updating T20 demo match simulator.

### 2. Real-Time Updates
- WebSocket-based live match communication.
- Broadcasts new ball information to connected clients.
- Supports retrieving previous deliveries using sequence numbers.
- Frontend periodically refreshes match information.

### 3. User Authentication
- User registration and login.
- JWT-based authentication.
- Protected API endpoints.
- Role-based access control.

### 4. Match Predictions
- Users can submit match predictions.
- Supports prediction score buckets:
  - 0–5
  - 6–10
  - 11+
- Prevents duplicate predictions.
- Provides leaderboard functionality.

### 5. AI-Powered Features
- Groq API integration.
- AI-based fan chat moderation.
- AI cricket commentary generation for match deliveries.
- Designed to provide contextual cricket-related responses.

*Note: AI commentary depends on external API availability and rate limits.*

### 6. External Cricket Data
- Integrates an external cricket data provider.
- Retrieves current cricket match information.
- Uses caching to reduce repeated API requests.

### 7. React Dashboard
- React-based user interface.
- Live match listing.
- Match score display.
- Cricket feature sections.
- Responsive styling.

---

## 🛠️ Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React.js, JavaScript, HTML, CSS |
| Frontend Build Tool | Vite |
| Backend | Java, Spring Boot |
| Database | MySQL 8 |
| ORM | Spring Data JPA, Hibernate |
| Authentication | Spring Security, JWT |
| Real-Time Communication | WebSocket |
| AI Integration | Groq API |
| External Data | Cricket Data API |
| Build Tool | Maven |
| Version Control | Git, GitHub |

---

## 📁 Project Structure

```text
krikbuzz-live/
│
├── src/
│   ├── main/
│   │   ├── java/com/krikbuzz/live/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   ├── service/
│   │   │   ├── websocket/
│   │   │   └── KrikbuzzLiveApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/com/krikbuzz/live/
│
├── frontend/
│   ├── src/
│   ├── public/
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
│
├── .env.example
├── .gitignore
├── mvnw
├── pom.xml
└── README.md
```

---

## ⚙️ Installation and Setup

### Prerequisites

Install the following before running the application:

- Java JDK 21 or later
- Maven (or use the included Maven Wrapper)
- Node.js and npm
- MySQL 8.0
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/MallelaPujitha21437/krikbuzz-live.git
```

Navigate into the project:

```bash
cd krikbuzz-live
```

### 2. Configure MySQL

Start your MySQL server and create the database:

```sql
CREATE DATABASE krikbuzz;
```

The Spring Boot application uses MySQL for storing application data.

### 3. Configure Environment Variables

Create a `.env` file in the project root.

Add your own credentials:

```env
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_secure_jwt_secret
GROQ_API_KEY=your_groq_api_key
CRICKET_API_KEY=your_cricket_api_key
```

Replace the placeholder values with your actual credentials.

**Important:** Never upload your `.env` file or API keys to GitHub.

### 4. Start the Backend

Open Git Bash in the project root.

Load the environment variables:

```bash
set -a
source .env
set +a
```

Run the Spring Boot application:

```bash
./mvnw spring-boot:run
```

Backend URL:

```text
http://localhost:8080
```

Health check:

```text
GET http://localhost:8080/api/health
```

Expected response:

```json
{
  "status": "ok"
}
```

### 5. Start the Frontend

Open another terminal:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the Vite development server:

```bash
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

### 6. Build the Frontend

To generate a production build:

```bash
npm run build
```

The generated production files are available in the `frontend/dist` directory.

---

## 🔗 API Endpoints

The backend exposes REST APIs for authentication, matches, scores, predictions, and chat functionality.

### Health

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Backend health check |

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/signup` | Register a user |
| POST | `/api/auth/login` | Authenticate a user |
| GET | `/api/auth/me` | Get authenticated user details |

### Matches and Scores

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/matches` | Retrieve available matches |
| GET | `/api/matches/{matchId}/score?innings=1` | Get innings score |
| GET | `/api/matches/{matchId}/balls?since=0` | Retrieve ball history |

### Predictions

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/matches/{matchId}/predictions` | Submit a prediction |
| GET | `/api/matches/{matchId}/predictions/leaderboard` | Retrieve leaderboard |

### WebSocket

Connect to the live match WebSocket:

```text
ws://localhost:8080/ws?matchId=demo-t20-live&since=0
```

The WebSocket endpoint provides real-time match updates and supports replaying deliveries from a sequence number.

*Note: Protected endpoints require the appropriate JWT authorization. Exact request and response formats should be checked against the backend DTOs and controllers.*

---

## 🏏 Demo Match

The project includes an automatically simulated T20 demo match.

| Detail | Value |
|---|---|
| Match ID | `demo-t20-live` |
| Team A | India |
| Team B | Australia |
| Venue | Narendra Modi Stadium, Ahmedabad |
| Format | T20 |
| Match Status | Live simulation |

The simulator automatically generates ball events and updates the match score.

**Note:** This is a simulated demonstration match, not a verified real-world live fixture.

---

## 🧪 Testing

Run backend tests:

```bash
./mvnw clean test
```

Build the frontend:

```bash
cd frontend
npm run build
```

The backend test suite includes application-context, ball broadcast, and prediction service tests.

---

## 🔐 Security

- JWT-based authentication.
- Spring Security configuration.
- Environment-based configuration for sensitive credentials.
- `.env` excluded from Git version control.
- Role-based access control for protected functionality.

---

## 🌐 GitHub Repository

Source code:

https://github.com/MallelaPujitha21437/krikbuzz-live

---

## 🔮 Future Enhancements

- Complete frontend integration for predictions and leaderboard.
- Real-time fan chat interface.
- More reliable AI-generated ball-by-ball commentary.
- Fully integrated Ask Match AI assistant.
- Improved live match synchronization.
- Deployment to a cloud hosting platform.
- Additional cricket statistics and analytics.

---

## 👩‍💻 Author

**Mallela Pujitha**

Full Stack Developer

GitHub: https://github.com/MallelaPujitha21437

---

## 📄 License

This project was developed as a full-stack development project and demonstration of real-time cricket application concepts.