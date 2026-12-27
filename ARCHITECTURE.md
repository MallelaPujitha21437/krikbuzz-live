# Krikbuzz Live — System Architecture

## 1. Project Overview

Krikbuzz Live is a full-stack cricket application that provides live cricket scores, ball-by-ball updates, match predictions, leaderboards, and AI-powered cricket features.

## 2. Technology Stack

- **Frontend:** React.js, JavaScript, HTML, CSS
- **Backend:** Java, Spring Boot
- **Database:** MySQL
- **Real-time communication:** WebSocket
- **Authentication:** JWT
- **AI Integration:** Groq API
- **Build Tools:** Maven, npm, Vite

## 3. System Architecture

The application follows a frontend-backend architecture.

- The React frontend provides the user interface.
- The Spring Boot backend exposes REST APIs and handles application logic.
- MySQL stores users, matches, ball records, and predictions.
- WebSocket provides real-time match updates.
- JWT secures authenticated endpoints.
- Groq API supports AI-related functionality.

## 4. Main Application Modules

### Authentication
Handles user registration, login, and JWT-based authentication.

### Match Management
Provides match information, score details, and ball-by-ball history.

### Live Updates
Uses WebSocket to broadcast match updates to connected clients.

### Predictions and Leaderboard
Allows users to submit match predictions and view leaderboard information.

### AI Integration
Integrates Groq API for AI-powered cricket-related functionality.

## 5. Data Flow

1. Users interact with the React frontend.
2. The frontend sends HTTP requests to Spring Boot REST APIs.
3. The backend processes requests and communicates with MySQL.
4. Match updates are broadcast through WebSocket.
5. The frontend displays updated match information.

## 6. Deployment Architecture

The application is intended to be deployed with:
- React frontend as a public web application.
- Spring Boot backend as a server-side service.
- MySQL as the persistent database.

Environment variables are used for sensitive configuration such as database credentials and API keys.

## 7. Future Improvements

- Improve AI commentary reliability.
- Add grounded AI match insights.
- Introduce scalable real-time infrastructure.
- Improve monitoring and deployment reliability.