# Runbook

## Prerequisites

- JDK 17 at `D:\Program Files\Java\jdk-17` or another configured JDK 17.
- Node.js 24 or a compatible current Node.js release.
- Windows PowerShell or a terminal with the project directory available.

## Start the backend

Stop any process already using port 8080, then run:

```powershell
cd "D:\IdeaProjects\lab-reservation"
$env:JAVA_HOME = "D:\Program Files\Java\jdk-17"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd clean package -DskipTests
& "$env:JAVA_HOME\bin\java.exe" -jar ".\target\lab-reservation-1.0.0.jar"
```

The backend listens on `http://localhost:8080`. The H2 console is available at `/h2-console` while the backend is running.

## Start the frontend

```powershell
cd "D:\IdeaProjects\lab-reservation\frontend"
$nodeDir = "D:\IntelliJ IDEA 2026.2.2\node-v24.20.0-win-x64\node-v24.20.0-win-x64"
$env:Path = "$nodeDir;$env:Path"
& "$nodeDir\npm.cmd" install
& "$nodeDir\npm.cmd" run dev
```

Open `http://localhost:5173` in a browser. Vite proxies `/api` requests to port 8080.

## Production frontend build

```powershell
& "$nodeDir\npm.cmd" run build
```

The generated static files are placed in `frontend/dist`.

## MySQL profile

The default profile uses an in-memory H2 database. For persistent data, configure MySQL and start the backend with:

```powershell
$env:SPRING_PROFILES_ACTIVE = "mysql"
$env:DB_URL = "jdbc:mysql://localhost:3306/lab_reservation?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-password"
& "$env:JAVA_HOME\bin\java.exe" -jar ".\target\lab-reservation-1.0.0.jar"
```

Create the `lab_reservation` database before startup. The application initializes the tables from `schema.sql` and seed data from `data.sql`.

## Troubleshooting

- `JAVA_HOME` must point to the JDK directory, not its `bin` directory.
- If Maven cannot delete a JAR, stop the Java process using port 8080 and rerun the package command.
- A 404 response at `http://localhost:8080/` is expected because the backend exposes API paths under `/api`.
- If the frontend cannot reach the backend, verify that both ports 5173 and 8080 are running.
