# Use official SBT image with Java 17
FROM sbtscala/scala-sbt:eclipse-temurin-jammy-17.0.5_8_1.8.2_2.13.10

# Set working directory inside container
WORKDIR /app

# Copy build files first (for better Docker layer caching)
COPY build.sbt .
COPY project/ project/

# Download dependencies (cached if build.sbt hasn't changed)
RUN sbt update

# Copy source code
COPY . .

# Compile the application
RUN sbt compile stage

# Expose port 9000
EXPOSE 9000

# Run the application
CMD ["target/universal/stage/bin/doctor-patient-matchmaking"]