param(
    [string]$Ffmpeg = "D:\A_CodeStorage\Z_MyLib\ffmpeg-8.0.1-essentials_build\bin\ffmpeg.exe"
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot
$repositoryFile = Join-Path $projectRoot "app\src\main\java\com\diversterminal\superearth\data\StratagemRepository.kt"
$outputDir = Join-Path $projectRoot "app\src\main\res\raw"
$tempDir = Join-Path $projectRoot "build-tools-temp\callouts"

$resolvedProject = [System.IO.Path]::GetFullPath($projectRoot)
$resolvedTemp = [System.IO.Path]::GetFullPath($tempDir)
$resolvedOutput = [System.IO.Path]::GetFullPath($outputDir)
if (-not $resolvedTemp.StartsWith($resolvedProject, [System.StringComparison]::OrdinalIgnoreCase)) {
    throw "Temporary output escaped project root: $resolvedTemp"
}
if (-not $resolvedOutput.StartsWith($resolvedProject, [System.StringComparison]::OrdinalIgnoreCase)) {
    throw "Callout output escaped project root: $resolvedOutput"
}

New-Item -ItemType Directory -Path $outputDir -Force | Out-Null
New-Item -ItemType Directory -Path $tempDir -Force | Out-Null

$source = Get-Content -LiteralPath $repositoryFile -Raw
$pattern = 'Stratagem\("(?<id>[^"]+)",\s*Category\.\w+,\s*"(?<zh>[^"]+)",\s*"(?<en>[^"]+)"'
$entries = [regex]::Matches($source, $pattern)
if ($entries.Count -lt 1) {
    throw "No stratagems found in generated repository"
}

Get-ChildItem -LiteralPath $resolvedOutput -Filter "callout_*.ogg" -File |
    Remove-Item -Force

Add-Type -AssemblyName System.Speech
$synth = New-Object System.Speech.Synthesis.SpeechSynthesizer
$synth.Rate = -1
$synth.Volume = 96

try {
    foreach ($entry in $entries) {
        $id = $entry.Groups["id"].Value
        $zh = $entry.Groups["zh"].Value
        $en = $entry.Groups["en"].Value

        $synth.SelectVoice("Microsoft Kangkang")
        $wavZh = Join-Path $tempDir "$id-zh.wav"
        $synth.SetOutputToWaveFile($wavZh)
        $synth.Speak("$zh，已批准部署")
        $synth.SetOutputToNull()
        & $Ffmpeg -hide_banner -loglevel error -i $wavZh `
            -af "highpass=f=110,acompressor=threshold=-18dB:ratio=2.5:attack=8:release=90,volume=0.92" `
            -c:a libvorbis -q:a 3 -y (Join-Path $outputDir "callout_${id}_zh.ogg")
        if ($LASTEXITCODE -ne 0) { throw "ffmpeg failed for $id zh" }

        $synth.SelectVoice("Microsoft Zira Desktop")
        $wavEn = Join-Path $tempDir "$id-en.wav"
        $synth.SetOutputToWaveFile($wavEn)
        $synth.Speak("$en. Deployment authorized.")
        $synth.SetOutputToNull()
        & $Ffmpeg -hide_banner -loglevel error -i $wavEn `
            -af "highpass=f=110,acompressor=threshold=-18dB:ratio=2.5:attack=8:release=90,volume=0.92" `
            -c:a libvorbis -q:a 3 -y (Join-Path $outputDir "callout_${id}_en.ogg")
        if ($LASTEXITCODE -ne 0) { throw "ffmpeg failed for $id en" }
    }
}
finally {
    $synth.Dispose()
}

Remove-Item -LiteralPath $resolvedTemp -Recurse -Force
$parent = Split-Path -Parent $resolvedTemp
if ((Test-Path -LiteralPath $parent) -and -not (Get-ChildItem -LiteralPath $parent -Force)) {
    Remove-Item -LiteralPath $parent -Force
}

Write-Output "Generated $($entries.Count * 2) bundled callout files."
