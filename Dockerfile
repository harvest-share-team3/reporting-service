FROM eclipse-temurin:21-jre

WORKDIR /app

COPY build/libs/*-SNAPSHOT.jar app.jar

EXPOSE 9006

ENTRYPOINT ["java", "-jar", "app.jar"]
