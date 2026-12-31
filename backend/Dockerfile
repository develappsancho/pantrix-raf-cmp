# The shop's server, built from this folder alone: docker build -t raf-backend backend
# The jar is the same for every processor, so it is built on this computer's own, whatever the image is for.
FROM --platform=$BUILDPLATFORM eclipse-temurin:21-jdk AS build
WORKDIR /src
COPY gradlew settings.gradle.kts gradle.properties ./
COPY gradle gradle
COPY config config
COPY app app
RUN --mount=type=cache,target=/root/.gradle ./gradlew --no-daemon -q :app:bootJar

FROM eclipse-temurin:21-jre
RUN useradd --system --no-create-home raf
USER raf
COPY --from=build /src/app/build/libs/raf-backend.jar /raf-backend.jar
# In a container the way in is the port Docker opens.
ENV RAF_ADDRESS=0.0.0.0
EXPOSE 8190
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/raf-backend.jar"]
