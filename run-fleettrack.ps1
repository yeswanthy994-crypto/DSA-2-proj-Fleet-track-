$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$psql = "C:\Program Files\PostgreSQL\18\bin\psql.exe"

if (!(Test-Path $psql)) {
    $psql = "C:\Program Files\PostgreSQL\18\pgAdmin 4\runtime\psql.exe"
}

if (!(Test-Path $psql)) {
    throw "Could not find psql.exe. Please check your PostgreSQL installation."
}

$dbUser = "postgres"
$dbName = "fleettrack"
$securePassword = Read-Host "Enter PostgreSQL password for user '$dbUser'" -AsSecureString
$plainPassword = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
    [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
)

$env:PGPASSWORD = $plainPassword
$databaseExists = (& $psql -h localhost -U $dbUser -d postgres -tc "SELECT 1 FROM pg_database WHERE datname = '$dbName'") |
    ForEach-Object { $_.Trim() } |
    Where-Object { $_ -eq "1" } |
    Select-Object -First 1

if ($databaseExists -ne "1") {
    & $psql -h localhost -U $dbUser -d postgres -c "CREATE DATABASE $dbName"
}

$env:FLEETTRACK_DB_URL = "jdbc:postgresql://localhost:5432/$dbName"
$env:FLEETTRACK_DB_USER = $dbUser
$env:FLEETTRACK_DB_PASSWORD = $plainPassword

Set-Location $projectRoot
javac -cp "lib\postgresql-42.7.11.jar" -d bin src\module-info.java src\App\App.java
java -cp "bin;lib\postgresql-42.7.11.jar" App.App
