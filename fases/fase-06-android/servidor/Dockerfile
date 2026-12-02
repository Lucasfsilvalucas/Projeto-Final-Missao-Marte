FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY . .
# O ZIP fonte nao inclui o binario do Wrapper; obtenha a versao oficial.
ADD https://raw.githubusercontent.com/gradle/gradle/v8.7.0/gradle/wrapper/gradle-wrapper.jar /app/gradle/wrapper/gradle-wrapper.jar
RUN chmod +x gradlew && ./gradlew --no-daemon bootJar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/libs/missao-marte-servidor-0.5.0.jar /app/app.jar
EXPOSE 10000
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
