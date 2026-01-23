FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN mvn -q -DskipTests install -N
RUN mvn -q -DskipTests install -pl common
RUN mvn -q -DskipTests package -pl generator-service

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/generator-service/target/generator-service-*.jar /app/app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/app.jar"]

