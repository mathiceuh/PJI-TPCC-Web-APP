#!/bin/sh
# "$@" used to pass arguments such as "--spring.datasource.hikari.maximum-pool-size=10" from the cmd line
exec /application/application "$@"