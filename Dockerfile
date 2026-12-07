# syntax=docker/dockerfile:1
# ============================================================
# Image Docker de SecureTask : construction en 2 étapes
#  1. "build"   : image Maven + JDK pour compiler (lourde, jetée ensuite)
#  2. finale    : image JRE Alpine minimale, utilisateur non-root
# ============================================================

# ---------- Étape 1 : compilation ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# On copie d'abord le pom.xml seul : tant qu'il ne change pas,
# Docker réutilise la couche des dépendances déjà téléchargées (build plus rapide).
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Puis le code source, et on construit le .jar.
# Les tests sont exécutés dans la CI (job build-test) avant la construction de l'image.
COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- Étape 2 : image d'exécution ----------
FROM eclipse-temurin:21-jre-alpine

# Applique les correctifs de sécurité Alpine publiés après l'image de base
# (sinon Trivy trouve des CVE corrigeables dans openssl, busybox...).
RUN apk upgrade --no-cache

# Utilisateur système sans mot de passe ni shell de connexion : le processus ne tourne jamais en root.
RUN addgroup -S app && adduser -S -G app -H -s /sbin/nologin app

WORKDIR /app
COPY --from=build --chown=app:app /build/target/securetask-0.0.1-SNAPSHOT.jar app.jar

USER app

# 8080 : application · 8081 : Actuator (health, prometheus), à ne pas publier sur Internet
EXPOSE 8080 8081

# La JVM s'adapte à la mémoire allouée au conteneur et s'arrête proprement en cas de manque de mémoire.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"

# Docker vérifie régulièrement que l'application répond.
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -qO- http://127.0.0.1:8081/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
