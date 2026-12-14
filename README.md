# BugTrail - Issue Tracker Microservices

A scalable Issue Tracking System like Jira, built with Java Microservices.

## Tech Stack
Java 17, Spring Boot 3, Spring Cloud, Eureka, API Gateway, MySQL, Docker

## Architecture
Client -> API Gateway (8080) -> Eureka (8761) -> Issue Service / User Service

## Features
- Create, Update, Delete Issues
- Status: TODO -> IN_PROGRESS -> DONE
- Service Discovery with Eureka
- Centralized Routing via API Gateway
- CI with GitHub Actions

## How to Run
1. Start Eureka Server - 8761
2. Start Issue Service & User Service
3. Start API Gateway - 8080
4. Test: GET http://localhost:8080/issues



Built by Khushi
