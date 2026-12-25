FROM node:24-bookworm-slim AS website-assets
WORKDIR /app/frontend
COPY website/frontend/package*.json ./
RUN npm ci
COPY website/frontend/ ./
RUN npm run build

FROM eclipse-temurin:25-jdk AS website-build
WORKDIR /app/backend
COPY website/backend/ ./
COPY --from=website-assets /app/frontend/dist/ src/main/resources/static/
COPY --from=website-assets /app/frontend/.build/blog.json src/main/resources/seed/blog.json
RUN sh ./mvnw -B -ntp -Dmaven.test.skip=true package

FROM eclipse-temurin:25-jdk AS stats-build
WORKDIR /app
COPY backend/remediaStats/.mvn/ .mvn/
COPY backend/remediaStats/mvnw backend/remediaStats/pom.xml ./
COPY backend/remediaStats/src/ src/
COPY deployment/stats-application.properties src/main/resources/application.properties
RUN sh ./mvnw -B -ntp -Dmaven.test.skip=true package

FROM eclipse-temurin:25-jre
RUN apt-get update && apt-get install -y --no-install-recommends curl nginx && rm -rf /var/lib/apt/lists/* \
    && groupadd --system remedia && useradd --system --gid remedia --home-dir /app remedia
WORKDIR /app
COPY --from=website-build /app/backend/target/remedia-web.jar website.jar
COPY --from=stats-build /app/target/remediaStats-*.jar gestiuni.jar
COPY deployment/nginx.conf deployment/management.conf deployment/website-preview.conf deployment/health.conf deployment/website-health.conf deployment/start.sh ./
COPY frontend/login/ /app/gestiuni/login/
COPY frontend/logout/ /app/gestiuni/logout/
COPY frontend/necesar/ /app/gestiuni/necesar/
COPY frontend/nerulate/ /app/gestiuni/nerulate/
COPY frontend/shared/ /app/gestiuni/shared/
COPY frontend/taskuri/ /app/gestiuni/taskuri/
COPY frontend/termen_scurt/ /app/gestiuni/termen_scurt/
USER remedia
EXPOSE 10000
ENTRYPOINT ["bash", "/app/start.sh"]
