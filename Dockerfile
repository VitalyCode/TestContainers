FROM openjdk:17-jdk-alpine

WORKDIR /app

COPY target/SpringBoot-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

# Запустим приложение при старте контейнера
CMD ["java", "-jar", "app.jar"]