FROM eclipse-temurin:11-jre
WORKDIR /opt/app

COPY target/*.jar /opt/app/app.jar

ENV JAVA_OPTS="-Xms256m -Xmx512m"

EXPOSE 8080

# optional: non-root user
RUN groupadd -r app && useradd -r -u 10001 -g app -d /nonexistent -s /usr/sbin/nologin app \
  && chown -R app:app /opt/app
USER app

CMD ["sh", "-c", "java $JAVA_OPTS -jar /opt/app/app.jar"]
