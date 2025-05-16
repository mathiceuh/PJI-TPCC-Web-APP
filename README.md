# Usage Guide

This **Git** branch contains the source code of the **[TPC-C](https://www.tpc.org/tpcc/)** workload toolkit based on the **[BenchBase](https://github.com/cmu-db/benchbase) (formerly [OLTPBench](https://github.com/oltpbenchmark/oltpbench/))** project.

```
# Git branches:
micronaut-api -> X
quarkus-api -> X
spring-api -> X
workload-toolkit -> current branch
main -> X
```

To switch from one source code to another, execute the following command from the root directory of the repository;
```shell
git checkout {One branch name defined above}
```

**Table of Contents**

- [Build and Run on Traditional Java Virtual Machine](#Build-and-Run-on-Traditional-Java-Virtual-Machine)
- [Build and Run with Docker](#Build-and-Run-with-Docker)
- [Runtime Arguments](#Runtime-Arguments)
- [Additional Information](#Additional-Information)
- [Acknowledgement](#Acknowledgement)
- [License](#License)

## Build and Run on Traditional Java Virtual Machine

This section describes how to build and run the workload toolkit on a traditional **Java** Virtual Machine (JVM).

### Build as a Java Archive (JAR)

To package the application as a **Java Archive (JAR)**, execute the following command from the root directory of the repository:

```shell
./mvnw clean package
```

This will generate the application artifacts in the `target` directory.

### Run on a Traditional Java Virtual Machine

Once built, the application can be executed using a standard **Java** Virtual Machine:

```shell
java -jar target/benchbase-tpcc-http.jar
```

*Note: Attempting to run the workload toolkit outside the `target` directory can cause a variety of errors due to unresolved dependencies.*
*Note 2: See [Runtime Arguments](#Runtime-Arguments) for supported runtime options.*

---

## Build and Run with Docker

If **[Docker](https://www.docker.com/)** is installed, the application can be containerized.

### Build and Run on a Traditional Java Virtual Machine with Docker

To build a **Docker** image of the application packaged as a **Java Archive (JAR)**, execute the following command from the root directory of the repository:
```shell
docker build -f docker/Dockerfile --no-cache -t tpcc-web-api-workload-toolkit-jar:latest .
```

Once the image is built, start a container using:
```shell
docker run --rm --net=host --name=tpcc-web-api-workload-toolkit tpcc-web-api-workload-toolkit-jar:latest
```

*Note: The `--net=host` option ensures that the container shares the host network, allowing seamless communication with the database or other services running on the host.*
*Note 2: See [Runtime Arguments](#Runtime-Arguments) for supported runtime options.*

---

## Runtime Arguments

### Required Arguments

- **`-b`**: This workload toolkit supports only the **TPC Benchmark C**. Therefore, the `-b` option must always be set to `tpcc`.
- **`-c`**: To configure the workload toolkit, provide a configuration file using the `-c` argument. When using a Docker image, mount a volume containing the file to the appropriate path.

**Example:**
```shell
java -jar target/benchbase-tpcc-http.jar -b tpcc -c config/postgres/sample_tpcc_config.xml
```

#### Setting Up the Database

Before running the workload against a web application, the database must be created and populated with the **TPC-C** dataset.
A **PostgreSQL** database must be available on port **5432**. If using **Docker**, an instance can be started using:
```shell
docker run --rm --net=host -d -e POSTGRES_USER=admin -e POSTGRES_HOST_AUTH_METHOD=trust -e POSTGRES_PASSWORD=password -e POSTGRES_DB=benchbase -v /tmp/postgresqlvolume/:/var/lib/postgresql/data --name pg_database postgres:16.4-alpine3.20
```

*Note: The `--net=host` option ensures that the container shares the host network, allowing seamless communication with the database or other services running on the host.*

Then to create the database schema and populate it with data, use the `--create=true` and `--load=true` arguments.
**Example:**
```shell
java -jar target/benchbase-tpcc-http.jar -b tpcc -c config/postgres/sample_tpcc_config.xml --create=true --load=true
```

**Example using a containerized workload toolkit:**
```shell
docker run --rm --net=host -v $(pwd)/config/:/application/config/ --name=tpcc-web-api-workload-toolkit tpcc-web-api-workload-toolkit-jar:latest -b tpcc -c /application/config/postgres/sample_tpcc_config.xml --create=true --load=true
```

*Note: A default configuration is provided in the image, which assumes the use of a database running on 127.0.0.1.*
*Note 2: The `--net=host` option ensures that the container shares the host network, allowing seamless communication with the database or other services running on the host.*

#### Executing the Workload

Once the database is set up and populated, start a web application (refer to relevant **Git** branches for implementation details / launch a web application as a container).

With all backend services ready, execute the workload using the `--execute=true` argument.
**Example:**
```shell
java -jar target/benchbase-tpcc-http.jar -b tpcc -c config/postgres/sample_tpcc_config.xml --execute=true
```

**Example using a containerized workload toolkit:**
```shell
mkdir -p $(pwd)/results/ && docker run --rm --net=host -v $(pwd)/config/:/application/config/ --user $(id -u):$(id -g) -v $(pwd)/results/:/results/ --name=tpcc-web-api-workload-toolkit tpcc-web-api-workload-toolkit-jar:latest -b tpcc -c /application/config/postgres/sample_tpcc_config.xml --execute=true -d /results/
```

*Note: A default configuration is provided in the image, which assumes that both the database and web application are listening on 127.0.0.1.*
*Note 2: To ensure that measurements are saved on the host, the rights of the output directory must match those of the container user.*
*Note 3: The `--net=host` option ensures that the container shares the host network, allowing seamless communication with the database or other services running on the host.*

---

## Additional Information

### Port Configuration

By default, all web applications implemented in others branches listen on port **8080**.
For the **[PostgreSQL](https://www.postgresql.org/)** database, the default port is **5432**.
If modifications to the network configuration are required, update `config/postgres/sample_tpcc_config.xml`, particularly the `<httpServerHost>` (for web application connections) and `<url>` (for database connections).

### Accessing the Database (When Running as a Container)

To access the database while running in a container, use:
```shell
docker exec -it pg_database psql -d benchbase -U admin --no-password
```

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

This toolkit is based on **BenchBase**.
We acknowledge and thank the contributors of this open-source tool.
While the **Maven** *groupId* is `com.oltpbenchmark` and **Java** package names are prefixed accordingly, this does not imply any affiliation between this repository's contributors and the **BenchBase** maintainers.

# License

Software materials provided for anonymous peer review are licensed under the BSD 3-Clause license.
