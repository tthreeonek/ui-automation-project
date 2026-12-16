param(
    [string]$ProjectPath = 'C:\Users\t31k\Projects\ui-automation-project',
    [string]$TargetHost = 'root@109.107.181.197',
    [string]$RemotePath = '/opt/ui-automation-project'
)

$ErrorActionPreference = 'Stop'
$project = (Resolve-Path $ProjectPath).Path
$key = Join-Path $env:USERPROFILE '.ssh\homework_vps_ed25519'
if (-not (Test-Path $key)) { throw "SSH key was not found: $key" }
if ($RemotePath -notmatch '^/[A-Za-z0-9._/-]+$') { throw 'RemotePath contains unsupported characters.' }

# A unique archive avoids touching any pre-existing file; only project source is included.
$token = [guid]::NewGuid().ToString('N')
$archive = Join-Path $env:TEMP "ui-automation-project-$token.zip"
$remoteArchive = "/tmp/ui-automation-project-$token.zip"
$include = @('pom.xml', 'README.md', '.gitignore', 'src', 'scripts')
try {
    [void][Reflection.Assembly]::LoadWithPartialName('System.IO.Compression')
    [void][Reflection.Assembly]::LoadWithPartialName('System.IO.Compression.FileSystem')
    $zip = [System.IO.Compression.ZipFile]::Open($archive, [System.IO.Compression.ZipArchiveMode]::Create)
    try {
        foreach ($relative in $include) {
            $source = Join-Path $project $relative
            if (Test-Path -LiteralPath $source -PathType Container) {
                Get-ChildItem -LiteralPath $source -File -Recurse | ForEach-Object {
                    $fullPath = $_.FullName
                    $entry = $fullPath.Substring($project.Length).TrimStart([char]92, [char]47).Replace([string][char]92, '/')
                    [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $fullPath, $entry, [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
                }
                Get-ChildItem -LiteralPath $source -Directory -Recurse | ForEach-Object {
                    $fullPath = $_.FullName
                    $entry = ($fullPath.Substring($project.Length).TrimStart([char]92, [char]47).Replace([string][char]92, '/') + '/')
                    $null = $zip.CreateEntry($entry)
                }
            } elseif (Test-Path -LiteralPath $source -PathType Leaf) {
                [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $source, $relative, [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
            }
        }
    } finally {
        $zip.Dispose()
    }
    & ssh.exe -i $key -o BatchMode=yes -o StrictHostKeyChecking=yes $TargetHost "mkdir -p '$RemotePath'"
    if ($LASTEXITCODE -ne 0) { throw 'Cannot create project folder on the VPS.' }
    & scp.exe -i $key -o BatchMode=yes -o StrictHostKeyChecking=yes $archive "${TargetHost}:$remoteArchive"
    if ($LASTEXITCODE -ne 0) { throw 'Project upload to the VPS failed.' }
    & ssh.exe -i $key -o BatchMode=yes -o StrictHostKeyChecking=yes $TargetHost "rm -rf -- '$RemotePath/src' && python3 -m zipfile -e '$remoteArchive' '$RemotePath' && rm -f -- '$remoteArchive'"
    if ($LASTEXITCODE -ne 0) { throw 'Project extraction on the VPS failed.' }
    Write-Output "Project source uploaded to ${TargetHost}:$RemotePath"
} finally {
    if (Test-Path -LiteralPath $archive) { [System.IO.File]::Delete($archive) }
}
