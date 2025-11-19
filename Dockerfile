# Use an official OpenJDK runtime as a parent image
FROM openjdk:17-jdk-slim

# Use a GraalVM-based JDK image as the base
# FROM ghcr.io/graalvm/jdk:17

LABEL authors="hayrolr"

# Set the working directory in the container
WORKDIR /app

# Copy the fat jar from the build context into the container
COPY target/tcidp-*.jar app.jar

# Make port 9001 available
EXPOSE 9001

# Run the jar file
ENTRYPOINT ["java","-jar","app.jar"]