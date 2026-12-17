# zbasu-mpulse
Assignment


Containerization & Publishing Note: 

I used Docker with a multi-stage Dockerfile (maven:3.9-eclipse-temurin-17 to build the Spring Boot JAR and eclipse-temurin:17-jre-alpine as a lightweight runtime image). After authenticating with Docker Hub using docker login, I built the image via docker build and ran it in local. (I am using Rancher Desktop - Open Source)

For Local Rancher Desktop :
	Docker Build Command:
		docker build -t zbasu-mpulse:0.0.1 .

	Docker Run Command:
		docker run --rm -p 8080:8080 zbasu-mpulse:0.0.1


For Docker Hub:

	### Docker Hub Publishing and Verification Steps

1. Installed and started Docker Desktop.
2. Created a public repository `zbasu-mpulse` on Docker Hub.
3. Created a multi-stage Dockerfile to build and package the Spring Boot application.
4. Built the Docker image:
   ```bash
   docker build -t ratnamkv930/zbasu-mpulse:1.0 .
   ```
5. Logged in to Docker Hub:
   ```bash
   docker login
   ```
6. Pushed the image to Docker Hub:
   ```bash
   docker push ratnamkv930/zbasu-mpulse:1.0
   ```
7. Pulled the published image to verify it:
   ```bash
   docker pull ratnamkv930/zbasu-mpulse:1.0
   ```
8. Ran a container using the pulled image:
   ```bash
   docker run -d --name zbasu-mpulse-test -p 8081:8080 ratnamkv930/zbasu-mpulse:1.0
   ```
9. Verified the container status and application logs:
   ```bash
   docker ps
   docker logs zbasu-mpulse-test
   ```
10. Tested the API endpoint:
	```bash
    curl -i "http://localhost:8081/v1/meaningful-use?year=2014"
    ```
11. Removed the test container after successful verification:
	```bash
    docker rm -f zbasu-mpulse-test
    ```

**Docker Hub Repository:** https://hub.docker.com/r/ratnamkv930/zbasu-mpulse

**Image:** `ratnamkv930/zbasu-mpulse:1.0`