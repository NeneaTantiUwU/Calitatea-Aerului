FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY .mvn ./.mvn
COPY mvnw pom.xml ./
# Bibliotecile se descarcă separat, ca să nu se repete la fiecare schimbare de cod.
RUN ./mvnw -B -ntp dependency:go-offline
COPY src ./src
RUN ./mvnw -B -ntp package -Dmaven.test.skip=true

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/lib ./lib
COPY --from=build /app/target/server.jar ./
USER nobody
CMD ["java", "-jar", "server.jar"]
