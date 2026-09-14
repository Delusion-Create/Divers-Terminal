[CmdletBinding()]
param(
    [string]$SourceRoot = ''
)

$ErrorActionPreference = 'Stop'

if ([string]::IsNullOrWhiteSpace($SourceRoot)) {
    # Keep the checked-in script ASCII-only so Windows PowerShell 5.1 can read it
    # reliably even when a checkout does not preserve a UTF-8 BOM.
    $animationSourceName = [string]::new([char[]](0x7A0B, 0x5E8F, 0x52A8, 0x753B))
    $SourceRoot = Join-Path 'D:\A_CodeStorage\A_Lab' $animationSourceName
}

$projectRoot = Split-Path -Parent $PSScriptRoot
$targetDirectory = Join-Path $projectRoot 'app\src\main\assets\animations'
$manifestPath = Join-Path $targetDirectory 'manifest.json'

# Keep this mapping here instead of hand-editing generated assets.  Most source pages are
# self-contained SVG/CSS/JS animations created outside the Android project.  The supplied
# Eagle 500kg GIF is wrapped as a self-contained HTML asset so Android still loads every
# success animation through the same WebView/manifest path.
$animations = @(
    @{ Id = 'ac_8_autocannon'; Source = 'autocannon_impact_motion'; DurationMs = 1800 },
    @{ Id = 'eagle_110mm_rocket_pods'; Source = 'eagle_stratagem_motion\eagle_110mm_rocket_pods'; DurationMs = 1600 },
    @{ Id = 'eagle_airstrike'; Source = 'eagle_stratagem_motion\eagle_airstrike'; DurationMs = 1800 },
    @{ Id = 'eagle_cluster_bomb'; Source = 'eagle_stratagem_motion\eagle_cluster_bomb'; DurationMs = 1800 },
    @{ Id = 'eagle_napalm_airstrike'; Source = 'eagle_stratagem_motion\eagle_napalm_airstrike'; DurationMs = 1600 },
    @{ Id = 'eagle_smoke_strike'; Source = 'eagle_stratagem_motion\eagle_smoke_strike'; DurationMs = 1600 },
    @{ Id = 'md_8_gas_mines'; Source = 'gas_mines_motion'; DurationMs = 2400 },
    @{ Id = 'nux_223_hellbomb'; Source = 'hellbomb_compression_motion'; DurationMs = 1800 },
    @{ Id = 'e_at_12_anti_tank_emplacement'; Source = 'helldivers2_stratagem_motion_pack\01_e_at_12_anti_tank_emplacement'; DurationMs = 2100 },
    @{ Id = 'e_mg_101_hmg_emplacement'; Source = 'helldivers2_stratagem_motion_pack\02_e_mg_101_hmg_emplacement'; DurationMs = 2200 },
    @{ Id = 'b_md_c4_pack'; Source = 'helldivers2_stratagem_motion_pack\03_b_md_c4_pack'; DurationMs = 1800 },
    @{ Id = 'cqc_1_one_true_flag'; Source = 'helldivers2_stratagem_motion_pack\04_cqc_1_one_true_flag'; DurationMs = 1800 },
    @{ Id = 'cqc_9_defoliation_tool'; Source = 'helldivers2_stratagem_motion_pack\05_cqc_9_defoliation_tool'; DurationMs = 1900 },
    @{ Id = 'las_98_laser_cannon'; Source = 'las98_laser_cannon_motion'; DurationMs = 2400 },
    @{ Id = 'lift_182_warp_pack'; Source = 'lift_182_exaggerated_motion'; DurationMs = 1200 },
    @{ Id = 'lift_860_hover_pack'; Source = 'lift_860_hover_pack_motion'; DurationMs = 1800 },
    @{ Id = 'eagle_strafing_run'; Source = 'mecha_eagle_motion'; DurationMs = 1850 },
    @{ Id = 'eagle_500kg_bomb'; Source = 'eagle_500kg_bomb_gif'; SourceFile = 'logo_motion.gif'; Kind = 'gif'; DurationMs = 7160 },
    @{ Id = 'a_mg_43_machine_gun_sentry'; Source = 'mg43_mecha_logo_motion'; DurationMs = 1600 },
    @{ Id = 'orbital_laser'; Source = 'orbital_laser_motion'; DurationMs = 3000 },
    @{ Id = 'orbital_precision_strike'; Source = 'orbital_precision_strike_motion'; DurationMs = 3600 },
    @{ Id = 'eat_17_expendable_anti_tank'; Source = 'pixel2motion_deliverables\eat_17_expendable_anti_tank'; DurationMs = 1800 },
    @{ Id = 'exo_45_patriot_exosuit'; Source = 'pixel2motion_deliverables\exo_45_patriot_exosuit'; DurationMs = 1800 },
    @{ Id = 'exo_49_emancipator_exosuit'; Source = 'pixel2motion_deliverables\exo_49_emancipator_exosuit'; DurationMs = 1800 },
    @{ Id = 'gl_21_grenade_launcher'; Source = 'pixel2motion_deliverables\gl_21_grenade_launcher'; DurationMs = 2400 },
    @{ Id = 'm_103_supply_frv'; Source = 'pixel2motion_deliverables\m_103_supply_frv'; DurationMs = 1800 },
    @{ Id = 'orbital_380mm_he_barrage'; Source = 'pixel2motion_output\orbital_380mm_he_barrage'; DurationMs = 1600 },
    @{ Id = 'orbital_ems_strike'; Source = 'pixel2motion_output\orbital_ems_strike'; DurationMs = 1500 },
    @{ Id = 'orbital_gas_strike'; Source = 'pixel2motion_output\orbital_gas_strike'; DurationMs = 1500 },
    @{ Id = 'orbital_gatling_barrage'; Source = 'pixel2motion_output\orbital_gatling_barrage'; DurationMs = 1400 },
    @{ Id = 'orbital_napalm_barrage'; Source = 'pixel2motion_output\orbital_napalm_barrage'; DurationMs = 1500 },
    @{ Id = 'a_m_23_ems_mortar_sentry'; Source = 'pixel2motion_outputs\01_ems_mortar'; DurationMs = 1800 },
    @{ Id = 'a_mls_4x_rocket_sentry'; Source = 'pixel2motion_outputs\02_rocket_sentry'; DurationMs = 2400 },
    @{ Id = 'arc_3_arc_thrower'; Source = 'pixel2motion_outputs\03_arc_thrower'; DurationMs = 1800 },
    @{ Id = 'a_las_98_laser_sentry'; Source = 'pixel2motion_outputs\04_laser_sentry'; DurationMs = 1600 },
    @{ Id = 'a_m_12_mortar_sentry'; Source = 'pixel2motion_outputs\05_mortar_sentry'; DurationMs = 1700 },
    @{ Id = 'a_ac_8_autocannon_sentry'; Source = 'pixel2motion_outputs\a_ac_8_autocannon_sentry'; DurationMs = 2100 },
    @{ Id = 'a_arc_3_tesla_tower'; Source = 'pixel2motion_outputs\a_arc_3_tesla_tower'; DurationMs = 1800 },
    @{ Id = 'a_flam_40_flame_sentry'; Source = 'pixel2motion_outputs\a_flam_40_flame_sentry'; DurationMs = 1800 },
    @{ Id = 'a_gm_17_gas_mortar_sentry'; Source = 'pixel2motion_outputs\a_gm_17_gas_mortar_sentry'; DurationMs = 1900 },
    @{ Id = 'a_g_16_gatling_sentry'; Source = 'pixel2motion_outputs\a_g_16_gatling_sentry'; DurationMs = 1800 },
    @{ Id = 'eagle_rearm'; Source = 'pixel2motion_stratagems\eagle_rearm'; DurationMs = 1600 },
    @{ Id = 'resupply'; Source = 'pixel2motion_stratagems\resupply'; DurationMs = 1500 },
    @{ Id = 'sos_beacon'; Source = 'pixel2motion_stratagems\sos_beacon'; DurationMs = 1600 },
    @{ Id = 'super_earth_flag'; Source = 'pixel2motion_stratagems\super_earth_flag'; DurationMs = 1700 },
    @{ Id = 'upload_data'; Source = 'pixel2motion_stratagems\upload_data'; DurationMs = 1600 },
    @{ Id = 'plas_45_epoch'; Source = 'plas_45_epoch_motion'; DurationMs = 1600 },
    @{ Id = 'las_99_quasar_cannon'; Source = 'quasar_cannon_motion'; DurationMs = 2400 },
    @{ Id = 'reinforce'; Source = 'reinforce_drop_pod_motion'; DurationMs = 2000 },
    @{ Id = 'td_220_bastion_mk_xvi'; Source = 'td_220_bastion_mk_xvi_motion'; DurationMs = 2000 }
)

$embeddedStyle = @'
<!-- Android terminal embedding: retain only the authored animated emblem. -->
<style id="android-terminal-embed">
html, body { width: 100% !important; height: 100% !important; min-height: 0 !important; margin: 0 !important; padding: 0 !important; overflow: hidden !important; background: transparent !important; }
body * { visibility: hidden !important; }
#logo-root, #logo-root * { visibility: visible !important; }
#logo-root { position: fixed !important; inset: 0 !important; z-index: 2147483647 !important; width: 100% !important; height: 100% !important; min-height: 0 !important; margin: 0 !important; padding: 0 !important; display: grid !important; place-items: center !important; overflow: visible !important; background: transparent !important; }
#logo-root > svg { width: min(100vw, 100vh) !important; height: min(100vw, 100vh) !important; max-width: 100% !important; max-height: 100% !important; display: block !important; }
</style>
'@

$forceMotionScript = @'
<!-- A user explicitly invoked this one-shot effect, so do not let the device's
     reduced-motion preference silently replace it with a static emblem. -->
<script>
(() => {
  const nativeMatchMedia = window.matchMedia.bind(window);
  window.matchMedia = query => {
    if (/prefers-reduced-motion/i.test(query)) {
      return {
        matches: false,
        media: query,
        onchange: null,
        addListener: () => {}, removeListener: () => {},
        addEventListener: () => {}, removeEventListener: () => {},
        dispatchEvent: () => false
      };
    }
    return nativeMatchMedia(query);
  };

})();
</script>
'@

function New-GifAnimationHtml {
    param(
        [Parameter(Mandatory = $true)][string]$GifPath,
        [Parameter(Mandatory = $true)][int]$DurationMs
    )

    $base64Gif = [Convert]::ToBase64String([System.IO.File]::ReadAllBytes($GifPath))
    return @"
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Eagle 500kg Bomb</title>
  <style>
    html, body { width: 100%; height: 100%; margin: 0; overflow: hidden; background: transparent; }
    #logo-root { width: 100%; height: 100%; display: grid; place-items: center; }
    #logo-root img { width: 100%; height: 100%; object-fit: contain; display: block; }
  </style>
</head>
<body>
  <main id="logo-root" aria-label="Eagle 500 kilogram bomb animation" data-p2m-duration="$DurationMs">
    <img src="data:image/gif;base64,$base64Gif" alt="">
  </main>
  <script>
    // MainActivity reads these values after the page is ready and closes this one-shot
    // GIF after its authored 60-frame, 7.16-second timeline has completed.
    const DURATION = $DurationMs;
    const playbackRate = 1;
    window.__p2mReady = true;
  </script>
</body>
</html>
"@
}

New-Item -ItemType Directory -Path $targetDirectory -Force | Out-Null

$manifest = foreach ($animation in $animations) {
    $sourceFile = if ($animation.ContainsKey('SourceFile')) { $animation.SourceFile } else { 'logo_motion.html' }
    $sourcePath = Join-Path (Join-Path $SourceRoot $animation.Source) $sourceFile
    if (-not (Test-Path -LiteralPath $sourcePath -PathType Leaf)) {
        throw "Animation source file was not found: $sourcePath"
    }

    $embeddedHtml = if ($animation.Kind -eq 'gif') {
        New-GifAnimationHtml -GifPath $sourcePath -DurationMs $animation.DurationMs
    } else {
        $html = [System.IO.File]::ReadAllText($sourcePath)
        if ($html -notmatch '</head>') {
            throw "Animation page is missing </head>, cannot embed safely: $sourcePath"
        }
        # The supplied pages correctly provide a static accessibility fallback.  Inside the terminal,
        # however, animation is explicitly invoked by a completed command, so make the authored motion
        # rules unconditional and keep the fallback inactive on devices that advertise reduced motion.
        $html = [regex]::Replace(
            $html,
            '@media\s*\(\s*prefers-reduced-motion\s*:\s*reduce\s*\)',
            '@media not all',
            [System.Text.RegularExpressions.RegexOptions]::IgnoreCase
        )
        $html = [regex]::Replace(
            $html,
            '@media\s*\(\s*prefers-reduced-motion\s*:\s*no-preference\s*\)',
            '@media all',
            [System.Text.RegularExpressions.RegexOptions]::IgnoreCase
        )
        $html -replace '</head>', "$embeddedStyle$forceMotionScript</head>"
    }
    $targetPath = Join-Path $targetDirectory "$($animation.Id).html"
    [System.IO.File]::WriteAllText($targetPath, $embeddedHtml, [System.Text.UTF8Encoding]::new($false))

    [pscustomobject]@{
        id = $animation.Id
        sourceDirectory = $animation.Source
        sourceFile = $sourceFile
        sourceKind = if ($animation.Kind) { $animation.Kind } else { 'html' }
        durationMs = $animation.DurationMs
        sourceSha256 = (Get-FileHash -LiteralPath $sourcePath -Algorithm SHA256).Hash
        packagedFile = "$($animation.Id).html"
    }
}

$manifest | ConvertTo-Json -Depth 3 | Set-Content -LiteralPath $manifestPath -Encoding utf8
Write-Host "Imported $($animations.Count) strategic-equipment animations into $targetDirectory"
