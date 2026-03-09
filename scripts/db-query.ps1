param(
    [Parameter(Mandatory = $true)]
    [string]$Sql
)

$dbHost = if ($env:DB_HOST) { $env:DB_HOST } else { "localhost" }
$dbPort = if ($env:DB_PORT) { $env:DB_PORT } else { "3306" }
$dbName = if ($env:DB_NAME) { $env:DB_NAME } else { "campus_textbook_trading" }
$dbUser = if ($env:DB_USERNAME) { $env:DB_USERNAME } else { "root" }

if (-not $env:DB_PASSWORD) {
    throw "DB_PASSWORD is required."
}

$env:MYSQL_PWD = $env:DB_PASSWORD

try {
    & mysql "--default-character-set=utf8mb4" "-h$dbHost" "-P$dbPort" "-u$dbUser" $dbName "-e" $Sql
} finally {
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
}
