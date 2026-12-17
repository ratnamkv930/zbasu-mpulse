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

	Using Powershell
	docker login
	docker build -t <my-dockerhub-username>/zbasu-mpulse:0.0.1 .
	docker push <my-dockerhub-username>/zbasu-mpulse:0.0.1