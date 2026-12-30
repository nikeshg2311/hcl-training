$ErrorActionPreference = 'Stop'
$oldDebug = $env:DEBUG
$previous = @{}
Push-Location (Join-Path $PSScriptRoot '../../../2.project/JFS-27-IT-Helpdesk/auth-service')
try {
    $env:DEBUG = 'false'
    foreach ($name in 'EMPLOYEE','EMPLOYEE2','AGENT','AGENT2','TEAM_LEAD','ADMIN') {
        $key = "DAY37_${name}_PASSWORD"
        $previous[$key] = [Environment]::GetEnvironmentVariable($key)
        [Environment]::SetEnvironmentVariable($key, [guid]::NewGuid().ToString('N'))
    }
    Copy-Item 'target/auth-service-1.0-SNAPSHOT.jar' 'target/expiry-check.jar'
    $p = Start-Process java -ArgumentList '-Xmx200m','-jar','target/expiry-check.jar','--spring.profiles.active=demo','--server.port=18382' -WindowStyle Hidden -PassThru -RedirectStandardOutput target/expiry-service.log -RedirectStandardError target/expiry-service.err
    $base = 'http://127.0.0.1:18382'
    $body = @{username='employee';password=$env:DAY37_EMPLOYEE_PASSWORD} | ConvertTo-Json
    $pair = $null
    for ($i = 0; $i -lt 50; $i++) {
        if ($p.HasExited) { throw 'Auth service failed to start' }
        try {
            $pair = Invoke-RestMethod "$base/auth/login" -Method Post -Body $body -ContentType application/json
            break
        } catch { Start-Sleep -Seconds 1 }
    }
    if ($pair.expiresIn -ne 300) { throw 'Expected 300 second lifetime' }
    $headers = @{Authorization="Bearer $($pair.accessToken)"}
    $watch = [Diagnostics.Stopwatch]::StartNew()
    $before = Invoke-WebRequest -UseBasicParsing "$base/api/auth/me" -Headers $headers
    Write-Output "Login TTL $($pair.expiresIn); initial HTTP $($before.StatusCode)"
    Start-Sleep -Seconds 302
    try {
        Invoke-WebRequest -UseBasicParsing "$base/api/auth/me" -Headers $headers | Out-Null
        throw 'Expired credential accepted'
    } catch {
        if ([int]$_.Exception.Response.StatusCode -ne 401) { throw }
    }
    $new = Invoke-RestMethod "$base/auth/refresh" -Method Post -Body (@{refreshToken=$pair.refreshToken} | ConvertTo-Json) -ContentType application/json
    $after = Invoke-WebRequest -UseBasicParsing "$base/api/auth/me" -Headers @{Authorization="Bearer $($new.accessToken)"}
    Write-Output "Elapsed $([int]$watch.Elapsed.TotalSeconds)s: expired HTTP 401; refreshed HTTP $($after.StatusCode)"
} finally {
    if ($p -and !$p.HasExited) { Stop-Process -InputObject $p }
    foreach ($key in $previous.Keys) { [Environment]::SetEnvironmentVariable($key, $previous[$key]) }
    $env:DEBUG = $oldDebug
    Pop-Location
}
