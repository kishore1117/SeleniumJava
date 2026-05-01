FROM eclipse-temurin:25-jdk

ENV DEBIAN_FRONTEND=noninteractive

# Install Maven + Google Chrome (for ChromeDriver via Selenium Manager) and basic deps.
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
      ca-certificates \
      curl \
      gnupg \
      maven \
    && install -m 0755 -d /etc/apt/keyrings \
    && curl -fsSL https://dl.google.com/linux/linux_signing_key.pub | gpg --dearmor -o /etc/apt/keyrings/google-linux.gpg \
    && chmod a+r /etc/apt/keyrings/google-linux.gpg \
    && echo "deb [arch=amd64 signed-by=/etc/apt/keyrings/google-linux.gpg] http://dl.google.com/linux/chrome/deb/ stable main" > /etc/apt/sources.list.d/google-chrome.list \
    && apt-get update \
    && apt-get install -y --no-install-recommends google-chrome-stable \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy Maven project
COPY pom.xml /app/pom.xml
COPY src /app/src

# Default: run in headless mode for containers
ENV HEADLESS=true

# Download dependencies first (better layer caching)
RUN mvn -q -DskipTests dependency:go-offline

CMD ["mvn", "test", "-Dheadless=true"]

