FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY . .

RUN chmod +x gradlew
RUN ./gradlew bootJar

CMD ["java", "-jar", "build/libs/app-0.0.1-SNAPSHOT.jar"]
