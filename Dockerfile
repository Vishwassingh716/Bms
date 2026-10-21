FROM eclipse-temurin:21-jdk
ADD target/bms-0.0.1-SNAPSHOT.jar bms-0.0.1-SNAPSHOT.jar

ENTRYPOINT ["java", "-jar", "/bms-0.0.1-SNAPSHOT.jar"]