FROM eclipse-temurin:21.0.2_13-jdk-jammy as builder

WORKDIR /build/

COPY ./src/ /build/src/
COPY ./pom.xml /build/pom.xml
COPY ./.mvn/ /build/.mvn/
COPY ./mvnw /build/mvnw

RUN ./mvnw package

FROM eclipse-temurin:21.0.2_13-jre-jammy

# Best practice: Create a non-root user.
RUN groupadd appgroup && useradd -g appgroup --create-home --shell /bin/bash appuser

WORKDIR /application

COPY --chown=appuser:appgroup ./docker/entrypoint-java-classic.sh /entrypoint.sh
COPY --chown=appuser:appgroup --from=builder /build/target/tpcc-api.jar /application/application.jar

RUN chmod 755 /entrypoint.sh

USER appuser

EXPOSE 8080

ENTRYPOINT ["/entrypoint.sh"]