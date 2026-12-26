param(
    [Parameter(Mandatory = $true)][long]$ShowtimeId,
    [Parameter(Mandatory = $true)][long]$SeatId,
    [Parameter(Mandatory = $true)][string]$OtherCustomerUsername,
    [Parameter(Mandatory = $true)][string]$OtherCustomerPassword,
    [string]$BaseUrl = 'http://localhost:8080/MovieTicketBooking-1.0-SNAPSHOT'
)

$ErrorActionPreference = 'Stop'
$runId = [guid]::NewGuid().ToString('N')
$scratch = Join-Path ([System.IO.Path]::GetTempPath()) "cinema-api-$runId"
New-Item -ItemType Directory -Path $scratch | Out-Null

function Invoke-CinemaApi {
    param(
        [string]$Method,
        [string]$Url,
        [string]$CookieJar,
        [string]$OutputFile,
        [string[]]$Headers = @(),
        [string]$Body
    )
    $curlArgs = @('-sS', '-o', $OutputFile, '-w', '%{http_code}', '-b', $CookieJar,
        '-c', $CookieJar, '-X', $Method, '-H', 'Accept: application/json')
    foreach ($header in $Headers) { $curlArgs += @('-H', $header) }
    if ($null -ne $Body) { $curlArgs += @('--data-binary', $Body) }
    $curlArgs += $Url
    $status = [int](& curl.exe @curlArgs)
    $json = $null
    if ((Test-Path -LiteralPath $OutputFile) -and (Get-Item -LiteralPath $OutputFile).Length -gt 0) {
        $json = Get-Content -LiteralPath $OutputFile -Raw | ConvertFrom-Json
    }
    [pscustomobject]@{ Status = $status; Json = $json; Body = $OutputFile }
}

function Assert-Status {
    param($Result, [int]$Expected, [string]$Label)
    if ($Result.Status -ne $Expected) {
        $body = if ($Result.Json) { $Result.Json | ConvertTo-Json -Compress -Depth 8 } else { '' }
        throw "$Label expected HTTP $Expected, received $($Result.Status). $body (response: $($Result.Body))"
    }
    Write-Host "$Label -> HTTP $Expected"
}

$customerCookies = Join-Path $scratch 'customer.cookies'
$otherCookies = Join-Path $scratch 'other-customer.cookies'
$headersFile = @('Content-Type: application/json')
$customerLogin = Invoke-CinemaApi POST "$BaseUrl/api/auth/login" $customerCookies `
    (Join-Path $scratch 'customer-login.json') $headersFile `
    (@{ username = 'demo-customer'; password = 'Customer123!' } | ConvertTo-Json -Compress)
Assert-Status $customerLogin 200 'Customer login'
$customerCsrf = $customerLogin.Json.csrfToken
$customerToken = $customerLogin.Json.accessToken

$movies = Invoke-CinemaApi GET "$BaseUrl/api/movies" $customerCookies `
    (Join-Path $scratch 'movies.json')
Assert-Status $movies 200 'Public movies'
$showtimes = Invoke-CinemaApi GET "$BaseUrl/api/showtimes" $customerCookies `
    (Join-Path $scratch 'showtimes.json')
Assert-Status $showtimes 200 'Public showtimes'
$seats = Invoke-CinemaApi GET "$BaseUrl/api/showtimes/$ShowtimeId/seats" $customerCookies `
    (Join-Path $scratch 'seats.json')
Assert-Status $seats 200 'Public seat map'
$selectedSeat = @($seats.Json.rows | ForEach-Object { $_.seats } |
    Where-Object { $_.id -eq $SeatId } | Select-Object -First 1)
if ($selectedSeat.Count -eq 0) { throw "Seat $SeatId is not in showtime $ShowtimeId." }
if ($selectedSeat[0].taken) { throw "Seat $SeatId is already taken. Choose a free seat ID and rerun." }

$bookingBody = @{ showtimeId = $ShowtimeId; seatIds = @($SeatId) } | ConvertTo-Json -Compress
$customerHeaders = @('Content-Type: application/json', "X-CSRF-Token: $customerCsrf",
    "Authorization: Bearer $customerToken")
$booking = Invoke-CinemaApi POST "$BaseUrl/api/reservations" $customerCookies `
    (Join-Path $scratch 'reservation.json') $customerHeaders $bookingBody
Assert-Status $booking 201 'Book selected seat'
$reservationCode = $booking.Json.confirmationCode
Write-Host "Confirmation code: $reservationCode"

$duplicate = Invoke-CinemaApi POST "$BaseUrl/api/reservations" $customerCookies `
    (Join-Path $scratch 'duplicate.json') $customerHeaders $bookingBody
Assert-Status $duplicate 409 'Book the same seat again'

$otherLogin = Invoke-CinemaApi POST "$BaseUrl/api/auth/login" $otherCookies `
    (Join-Path $scratch 'other-login.json') $headersFile `
    (@{ username = $OtherCustomerUsername; password = $OtherCustomerPassword } | ConvertTo-Json -Compress)
Assert-Status $otherLogin 200 'Second customer login'
$otherCsrf = $otherLogin.Json.csrfToken
$otherToken = $otherLogin.Json.accessToken
$otherRead = Invoke-CinemaApi GET "$BaseUrl/api/reservations/$reservationCode" $otherCookies `
    (Join-Path $scratch 'other-read.json') @("X-CSRF-Token: $otherCsrf", "Authorization: Bearer $otherToken")
Assert-Status $otherRead 404 'Second customer reads the reservation'

Write-Host "Responses and cookie jars are in $scratch"
