#!/bin/sh

java -Dlogback.configurationFile=config/logback.xml \
     -Dvertx.logger-delegate-factory-class-name=io.vertx.core.logging.SLF4JLogDelegateFactory \
     -jar xiot-databus/build/libs/xiot-databus-1.0.5-SNAPSHOT-fat.jar

# 不需要指定cluster，因为Main.java中显式配置了Vert.x集群管理器
#     -cluster \
#     -Dhazelcast.max.no.heartbeat.seconds=5 \
#     -Dcom.hazelcast.level=INFO

