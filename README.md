# inovace-log-summarizer
A log summarizer module built by integrating gemini's gemini-2.5-flash llm model in order to analyze logs effectively with ai.
This project was bootstrapped with Spring Boot 3.2.5 and is compatible with Java 17.

# Getting Started
- Set env variable using your GEMINI API KEY. For Windows command - setx GEMINI_API_KEY ******** . Generate key if not available from here
  https://aistudio.google.com/api-keys
- Set jdk 17 in env
- Install dependencies : maven
- mvn clean install - command generates war file for tomcat based deployment

# Features
- Detects recurring errors and patterns in logs
- Uses AI for root cause analysis
- Returns structured JSON response
- Clean layered architecture (Controller → Service → Helper)
- Secure API key handling via environment variables

# Design Highlights
- Clear separation of concerns (Controller, Service, Helper)
- Prompt engineering for consistent AI output
- Structured DTO-based response mapping
- Implementation of SOLID principles
- Rate limiter to prevent thread exhaustion/abusive use

# Tradeoffs and Limitations
- Minimal error handling
- WebClient + .block() not fully reactive
- No retry mechanism
- Global rate limiter implemented but not per user rate limiter


# Final Prompt 
- You are an expert SRE. Identify recurring errors, unusual patterns, or potential causal relationships by analyzing the following logs and return a JSON object 
matching this structure: 
{
"summary": "High level summary",
"keyErrorSignatures": ["error 1", "error 2"],
"recommendation": "Technical fix"
}
Rules:
- No explanation
- No markdown
- Only JSON

LOG DATA:
[2025-10-15T10:00:05] ERROR payment-service: Database connection timed out after 3001ms
[2025-10-15T10:00:07] ERROR payment-service: Database connection timed out after 3005ms
[2025-10-15T10:01:10] WARN payment-service: Retrying payment due to previous failure
[2025-10-15T10:02:15] ERROR order-service: Failed to create order due to payment failure
[2025-10-15T10:03:20] INFO inventory-service: Stock reserved for product ID 12345
[2025-10-15T10:04:25] ERROR payment-service: Database connection timed out after 2998ms
[2025-10-15T10:05:30] WARN gateway-service: High response time detected: 1200ms
[2025-10-15T10:06:35] ERROR gateway-service: Upstream payment-service not responding
[2025-10-15T10:07:40] INFO order-service: Order request received
[2025-10-15T10:08:45] ERROR order-service: Order validation failed due to missing payment confirmation
[2025-10-15T10:09:50] ACTION user-service: User initiated checkout
[2025-10-15T10:10:55] ERROR payment-service: Database connection timed out after 3010ms

# CURL request ->

curl -X POST http://localhost:8080/summarize-logs \
  -H "Content-Type: application/json" \
  -d '{
    "logs": [
    {
      "timestamp": "2025-10-15T10:00:05Z",
      "level": "ERROR",
      "service": "payment-service",
      "message": "Database connection timed out after 3001ms"
    },
    {
      "timestamp": "2025-10-15T10:00:07Z",
      "level": "ERROR",
      "service": "payment-service",
      "message": "Database connection timed out after 3005ms"
    },
    {
      "timestamp": "2025-10-15T10:01:10Z",
      "level": "WARN",
      "service": "payment-service",
      "message": "Retrying payment due to previous failure"
    },
    {
      "timestamp": "2025-10-15T10:02:15Z",
      "level": "ERROR",
      "service": "order-service",
      "message": "Failed to create order due to payment failure"
    },
    {
      "timestamp": "2025-10-15T10:03:20Z",
      "level": "INFO",
      "service": "inventory-service",
      "message": "Stock reserved for product ID 12345"
    },
    {
      "timestamp": "2025-10-15T10:04:25Z",
      "level": "ERROR",
      "service": "payment-service",
      "message": "Database connection timed out after 2998ms"
    },
    {
      "timestamp": "2025-10-15T10:05:30Z",
      "level": "WARN",
      "service": "gateway-service",
      "message": "High response time detected: 1200ms"
    },
    {
      "timestamp": "2025-10-15T10:06:35Z",
      "level": "ERROR",
      "service": "gateway-service",
      "message": "Upstream payment-service not responding"
    },
    {
      "timestamp": "2025-10-15T10:07:40Z",
      "level": "INFO",
      "service": "order-service",
      "message": "Order request received"
    },
    {
      "timestamp": "2025-10-15T10:08:45Z",
      "level": "ERROR",
      "service": "order-service",
      "message": "Order validation failed due to missing payment confirmation"
    },
    {
      "timestamp": "2025-10-15T10:09:50Z",
      "level": "ACTION",
      "service": "user-service",
      "message": "User initiated checkout"
    },
    {
      "timestamp": "2025-10-15T10:10:55Z",
      "level": "ERROR",
      "service": "payment-service",
      "message": "Database connection timed out after 3010ms"
    }
  ]
}'
