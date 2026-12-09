# Jani Biryani – AI Customer Support Assistant

An independent student project demonstrating an AI-powered customer support chatbot built with Java, Spring Boot, and Google's Gemini API.

## Project Overview

This project explores how generative AI can answer customer questions using a structured knowledge base.

The chatbot, named **Jani**, responds to questions about menu items, prices, branch information, and delivery. It is designed to distinguish recorded information from unverified details instead of inventing answers.

## Key Features

- AI-powered conversational responses using Gemini API.
- Java backend built with Spring Boot.
- Structured restaurant knowledge stored in JSON.
- Source-aware information verification.
- Branch-specific menu information.
- Protection against invented prices and unavailable information.
- Input validation and message-length limits.
- Environment-variable-based API key configuration.
- Responsive web-based chat interface.

## Technologies Used

- Java
- Spring Boot
- Maven
- Google Gemini API
- HTML, CSS, JavaScript
- JSON
- Git and GitHub

## How It Works

1. A user submits a question through the web interface.
2. The Spring Boot backend validates the message.
3. The knowledge service loads restaurant information from the JSON knowledge base.
4. The Gemini service combines the knowledge data with verification and security instructions.
5. Gemini generates a response.
6. The chatbot returns the response to the user.

## Project Structure

```text
src/
├── main/
│   ├── java/com/jani/supportbot/
│   │   ├── ChatController.java
│   │   ├── GeminiService.java
│   │   ├── KnowledgeService.java
│   │   └── SupportbotApplication.java
│   └── resources/
│       ├── knowledge/
│       │   └── jani-info.json
│       ├── static/
│       │   └── index.html
│       └── application.properties
└── test/
```

## Setup and Installation

### Requirements

- Java 25
- Git
- Internet connection
- Google Gemini API key

### 1. Clone the repository

```bash
git clone https://github.com/syedsaadabbasi00-crypto/jani-biryani-ai-support-bot.git
cd jani-biryani-ai-support-bot
```

### 2. Configure the API key

Set your Gemini API key as an environment variable:

```bash
export GEMINI_API_KEY="your_api_key_here"
```

Never commit your actual API key to GitHub.

### 3. Run the application

```bash
./mvnw spring-boot:run
```

Open the application at:

http://localhost:8080

## Testing

Run the automated tests:

```bash
./mvnw test
```

Build the project:

```bash
./mvnw clean package
```

## Information Reliability

The chatbot uses a structured knowledge base with source information and verification labels.

- Unknown prices are not invented.
- Third-party listings are not treated as official confirmation.
- Branch-specific menu listings are distinguished.
- Unverified delivery information is presented as unknown.
- Missing information is not treated as proof that an item or service does not exist.

## Project Limitations

- No real-time menu or price updates.
- No live stock or delivery availability checks.
- No real order placement or tracking.
- Responses depend on the available knowledge base and Gemini API.

## Project Disclaimer

This is an independent student project developed for educational and portfolio purposes. It is not affiliated with, endorsed by, or operated by Jani Biryani.

All business information is based on publicly available sources and may not reflect current availability, prices, or restaurant policies.

The chatbot is a demonstration prototype, not an official customer-service channel.

## Screenshots

### Homepage

![Jani Biryani Chatbot Homepage](screenshots/homepage.png)

*Figure 1: Homepage of the independent AI customer support chatbot.*

### Menu Response

![Jani Biryani Chatbot Menu Response](screenshots/MENU.png)

*Figure 2: AI chatbot responding to a customer menu inquiry.*

## Author

Developed as a Computer Science portfolio project.
