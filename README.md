# Usage Guide

This **Git** branch contains the source code of the **[TPC-C](https://www.tpc.org/tpcc/)** Web API based on the **[Spring](https://spring.io/)** framework.

```
# Git branches:
micronaut-api -> X
quarkus-api -> X
spring-api -> current branch
workload-toolkit -> X
main -> X
```

To switch from one source code to another, execute the following command from the root directory of the repository;
```shell
git checkout {One branch name defined above}
```

**Table of Contents**

- [Build and Run on Traditional Java Virtual Machine](#Build-and-Run-on-Traditional-Java-Virtual-Machine)
- [Build and Run as a Native Binary](#Build-and-Run-as-a-Native-Binary)
- [Build and Run with Docker](#Build-and-Run-with-Docker)
- [Runtime Arguments](#Runtime-Arguments)
- [Additional Information](#Additional-Information)
- [Acknowledgement](#Acknowledgement)
- [License](#License)

## Execution Preamble

To run the built Web application, a **PostgreSQL** database listening on port **5432** is required.
With docker, an instance can be started with the command:
```shell
docker run --rm --net=host -d -e POSTGRES_USER=admin -e POSTGRES_HOST_AUTH_METHOD=trust -e POSTGRES_PASSWORD=password -e POSTGRES_DB=benchbase -v /tmp/postgresqlvolume/:/var/lib/postgresql/data --name pg_database postgres:16.4-alpine3.20
```

Finally, the database schema must have been created using the workload toolkit (See the `workload-toolkit` branch).

## Build and Run on Traditional Java Virtual Machine

This section describes how to build and run the application on a traditional **Java** Virtual Machine (JVM) and as a native binary using **[Oracle GraalVM Native Image](https://www.graalvm.org/latest/reference-manual/native-image/)**.


### Build as a Java Archive (JAR)

To package the application as a **Java Archive (JAR)**, execute the following command from the root directory of the repository:

```shell
./mvnw clean package
```

This will generate the application artifacts in the `target` directory.

### Run on a Traditional Java Virtual Machine

Once built, the application can be executed using a standard **Java** Virtual Machine:

```shell
export DB_IP_ADDRESS=127.0.0.1; java -jar target/tpcc-api.jar
```

## Build and Run as a Native Binary

If **Oracle GraalVM Native Image** is installed, the application can be compiled into a standalone binary.

### Build as a Native Binary

To build the application as a native binary, execute the following command from the root directory of the repository:
```shell
./mvnw clean package -Pnative
```

This will generate the binary executable in the `target` folder.

### Run as a Native Binary

Once built, execute the binary as follows:
```shell
export DB_IP_ADDRESS=127.0.0.1; ./target/tpcc-api
```

---

## Build and Run with Docker

If **[Docker](https://www.docker.com/)** is installed, the application can be containerized.

### Build and Run on a Traditional Java Virtual Machine with Docker

To build a **Docker** image of the application packaged as a **Java Archive (JAR)**, execute the following command from the root directory of the repository:
```shell
docker build -f docker/java-classic.Dockerfile --no-cache -t spring-tpcc-web-api-jar:latest .
```

Once the image is built, start a container using:
```shell
docker run --rm --net=host -e DB_IP_ADDRESS=127.0.0.1 --name=spring-tpcc-web-api-jar spring-tpcc-web-api-jar:latest
```

*Note: The `--net=host` option ensures that the container shares the host network, allowing seamless communication with the database or other services running on the host.*

### Build and Run as a Native Binary with Docker

To build a **Docker** image containing the native binary version of the application, run the following command from the root directory of the repository:
```shell
docker build -f docker/graalvm.Dockerfile --no-cache -t spring-tpcc-web-api-aot-graalvm:latest .
```

*Note: A warning message "SLF4J(W): No SLF4J providers were found." can be ignored (This warning is related to the Spring configuration for the compiler, but does not cause any known runtime bugs).*

Then, start a container using:
```shell
docker run --rm --net=host -e DB_IP_ADDRESS=127.0.0.1 --name=spring-tpcc-web-api-aot-graalvm spring-tpcc-web-api-aot-graalvm:latest
```

*Note: The `--net=host` option ensures that the container shares the host network, allowing seamless communication with the database or other services running on the host.*

---

## Runtime Arguments

Additional runtime arguments can be passed to the application.
For example, `--spring.datasource.hikari.maximum-pool-size=10` can be used as follows:
```shell
export DB_IP_ADDRESS=127.0.0.1; java -jar target/tpcc-api.jar --spring.datasource.hikari.maximum-pool-size=10
```
Refer to the **Spring** framework documentation for further details on available configuration options.
To pass arguments to **Docker** images, see the *entrypoint* files in the `docker` directory.


## Additional Information

### Port Configuration

By default, applications developed with the **Spring** framework listen on port **8080**.
For the **[PostgreSQL](https://www.postgresql.org/)** database, the default port is **5432**.
If modifications to the network configuration are required, the `src/main/resources/application.properties` file should be updated accordingly.

### Docker Root Privileges

Root privileges might be required to build and run **Docker** images.
Granting these privileges through the **Docker** group can introduce security risks, as the **Docker** group provides root-level access to the user:
**Proceed at your own risk.**

```shell
sudo groupadd docker
sudo usermod -aG docker $USER
# Enable changes to groups without rebooting:
newgrp docker
```

For more information on the security implications of granting **Docker** root privileges, refer to the [Docker Daemon Attack Surface](https://docs.docker.com/engine/security/#docker-daemon-attack-surface) guide.

---

# Acknowledgement

This project leverages several open-source technologies, which may be trademarks of their respective owners.

The workload toolkit is based on **[BenchBase](https://github.com/cmu-db/benchbase) (formerly [OLTPBench](https://github.com/oltpbenchmark/oltpbench/))**.
We acknowledge and thank the contributors of this open-source tool.
While the **Maven** *groupId* is `com.oltpbenchmark` and **Java** package names are prefixed accordingly, this does not imply any affiliation between this repository's contributors and the **BenchBase** maintainers.

# License

Software materials provided for anonymous peer review are licensed under the BSD 3-Clause license.