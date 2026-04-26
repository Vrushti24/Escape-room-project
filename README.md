# Escape Room Project

A full-stack Escape Room web application built with **Spring Boot** and **React**. The system provides an interactive escape-room experience where users can navigate challenges, solve puzzles, and interact with game logic through a backend API.

## Tech Stack

- **Backend:** Java 17, Spring Boot 3.2, Spring Web, Spring Data JPA
- **Database:** H2 Database
- **Frontend:** React 18, React Router, Axios
- **Build Tools:** Maven, npm

## Project Structure

bash
Escape-room-project/
├── backend/        # Spring Boot backend
├── frontend/       # React frontend
├── README.md
└── .gitignore
Features
Interactive escape room gameplay
Backend REST API for game logic
React-based user interface
Client-side routing with React Router
API communication using Axios
H2 database support for local development
Getting Started
Prerequisites

## Make sure you have installed:

Java 17+
Maven
Node.js
npm
Run Backend
cd backend
mvn spring-boot:run

## Backend will run at:

http://localhost:8080
Run Frontend

## Open a new terminal:

cd frontend
npm install
npm start

## Frontend will run at:

http://localhost:3000

## The React app is configured to proxy backend requests to:

http://localhost:8080
Build Frontend
cd frontend
npm run build
Notes
Local database files are ignored through .gitignore.
Do not commit generated files such as target/, node_modules/, or local database files.
This project was developed as a full-stack academic/team project.
Author

Vrushti Shah
GitHub: Vrushti24

