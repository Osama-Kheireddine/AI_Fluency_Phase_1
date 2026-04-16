# AI Fluency Project - Phase 1

## About
 - This project is a simple introduction to creating an AI-based agent that will fetch and analyse the bookmaker odds for a given sport.

## Stack
- This is a Java/Kotlin based backend with a React Front-end

## How to Run
- Add your Anthropic API Key and Odds API Key to the application.properties file
- Install `npm` so that you can run a front-end, alongside the back-end
  - Backend: Run AiFluencyApplication from IntelliJ or `mvn spring-boot:run`
    Frontend: `cd frontend && npm install && npm run dev`
- Configure the proxy for the front to work with the back

## Endpoints
- GET  /api/sports           - returns list of available sports
- GET  /api/odds/{sport}     - returns current odds for a sport
- GET  /api/analyse/{sport}  - runs AI analysis using tool use loop

## Learnings
- Grasped fundemental knowledge with how to integrate AI agent into an existing project