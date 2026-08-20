const fs = require("fs");
const path = require("path");
const sharp = require("sharp");

const root = path.resolve(__dirname, "..");
const drawableDir = path.join(root, "app", "src", "main", "res", "drawable-nodpi");
const assetsDir = path.join(root, "app", "src", "main", "assets");
const repositoryFile = path.join(
  root,
  "app",
  "src",
  "main",
  "java",
  "com",
  "diversterminal",
  "superearth",
  "data",
  "StratagemRepository.kt"
);

const translations = {
  "AX/AR-23 Guard Dog": "AX/AR-23 护卫犬",
  "AX/ARC-3 K-9": "AX/ARC-3 K-9 护卫犬",
  "AX/FLAM-75 Hot Dog": "AX/FLAM-75 “热狗”",
  "AX/LAS-5 Rover": "AX/LAS-5 “漫游者”",
  "AX/TX-13 Dog Breath": "AX/TX-13 “毒息犬”",
  "B-1 Supply Pack": "B-1 补给背包",
  "B-100 Portable Hellbomb": "B-100 便携式地狱火炸弹",
  "LIFT-182 Warp Pack": "LIFT-182 跃迁背包",
  "LIFT-850 Jump Pack": "LIFT-850 喷气背包",
  "LIFT-860 Hover Pack": "LIFT-860 悬浮背包",
  "SH-20 Ballistic Shield Backpack": "SH-20 防弹盾牌背包",
  "SH-32 Shield Generator Pack": "SH-32 护盾生成背包",
  "SH-51 Directional Shield": "SH-51 定向护盾",
  "Eagle 110mm Rocket Pods": "飞鹰 110 毫米火箭巢",
  "Eagle 500kg Bomb": "飞鹰 500KG 炸弹",
  "Eagle Airstrike": "飞鹰空袭",
  "Eagle Cluster Bomb": "飞鹰集束炸弹",
  "Eagle Napalm Airstrike": "飞鹰凝固汽油弹空袭",
  "Eagle Smoke Strike": "飞鹰烟雾攻击",
  "Eagle Strafing Run": "飞鹰机枪扫射",
  "E/AT-12 Anti-Tank Emplacement": "E/AT-12 反坦克炮阵地",
  "E/GL-21 Grenadier Battlement": "E/GL-21 榴弹兵垛口",
  "E/MG-101 HMG Emplacement": "E/MG-101 重机枪阵地",
  "FX-12 Shield Generator Relay": "FX-12 护盾生成中继器",
  "MD-17 Anti-Tank Mines": "MD-17 反坦克地雷",
  "MD-6 Anti-Personnel Minefield": "MD-6 反步兵雷区",
  "MD-8 Gas Mines": "MD-8 毒气地雷",
  "MD-I4 Incendiary Mines": "MD-I4 燃烧地雷",
  "Cargo Container": "货物集装箱",
  "Dark Fluid Vessel": "暗流体容器",
  "Hive Breaker Drill": "破巢钻机",
  "NUX-223 Hellbomb": "NUX-223 地狱火炸弹",
  "Prospecting Drill": "勘探钻机",
  "Reinforcement Pods": "增援舱",
  "SEAF Artillery": "超级地球武装部队火炮",
  "Seismic Probe": "地震探测器",
  "SSSD Delivery": "SSSD 运送",
  "Super Earth Flag": "超级地球旗帜",
  "Tectonic Drill": "地质构造钻机",
  "Upload Data": "上传数据",
  "Orbital 120mm HE Barrage": "轨道 120 毫米高爆弹火力网",
  "Orbital 380mm HE Barrage": "轨道 380 毫米高爆弹火力网",
  "Orbital Airburst Strike": "轨道空爆攻击",
  "Orbital EMS Strike": "轨道电磁场攻击",
  "Orbital Gas Strike": "轨道毒气攻击",
  "Orbital Gatling Barrage": "轨道加特林火力网",
  "Orbital Laser": "轨道激光",
  "Orbital Napalm Barrage": "轨道凝固汽油弹火力网",
  "Orbital Precision Strike": "轨道精确打击",
  "Orbital Railcannon Strike": "轨道磁轨炮攻击",
  "Orbital Smoke Strike": "轨道烟雾攻击",
  "Orbital Walking Barrage": "轨道游走火力网",
  "Orbital Illumination Flare": "轨道照明弹",
  "A/AC-8 Autocannon Sentry": "A/AC-8 机炮哨戒炮",
  "A/ARC-3 Tesla Tower": "A/ARC-3 特斯拉塔",
  "A/FLAM-40 Flame Sentry": "A/FLAM-40 火焰哨戒炮",
  "A/G-16 Gatling Sentry": "A/G-16 加特林哨戒炮",
  "A/GM-17 Gas Mortar Sentry": "A/GM-17 毒气迫击炮哨戒炮",
  "A/LAS-98 Laser Sentry": "A/LAS-98 激光哨戒炮",
  "A/M-12 Mortar Sentry": "A/M-12 迫击炮哨戒炮",
  "A/M-23 EMS Mortar Sentry": "A/M-23 电磁迫击炮哨戒炮",
  "A/MG-43 Machine Gun Sentry": "A/MG-43 机枪哨戒炮",
  "A/MLS-4X Rocket Sentry": "A/MLS-4X 火箭哨戒炮",
  "Call In Super Destroyer": "呼叫超级驱逐舰",
  "Eagle Rearm": "飞鹰重新武装",
  "Reinforce": "增援",
  "Resupply": "重新补给",
  "SoS Beacon": "SOS 信标",
  "AC-8 Autocannon": "AC-8 机炮",
  "APW-1 Anti-Materiel Rifle": "APW-1 反器材步枪",
  "ARC-3 Arc Thrower": "ARC-3 电弧发射器",
  "B/FLAM-80 Cremator": "B/FLAM-80 火葬者",
  "B/MD C4 Pack": "B/MD C4 炸药背包",
  "CQC-1 One True Flag": "CQC-1 唯一真旗",
  "CQC-20 Breaching Hammer": "CQC-20 破门锤",
  "CQC-9 Defoliation Tool": "CQC-9 除叶工具",
  "EAT-17 Expendable Anti-Tank": "EAT-17 消耗性反坦克武器",
  "EAT-411 Leveller": "EAT-411 平定者",
  "EAT-700 Expendable Napalm": "EAT-700 消耗性凝固汽油弹",
  "FAF-14 Spear": "FAF-14 “飞矛”",
  "FLAM-40 Flamethrower": "FLAM-40 火焰喷射器",
  "GL-21 Grenade Launcher": "GL-21 榴弹发射器",
  "GL-28 Belt-Fed Grenade Launcher": "GL-28 弹链供弹榴弹发射器",
  "GL-52 De-Escalator": "GL-52 降级者",
  "GR-8 Recoilless Rifle": "GR-8 无后坐力步枪",
  "LAS-98 Laser Cannon": "LAS-98 激光大炮",
  "LAS-99 Quasar Cannon": "LAS-99 类星体加农炮",
  "M-1000 Maxigun": "M-1000 巨型机枪",
  "M-105 Stalwart": "M-105 “盟友”",
  "MG-206 Heavy Machine Gun": "MG-206 重机枪",
  "MG-43 Machine Gun": "MG-43 机枪",
  "MGX-42 Bullet Storm": "MGX-42 子弹风暴",
  "MLS-4X Commando": "MLS-4X “突击兵”",
  "MS-11 Solo Silo": "MS-11 单兵导弹井",
  "PLAS-45 Epoch": "PLAS-45 纪元",
  "RL-77 Airburst Rocket Launcher": "RL-77 空爆火箭发射器",
  "RS-422 Railgun": "RS-422 磁轨炮",
  "S-11 Speargun": "S-11 鱼叉枪",
  "StA-X3 W.A.S.P. Launcher": "StA-X3 “黄蜂”发射器",
  "TX-41 Sterilizer": "TX-41 灭菌器",
  "EXO-45 Patriot Exosuit": "EXO-45 爱国者外骨骼装甲",
  "EXO-49 Emancipator Exosuit": "EXO-49 解放者外骨骼装甲",
  "EXO-51 Lumberer Exosuit": "EXO-51 伐木者外骨骼装甲",
  "EXO-55 Breakthrough Exosuit": "EXO-55 突破者外骨骼装甲",
  "M-102 Fast Recon Vehicle": "M-102 快速侦察载具",
  "M-103 Supply FRV": "M-103 补给型快速侦察载具",
  "M-104 Incinerator FRV": "M-104 焚化型快速侦察载具",
  "TD-220 Bastion MK XVI": "TD-220 堡垒 MK XVI"
};

const categoryMap = {
  Ship: "GENERAL",
  Objective: "GENERAL",
  Other: "GENERAL",
  Orbital: "ORBITAL",
  Eagle: "EAGLE",
  "Support Weapon": "SUPPORT",
  Backpack: "SUPPORT",
  Emplacement: "DEFENSE",
  Sentry: "DEFENSE",
  Vehicle: "VEHICLE"
};

const categoryRank = {
  GENERAL: 0,
  ORBITAL: 1,
  EAGLE: 2,
  SUPPORT: 3,
  DEFENSE: 4,
  VEHICLE: 5
};

const directionMap = {
  Up: "UP",
  Down: "DOWN",
  Left: "LEFT",
  Right: "RIGHT"
};

function slugify(value) {
  return value
    .toLowerCase()
    .replace(/&/g, " and ")
    .replace(/[^a-z0-9]+/g, "_")
    .replace(/^_+|_+$/g, "");
}

function fileKey(value) {
  return value.replace(/_/g, " ").replace(/\s+/g, " ").trim().toLowerCase();
}

function kotlinString(value) {
  return value.replace(/\\/g, "\\\\").replace(/"/g, '\\"').replace(/\$/g, "\\$");
}

async function fetchJson(url) {
  const response = await fetch(url, {
    headers: { "User-Agent": "Divers-Terminal/2.0 research" }
  });
  if (!response.ok) throw new Error(`${response.status} ${response.statusText}: ${url}`);
  return response.json();
}

async function loadCargoRows() {
  const url = new URL("https://helldivers.wiki.gg/api.php");
  url.search = new URLSearchParams({
    action: "cargoquery",
    format: "json",
    limit: "500",
    tables: "Stratagems",
    fields: "_pageName=page,image,stratagem_type,stratagem_code,source,unlock_cost,unlock_level,base_cooldown",
    where: 'stratagem_type IS NOT NULL AND stratagem_type != "" AND _pageName NOT RLIKE "/[a-z]+$"',
    order_by: "stratagem_type,_pageName"
  });
  const payload = await fetchJson(url);
  return payload.cargoquery.map((entry) => entry.title);
}

async function loadImageUrls(imageNames) {
  const result = new Map();
  for (let index = 0; index < imageNames.length; index += 40) {
    const batch = imageNames.slice(index, index + 40);
    const url = new URL("https://helldivers.wiki.gg/api.php");
    url.search = new URLSearchParams({
      action: "query",
      format: "json",
      formatversion: "2",
      prop: "imageinfo",
      iiprop: "url",
      redirects: "1",
      titles: batch.map((name) => `File:${name}`).join("|")
    });
    const payload = await fetchJson(url);
    for (const page of payload.query.pages) {
      if (!page.imageinfo?.[0]?.url) continue;
      result.set(fileKey(page.title.replace(/^File:/, "")), page.imageinfo[0].url);
    }
  }
  return result;
}

async function mapConcurrent(values, limit, work) {
  let cursor = 0;
  const workers = Array.from({ length: limit }, async () => {
    while (cursor < values.length) {
      const index = cursor++;
      await work(values[index], index);
    }
  });
  await Promise.all(workers);
}

function buildRepository(items) {
  const body = items.map((item) => {
    const sequence = item.sequence.join(", ");
    return `        Stratagem("${item.id}", Category.${item.category}, "${kotlinString(item.nameZh)}", "${kotlinString(item.nameEn)}", listOf(${sequence}), "${item.id}")`;
  }).join(",\n");

  return `package com.diversterminal.superearth.data

import com.diversterminal.superearth.model.Category
import com.diversterminal.superearth.model.Direction.DOWN
import com.diversterminal.superearth.model.Direction.LEFT
import com.diversterminal.superearth.model.Direction.RIGHT
import com.diversterminal.superearth.model.Direction.UP
import com.diversterminal.superearth.model.Stratagem

/**
 * Generated from the Helldivers Wiki Cargo table by tools/sync-stratagems.cjs.
 * Source snapshot: app/src/main/assets/stratagem_catalog.json
 */
object StratagemRepository {
    val items: List<Stratagem> = listOf(
${body}
    )
}
`;
}

async function main() {
  const rows = await loadCargoRows();
  if (rows.length !== 108) {
    throw new Error(`Expected the audited 108-row catalog, received ${rows.length}`);
  }

  const missingTranslations = rows
    .map((row) => row.page)
    .filter((name) => !translations[name]);
  if (missingTranslations.length) {
    throw new Error(`Missing Chinese translations: ${missingTranslations.join(", ")}`);
  }

  const items = rows.map((row) => {
    const sequence = Array.from(
      row["stratagem code"].matchAll(/Stratagem Arrow (Up|Down|Left|Right)\.svg/g),
      (match) => directionMap[match[1]]
    );
    if (!sequence.length) throw new Error(`No code found for ${row.page}`);
    const category = categoryMap[row["stratagem type"]];
    if (!category) throw new Error(`Unknown category ${row["stratagem type"]} for ${row.page}`);
    return {
      id: slugify(row.page),
      category,
      sourceType: row["stratagem type"],
      nameZh: translations[row.page],
      nameEn: row.page,
      sequence,
      sourceImage: row.image,
      source: row.source || "",
      unlockCost: row["unlock cost"] || "",
      unlockLevel: row["unlock level"] || "",
      baseCooldown: row["base cooldown"] || ""
    };
  }).sort((a, b) =>
    categoryRank[a.category] - categoryRank[b.category] ||
    a.sourceType.localeCompare(b.sourceType) ||
    a.nameEn.localeCompare(b.nameEn)
  );

  const ids = new Set(items.map((item) => item.id));
  if (ids.size !== items.length) throw new Error("Generated IDs are not unique");

  fs.mkdirSync(drawableDir, { recursive: true });
  fs.mkdirSync(assetsDir, { recursive: true });
  const expectedDrawable = path.resolve(root, "app", "src", "main", "res", "drawable-nodpi");
  if (path.resolve(drawableDir) !== expectedDrawable) throw new Error("Unsafe drawable output path");
  for (const filename of fs.readdirSync(drawableDir)) {
    if (filename.endsWith(".png")) fs.rmSync(path.join(drawableDir, filename));
  }

  const uniqueImages = [...new Set(items.map((item) => item.sourceImage))];
  const imageUrls = await loadImageUrls(uniqueImages);
  const missingImages = uniqueImages.filter((name) => !imageUrls.has(fileKey(name)));
  if (missingImages.length) throw new Error(`Missing image URLs: ${missingImages.join(", ")}`);

  await mapConcurrent(items, 8, async (item) => {
    const imageUrl = imageUrls.get(fileKey(item.sourceImage));
    const response = await fetch(imageUrl, {
      headers: { "User-Agent": "Divers-Terminal/2.0 icon sync" }
    });
    if (!response.ok) throw new Error(`Icon download failed for ${item.nameEn}: ${response.status}`);
    const buffer = Buffer.from(await response.arrayBuffer());
    await sharp(buffer)
      .resize(256, 256, { fit: "contain" })
      .png({ compressionLevel: 9, palette: true })
      .toFile(path.join(drawableDir, `${item.id}.png`));
  });

  const snapshot = {
    generatedAt: new Date().toISOString(),
    source: "https://helldivers.wiki.gg/wiki/Stratagems",
    cargoApi: "https://helldivers.wiki.gg/api.php?action=cargoquery&tables=Stratagems",
    count: items.length,
    items
  };
  fs.writeFileSync(
    path.join(assetsDir, "stratagem_catalog.json"),
    `${JSON.stringify(snapshot, null, 2)}\n`,
    "utf8"
  );
  fs.writeFileSync(repositoryFile, buildRepository(items), "utf8");
  process.stdout.write(`Synchronized ${items.length} stratagems and icons.\n`);
}

main().catch((error) => {
  process.stderr.write(`${error.stack}\n`);
  process.exitCode = 1;
});
