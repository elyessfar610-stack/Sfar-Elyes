# Attend la fin de la tache de calcul SonarQube puis verifie le Quality Gate.
#
# Pourquoi ce script ?
#   SonarQube 26.x refuse d'envoyer son webhook vers une adresse privee
#   (localhost, host.docker.internal, 172.x, ...). Le site Jenkins tourne
#   derriere un ngrok, mais l'analyse Sonar est locale : le webhook ne peut
#   donc pas notifier Jenkins. Au lieu de dependre de ce webhook, on
#   interroge directement l'API SonarQube (tache CE + statut du gate).
#
# Variables lues depuis l'environnement (fournies par withSonarQubeEnv) :
#   SONAR_HOST_URL, SONAR_AUTH_TOKEN
#
# Code de sortie :
#   0 = analyse SUCCESS + Quality Gate OK
#   2 = report-task.txt absent / incomplet
#   3 = analyse en echec (FAILURE / CANCELED / timeout)
#   4 = erreur lors de la lecture du Quality Gate
#   5 = Quality Gate en echec (ERROR)

param(
    [Parameter(Mandatory = $true)][string]$ReportFile,
    [int]$TimeoutSeconds = 840
)

$ErrorActionPreference = 'Continue'

$hostUrl = $env:SONAR_HOST_URL
$token = $env:SONAR_AUTH_TOKEN

if (-not $hostUrl -or -not $token) {
    Write-Host "SONAR_HOST_URL / SONAR_AUTH_TOKEN absents de l'environnement."
    exit 2
}

if (-not (Test-Path $ReportFile)) {
    Write-Host "Rapport SonarQube introuvable : $ReportFile"
    exit 2
}

$props = @{}
Get-Content $ReportFile | ForEach-Object {
    $i = $_.IndexOf('=')
    if ($i -gt 0) {
        $props[$_.Substring(0, $i).Trim()] = $_.Substring($i + 1).Trim()
    }
}

$taskId = $props['ceTaskId']
$projectKey = $props['projectKey']
if (-not $taskId -or -not $projectKey) {
    Write-Host "report-task.txt incomplet (ceTaskId / projectKey manquant)."
    exit 2
}

Write-Host "Checking status of SonarQube task '$taskId' on server 'SonarQube'"

$basic = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("${token}:"))
$headers = @{ Authorization = "Basic $basic" }

$deadline = (Get-Date).AddSeconds($TimeoutSeconds)
$status = 'PENDING'

while ((Get-Date) -lt $deadline) {
    try {
        $task = Invoke-RestMethod -Uri "$hostUrl/api/ce/task?id=$taskId" -Headers $headers -TimeoutSec 20
        $status = $task.task.status
    }
    catch {
        Write-Host "Erreur API SonarQube (nouvel essai dans 10 s) : $($_.Exception.Message)"
        $status = 'PENDING'
    }
    Write-Host "SonarQube task '$taskId' status is '$status'"
    if ($status -in @('SUCCESS', 'FAILURE', 'CANCELED')) {
        break
    }
    Start-Sleep -Seconds 10
}

if ($status -ne 'SUCCESS') {
    Write-Host "Analyse SonarQube de '$projectKey' terminee avec le statut '$status'"
    exit 3
}

try {
    $gate = Invoke-RestMethod -Uri "$hostUrl/api/qualitygates/project_status?projectKey=$projectKey" -Headers $headers -TimeoutSec 20
    $gateStatus = $gate.projectStatus.status
}
catch {
    Write-Host "Erreur lors de la lecture du Quality Gate : $($_.Exception.Message)"
    exit 4
}

Write-Host "SonarQube task '$taskId' completed. Quality gate is '$gateStatus'"

if ($gateStatus -ne 'OK') {
    Write-Host "Quality Gate en echec pour '$projectKey' : $gateStatus"
    exit 5
}

exit 0
