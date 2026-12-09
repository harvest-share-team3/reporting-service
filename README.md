# Harvest Share Reporting Service

## Overview

The Reporting Service allows restaurants to generate monthly
reports of their completed food donations.

## Features

- Monthly donation reports by year and month
- Total completed donations and total food quantity
- Synchronous communication with Delivery Service
- JWT token relay
- Donor-specific authorization
- Request validation
- Connection and read timeouts
- Circuit breaker and failure handling
- Kubernetes health probes

## Technologies

- Java 21
- Spring Boot 3.5.9
- Gradle
- Spring Security
- Keycloak
- Resilience4j
- Docker
- Kubernetes

## API Endpoint

GET /reports/monthly?year=2026&month=12

Requires a valid JWT with the donor role.

The report includes the restaurant username, selected year
and month, total completed donations, total quantity,
and individual completed donation details.

## Delivery Service Integration

Proposed downstream endpoint:

GET /deliveries/completed?year=2026&month=12

The original JWT is forwarded to Delivery Service.
Delivery Service must filter completed donations using
the authenticated restaurant's identity.

The downstream endpoint and response format are pending
final confirmation and live integration.

## Error Handling

- 400: Invalid request parameters
- 401: Missing or invalid authentication
- 403: Insufficient permissions
- 502: Empty downstream response body
- 503: Delivery Service unavailable

## Run Locally

./gradlew bootRun

Default port: 9006

## Run Tests

./gradlew test

## Build Docker Image

./gradlew clean build
docker build -t reporting-service:dev .

## Environment Variables

KEYCLOAK_ISSUER_URI: Keycloak realm issuer URL
DELIVERY_SERVICE_URL: Delivery Service base URL

## Health Check

GET /actuator/health

## Kubernetes

Deployment manifests are maintained in the
harvest-share-deployment repository.

## Current Status

Local builds, automated tests, Docker execution, Kubernetes
deployment, donor authentication, input validation and
unavailable-service handling have been verified.

Live Delivery Service and Edge Service integration are pending.
