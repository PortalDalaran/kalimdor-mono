FROM eclipse-temurin:25-jre-font

MAINTAINER dockerman

ENV JAVA_OPTS "-Xms2048m -Xmx2048m -Xss1024K -XX:+UseG1GC -XX:MetaspaceSize=256m -XX:MaxMetaspaceSize=256m"
# JDK 24+ 对 sun.misc.Unsafe 内存访问默认 warn；fastjson2 2.0.x 仍走 Unsafe（2.1 才换 VarHandle），允许以免刷屏
ENV JAVA_VMS "--add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED --add-opens java.base/java.lang.invoke=ALL-UNNAMED --add-opens java.base/java.io=ALL-UNNAMED --add-opens java.base/java.util=ALL-UNNAMED --add-opens java.base/java.util.concurrent=ALL-UNNAMED --add-opens java.rmi/sun.rmi.transport=ALL-UNNAMED --sun-misc-unsafe-memory-access=allow"
ENV SPRING_CONFIG_FILES="/data/kalimdor/conf/application.yaml,/data/kalimdor/conf/application-prod.yaml"
ENV LOGGING_CONFIG="/data/kalimdor/conf/logback-spring.xml"

ARG JAR_FILE
COPY ${JAR_FILE} app.jar
COPY ./data/font/ /usr/share/fonts/
RUN echo "Asia/Shanghai" > /etc/timezone
# 主 jar 进镜像；依赖不 COPY，由宿主机 /data/kalimdor/lib 挂载后经 PropertiesLauncher 加载
ENTRYPOINT java $JAVA_OPTS $JAVA_VMS -Djava.security.egd=file:/dev/./urandom -Dloader.path=/data/kalimdor/lib -jar /app.jar --spring.config.location=$SPRING_CONFIG_FILES --logging.config=$LOGGING_CONFIG
