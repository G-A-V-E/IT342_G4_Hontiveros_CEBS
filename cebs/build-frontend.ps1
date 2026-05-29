# Build the frontend (Vite) and copy the production output to Spring Boot static resources
# Usage: Open PowerShell in repo root and run: .\build-frontend.ps1

$webDir = Join-Path $PSScriptRoot "web"
if (-not (Test-Path $webDir)) {
  Write-Error "web directory not found: $webDir"
  exit 1
}

Push-Location $webDir
Write-Host "Installing frontend dependencies..."
if (Test-Path "package-lock.json") {
  npm ci
} else {
  npm install
}

Write-Host "Building frontend (vite)..."
npm run build

if ($LASTEXITCODE -ne 0) {
  Write-Error "Frontend build failed"
  Pop-Location
  exit $LASTEXITCODE
}

$distDir = Join-Path $webDir "dist"
if (-not (Test-Path $distDir)) {
  Write-Error "Build output not found: $distDir"
  Pop-Location
  exit 1
}

Pop-Location

$targetStatic = Join-Path $PSScriptRoot "src\main\resources\static"
Write-Host "Copying build output to $targetStatic"
if (Test-Path $targetStatic) {
  Remove-Item $targetStatic -Recurse -Force
}

New-Item -ItemType Directory -Path $targetStatic | Out-Null

Copy-Item -Path (Join-Path $distDir "*") -Destination $targetStatic -Recurse -Force
Write-Host "Frontend build copied to Spring Boot static resources."
exit 0
