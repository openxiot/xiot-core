#!/bin/sh


java -Dlogback.configurationFile=config/logback-controller.xml \
     -Dvertx.logger-delegate-factory-class-name=io.vertx.core.logging.SLF4JLogDelegateFactory \
     -jar xcp-vertx-ws-controller-example/build/libs/xcp-vertx-ws-controller-example-1.0.2-SNAPSHOT-fat.jar
