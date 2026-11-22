param(
    [string]$Action,
    [string]$Service
)

function Get-Coverage($svc) {
    $reportPath = Join-Path $svc "$svc\target\site\jacoco\jacoco.csv"
    if (Test-Path $reportPath) {
        $lines = Import-Csv $reportPath
        $instructionMissed = 0
        $instructionCovered = 0
        $branchMissed = 0
        $branchCovered = 0
        $lineMissed = 0
        $lineCovered = 0

        foreach ($row in $lines) {
            $instructionMissed += [int]$row.INSTRUCTION_MISSED
            $instructionCovered += [int]$row.INSTRUCTION_COVERED
            $branchMissed += [int]$row.BRANCH_MISSED
            $branchCovered += [int]$row.BRANCH_COVERED
            $lineMissed += [int]$row.LINE_MISSED
            $lineCovered += [int]$row.LINE_COVERED
        }

        $totalBranches = $branchMissed + $branchCovered
        $branchPct = if ($totalBranches -gt 0) { [math]::Round(($branchCovered / $totalBranches) * 100, 2) } else { 100.0 }

        $totalLines = $lineMissed + $lineCovered
        $linePct = if ($totalLines -gt 0) { [math]::Round(($lineCovered / $totalLines) * 100, 2) } else { 100.0 }

        [PSCustomObject]@{
            Service = $svc
            BranchPct = "$branchPct% ($branchCovered/$totalBranches)"
            LinePct = "$linePct% ($lineCovered/$totalLines)"
        }
    } else {
        Write-Host "No JaCoCo CSV found at $reportPath"
    }
}

if ($Action -eq "coverage") {
    if ($Service) {
        Get-Coverage $Service
    } else {
        $services = @(
            "vendora-eureka-server",
            "vendora-api-gateway",
            "vendora-payment-service",
            "vendora-auth-service",
            "vendora-user-service",
            "vendora-helpdesk-service",
            "vendora-scrap-service",
            "vendora-marketplace-service"
        )
        foreach ($s in $services) {
            Get-Coverage $s
        }
    }
} elseif ($Action -eq "missed") {
    $reportPath = Join-Path $Service "$Service\target\site\jacoco\jacoco.csv"
    if (Test-Path $reportPath) {
        $lines = Import-Csv $reportPath
        $lines | Where-Object { [int]$_.BRANCH_MISSED -gt 0 } | Select-Object CLASS, BRANCH_MISSED, BRANCH_COVERED | Format-Table -AutoSize
    }
} elseif ($Action -eq "files") {
    $dir = Join-Path $Service "$Service\src"
    Get-ChildItem -Recurse -File $dir | ForEach-Object {
        $rel = $_.FullName.Substring((Get-Item .).FullName.Length + 1)
        Write-Host $rel
    }
} elseif ($Action -eq "init-lombok") {
    $services = @(
        "vendora-eureka-server",
        "vendora-api-gateway",
        "vendora-payment-service",
        "vendora-auth-service",
        "vendora-user-service",
        "vendora-helpdesk-service",
        "vendora-scrap-service",
        "vendora-marketplace-service"
    )
    foreach ($s in $services) {
        $dest1 = Join-Path $s "lombok.config"
        $dest2 = Join-Path $s "$s\lombok.config"
        Copy-Item "lombok.config" $dest1 -Force -ErrorAction SilentlyContinue
        Copy-Item "lombok.config" $dest2 -Force -ErrorAction SilentlyContinue
        Write-Host "Configured lombok.config in $s"
    }
}
