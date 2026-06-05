#!/bin/sh


java -Dlogback.configurationFile=config/logback-client.xml \
     -Dvertx.logger-delegate-factory-class-name=io.vertx.core.logging.SLF4JLogDelegateFactory \
     -jar xcp-uart-vertx-host-example/build/libs/xcp-uart-vertx-host-example-1.0.2-SNAPSHOT-fat.jar
