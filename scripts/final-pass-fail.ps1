$ErrorActionPreference = 'Stop'

$results = New-Object System.Collections.Generic.List[Object]

function Add-Result {
    param(
        [string]$Name,
        [string]$Expected,
        [string]$Actual,
        [bool]$Passed,
        [string]$Detail
    )
    $results.Add([PSCustomObject]@{
        Name = $Name
        Expected = $Expected
        Actual = $Actual
        Status = if ($Passed) { 'PASS' } else { 'FAIL' }
        Detail = $Detail
    }) | Out-Null
}

function Get-StatusCode {
    param(
        [string]$Method,
        [string]$Uri,
        [string]$Body = $null,
        [hashtable]$Headers = $null
    )

    try {
        $params = @{
            UseBasicParsing = $true
            Method = $Method
            Uri = $Uri
            TimeoutSec = 30
        }

        if ($null -ne $Headers) {
            $params.Headers = $Headers
        }

        if (-not [string]::IsNullOrWhiteSpace($Body)) {
            $params.ContentType = 'application/json'
            $params.Body = $Body
        }

        $resp = Invoke-WebRequest @params
        return @{ Code = [int]$resp.StatusCode; Content = $resp.Content }
    } catch {
        if ($_.Exception.Response) {
            $code = [int]$_.Exception.Response.StatusCode.value__
            $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
            $bodyText = $reader.ReadToEnd()
            $reader.Close()
            return @{ Code = $code; Content = $bodyText }
        }
        return @{ Code = -1; Content = $_.Exception.Message }
    }
}

Write-Output '=== FINAL FLOW CHECK START ==='

$healthChecks = @(
    @{ Name = 'gateway-health'; Uri = 'http://127.0.0.1:8080/health' },
    @{ Name = 'identity-health'; Uri = 'http://127.0.0.1:8081/health' },
    @{ Name = 'product-health'; Uri = 'http://127.0.0.1:8082/health' },
    @{ Name = 'order-health'; Uri = 'http://127.0.0.1:8083/health' },
    @{ Name = 'inventory-health'; Uri = 'http://127.0.0.1:8084/health' },
    @{ Name = 'payment-health'; Uri = 'http://127.0.0.1:8085/health' },
    @{ Name = 'orchestration-health'; Uri = 'http://127.0.0.1:8086/health' }
)

foreach ($h in $healthChecks) {
    $r = Get-StatusCode -Method 'GET' -Uri $h.Uri
    Add-Result -Name $h.Name -Expected '200' -Actual "$($r.Code)" -Passed ($r.Code -eq 200) -Detail $r.Content
}

$u = [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
$username = "u$u"
$email = "$username@example.com"
$registerPayload = @{ username = $username; password = 'Passw0rd!'; email = $email } | ConvertTo-Json -Compress
$loginPayload = @{ username = $username; password = 'Passw0rd!' } | ConvertTo-Json -Compress

$reg = Get-StatusCode -Method 'POST' -Uri 'http://127.0.0.1:8080/api/v1/auth/register' -Body $registerPayload
Add-Result -Name 'auth-register-via-gateway' -Expected '200|201' -Actual "$($reg.Code)" -Passed (($reg.Code -eq 200) -or ($reg.Code -eq 201)) -Detail $reg.Content

$login = Get-StatusCode -Method 'POST' -Uri 'http://127.0.0.1:8080/api/v1/auth/login' -Body $loginPayload
$token = $null
if (($login.Code -eq 200) -or ($login.Code -eq 201)) {
    try {
        $loginObj = $login.Content | ConvertFrom-Json
        if ($loginObj.result -and $loginObj.result.accessToken) {
            $token = $loginObj.result.accessToken
        } elseif ($loginObj.token) {
            $token = $loginObj.token
        }
    } catch {
        $token = $null
    }
}
$loginPassed = (($login.Code -eq 200) -or ($login.Code -eq 201)) -and (-not [string]::IsNullOrWhiteSpace($token))
Add-Result -Name 'auth-login-via-gateway' -Expected '200 + token' -Actual "$($login.Code)" -Passed $loginPassed -Detail $login.Content

$prod = Get-StatusCode -Method 'GET' -Uri 'http://127.0.0.1:8080/api/v1/products'
Add-Result -Name 'products-via-gateway' -Expected '200' -Actual "$($prod.Code)" -Passed ($prod.Code -eq 200) -Detail $prod.Content

$orderPayload = @{ items = @(@{ productId = 'P01'; quantity = 1; price = 10.5 }) } | ConvertTo-Json -Compress
$orderNoToken = Get-StatusCode -Method 'POST' -Uri 'http://127.0.0.1:8080/api/v1/orders' -Body $orderPayload
Add-Result -Name 'order-create-no-token' -Expected '401' -Actual "$($orderNoToken.Code)" -Passed ($orderNoToken.Code -eq 401) -Detail $orderNoToken.Content

if (-not [string]::IsNullOrWhiteSpace($token)) {
    $authHeader = @{ Authorization = "Bearer $token" }
    $orderWithToken = Get-StatusCode -Method 'POST' -Uri 'http://127.0.0.1:8080/api/v1/orders' -Headers $authHeader -Body $orderPayload
    Add-Result -Name 'order-create-with-token' -Expected '202' -Actual "$($orderWithToken.Code)" -Passed ($orderWithToken.Code -eq 202) -Detail $orderWithToken.Content

    $orderIdForPayment = $null
    if ($orderWithToken.Code -eq 202) {
        try {
            $orderWithTokenObj = $orderWithToken.Content | ConvertFrom-Json
            $orderIdForPayment = $orderWithTokenObj.result.orderId
        } catch {
            $orderIdForPayment = $null
        }
    }

    $orderSpoof = Get-StatusCode -Method 'POST' -Uri 'http://127.0.0.1:8080/api/v1/orders' -Headers $authHeader -Body '{"userId":"spoof","items":[{"productId":"P01","quantity":1,"price":10.5}]}'
    Add-Result -Name 'order-create-spoof-userid' -Expected '400' -Actual "$($orderSpoof.Code)" -Passed ($orderSpoof.Code -eq 400) -Detail $orderSpoof.Content

    if (-not [string]::IsNullOrWhiteSpace($orderIdForPayment)) {
        $paymentInitPayload = @{ orderId = $orderIdForPayment; amount = 100; paymentMethod = 'CREDIT_CARD' } | ConvertTo-Json -Compress
        $payInit = Get-StatusCode -Method 'POST' -Uri 'http://127.0.0.1:8085/api/v1/payments/initiate' -Body $paymentInitPayload
        $paymentId = $null
        if ($payInit.Code -eq 201) {
            try {
                $payInitObj = $payInit.Content | ConvertFrom-Json
                $paymentId = $payInitObj.result.paymentId
            } catch {
                $paymentId = $null
            }
        }
        Add-Result -Name 'payment-initiate-direct' -Expected '201 + paymentId' -Actual "$($payInit.Code)" -Passed (($payInit.Code -eq 201) -and (-not [string]::IsNullOrWhiteSpace($paymentId))) -Detail $payInit.Content

        if (-not [string]::IsNullOrWhiteSpace($paymentId)) {
            $mockPayload = @{ paymentId = $paymentId; status = 'SUCCEEDED'; transactionId = "tx-$([DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds())" } | ConvertTo-Json -Compress
            $payMock = Get-StatusCode -Method 'POST' -Uri 'http://127.0.0.1:8085/api/v1/payments/mock-result' -Body $mockPayload
            Add-Result -Name 'payment-mock-result-direct' -Expected '200|409' -Actual "$($payMock.Code)" -Passed (($payMock.Code -eq 200) -or ($payMock.Code -eq 409)) -Detail $payMock.Content
        } else {
            Add-Result -Name 'payment-mock-result-direct' -Expected '200|409' -Actual 'SKIPPED' -Passed $false -Detail 'Missing paymentId from initiate'
        }
    } else {
        Add-Result -Name 'payment-initiate-direct' -Expected '201 + paymentId' -Actual 'SKIPPED' -Passed $false -Detail 'Missing orderId from order-create-with-token'
        Add-Result -Name 'payment-mock-result-direct' -Expected '200|409' -Actual 'SKIPPED' -Passed $false -Detail 'Missing orderId from order-create-with-token'
    }
} else {
    Add-Result -Name 'order-create-with-token' -Expected '202' -Actual 'SKIPPED' -Passed $false -Detail 'Missing token from login'
    Add-Result -Name 'order-create-spoof-userid' -Expected '400' -Actual 'SKIPPED' -Passed $false -Detail 'Missing token from login'
}

$passCount = ($results | Where-Object { $_.Status -eq 'PASS' }).Count
$failCount = ($results | Where-Object { $_.Status -eq 'FAIL' }).Count

Write-Output '=== FINAL FLOW CHECK RESULT ==='
$results | Format-Table -AutoSize
Write-Output ("SUMMARY pass=$passCount fail=$failCount total=$($results.Count)")

$results | ConvertTo-Json -Depth 5 | Set-Content -Encoding ascii 'final-pass-fail-result.json'
Write-Output 'Saved JSON report: final-pass-fail-result.json'
