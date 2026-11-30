$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot
New-Item -ItemType Directory -Path build -Force | Out-Null
$files = @(Get-ChildItem -Path 'Lab*' -Directory | Get-ChildItem -Recurse -Filter *.java | ForEach-Object FullName)
$files += @(Get-ChildItem -LiteralPath tests -Recurse -Filter *.java | ForEach-Object FullName)
& javac --release 17 -encoding UTF-8 -d build $files
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
& java '-Dfile.encoding=UTF-8' -cp build practice.Checks
if ($LASTEXITCODE -ne 0) { throw 'Checks failed' }
