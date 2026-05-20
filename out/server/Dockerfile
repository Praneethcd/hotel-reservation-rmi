FROM openjdk:17-jdk-slim

WORKDIR /app

# Copy all source folders into the container
COPY common/ ./common/
COPY server/ ./server/
COPY client/ ./client/

# Create an output directory and compile the Java classes
RUN mkdir out
RUN javac -d out common/*.java server/*.java client/*.java

# Inform Railway that the app communicates via TCP
EXPOSE 1099

# Run the server using the compiled classpath
CMD ["java", "-cp", "out", "server.ReservationServer"]