# Bajaj Finserv Health — Qualifier 1 (JAVA)

## What this project does
A Spring Boot application that automatically:
1. Calls `generateWebhook` endpoint on startup.
2. Receives a `webhook` and `accessToken`.
3. Builds the final SQL query (based on regNo parity).
4. Submits the final SQL to the returned `webhook` using the provided token.

This project was built & tested using IntelliJ Ultimate, Java 17, and Maven.

## How to run locally
1. Clone the repo:
git clone https://github.com/GargiBhadoriya/bajaj-qualifier.git
cd bajaj-qualifier
2. Build:
mvn -DskipTests clean package
3. Run:
java -jar target/bajaj-qualifier-0.0.1-SNAPSHOT.jar

## Files included
- `src/main/java/.../BajajQualifierApplication.java`
- `src/main/java/.../TaskRunner.java` — contains the startup flow that calls the API and submits the solution.
- `README.md`
- `.gitignore`

## How I tested
- Ran the app in IntelliJ (Application run configuration).
- Console output (token truncated for privacy):

## Notes / Assumptions
- I used `REG12347` for determining which question applies (odd -> Question 1).
- The SQL in `TaskRunner` is the final solution for Question 1 (MySQL syntax).
- No controllers exposed; flow runs from `ApplicationRunner` on startup.

## Contact
GitHub: https://github.com/GargiBhadoriya
