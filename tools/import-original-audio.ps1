param(
    [string]$SourceRoot
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path $PSScriptRoot -Parent
if ([string]::IsNullOrWhiteSpace($SourceRoot)) {
    $SourceRoot = Join-Path $projectRoot "artifacts\audio\original-game"
}

$resolvedProject = (Resolve-Path -LiteralPath $projectRoot).Path
$resolvedSource = (Resolve-Path -LiteralPath $SourceRoot).Path
$rawOutput = Join-Path $projectRoot "app\src\main\res\raw"
$manifestOutput = Join-Path $projectRoot "app\src\main\assets\original_audio_manifest.json"
$resolvedRawOutput = (Resolve-Path -LiteralPath $rawOutput).Path
if (-not $resolvedRawOutput.StartsWith($resolvedProject, [System.StringComparison]::OrdinalIgnoreCase)) {
    throw "Refusing to write outside project: $resolvedRawOutput"
}

$helldiverRoot = Join-Path $resolvedSource "bilingual-ready\ogg"
$featuredRoot = Join-Path $resolvedSource "expanded\featured"
$bankRoot = Join-Path $resolvedSource "expanded\stratagem-banks\content\audio"
foreach ($required in @($helldiverRoot, $featuredRoot, $bankRoot)) {
    if (-not (Test-Path -LiteralPath $required -PathType Container)) {
        throw "Required original-game audio directory is missing: $required"
    }
}

Get-ChildItem -LiteralPath $resolvedRawOutput -Filter "og_*.ogg" -File |
    Remove-Item -Force

$manifest = [System.Collections.Generic.List[object]]::new()

function Get-ChildRelativePath {
    param(
        [Parameter(Mandatory = $true)][string]$Parent,
        [Parameter(Mandatory = $true)][string]$Child
    )

    if (-not $Child.StartsWith($Parent, [System.StringComparison]::OrdinalIgnoreCase)) {
        throw "Path is not inside its expected parent: $Child"
    }
    return $Child.Substring($Parent.Length).TrimStart("\").TrimStart("/")
}

function Copy-OriginalAudio {
    param(
        [Parameter(Mandatory = $true)][string]$Source,
        [Parameter(Mandatory = $true)][string]$ResourceName,
        [Parameter(Mandatory = $true)][string]$Kind
    )

    if (-not (Test-Path -LiteralPath $Source -PathType Leaf)) {
        throw "Mapped original-game audio is missing: $Source"
    }
    $destination = Join-Path $resolvedRawOutput "$ResourceName.ogg"
    Copy-Item -LiteralPath $Source -Destination $destination -Force
    $manifest.Add([ordered]@{
        kind = $Kind
        resource = $ResourceName
        source = (Get-ChildRelativePath -Parent $resolvedSource -Child $Source).Replace("\", "/")
        bytes = (Get-Item -LiteralPath $destination).Length
    })
}

$helldiverCues = @(
    "sentry",
    "support_weapon",
    "vehicle",
    "walker",
    "equipment",
    "fortifications",
    "supplies",
    "hellbomb",
    "eagle",
    "orbital",
    "reinforcements",
    "sos",
    "stratagem_selected"
)
$languages = @(
    [ordered]@{ Source = "cn"; Resource = "zh" },
    [ordered]@{ Source = "en"; Resource = "en" }
)

foreach ($language in $languages) {
    foreach ($voice in 1..4) {
        $voiceDirectory = Join-Path $helldiverRoot "$($language.Source)\voice_$voice"
        foreach ($cue in $helldiverCues) {
            $source = Get-ChildItem -LiteralPath $voiceDirectory -Filter "${cue}_*.ogg" -File
            if ($source.Count -ne 1) {
                throw "Expected one $cue clip in $voiceDirectory, found $($source.Count)."
            }
            Copy-OriginalAudio `
                -Source $source.FullName `
                -ResourceName "og_helldiver_$($language.Resource)_v${voice}_$cue" `
                -Kind "helldiver"
        }
    }
}

$dispatcherClips = [ordered]@{
    sentry = "118874698"
    support_weapon = "253916960"
    equipment = "174021836"
    fortification = "125866859"
    weapon_emplacement = "149361160"
    minefield = "435905923"
    support_station = "396986881"
    reinforcements = "617693117"
    orbital_strike = "151163325"
    orbital_barrage = "172835727"
    orbital_laser = "226359966"
    smoke_screen = "200823284"
    gas_strike = "671198220"
    illumination_flare = "153270549"
    non_lethal_payload = "235950389"
    hellbomb = "227033162"
}
foreach ($language in $languages) {
    foreach ($entry in $dispatcherClips.GetEnumerator()) {
        $source = Join-Path $featuredRoot "$($language.Source)\mission-control\$($entry.Value).ogg"
        Copy-OriginalAudio `
            -Source $source `
            -ResourceName "og_dispatch_$($language.Resource)_$($entry.Key)" `
            -Kind "dispatcher"
    }
}

$eaglePilotClips = [ordered]@{
    attack_underway = "322119018"
    delivering_payload = "4706947"
    democracy_on_its_way = "608823169"
    unleashing_democracy = "411234694"
    administering_freedom = "965097520"
    coming_in_hot = "1045814843"
    rearming = "259697623"
}
foreach ($language in $languages) {
    foreach ($entry in $eaglePilotClips.GetEnumerator()) {
        $source = Join-Path $featuredRoot "$($language.Source)\eagle-pilot\$($entry.Value).ogg"
        Copy-OriginalAudio `
            -Source $source `
            -ResourceName "og_eagle_$($language.Resource)_$($entry.Key)" `
            -Kind "eagle_pilot"
    }
}

# Prefer bank-specific media; use shared media only where a bank has no unique candidate.
$effectClips = @(
    "bomb_backpack|stratagem_bomb_backpack.bnk.dir|1045203190.ogg",
    "c4_backpack|stratagem_c4_backpack.bnk.dir|149420800.ogg",
    "hoverpack|stratagem_hoverpack.bnk.dir|952581814.ogg",
    "anti_personnel_mine|stratagems_anti_personnel_mine.bnk.dir|403457980.ogg",
    "anti_tank_emplacement|stratagems_anti_tank_emplacement.bnk.dir|493098171.ogg",
    "anti_tank_mine|stratagems_anti_tank_mine.bnk.dir|164469730.ogg",
    "ballistic_shield_pack|stratagems_ballistic_shield_pack.bnk.dir|876162803.ogg",
    "defense_wall|stratagems_defense_wall.bnk.dir|418796171.ogg",
    "directional_energy_shield|stratagems_directional_energy_shield.bnk.dir|849219371.ogg",
    "displacement_pack|stratagems_displacement_pack.bnk.dir|351772501.ogg",
    "eagle_110mm_rockets|stratagems_eagle_110m_rockets.bnk.dir|319498238.ogg",
    "eagle_500kg_bomb|stratagems_eagle_500kg_bomb.bnk.dir|679511476.ogg",
    "eagle_airstrike_smoke|stratagems_eagle_airstrike_smoke.bnk.dir|527897402.ogg",
    "eagle_airstrike|stratagems_eagle_airstrike.bnk.dir|11159881.ogg",
    "eagle_cluster_bombs|stratagems_eagle_clusterbombs.bnk.dir|342731840.ogg",
    "eagle_napalm_strike|stratagems_eagle_napalm_strike.bnk.dir|10276578.ogg",
    "eagle_strafing_run|stratagems_eagle_strafing_run.bnk.dir|819003864.ogg",
    "gas_mine|stratagems_gas_mine.bnk.dir|436577287.ogg",
    "guard_dog_flamethrower|stratagems_guard_dog_flamethrower.bnk.dir|855665544.ogg",
    "guard_dog_gas_projector|stratagems_guard_dog_gas_projector.bnk.dir|855665544.ogg",
    "guard_dog_stun|stratagems_guard_dog_stun.bnk.dir|954017558.ogg",
    "guard_dog|stratagems_guard_dog.bnk.dir|867417042.ogg",
    "incendiary_mine|stratagems_incendiary_mine.bnk.dir|16644433.ogg",
    "jump_pack|stratagems_jump_pack.bnk.dir|317698705.ogg",
    "mini_silo|stratagems_mini_silo.bnk.dir|158356096.ogg",
    "orbital_380mm_he|stratagems_orbital_380mm_he.bnk.dir|387644998.ogg",
    "orbital_airburst_strike|stratagems_orbital_airburst_strike.bnk.dir|930013766.ogg",
    "orbital_ems_strike|stratagems_orbital_ems_strike.bnk.dir|27614841.ogg",
    "orbital_gas_strike|stratagems_orbital_gas_strike.bnk.dir|802376076.ogg",
    "orbital_gatling_barrage|stratagems_orbital_gatling_barrage.bnk.dir|975890604.ogg",
    "orbital_laser|stratagems_orbital_laser.bnk.dir|289082718.ogg",
    "orbital_napalm_barrage|stratagems_orbital_napalm_barrage.bnk.dir|880412781.ogg",
    "orbital_rail_cannon|stratagems_orbital_rail_cannon.bnk.dir|408452408.ogg",
    "orbital_smoke_barrier|stratagems_orbital_smoke_barrier.bnk.dir|341174335.ogg",
    "sentry_auto_cannon|stratagems_sentry_auto_cannon.bnk.dir|165315576.ogg",
    "sentry_flamethrower|stratagems_sentry_flamethrower.bnk.dir|1047660188.ogg",
    "sentry_gatling|stratagems_sentry_gatling.bnk.dir|298733928.ogg",
    "sentry_laser_cannon|stratagems_sentry_laser_cannon.bnk.dir|510322318.ogg",
    "sentry_machine_gun|stratagems_sentry_machine_gun.bnk.dir|208391319.ogg",
    "sentry_mortar_gas|stratagems_sentry_mortar_gas.bnk.dir|77224260.ogg",
    "sentry_mortar|stratagems_sentry_mortar.bnk.dir|622922710.ogg",
    "sentry_rocket|stratagems_sentry_rocket.bnk.dir|913177925.ogg",
    "sentry_static_field|stratagems_sentry_static_field.bnk.dir|1032957472.ogg",
    "shield_generator_pack|stratagems_shield_generator_pack.bnk.dir|375158900.ogg",
    "shield_generator_relay|stratagems_shield_generator_relay.bnk.dir|813526152.ogg",
    "supply_pack|stratagems_supply_pack.bnk.dir|1047216777.ogg",
    "tesla_tower|stratagems_tesla_tower.bnk.dir|629370229.ogg"
)
foreach ($effectRow in $effectClips) {
    $effect = $effectRow.Split("|")
    $source = Join-Path $bankRoot "$($effect[1])\$($effect[2])"
    Copy-OriginalAudio `
        -Source $source `
        -ResourceName "og_effect_$($effect[0])" `
        -Kind "effect"
}

$manifestDocument = [ordered]@{
    generatedAt = (Get-Date).ToString("yyyy-MM-ddTHH:mm:ssK")
    sourceRoot = (Get-ChildRelativePath -Parent $resolvedProject -Child $resolvedSource).Replace("\", "/")
    count = $manifest.Count
    files = $manifest
}
$manifestDocument |
    ConvertTo-Json -Depth 5 |
    Set-Content -LiteralPath $manifestOutput -Encoding utf8

$generatedCount = (Get-ChildItem -LiteralPath $resolvedRawOutput -Filter "og_*.ogg" -File).Count
if ($generatedCount -ne $manifest.Count) {
    throw "Generated resource count $generatedCount does not match manifest count $($manifest.Count)."
}

Write-Output "Imported $generatedCount original-game audio resources."
Write-Output "Manifest: $manifestOutput"
