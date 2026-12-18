FROM ghcr.io/ministryofjustice/laa-base-container-images/java:25-corretto-alpine

COPY --chown=1001:1001 ./equinity-historical-data/build/libs/equinity-historical-data.jar /app/app.jar

EXPOSE 8089 8188
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
