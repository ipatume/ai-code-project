# ---------- Build stage ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
# Pre-download dependencies for faster subsequent builds
RUN mvn -q -e -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

# ---------- Run stage ----------
FROM eclipse-temurin:21-jre
ENV TZ=Asia/Bangkok
WORKDIR /opt/app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
# Use environment to switch profile; default to mysql if running in Compose
ENV SPRING_PROFILES_ACTIVE=${SPRING_PROFILES_ACTIVE:-mysql}
ENTRYPOINT ["java","-jar","/opt/app/app.jar"]
