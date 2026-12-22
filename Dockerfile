FROM eclipse-temurin:21-jre
MAINTAINER baeldung.com
COPY target/ghproxy-1.0-SNAPSHOT.jar /ghproxy-1.0-SNAPSHOT.jar
ENTRYPOINT ["java", "-jar", "/ghproxy-1.0-SNAPSHOT.jar"]