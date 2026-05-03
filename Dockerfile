FROM eclipse-temurin:17-jre-focal
WORKDIR /app
COPY target/integration-service-0.1.0.jar /app/app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
