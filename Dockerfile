FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN mvn -q -DskipTests clean package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/minis-shop.jar /app/minis-shop.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/minis-shop.jar"]
