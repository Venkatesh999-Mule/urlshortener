# URL Shortener Service

A RESTful URL Shortener built using Java 17, Spring Boot, Spring Data JPA, and MySQL.

The project includes Docker containerization, Jenkins CI/CD, Docker Hub integration, and Kubernetes deployment using Minikube.

## Tech Stack

- Java 17
- Spring Boot
- Spring Data JPA
- MySQL
- Maven
- Docker
- Docker Compose
- Jenkins
- Kubernetes
- Minikube
- Git and GitHub
- Postman

## Features

- Convert long URLs into short codes
- SHA-256 hashing for short-code generation
- Duplicate URL handling
- Short-code collision handling
- URL validation
- HTTP 302 redirects
- Click tracking
- URL statistics
- Delete short links

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/shorten | Create a short URL |
| GET | /{shortCode} | Redirect to the original URL |
| GET | /api/stats/{shortCode} | Get URL statistics |
| DELETE | /api/{shortCode} | Delete a short URL |

## Example Request

POST /api/shorten

```json
{
  "url": "https://www.google.com"
}
```

## Example Response

```json
{
  "shortCode": "ac6bb66"
}
```

## Run Locally

Requirements

- Java 17 or compatible JDK
- MySQL
- Maven or the included Maven Wrapper

Create a MySQL database named `url_shortener`.

The application requires the database connection settings described in `application.properties`.

Run the application

```bash
./mvnw spring-boot:run
```

The API runs at

http://localhost:8080

## Run with Docker

With Docker Desktop running and the local Compose environment configured, run

```bash
docker compose up --build
```

The application runs at

http://localhost:8080

Stop the containers

```bash
docker compose down
```

## Kubernetes

Start Minikube

```bash
minikube start --driver=docker
```

With the MySQL and application database settings supplied to the cluster, apply the manifests

```bash
kubectl apply -f k8s/
```

Check pods

```bash
kubectl get pods
```

Forward the application port

```bash
kubectl port-forward service/urlshortener-service 8082:8080
```

The API is available at

http://localhost:8082

## Jenkins Pipeline

The Jenkins pipeline performs these stages

1. Build the Spring Boot JAR with Maven
2. Build the Docker image
3. Push the image to Docker Hub

The pipeline is defined in `Jenkinsfile`.

## Project Structure

```text
urlshortener/
├── src/
├── k8s/
├── Dockerfile
├── docker-compose.yml
├── Jenkinsfile
├── pom.xml
└── README.md
```

## Docker Hub

https://hub.docker.com/r/mulevenkatesh/urlshortener

## Future Improvements

- Custom short aliases
- URL expiration
- Automated integration tests
- Additional monitoring