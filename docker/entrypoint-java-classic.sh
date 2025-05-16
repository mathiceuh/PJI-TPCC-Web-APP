#!/bin/sh
# The `spring.aot.enabled` argument is mandatory to effectively enable aot optimizations.
# "$@" used to pass arguments such as "--spring.datasource.hikari.maximum-pool-size=10" from the cmd line
exec java -Dspring.aot.enabled=true -jar /application/application.jar "$@"