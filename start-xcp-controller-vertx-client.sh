#!/bin/sh


java -Dlogback.configurationFile=config/logback-client.xml \
     -Dvertx.logger-delegate-factory-class-name=io.vertx.core.logging.SLF4JLogDelegateFactory \
     -jar xcp-vertx-controller-client-example/build/libs/xcp-vertx-controller-client-example-1.0.2-SNAPSHOT-fat.jar
