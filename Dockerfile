FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY src src
COPY web web
RUN javac -d out src/*.java && java -cp out RateLimiterTest
CMD ["java", "-cp", "out", "Server"]
