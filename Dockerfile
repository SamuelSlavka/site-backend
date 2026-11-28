FROM eclipse-temurin:25-jre-alpine

RUN addgroup -S app && adduser -S -G app app
WORKDIR /app
COPY target/*.jar app.jar
USER app

EXPOSE 8090
# exec form: java is PID 1 and gets SIGTERM directly, so Spring Boot shuts down gracefully
ENTRYPOINT ["java","-jar","/app/app.jar"]
