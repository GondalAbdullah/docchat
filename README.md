# DocChat (local version)

Upload a .pdf, .txt or .md file, ask a question, get an answer with its sources.
Spring Boot 4.2.1, Spring AI 2.1.1, Java 17 or newer. No database to install: the vectors are kept in data/vectors.json.

1. Copy `.env.example` to `.env` and paste your Gemini key after the `=`, without quotes.
2. Run `./mvnw spring-boot:run`
3. Open http://localhost:8080

Tested with a stand-in Gemini server, not yet with a real key.
# docchat
