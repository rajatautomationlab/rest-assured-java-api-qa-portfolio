FROM eclipse-temurin:17-jdk-jammy

WORKDIR /work

COPY .mvn/ .mvn/
COPY pom.xml mvnw ./
RUN tr -d '\015' < mvnw > mvnw-linux && mv mvnw-linux mvnw

COPY src/ src/

ENTRYPOINT ["sh", "./mvnw", "-ntp"]
CMD ["test", "allure:report", "-Pstable"]