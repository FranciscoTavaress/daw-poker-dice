# Chelas Multi-Player Poker Dice

## Overview

This repository contains the implementation of the Chelas Multi-Player Poker Dice application, developed as part of the Development of a Web Application course at Instituto Superior de Engenharia de Lisboa (ISEL) for the Winter Semester 2025/2026.

The application is a multi-player Poker Dice game where players use their own devices to join lobbies, create lobbies, browse loobies, and compete in rounds based on dice combinations.

## Group 11 Members

- [51618] : Francisco Duarte Tavares
- [51619] : Martim Silva Seriz Monteiro
- [51620] : Radesh Ilesh Gamanbhai Govind

## Technologies Used

- Kotlin / Spring Boot
- PostgreSQL / JDBI
- React / Vite / TypeScript
- Docker / Docker Compose
- Nginx (Reverse Proxy & Load Balancer)

## Prerequisites

To run this project, you need the following installed:

1.  Docker Desktop
2.  Node.js (v18 or higher) and npm

## How to Start the Game (For the Host)

The person hosting the game on their computer must follow these steps to initialize the infrastructure and the frontend.

### 1\. Start the Infrastructure (Backend + DB + Nginx)

Open a terminal in the project root and execute the following commands to build and start the containers. This will start 3 backend instances to ensure high availability.

```bash
# 1. Stop old containers to ensure a clean slate
docker compose down

# 2. Build the Spring Boot JAR file
# For Mac/Linux:
./gradlew bootJar
# For Windows (Command Prompt/PowerShell):
./gradlew.bat bootJar

# 3. Build the images (Backend and Database)
docker compose build

# 4. Start the scaled system (3 Backend Servers + 1 Nginx + 1 DB)
# Note: Nginx will listen on port 80 of your computer
docker compose up -d --scale pokerdice-jdbi=3

# 5. Create admin at CreatAdmin.http
```

You can verify the system status by running `docker compose ps`. You should see 5 active containers (nginx, postgres, and 3x pokerdice-jdbi).

## How to Play Multiplayer (LAN)

For other players to join the game using their own computers or mobile devices, everyone must be connected to the same Wi-Fi or local network.

1.  **Find the Host IP:**

    * **Windows:** Open terminal and run `ipconfig`. Look for the IPv4 Address (e.g., 192.168.1.15).
    * **Mac/Linux:** Open terminal and run `ifconfig` or `ip a`.

2.  **Share the Link:**
    Other players should open their browser and navigate to: `http://<HOST_IP>:5173`

    Example: `http://192.168.1.15:5173`

## Contributing

This is an academic project.