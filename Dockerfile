# ---------------------------------------------------------------------------
# Smart City Management System - container image
#
# Vercel cannot run this app: it executes Node/Python/static assets, not a JVM
# servlet container, and this project is Jakarta Servlet 6 + JSP on Tomcat.
# This image runs on any Docker host (Render, Railway, Fly.io, Koyeb, a VPS).
#
#   docker build -t smart-city .
#   docker run -p 8080:8080 -e DB_URL=... -e DB_USER=... -e DB_PASSWORD=... \
#     -e ADMIN_USERNAME=root.admin -e ADMIN_INITIAL_PASSWORD=... smart-city
# ---------------------------------------------------------------------------

# ---- stage 1: build the WAR with Maven ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src

# Module POMs first so dependency resolution is cached independently of sources
COPY pom.xml .
COPY smart-city-core/pom.xml smart-city-core/
COPY smart-city-gui/pom.xml smart-city-gui/
COPY smart-city-web/pom.xml smart-city-web/

COPY smart-city-core/src smart-city-core/src
COPY smart-city-web/src smart-city-web/src

RUN mvn -B -q -DskipTests -pl smart-city-web -am package

# ---- stage 2: run it on Tomcat 10.1 ----
FROM tomcat:10.1-jdk21-temurin

RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /src/smart-city-web/target/smart-city-web.war /usr/local/tomcat/webapps/ROOT.war
COPY docker/entrypoint.sh /usr/local/bin/smartcity-entrypoint
RUN chmod +x /usr/local/bin/smartcity-entrypoint

# DB_URL / DB_USER / DB_PASSWORD / ADMIN_USERNAME / ADMIN_INITIAL_PASSWORD are
# supplied by the host at runtime.
# Nothing sensitive is baked into the image.
EXPOSE 8080
ENTRYPOINT ["/usr/local/bin/smartcity-entrypoint"]
