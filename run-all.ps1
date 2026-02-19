# Start infrastructure (Redis, Kafka) then all microservices.
# Requires: Java 21, Maven. Optional: Docker for Redis + Kafka.

$ErrorActionPreference = "Stop"
$root = $PSScriptRoot

# 1. Start Redis + Kafka if Docker is available
try {
    Push-Location $root
    docker compose up -d 2>$null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Waiting for Redis and Kafka to be ready..."
        Start-Sleep -Seconds 5
    }
} catch {
    Write-Host "Docker not available or compose failed. Start Redis (6379) and Kafka (9092) manually if needed."
} finally {
    Pop-Location
}

# 2. Start services in order (each in a new window or background)
$services = @(
    @{ Name = "seat-lock-service"; Dir = "seat-lock-service"; Port = "8083,9090" },
    @{ Name = "search-service";     Dir = "search-service";     Port = "8081" },
    @{ Name = "booking-service";    Dir = "booking-service";    Port = "8082" },
    @{ Name = "notification-service"; Dir = "notification-service"; Port = "8084" },
    @{ Name = "api-gateway";        Dir = "api-gateway";        Port = "8080" }
)

Write-Host "Starting services. Run each in a separate terminal:"
foreach ($s in $services) {
    Write-Host "  cd $($s.Dir); mvn spring-boot:run   # $($s.Name) ports $($s.Port)"
}
Write-Host ""
Write-Host "Or start seat-lock first (gRPC 9090), then search, booking, notification, api-gateway."
Write-Host "Test: GET http://localhost:8080/api/search?q=av"

# Start first service in background so user sees one running
Push-Location (Join-Path $root "seat-lock-service")
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PWD'; mvn spring-boot:run"
Pop-Location
Write-Host "Started seat-lock-service in a new window. Start the others in separate terminals as above."
