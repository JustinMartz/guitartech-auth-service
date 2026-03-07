FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

COPY build/libs/guitartech-auth-service-[0-9]*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
