#!/bin/sh


java -Dlogback.configurationFile=config/logback-server.xml \
     -Dvertx.logger-delegate-factory-class-name=io.vertx.core.logging.SLF4JLogDelegateFactory \
     -jar xcp-vertx-device-server-mqtt-example/build/libs/xcp-vertx-device-server-mqtt-example-1.0.2-SNAPSHOT-fat.jar
