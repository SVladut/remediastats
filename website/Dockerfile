FROM node:24-bookworm-slim AS frontend-build
WORKDIR /app/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM eclipse-temurin:25-jdk AS backend-build
WORKDIR /app/backend
COPY backend/ ./
COPY --from=frontend-build /app/frontend/dist/ src/main/resources/static/
COPY --from=frontend-build /app/frontend/.build/blog.json src/main/resources/seed/blog.json
RUN sh ./mvnw -B -ntp -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN groupadd --system remedia && useradd --system --gid remedia --home-dir /app remedia
COPY --from=backend-build --chown=remedia:remedia /app/backend/target/remedia-web.jar app.jar
USER remedia
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=55.0 -XX:+UseSerialGC -XX:ActiveProcessorCount=2"
EXPOSE 10000
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
