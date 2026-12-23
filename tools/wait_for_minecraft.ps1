# Waits until no Minecraft is open on this computer: client, server or game test, of any project, agent or the user.
# Run it right before starting Minecraft yourself. CLAUDE.md, "Testing". Only looks at processes, never touches them.
#   pwsh -File tools/wait_for_minecraft.ps1            wait (exit 0 when free, 1 after -MaxMinutes)
#   pwsh -File tools/wait_for_minecraft.ps1 -Check     only say what is open (exit 0 free, 1 busy)
# -QuietSeconds: benchmarks start several games in a row with a gap between them, so it must stay quiet for a while.
param([int]$QuietSeconds = 60, [int]$MaxMinutes = 240, [switch]$Check)
$game = 'dli\.env=|KnotClient|KnotServer|minecraft\.client\.main|minecraft\.server\.Main|fabric-server|[\\/ "]server\.jar'
function Get-Games {
    Get-CimInstance Win32_Process -Filter "Name='java.exe' or Name='javaw.exe'" | Where-Object CommandLine -match $game | ForEach-Object {
        $where = [regex]::Match($_.CommandLine, 'dli\.config=(\S+?)[\\/]\.gradle').Groups[1].Value
        "$($_.ProcessId) since $($_.CreationDate.ToString('HH:mm:ss')) $where"
    }
}
if ($Check) { $g = @(Get-Games); if ($g) { "Minecraft is open:"; $g; exit 1 }; 'No Minecraft open'; exit 0 }
$end = (Get-Date).AddMinutes($MaxMinutes); $quiet = 0; $last = ''
while ((Get-Date) -lt $end) {
    $g = @(Get-Games)
    if ($g) { $quiet = 0; if ("$g" -ne $last) { "waiting for: $($g -join '; ')"; $last = "$g" } }
    elseif ($quiet -ge $QuietSeconds) { "free at $(Get-Date -Format HH:mm:ss)"; exit 0 }
    Start-Sleep 5; if (-not $g) { $quiet += 5 }
}
'still busy, gave up'; exit 1
