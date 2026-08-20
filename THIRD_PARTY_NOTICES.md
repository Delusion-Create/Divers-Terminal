# Third-party notices

## Stratagem icons

- Source: [Helldivers Wiki stratagem catalog](https://helldivers.wiki.gg/wiki/Stratagems)
- Retrieved through the MediaWiki file API on 2026-07-23
- Modifications: source SVG/PNG files were rendered to transparent 256×256 PNG
  files and losslessly compressed.

The repository retains an optional legacy rendering script for the community
icon collection
[nvigneux/Helldivers-2-Stratagems-icons-svg](https://github.com/nvigneux/Helldivers-2-Stratagems-icons-svg).
The v2 APK uses the Wiki-synchronized icon set instead.

HELLDIVERS, HELLDIVERS 2, their names, designs, and related game content are
trademarks or copyrighted materials of their respective owners. This fan-made,
non-commercial project is not affiliated with or endorsed by Arrowhead Game
Studios or Sony Interactive Entertainment.

## Reference data

Strategem names, categories, and directional input sequences were cross-checked
against:

- https://helldivers.wiki.gg/wiki/Stratagem
- https://helldivers.wiki.gg/api.php?action=cargoquery&tables=Stratagems
- https://cheatography.com/davechild/cheat-sheets/helldivers-2-stratagems/

The v2 catalog and 108 icon renders were synchronized from the Helldivers Wiki
Cargo table and MediaWiki file API on 2026-07-23. No Wiki prose is embedded
beyond short factual names, categories, and directional sequences.

## Original-game audio

The local v2.1 prototype uses selected voice and sound-effect clips extracted
read-only from the user's own installed copy of HELLDIVERS 2. The clips remain
copyrighted by their respective owners. They are included only for private,
non-commercial study and local use and must not be redistributed separately or
as part of a public APK without permission.

The deterministic local import is documented in
`tools/import-original-audio.ps1`; the generated audit manifest records the
source bank/media mapping for every bundled clip.
