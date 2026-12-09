FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY lib/postgresql-42.7.7.jar lib/postgresql-42.7.7.jar
COPY *.java ./
RUN mkdir -p target/classes \
    && javac -cp lib/postgresql-42.7.7.jar -d target/classes *.java

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/classes target/classes
COPY --from=build /app/lib lib
COPY web web
EXPOSE 8080
CMD ["java", "-cp", "target/classes:lib/postgresql-42.7.7.jar", "ResumeServer"]
