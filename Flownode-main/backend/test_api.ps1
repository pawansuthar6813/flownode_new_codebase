Write-Host "Starting Spring Boot application in background..."
$process = Start-Process -FilePath ".\mvnw.cmd" -ArgumentList "spring-boot:run" -PassThru

Write-Host "Waiting for application to start on port 8080..."
$started = $false
for ($i = 0; $i -lt 30; $i++) {
    $res = curl.exe -s -o NUL -w "%{http_code}" http://localhost:8080/actuator/health
    if ($res -eq "200") {
        $started = $true
        break
    }
    Start-Sleep -Seconds 2
}

if (-not $started) {
    Write-Host "Application failed to start within 60 seconds."
    Stop-Process -Id $process.Id -Force
    exit 1
}

Write-Host "Application started! Testing OpenAPI Spec..."
$docsCode = curl.exe -s -o NUL -w "%{http_code}" http://localhost:8080/v3/api-docs
Write-Host "OpenAPI docs status (Expected 200): $docsCode"

Write-Host "Testing API Key generation..."
$keyJson = curl.exe -s -X POST -H "Content-Type: application/json" -d "{`"name`":`"Integration Test Key`"}" http://localhost:8080/api/keys
Write-Host "Raw response from key gen: $keyJson"

$apiKey = ""
if ($keyJson -match '"key":"([^"]+)"') {
    $apiKey = $Matches[1]
}
Write-Host "Extracted Key: $apiKey"

if (-not $apiKey) {
    Write-Host "Failed to extract API key"
} else {
    Write-Host "Testing Protected Route without API Key (Should fail with 401)..."
    $unauthCode = curl.exe -s -o NUL -w "%{http_code}" http://localhost:8080/api/workflows/invalid-id/status
    Write-Host "Protected route without key status (Expected 401): $unauthCode"

    Write-Host "Testing Protected Route WITH API Key (Should not be 401)..."
    $authCode = curl.exe -s -o NUL -w "%{http_code}" -H "X-API-Key: $apiKey" http://localhost:8080/api/workflows/invalid-id/status
    Write-Host "Protected route with key status (Expected not 401, probably 404): $authCode"
}

Write-Host "Killing Java processes..."
Stop-Process -Name java -Force -ErrorAction SilentlyContinue
Write-Host "Done."
