FROM eclipse-temurin:21.0.2_13-jdk-alpine as builder

WORKDIR /build/

COPY ./config /build/config/
COPY ./mvnw /build/mvnw
COPY ./.mvn /build/.mvn
COPY ./pom.xml /build/pom.xml
COPY ./src /build/src

RUN ./mvnw clean package

FROM eclipse-temurin:21.0.2_13-jre-alpine

# A non-root user is created.
RUN addgroup -S appgroup && adduser -S appuser -G appgroup -D -H

WORKDIR /application

COPY --chown=appuser:appgroup ./docker/entrypoint.sh /entrypoint.sh
COPY --chown=appuser:appgroup --from=builder /build/config/ /application/config/
COPY --chown=appuser:appgroup --from=builder /build/target/benchbase-tpcc-http.jar /application/application.jar

RUN chown appuser:appgroup /application && chmod 755 /entrypoint.sh

USER appuser

ENTRYPOINT ["/entrypoint.sh"]
CMD "--help"


