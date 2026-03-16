# A Java Demo

## Requirements
- JDK 25
- Docker

## How to run locally

1. Launch the bank simulator first
```shell script
docker compose up
```

2. Run the application
```shell
# Linux or macOS
./gradlew bootRun
# Windows
gradlew.bat bootRun
```

## Structure

- `src/` - a SpringBoot application
- `test/` - unit and integration tests
- `imposters/` - contains the bank simulator configuration. Don't change this
- `.editorconfig` - for reformatting code. Now it is 4 spaces for indent_size and tab_width
- `docker-compose.yml` - configures the bank simulator


## API Documentation
- **Swagger**: http://localhost:8090/payment-gateway-api/swagger-ui/index.html

## Health APIs
- http://localhost:8091/actuator/health/
- http://localhost:8091/actuator/health/liveness
- http://localhost:8091/actuator/health/readiness