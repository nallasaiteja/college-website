# College On-Premises PostgreSQL Automated Backup Script (Windows PowerShell)
param(
    [string]$BackupDir = "C:\CollegeERP_Backups",
    [string]$ContainerName = "infra-postgres-1",
    [string]$DatabaseName = "merugu_college_erp"
)

New-Item -ItemType Directory -Force -Path $BackupDir | Out-Null
$timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
$outFile = Join-Path $BackupDir "college_erp_$timestamp.sql"

docker exec $ContainerName pg_dump -U postgres -d $DatabaseName --clean --if-exists > $outFile
Write-Host "PostgreSQL backup saved to $outFile"
