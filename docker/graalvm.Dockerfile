# Oracle GraalVM Native Image released under the GraalVM Free Terms and Conditions (GFTC):
# See https://container-registry.oracle.com/ords/ocr/ba/graalvm/native-image
FROM container-registry.oracle.com/graalvm/native-image:21.0.2 as builder

WORKDIR /build

COPY ./src/ /build/src/
COPY ./pom.xml /build/pom.xml
COPY ./.mvn/ /build/.mvn/
COPY ./mvnw /build/mvnw

RUN ./mvnw package -Pnative

# Run in the same environment as the JRE version:
# See: https://github.com/adoptium/containers/blob/main/21/jre/ubuntu/jammy/Dockerfile
FROM ubuntu:22.04

# Best practice: Create a non-root user.
RUN groupadd appgroup && useradd -g appgroup --create-home --shell /bin/bash appuser

WORKDIR /application

COPY --chown=appuser:appgroup ./docker/entrypoint-graalvm.sh /entrypoint.sh
# See finalName in pom.xml for artifact name:
COPY --chown=appuser:appgroup --from=builder /build/target/tpcc-api /application/application
COPY --chown=appuser:appgroup --from=builder /build/target/*.so /application/

RUN chmod 755 /entrypoint.sh /application/application

USER appuser

EXPOSE 8080

ENTRYPOINT ["/entrypoint.sh"]