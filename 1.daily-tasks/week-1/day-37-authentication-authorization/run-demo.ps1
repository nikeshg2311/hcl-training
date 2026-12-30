$ErrorActionPreference = 'Stop'
$root = (Resolve-Path "$PSScriptRoot/../../..").Path
$project = "$root/2.project/JFS-27-IT-Helpdesk"
$build = "$project/ticket-service/target"
$oldDebug = $env:DEBUG
$env:DEBUG = 'false'
$services = @(
    "$PSScriptRoot/daily-hands-on/BooksAPI/target/books-api-0.0.1-SNAPSHOT.jar"
    "$project/auth-service/target/auth-service-1.0-SNAPSHOT.jar"
    "$build/ticket-service-1.0-SNAPSHOT-boot.jar"
)
$processes = @()
$names = 'USER','ADMIN','EMPLOYEE','AGENT','TEAM_LEAD'
$previous = @{}
foreach ($name in $names) {
    $key = "DAY37_${name}_PASSWORD"
    $previous[$key] = [Environment]::GetEnvironmentVariable($key)
    [Environment]::SetEnvironmentVariable($key,[guid]::NewGuid().ToString('N'))
}
try {
    foreach ($jar in $services) {
        $file = Get-Item -LiteralPath $jar
        $processes += Start-Process java -ArgumentList @('-Xmx256m','-XX:ActiveProcessorCount=2','-jar', ('"' + $file.FullName + '"'), '--spring.profiles.active=demo','--debug=false') -WindowStyle Hidden -PassThru -RedirectStandardOutput "$build/$($file.BaseName).log" -RedirectStandardError "$build/$($file.BaseName).err"
    }
    foreach ($port in 8080,8082,8081) {
        $deadline = (Get-Date).AddSeconds(180)
        while ($true) {
            if ($processes.HasExited -contains $true) { throw "A service failed. Check $build logs." }
            if ((Get-Date) -gt $deadline) { throw "Timeout on port $port" }
            try {
                $client = [System.Net.Sockets.TcpClient]::new('127.0.0.1',$port)
                $client.Dispose()
                break
            } catch { Start-Sleep -Seconds 1 }
        }
    }
    Start-Sleep -Seconds 2
    node "$PSScriptRoot/run-collection.cjs"
    if ($LASTEXITCODE -ne 0) { throw 'Newman failed' }
} finally {
    foreach ($proc in $processes) {
        if (!$proc.HasExited) { Stop-Process -InputObject $proc }
    }
    $env:DEBUG = $oldDebug
    foreach ($key in $previous.Keys) { [Environment]::SetEnvironmentVariable($key,$previous[$key]) }
}
