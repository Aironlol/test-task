FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN mvn -q -DskipTests install -N
RUN mvn -q -DskipTests install -pl common
RUN mvn -q -DskipTests package -pl registrar-service

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/registrar-service/target/registrar-service-*.jar /app/app.jar
EXPOSE 8082
ENTRYPOINT ["java","-jar","/app/app.jar"]

