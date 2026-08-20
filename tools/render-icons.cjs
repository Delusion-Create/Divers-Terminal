const fs = require("fs");
const path = require("path");
const Module = require("module");

if (process.env.CODEX_NODE_MODULES) {
  process.env.NODE_PATH = process.env.CODEX_NODE_MODULES;
  Module._initPaths();
}
const sharp = require("sharp");

const root = path.resolve(__dirname, "..");
const source = path.join(root, ".asset-source");
const output = path.join(root, "app", "src", "main", "res", "drawable-nodpi");

const icons = {
  reinforce: ["General Stratagems", "Reinforce.svg"],
  resupply: ["General Stratagems", "Resupply.svg"],
  sos_beacon: ["General Stratagems", "SOS Beacon.svg"],
  orbital_precision_strike: ["Bridge", "Orbital Precision Strike.svg"],
  orbital_gatling_barrage: ["Orbital Cannons", "Orbital Gatling Barrage.svg"],
  orbital_120mm: ["Orbital Cannons", "Orbital 120MM HE Barrage.svg"],
  orbital_380mm: ["Orbital Cannons", "Orbital 380MM HE Barrage.svg"],
  orbital_railcannon: ["Orbital Cannons", "Orbital Railcannon Strike.svg"],
  orbital_laser: ["Orbital Cannons", "Orbital Laser.svg"],
  eagle_strafing_run: ["Hangar", "Eagle Strafing Run.svg"],
  eagle_airstrike: ["Hangar", "Eagle Airstrike.svg"],
  eagle_cluster_bomb: ["Hangar", "Eagle Cluster Bomb.svg"],
  eagle_napalm: ["Hangar", "Eagle Napalm Airstrike.svg"],
  eagle_500kg: ["Hangar", "Eagle 500KG Bomb.svg"],
  machine_gun: ["Patriotic Administration Center", "Machine Gun.svg"],
  anti_materiel_rifle: ["Patriotic Administration Center", "Anti-Materiel Rifle.svg"],
  expendable_anti_tank: ["Patriotic Administration Center", "Expendable Anti-Tank.svg"],
  recoilless_rifle: ["Patriotic Administration Center", "Recoilless Rifle.svg"],
  flamethrower: ["Patriotic Administration Center", "Flamethrower.svg"],
  autocannon: ["Patriotic Administration Center", "Autocannon.svg"],
  railgun: ["Patriotic Administration Center", "Railgun.svg"],
  supply_pack: ["Engineering Bay", "Supply Pack.svg"],
  jump_pack: ["Hangar", "Jump Pack.svg"],
  guard_dog_rover: ["Engineering Bay", "Guard Dog Rover.svg"],
  shield_generator_pack: ["Engineering Bay", "Shield Generator Pack.svg"],
  gatling_sentry: ["Robotics Workshop", "Gatling Sentry.svg"],
  autocannon_sentry: ["Robotics Workshop", "Autocannon Sentry.svg"],
  mortar_sentry: ["Robotics Workshop", "Mortar Sentry.svg"],
  hmg_emplacement: ["Bridge", "HMG Emplacement.svg"],
  patriot_exosuit: ["Robotics Workshop", "Patriot Exosuit.svg"],
};

async function main() {
  fs.mkdirSync(output, { recursive: true });
  for (const [name, parts] of Object.entries(icons)) {
    const input = path.join(source, ...parts);
    if (!fs.existsSync(input)) throw new Error(`Missing source icon: ${input}`);
    await sharp(input)
      .resize(256, 256, { fit: "contain" })
      .png({ compressionLevel: 9, palette: true })
      .toFile(path.join(output, `${name}.png`));
  }
  process.stdout.write(`Rendered ${Object.keys(icons).length} icons to ${output}\n`);
}

main().catch((error) => {
  process.stderr.write(`${error.stack}\n`);
  process.exitCode = 1;
});
