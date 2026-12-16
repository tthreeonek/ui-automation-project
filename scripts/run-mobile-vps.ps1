param(
    [string]$HostAddress = '109.107.181.197',
    [string]$UserName = 'root'
)

$ErrorActionPreference = 'Stop'
$OutputEncoding = [System.Text.UTF8Encoding]::new($false)
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)
if ($HostAddress -match '^([^@]+)@(.+)$') { $UserName = $Matches[1]; $hostAddress = $Matches[2] } else { $hostAddress = $HostAddress }
$sshKey = Join-Path $env:USERPROFILE '.ssh\homework_vps_ed25519'
$project = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$reportFile = Join-Path $project 'target\surefire-reports\TEST-TestSuite-android.xml'
$remoteCommand = @'
export ANDROID_HOME=/opt/android-sdk ANDROID_SDK_ROOT=/opt/android-sdk JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 PATH=/opt/android-sdk/cmdline-tools/latest/bin:/opt/android-sdk/platform-tools:/opt/android-sdk/emulator:/usr/local/bin:/usr/bin:/bin
adb -s emulator-5554 shell am force-stop org.wikipedia
adb -s emulator-5554 shell monkey -p org.wikipedia 1 >/dev/null 2>&1
sleep 5
for attempt in 1 2 3 4; do
  activity=$(adb -s emulator-5554 shell dumpsys activity activities | grep -o 'org.wikipedia/[.][^ ]*' | tail -1)
  case "$activity" in
    org.wikipedia/.language.*|org.wikipedia/.page.PageActivity|org.wikipedia/.search.SearchActivity)
      adb -s emulator-5554 shell input keyevent 4
      sleep 1
      ;;
    *) break ;;
  esac
done
cd /opt/ui-automation-project
mvn -B -Pmobile test -Dandroid.device.name=emulator-5554 -Dandroid.udid=emulator-5554
'@

if (-not (Test-Path -LiteralPath $sshKey)) { throw 'SSH key not found.' }
# Stream the actual SSH/Maven session to this terminal.
& ssh.exe -i $sshKey -o BatchMode=yes -o StrictHostKeyChecking=yes -o ServerAliveInterval=30 -tt "$UserName@$hostAddress" $remoteCommand
$testExit = $LASTEXITCODE
if ($testExit -ne 0) { throw "Mobile tests failed with exit code $testExit. See Maven output above." }

# Download the generated TestNG/Surefire XML report to a temporary path first.
New-Item -ItemType Directory -Path (Split-Path $reportFile) -Force | Out-Null
$tempReportFile = Join-Path (Split-Path $reportFile) 'TEST-TestSuite-mobile-download.xml'
& scp.exe -i $sshKey -o BatchMode=yes -o StrictHostKeyChecking=yes "$UserName@${hostAddress}:/opt/ui-automation-project/target/surefire-reports/TEST-TestSuite.xml" $tempReportFile
if ($LASTEXITCODE -ne 0) { throw 'Could not download the TestNG report from the VPS.' }
[xml]$report = Get-Content -Raw -Encoding utf8 $tempReportFile
if ($null -eq $report.testsuite) { throw 'The downloaded file is not a Surefire testsuite report.' }
if ([int]$report.testsuite.tests -ne 4) { throw "Expected 4 mobile tests, but received $($report.testsuite.tests). Check testng-mobile.xml on the VPS." }
if ([int]$report.testsuite.skipped -ne 0) { throw "Expected zero skipped mobile tests, got $($report.testsuite.skipped)." }
$cases = @($report.testsuite.SelectNodes('.//testcase'))
if ($cases.Count -ne 4) { throw "Expected 4 mobile test cases, but the report contains $($cases.Count)." }
$failedCases = @($cases | Where-Object { $_.SelectSingleNode('./failure') -or $_.SelectSingleNode('./error') -or $_.SelectSingleNode('./skipped') })
if ($failedCases.Count -ne 0) { throw "The mobile report lists $($failedCases.Count) failed test cases." }
if ([int]$report.testsuite.failures -gt 0 -or [int]$report.testsuite.errors -gt 0) {
    throw "Test report contains failures: tests=$($report.testsuite.tests), failures=$($report.testsuite.failures), errors=$($report.testsuite.errors)"
}
Copy-Item -LiteralPath $tempReportFile -Destination $reportFile -Force
Write-Output "Mobile tests passed: $($report.testsuite.tests); errors: 0; skipped: 0."
