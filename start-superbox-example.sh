#!/bin/sh

#java -jar superbox-vertx-example/build/libs/superbox-vertx-example-0.11.3-SNAPSHOT-fat.jar

java -Dlogback.configurationFile=config/logback-server.xml \
     -Dvertx.logger-delegate-factory-class-name=io.vertx.core.logging.SLF4JLogDelegateFactory \
     -jar superbox-vertx-example/build/libs/superbox-vertx-example-1.0.2-SNAPSHOT-fat.jar
