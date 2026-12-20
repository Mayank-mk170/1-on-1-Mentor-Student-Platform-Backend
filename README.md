# Mentor_Student Platform

A real-time 1-on-1 mentorship platform that connects mentors and students through collaborative coding, live chat, and video communication.

## Project Overview

Mentor_Student Platform is a full-stack web application designed to make online mentorship interactive and collaborative.

Mentors and students can create or join mentorship sessions, communicate through real-time messaging, collaborate on code using a shared editor, and connect through video calls.

## Key Features

### Authentication and Authorization
- User registration and login.
- JWT-based authentication.
- Role-based access for mentors and students.
- Protected backend APIs.

### Mentorship Session Management
- Create mentorship sessions.
- Invite and accept or decline session invitations.
- Schedule mentorship sessions.
- Start and end meetings.
- Separate mentor and student workflows.

### Collaborative Code Editor
- Integrated Monaco Editor.
- Real-time code synchronization using WebSockets.
- Collaborative coding between mentor and student.
- Code execution through the OnlineCompiler API.

### Real-Time Chat
- Live messaging using WebSockets and STOMP.
- Persistent chat message history.
- Separate message alignment for sender and receiver.

### Video Calling
- Real-time video communication using WebRTC.
- Camera and microphone controls.
- WebSocket-based signaling.
- End Meeting functionality.

## Technology Stack

### Frontend
- React.js
- TypeScript
- Vite
- CSS
- Monaco Editor
- STOMP.js
- SockJS
- WebRTC
- Axios

### Backend
- Java 21
- Spring Boot
- Spring Web
- Spring Security
- Spring Data JPA
- Hibernate
- JWT Authentication
- Spring WebSocket
- STOMP

### Database and APIs
- PostgreSQL
- OnlineCompiler API

### Development Tools
- IntelliJ IDEA
- Visual Studio Code
- Postman
- Git
- GitHub
- npm
- Maven

## Project Architecture

```text
Mentor_Student-Platform/
│
├── Backend/
│   ├── src/
│   ├── pom.xml
│   ├── .env.example
│   └── .gitignore
│
├── Frontend/
│   ├── src/
│   ├── public/
│   ├── package.json
│   ├── .env.example
│   └── .gitignore
│
└── README.md
```

## Prerequisites

Install the following before running the project:

- Java JDK 21
- Node.js and npm
- PostgreSQL
- Maven
- Git

## Installation and Setup

### 1. Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
cd Mentor_Student-Platform
```

### 2. Backend Setup

Navigate to the Backend directory:

```bash
cd Backend
```

Create a `.env` file using `.env.example` as a reference.

Configure your environment variables:

```env
SPRING_APPLICATION_NAME=mentorplatform

SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/mentor_platform
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=YOUR_DATABASE_PASSWORD

SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_JPA_SHOW_SQL=true
SPRING_JPA_PROPERTIES_HIBERNATE_FORMAT_SQL=true

SERVER_PORT=8080

JWT_SECRET=YOUR_JWT_SECRET
JWT_EXPIRATION_MS=86400000

ONLINECOMPILER_API_BASE_URL=https://api.onlinecompiler.io
ONLINECOMPILER_API_RUN_ENDPOINT=/api/run-code-sync/
ONLINECOMPILER_API_KEY=YOUR_ONLINECOMPILER_API_KEY
ONLINECOMPILER_API_TIMEOUT=60000
```

Create a PostgreSQL database named:

```sql
CREATE DATABASE mentor_platform;
```

Start the backend:

```bash
mvn spring-boot:run
```

Backend default address:

```text
http://localhost:8080
```

**Note:** Spring Boot does not automatically load `.env` files. Configure the variables in your system environment or IDE run configuration before starting the backend.

### 3. Frontend Setup

Open another terminal and navigate to the Frontend directory:

```bash
cd Frontend
```

Install dependencies:

```bash
npm install
```

Create a `.env` file:

```env
VITE_API_BASE_URL=http://localhost:8080
```

Start the frontend:

```bash
npm run dev
```

Frontend default address:

```text
http://localhost:5173
```

## Application Workflow

1. Register as a mentor or student.
2. Log in using your account.
3. Create or join a mentorship session.
4. Start the mentorship meeting.
5. Collaborate using the shared code editor.
6. Execute code using the OnlineCompiler API.
7. Communicate through real-time chat.
8. Connect using video calling.
9. End the meeting when the session is complete.

## Environment Variables and Security

- Never commit `.env` files.
- Keep API keys, JWT secrets, and database passwords private.
- Use `.env.example` to document required configuration variables.
- Configure production environment variables in your hosting platform.
- Use a strong, unique JWT secret in production.

## Deployment

The application is designed with the following deployment options:

| Component | Deployment Platform |
|---|---|
| Frontend | Vercel |
| Backend | Railway / Render |
| Database | PostgreSQL hosting |
| Source Code | GitHub |

Production deployment requires configuring the backend API URL, database credentials, JWT secret, OnlineCompiler API key, and WebSocket connection URL.

## Future Improvements

Potential enhancements include:

- Collaborative cursor synchronization.
- Screen sharing.
- Improved collaborative editing with conflict resolution.
- API documentation with Swagger.
- Docker-based deployment.
- Redis-based real-time scaling.

## Author

**Mayank Kumar**

Java Full Stack Developer

## License

This project is available for learning and development purposes. Add an appropriate open-source license if you intend to distribute it under specific terms.
