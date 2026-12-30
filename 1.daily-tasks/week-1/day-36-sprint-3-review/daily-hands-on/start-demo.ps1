$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '../../../../2.project/JFS-27-IT-Helpdesk/ticket-service')
try {
    mvn test "-Dtest=Day35Tests"
    if ($LASTEXITCODE -ne 0) { throw 'Day35Tests failed' }
    [xml]$report = Get-Content 'target/surefire-reports/TEST-com.hcl.jfs27.ticket.Day35Tests.xml' -Raw
    $classpath = ($report.testsuite.properties.property | Where-Object name -eq 'java.class.path').value
    if (!$classpath) { throw 'Missing test classpath' }
    $arguments = @(
        '-cp'
        ('"' + $classpath.Replace('\','/') + '"')
        '-Dspring.devtools.restart.enabled=false'
        'com.hcl.jfs27.ticket.TicketServiceApplication'
        '--spring.profiles.active=test'
        '--server.address=127.0.0.1'
        '--server.port=18336'
        '--spring.datasource.url=jdbc:h2:mem:day36;MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=COMMENT;DB_CLOSE_DELAY=-1'
        '--spring.datasource.username=sa'
        '--spring.datasource.password='
        '--debug=false'
    )
    Set-Content target/day36.args $arguments -Encoding ascii
    java '@target/day36.args'
} finally {
    Pop-Location
}
