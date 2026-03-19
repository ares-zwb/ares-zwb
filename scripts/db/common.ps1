function Get-DatabaseSettings {
    $dbUrl = if ($env:SPRING_DATASOURCE_URL) { $env:SPRING_DATASOURCE_URL } elseif ($env:DB_URL) { $env:DB_URL } else { $null }
    $dbHost = if ($env:DB_HOST) { $env:DB_HOST } else { "localhost" }
    $dbPort = if ($env:DB_PORT) { $env:DB_PORT } else { "3306" }
    $dbName = if ($env:DB_NAME) { $env:DB_NAME } else { "campus_textbook_trading" }
    $dbUser = if ($env:SPRING_DATASOURCE_USERNAME) { $env:SPRING_DATASOURCE_USERNAME } elseif ($env:DB_USERNAME) { $env:DB_USERNAME } else { "root" }
    $dbPassword = if ($env:SPRING_DATASOURCE_PASSWORD) { $env:SPRING_DATASOURCE_PASSWORD } elseif ($env:DB_PASSWORD) { $env:DB_PASSWORD } else { $null }

    if (-not $dbPassword) {
        throw "SPRING_DATASOURCE_PASSWORD or DB_PASSWORD is required."
    }

    if ($dbUrl -and $dbUrl -match '^jdbc:mysql://(?<host>[^:/?#]+)(:(?<port>\d+))?/(?<name>[^?]+)') {
        $dbHost = $Matches.host
        if ($Matches.port) {
            $dbPort = $Matches.port
        }
        $dbName = $Matches.name
    }

    return @{
        Url = $dbUrl
        Host = $dbHost
        Port = $dbPort
        Name = $dbName
        User = $dbUser
        Password = $dbPassword
    }
}
