#!/usr/bin/env python3
"""
Programmatic Minecraft 1.20.4 (DataVersion 3700) Jigsaw structure generator for Iron & Wyrm.
Generates:
  - Gzipped .nbt structure templates with 4-block solid foundations, empty entities[],
    DATA-mode spawn markers (iron_and_wyrm:spawn/<entity_id>), loot chests, and Jigsaw connectors.
  - Worldgen processor_list, template_pool, structure, structure_set, biome tags, and loot tables.
"""
import gzip
import json
import os
import struct
from pathlib import Path

DATA_VERSION = 3700
MOD_ID = "iron_and_wyrm"
ROOT = Path(__file__).resolve().parent.parent / "src" / "main" / "resources" / "data" / MOD_ID


# ---------------------------------------------------------------------------
# Minimal pure-Python NBT writer (big-endian, gzip-compressed)
# ---------------------------------------------------------------------------
TAG_END = 0
TAG_BYTE = 1
TAG_SHORT = 2
TAG_INT = 3
TAG_LONG = 4
TAG_FLOAT = 5
TAG_DOUBLE = 6
TAG_BYTE_ARRAY = 7
TAG_STRING = 8
TAG_LIST = 9
TAG_COMPOUND = 10
TAG_INT_ARRAY = 11
TAG_LONG_ARRAY = 12


class NbtTag:
    __slots__ = ("type_id", "value")

    def __init__(self, type_id, value):
        self.type_id = type_id
        self.value = value


def n_int(v): return NbtTag(TAG_INT, int(v))
def n_str(v): return NbtTag(TAG_STRING, str(v))
def n_byte(v): return NbtTag(TAG_BYTE, int(v))
def n_list(elem_type, items): return NbtTag(TAG_LIST, (elem_type, list(items)))
def n_compound(d): return NbtTag(TAG_COMPOUND, dict(d))


def _write_str(buf: bytearray, s: str):
    encoded = s.encode("utf-8")
    buf.extend(struct.pack(">H", len(encoded)))
    buf.extend(encoded)


def _write_payload(buf: bytearray, tag: NbtTag):
    t = tag.type_id
    v = tag.value
    if t == TAG_BYTE:
        buf.extend(struct.pack(">b", v))
    elif t == TAG_SHORT:
        buf.extend(struct.pack(">h", v))
    elif t == TAG_INT:
        buf.extend(struct.pack(">i", v))
    elif t == TAG_LONG:
        buf.extend(struct.pack(">q", v))
    elif t == TAG_FLOAT:
        buf.extend(struct.pack(">f", v))
    elif t == TAG_DOUBLE:
        buf.extend(struct.pack(">d", v))
    elif t == TAG_STRING:
        _write_str(buf, v)
    elif t == TAG_LIST:
        elem_type, items = v
        buf.extend(struct.pack(">bi", elem_type, len(items)))
        for item in items:
            _write_payload(buf, item)
    elif t == TAG_COMPOUND:
        for k, child in v.items():
            buf.extend(struct.pack(">b", child.type_id))
            _write_str(buf, k)
            _write_payload(buf, child)
        buf.extend(struct.pack(">b", TAG_END))
    else:
        raise ValueError(f"Unsupported NBT tag type: {t}")


def write_nbt(path: Path, root_compound: NbtTag):
    buf = bytearray()
    buf.extend(struct.pack(">b", TAG_COMPOUND))
    _write_str(buf, "")
    _write_payload(buf, root_compound)
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, "wb") as raw, gzip.GzipFile(fileobj=raw, mode="wb", mtime=0) as f:
        f.write(buf)


def write_json(path: Path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")


# ---------------------------------------------------------------------------
# Structure Builder (y = 0..3 solid foundation, y = 4 ground floor surface)
# ---------------------------------------------------------------------------
FLOOR_Y = 4


class StructBuilder:
    def __init__(self, sx: int, sy: int, sz: int):
        self.sx = sx
        self.sy = sy
        self.sz = sz
        self.blocks = {}  # (x, y, z) -> (block_name, props_tuple, nbt_dict_or_None)

    def set(self, x: int, y: int, z: int, block: str, props: dict = None, nbt: dict = None):
        if 0 <= x < self.sx and 0 <= y < self.sy and 0 <= z < self.sz:
            pt = tuple(sorted((props or {}).items()))
            self.blocks[(x, y, z)] = (block, pt, nbt)

    def fill(self, x1, y1, z1, x2, y2, z2, block: str, props: dict = None):
        for x in range(min(x1, x2), max(x1, x2) + 1):
            for y in range(min(y1, y2), max(y1, y2) + 1):
                for z in range(min(z1, z2), max(z1, z2) + 1):
                    self.set(x, y, z, block, props)

    def hollow_box(self, x1, y1, z1, x2, y2, z2, wall_block: str, pillar_block: str = None, floor_block: str = None, roof_block: str = None):
        xa, xb = min(x1, x2), max(x1, x2)
        ya, yb = min(y1, y2), max(y1, y2)
        za, zb = min(z1, z2), max(z1, z2)
        for x in range(xa, xb + 1):
            for y in range(ya, yb + 1):
                for z in range(za, zb + 1):
                    on_x = x == xa or x == xb
                    on_z = z == za or z == zb
                    if y == ya and floor_block:
                        self.set(x, y, z, floor_block)
                    elif y == yb and roof_block:
                        self.set(x, y, z, roof_block)
                    elif on_x and on_z and pillar_block:
                        self.set(x, y, z, pillar_block)
                    elif on_x or on_z:
                        self.set(x, y, z, wall_block)
                    else:
                        self.set(x, y, z, "minecraft:air")

    def foundation(self, sub_block: str, floor_block: str, margin: int = 0):
        self.fill(margin, 0, margin, self.sx - 1 - margin, FLOOR_Y - 1, self.sz - 1 - margin, sub_block)
        self.fill(margin, FLOOR_Y, margin, self.sx - 1 - margin, FLOOR_Y, self.sz - 1 - margin, floor_block)

    def pitched_roof(self, x1, z1, x2, z2, base_y: int, block: str, cap_block: str = None):
        xa, xb = min(x1, x2), max(x1, x2)
        za, zb = min(z1, z2), max(z1, z2)
        step = 0
        while xa + step <= xb - step and base_y + step < self.sy:
            cur_block = cap_block if (cap_block and xa + step + 1 > xb - step - 1) else block
            for x in range(xa + step, xb - step + 1):
                for z in range(za, zb + 1):
                    if x == xa + step or x == xb - step or z == za or z == zb or xa + step + 1 > xb - step - 1:
                        self.set(x, base_y + step, z, cur_block)
            step += 1

    def tower(self, cx, cz, half_w, top_y, wall, corner, battlement, light="minecraft:lantern", floor_y=FLOOR_Y):
        x1, x2 = cx - half_w, cx + half_w
        z1, z2 = cz - half_w, cz + half_w
        self.fill(x1, 0, z1, x2, floor_y - 1, z2, corner)
        self.hollow_box(x1, floor_y, z1, x2, top_y, z2, wall, pillar_block=corner, floor_block=corner, roof_block=corner)
        # Crenellations
        for x in range(x1, x2 + 1):
            for z in (z1, z2):
                if (x + z) % 2 == 0:
                    self.set(x, top_y + 1, z, battlement)
        for z in range(z1 + 1, z2):
            for x in (x1, x2):
                if (x + z) % 2 == 0:
                    self.set(x, top_y + 1, z, battlement)
        self.set(cx, top_y + 1, cz, light)
        # Small arrow slits
        if top_y - floor_y >= 4:
            mid = (floor_y + top_y) // 2
            self.set(cx, mid, z1, "minecraft:iron_bars")
            self.set(cx, mid, z2, "minecraft:iron_bars")
            self.set(x1, mid, cz, "minecraft:iron_bars")
            self.set(x2, mid, cz, "minecraft:iron_bars")

    def spawn(self, x: int, y: int, z: int, entity_id: str):
        nbt = {
            "id": n_str("minecraft:structure_block"),
            "mode": n_str("DATA"),
            "metadata": n_str(f"{MOD_ID}:spawn/{entity_id}"),
        }
        self.set(x, y, z, "minecraft:structure_block", {"mode": "data"}, nbt)

    def chest(self, x: int, y: int, z: int, loot_table: str, facing: str = "south"):
        nbt = {
            "id": n_str("minecraft:chest"),
            "LootTable": n_str(f"{MOD_ID}:chests/{loot_table}"),
        }
        self.set(x, y, z, "minecraft:chest", {"facing": facing, "type": "single", "waterlogged": "false"}, nbt)

    def jigsaw(self, x: int, y: int, z: int, orientation: str, name: str, target: str, pool: str, final_state: str):
        nbt = {
            "id": n_str("minecraft:jigsaw"),
            "name": n_str(f"{MOD_ID}:{name}"),
            "target": n_str(f"{MOD_ID}:{target}"),
            "pool": n_str(pool if ":" in pool else f"{MOD_ID}:{pool}"),
            "final_state": n_str(final_state),
            "joint": n_str("rollable"),
        }
        self.set(x, y, z, "minecraft:jigsaw", {"orientation": orientation}, nbt)

    def save(self, rel_path: str):
        palette_index = {}
        palette_list = []
        blocks_list = []

        for (x, y, z), (block_name, props_tuple, nbt_dict) in sorted(self.blocks.items()):
            key = (block_name, props_tuple)
            if key not in palette_index:
                palette_index[key] = len(palette_list)
                entry = {"Name": n_str(block_name)}
                if props_tuple:
                    entry["Properties"] = n_compound({k: n_str(v) for k, v in props_tuple})
                palette_list.append(n_compound(entry))
            b = {
                "pos": n_list(TAG_INT, [n_int(x), n_int(y), n_int(z)]),
                "state": n_int(palette_index[key]),
            }
            if nbt_dict is not None:
                b["nbt"] = n_compound(nbt_dict)
            blocks_list.append(n_compound(b))

        root = n_compound({
            "DataVersion": n_int(DATA_VERSION),
            "size": n_list(TAG_INT, [n_int(self.sx), n_int(self.sy), n_int(self.sz)]),
            "palette": n_list(TAG_COMPOUND, palette_list),
            "blocks": n_list(TAG_COMPOUND, blocks_list),
            "entities": n_list(TAG_COMPOUND, []),  # Strictly NO baked raw entities
        })
        write_nbt(ROOT / "structures" / rel_path, root)


# ---------------------------------------------------------------------------
# Structure Templates (31 .nbt builds)
# ---------------------------------------------------------------------------
def build_all_nbts():
    # --- 1. Human Frontier Village ---
    b = StructBuilder(17, 12, 17)
    b.foundation("minecraft:cobblestone", "minecraft:cobblestone")
    b.fill(6, FLOOR_Y, 0, 10, FLOOR_Y, 16, "minecraft:dirt_path")
    b.fill(0, FLOOR_Y, 6, 16, FLOOR_Y, 10, "minecraft:dirt_path")
    # Central well
    b.fill(6, FLOOR_Y, 6, 10, FLOOR_Y, 10, "minecraft:stone_bricks")
    b.fill(7, FLOOR_Y, 7, 9, FLOOR_Y, 9, "minecraft:water")
    for px, pz in [(6, 6), (10, 6), (6, 10), (10, 10)]:
        b.fill(px, FLOOR_Y + 1, pz, px, FLOOR_Y + 3, pz, "minecraft:spruce_fence")
    b.fill(6, FLOOR_Y + 4, 6, 10, FLOOR_Y + 4, 10, "minecraft:spruce_planks")
    b.set(8, FLOOR_Y + 3, 8, "minecraft:lantern", {"hanging": "true"})
    # Corner planters & lamp posts
    for lx, lz in [(2, 2), (14, 2), (2, 14), (14, 14)]:
        b.fill(lx, FLOOR_Y + 1, lz, lx, FLOOR_Y + 3, lz, "minecraft:oak_fence")
        b.set(lx, FLOOR_Y + 4, lz, "minecraft:lantern")
    b.spawn(4, FLOOR_Y + 1, 8, "human_citizen")
    b.spawn(12, FLOOR_Y + 1, 8, "human_guard")
    b.jigsaw(8, FLOOR_Y, 0, "north_up", "human_v_street", "human_v_street", "human_village/buildings", "minecraft:dirt_path")
    b.jigsaw(8, FLOOR_Y, 16, "south_up", "human_v_street", "human_v_street", "human_village/buildings", "minecraft:dirt_path")
    b.jigsaw(0, FLOOR_Y, 8, "west_up", "human_v_street", "human_v_street", "human_village/buildings", "minecraft:dirt_path")
    b.jigsaw(16, FLOOR_Y, 8, "east_up", "human_v_street", "human_v_street", "human_village/buildings", "minecraft:dirt_path")
    b.save("human_village/center.nbt")

    b = StructBuilder(13, 12, 13)
    b.foundation("minecraft:cobblestone", "minecraft:grass_block")
    b.fill(5, FLOOR_Y, 9, 7, FLOOR_Y, 12, "minecraft:dirt_path")
    b.hollow_box(2, FLOOR_Y, 2, 10, FLOOR_Y + 4, 9, "minecraft:oak_planks", "minecraft:spruce_log", "minecraft:spruce_planks", "minecraft:spruce_planks")
    b.fill(6, FLOOR_Y + 1, 9, 6, FLOOR_Y + 2, 9, "minecraft:air")
    for wx in (4, 8):
        b.set(wx, FLOOR_Y + 2, 2, "minecraft:glass_pane", {"east": "true", "west": "true"})
        b.set(wx, FLOOR_Y + 2, 9, "minecraft:glass_pane", {"east": "true", "west": "true"})
    b.pitched_roof(1, 1, 11, 10, FLOOR_Y + 5, "minecraft:spruce_planks", "minecraft:cobblestone")
    b.set(6, FLOOR_Y + 3, 5, "minecraft:lantern", {"hanging": "true"})
    b.chest(3, FLOOR_Y + 1, 3, "human_village", "south")
    b.set(9, FLOOR_Y + 1, 3, "minecraft:crafting_table")
    b.spawn(6, FLOOR_Y + 1, 6, "human_citizen")
    b.jigsaw(6, FLOOR_Y, 12, "south_up", "human_v_street", "human_v_street", "minecraft:empty", "minecraft:dirt_path")
    b.save("human_village/cottage.nbt")

    b = StructBuilder(13, 13, 13)
    b.foundation("minecraft:stone_bricks", "minecraft:cobblestone")
    b.fill(5, FLOOR_Y, 9, 7, FLOOR_Y, 12, "minecraft:dirt_path")
    b.hollow_box(2, FLOOR_Y, 2, 10, FLOOR_Y + 4, 9, "minecraft:bricks", "minecraft:spruce_log", "minecraft:stone_bricks", "minecraft:stone_bricks")
    b.fill(5, FLOOR_Y + 1, 9, 7, FLOOR_Y + 2, 9, "minecraft:air")
    b.pitched_roof(1, 1, 11, 10, FLOOR_Y + 5, "minecraft:dark_oak_planks", "minecraft:stone_bricks")
    b.fill(9, FLOOR_Y + 1, 2, 9, FLOOR_Y + 10, 2, "minecraft:cobblestone")  # Chimney
    b.set(4, FLOOR_Y + 1, 3, f"{MOD_ID}:gunsmith_bench")
    b.set(3, FLOOR_Y + 1, 3, "minecraft:anvil")
    b.set(8, FLOOR_Y + 1, 3, "minecraft:blast_furnace")
    b.chest(8, FLOOR_Y + 1, 4, "human_village", "west")
    b.set(6, FLOOR_Y + 3, 6, "minecraft:lantern", {"hanging": "true"})
    b.spawn(6, FLOOR_Y + 1, 6, "human_gunsmith")
    b.jigsaw(6, FLOOR_Y, 12, "south_up", "human_v_street", "human_v_street", "minecraft:empty", "minecraft:dirt_path")
    b.save("human_village/gunsmith_shop.nbt")

    b = StructBuilder(9, 14, 9)
    b.foundation("minecraft:cobblestone", "minecraft:cobblestone")
    b.tower(4, 4, 2, FLOOR_Y + 7, "minecraft:cobblestone", "minecraft:stone_bricks", "minecraft:stone_bricks")
    b.fill(4, FLOOR_Y + 1, 6, 4, FLOOR_Y + 2, 6, "minecraft:air")
    b.fill(4, FLOOR_Y, 7, 4, FLOOR_Y, 8, "minecraft:dirt_path")
    b.spawn(4, FLOOR_Y + 8, 4, "human_guard")
    b.jigsaw(4, FLOOR_Y, 8, "south_up", "human_v_street", "human_v_street", "minecraft:empty", "minecraft:dirt_path")
    b.save("human_village/watchtower.nbt")

    # --- 2. Elven Forest Village ---
    b = StructBuilder(17, 13, 17)
    b.foundation("minecraft:stone_bricks", "minecraft:calcite")
    b.fill(6, FLOOR_Y, 0, 10, FLOOR_Y, 16, "minecraft:smooth_quartz")
    b.fill(0, FLOOR_Y, 6, 16, FLOOR_Y, 10, "minecraft:smooth_quartz")
    b.fill(6, FLOOR_Y, 6, 10, FLOOR_Y, 10, "minecraft:prismarine_bricks")
    b.fill(7, FLOOR_Y, 7, 9, FLOOR_Y, 9, "minecraft:water")
    b.fill(8, FLOOR_Y, 8, 8, FLOOR_Y + 3, 8, "minecraft:quartz_pillar")
    b.set(8, FLOOR_Y + 4, 8, f"{MOD_ID}:mana_crystal_block")
    for px, pz in [(2, 2), (14, 2), (2, 14), (14, 14)]:
        b.set(px, FLOOR_Y, pz, f"{MOD_ID}:elven_moss_block")
        b.fill(px, FLOOR_Y + 1, pz, px, FLOOR_Y + 3, pz, f"{MOD_ID}:silverwood_log")
        b.fill(px - 1, FLOOR_Y + 4, pz - 1, px + 1, FLOOR_Y + 4, pz + 1, f"{MOD_ID}:silverwood_leaves")
        b.set(px, FLOOR_Y + 3, pz + (1 if pz < 8 else -1), "minecraft:soul_lantern")
    b.spawn(5, FLOOR_Y + 1, 8, "elf_citizen")
    b.spawn(11, FLOOR_Y + 1, 8, "elf_archer")
    b.jigsaw(8, FLOOR_Y, 0, "north_up", "elf_v_street", "elf_v_street", "elven_village/buildings", "minecraft:smooth_quartz")
    b.jigsaw(8, FLOOR_Y, 16, "south_up", "elf_v_street", "elf_v_street", "elven_village/buildings", "minecraft:smooth_quartz")
    b.jigsaw(0, FLOOR_Y, 8, "west_up", "elf_v_street", "elf_v_street", "elven_village/buildings", "minecraft:smooth_quartz")
    b.jigsaw(16, FLOOR_Y, 8, "east_up", "elf_v_street", "elf_v_street", "elven_village/buildings", "minecraft:smooth_quartz")
    b.save("elven_village/center.nbt")

    b = StructBuilder(13, 13, 13)
    b.foundation("minecraft:stone_bricks", f"{MOD_ID}:elven_moss_block")
    b.fill(5, FLOOR_Y, 9, 7, FLOOR_Y, 12, "minecraft:smooth_quartz")
    b.hollow_box(2, FLOOR_Y, 2, 10, FLOOR_Y + 4, 9, "minecraft:smooth_quartz", f"{MOD_ID}:silverwood_log", f"{MOD_ID}:silverwood_planks", "minecraft:prismarine_bricks")
    b.fill(6, FLOOR_Y + 1, 9, 6, FLOOR_Y + 2, 9, "minecraft:air")
    b.set(4, FLOOR_Y + 2, 9, "minecraft:cyan_stained_glass_pane", {"east": "true", "west": "true"})
    b.set(8, FLOOR_Y + 2, 9, "minecraft:cyan_stained_glass_pane", {"east": "true", "west": "true"})
    b.pitched_roof(1, 1, 11, 10, FLOOR_Y + 5, "minecraft:prismarine_bricks", "minecraft:sea_lantern")
    b.chest(3, FLOOR_Y + 1, 3, "elven_village", "south")
    b.set(6, FLOOR_Y + 3, 5, "minecraft:soul_lantern", {"hanging": "true"})
    b.spawn(6, FLOOR_Y + 1, 6, "elf_citizen")
    b.jigsaw(6, FLOOR_Y, 12, "south_up", "elf_v_street", "elf_v_street", "minecraft:empty", "minecraft:smooth_quartz")
    b.save("elven_village/pavilion.nbt")

    b = StructBuilder(11, 16, 11)
    b.foundation("minecraft:stone_bricks", "minecraft:calcite")
    b.tower(5, 5, 3, FLOOR_Y + 9, "minecraft:smooth_quartz", "minecraft:quartz_pillar", "minecraft:prismarine_bricks", "minecraft:soul_lantern")
    b.set(5, FLOOR_Y + 10, 5, f"{MOD_ID}:mana_crystal_block")
    b.fill(5, FLOOR_Y + 1, 8, 5, FLOOR_Y + 2, 8, "minecraft:air")
    b.fill(5, FLOOR_Y, 9, 5, FLOOR_Y, 10, "minecraft:smooth_quartz")
    b.set(3, FLOOR_Y + 1, 3, "minecraft:bookshelf")
    b.set(7, FLOOR_Y + 1, 3, "minecraft:bookshelf")
    b.chest(5, FLOOR_Y + 1, 3, "elven_village", "south")
    b.spawn(5, FLOOR_Y + 1, 6, "elf_mage")
    b.jigsaw(5, FLOOR_Y, 10, "south_up", "elf_v_street", "elf_v_street", "minecraft:empty", "minecraft:smooth_quartz")
    b.save("elven_village/mage_tower.nbt")

    b = StructBuilder(9, 13, 9)
    b.foundation("minecraft:stone_bricks", f"{MOD_ID}:elven_moss_block")
    b.tower(4, 4, 2, FLOOR_Y + 6, f"{MOD_ID}:silverwood_planks", f"{MOD_ID}:silverwood_log", "minecraft:prismarine_bricks", "minecraft:soul_lantern")
    b.fill(4, FLOOR_Y + 1, 6, 4, FLOOR_Y + 2, 6, "minecraft:air")
    b.fill(4, FLOOR_Y, 7, 4, FLOOR_Y, 8, "minecraft:smooth_quartz")
    b.spawn(4, FLOOR_Y + 7, 4, "elf_archer")
    b.jigsaw(4, FLOOR_Y, 8, "south_up", "elf_v_street", "elf_v_street", "minecraft:empty", "minecraft:smooth_quartz")
    b.save("elven_village/ranger_post.nbt")

    # --- 3. Orcish War Camp ---
    b = StructBuilder(17, 12, 17)
    b.foundation("minecraft:cobbled_deepslate", f"{MOD_ID}:scorched_earth_block")
    b.fill(6, FLOOR_Y, 0, 10, FLOOR_Y, 16, "minecraft:polished_blackstone_bricks")
    b.fill(0, FLOOR_Y, 6, 16, FLOOR_Y, 10, "minecraft:polished_blackstone_bricks")
    b.fill(7, FLOOR_Y, 7, 9, FLOOR_Y, 9, "minecraft:netherrack")
    b.set(8, FLOOR_Y + 1, 8, "minecraft:campfire")
    for px, pz in [(2, 2), (14, 2), (2, 14), (14, 14)]:
        b.fill(px, FLOOR_Y + 1, pz, px, FLOOR_Y + 4, pz, f"{MOD_ID}:charred_log")
        b.set(px, FLOOR_Y + 5, pz, "minecraft:netherrack")
        b.set(px, FLOOR_Y + 6, pz, "minecraft:fire")
    b.spawn(5, FLOOR_Y + 1, 8, "orc_grunt")
    b.spawn(11, FLOOR_Y + 1, 8, "orc_shaman")
    b.jigsaw(8, FLOOR_Y, 0, "north_up", "orc_c_street", "orc_c_street", "orc_camp/buildings", "minecraft:polished_blackstone_bricks")
    b.jigsaw(8, FLOOR_Y, 16, "south_up", "orc_c_street", "orc_c_street", "orc_camp/buildings", "minecraft:polished_blackstone_bricks")
    b.jigsaw(0, FLOOR_Y, 8, "west_up", "orc_c_street", "orc_c_street", "orc_camp/buildings", "minecraft:polished_blackstone_bricks")
    b.jigsaw(16, FLOOR_Y, 8, "east_up", "orc_c_street", "orc_c_street", "orc_camp/buildings", "minecraft:polished_blackstone_bricks")
    b.save("orc_camp/center.nbt")

    b = StructBuilder(13, 13, 13)
    b.foundation("minecraft:cobbled_deepslate", f"{MOD_ID}:volcanic_ash_block")
    b.fill(5, FLOOR_Y, 9, 7, FLOOR_Y, 12, "minecraft:polished_blackstone_bricks")
    b.hollow_box(2, FLOOR_Y, 2, 10, FLOOR_Y + 4, 9, "minecraft:red_wool", f"{MOD_ID}:charred_log", "minecraft:deepslate_tiles", "minecraft:brown_wool")
    b.fill(5, FLOOR_Y + 1, 9, 7, FLOOR_Y + 2, 9, "minecraft:air")
    b.pitched_roof(2, 2, 10, 9, FLOOR_Y + 5, "minecraft:red_wool", "minecraft:brown_wool")
    b.chest(3, FLOOR_Y + 1, 3, "orc_camp", "south")
    b.spawn(5, FLOOR_Y + 1, 5, "orc_grunt")
    b.spawn(8, FLOOR_Y + 1, 5, "orc_berserker")
    b.jigsaw(6, FLOOR_Y, 12, "south_up", "orc_c_street", "orc_c_street", "minecraft:empty", "minecraft:polished_blackstone_bricks")
    b.save("orc_camp/tent.nbt")

    b = StructBuilder(11, 12, 11)
    b.foundation("minecraft:polished_blackstone", "minecraft:deepslate_bricks")
    b.fill(4, FLOOR_Y, 4, 6, FLOOR_Y + 1, 6, "minecraft:basalt")
    b.set(5, FLOOR_Y + 2, 5, f"{MOD_ID}:sulfur_block")
    b.set(5, FLOOR_Y + 3, 5, "minecraft:soul_fire")
    for px, pz in [(2, 2), (8, 2), (2, 8), (8, 8)]:
        b.fill(px, FLOOR_Y + 1, pz, px, FLOOR_Y + 4, pz, "minecraft:polished_basalt")
        b.set(px, FLOOR_Y + 5, pz, "minecraft:netherrack")
        b.set(px, FLOOR_Y + 6, pz, "minecraft:fire")
    b.chest(5, FLOOR_Y + 1, 2, "orc_camp", "south")
    b.spawn(5, FLOOR_Y + 1, 8, "orc_shaman")
    b.jigsaw(5, FLOOR_Y, 10, "south_up", "orc_c_street", "orc_c_street", "minecraft:empty", "minecraft:polished_blackstone_bricks")
    b.save("orc_camp/shaman_altar.nbt")

    b = StructBuilder(9, 13, 9)
    b.foundation("minecraft:cobbled_deepslate", "minecraft:deepslate_bricks")
    b.tower(4, 4, 2, FLOOR_Y + 6, f"{MOD_ID}:charred_planks", f"{MOD_ID}:charred_log", "minecraft:deepslate_bricks", "minecraft:soul_lantern")
    b.fill(4, FLOOR_Y + 1, 6, 4, FLOOR_Y + 2, 6, "minecraft:air")
    b.fill(4, FLOOR_Y, 7, 4, FLOOR_Y, 8, "minecraft:polished_blackstone_bricks")
    b.spawn(4, FLOOR_Y + 7, 4, "orc_grunt")
    b.jigsaw(4, FLOOR_Y, 8, "south_up", "orc_c_street", "orc_c_street", "minecraft:empty", "minecraft:polished_blackstone_bricks")
    b.save("orc_camp/palisade_tower.nbt")

    # --- 4. Royal Castle ---
    b = StructBuilder(19, 18, 19)
    b.foundation("minecraft:stone_bricks", "minecraft:cobblestone")
    b.hollow_box(3, FLOOR_Y, 3, 15, FLOOR_Y + 10, 15, "minecraft:stone_bricks", "minecraft:chiseled_stone_bricks", "minecraft:polished_andesite", "minecraft:stone_bricks")
    # Corner turrets
    for tx, tz in [(3, 3), (15, 3), (3, 15), (15, 15)]:
        b.tower(tx, tz, 2, FLOOR_Y + 12, "minecraft:stone_bricks", "minecraft:cobblestone", "minecraft:stone_brick_slab")
    # Grand entrances on all 4 sides
    for gx, gz in [(9, 3), (9, 15), (3, 9), (15, 9)]:
        b.fill(gx - 1 if gz in (3, 15) else gx, FLOOR_Y + 1, gz if gz in (3, 15) else gz - 1,
               gx + 1 if gz in (3, 15) else gx, FLOOR_Y + 3, gz if gz in (3, 15) else gz + 1, "minecraft:air")
    b.set(6, FLOOR_Y + 1, 6, f"{MOD_ID}:gunsmith_bench")
    b.chest(9, FLOOR_Y + 1, 6, "castle_vault", "south")
    b.set(12, FLOOR_Y + 1, 6, "minecraft:gold_block")
    b.set(9, FLOOR_Y + 9, 9, "minecraft:lantern", {"hanging": "true"})
    b.spawn(7, FLOOR_Y + 1, 10, "human_guard")
    b.spawn(11, FLOOR_Y + 1, 10, "human_guard")
    b.spawn(9, FLOOR_Y + 1, 8, "human_gunsmith")
    b.jigsaw(9, FLOOR_Y, 0, "north_up", "royal_wall", "royal_wall", "royal_castle/wings", "minecraft:stone_bricks")
    b.jigsaw(9, FLOOR_Y, 18, "south_up", "royal_wall", "royal_wall", "royal_castle/wings", "minecraft:stone_bricks")
    b.jigsaw(0, FLOOR_Y, 9, "west_up", "royal_wall", "royal_wall", "royal_castle/wings", "minecraft:stone_bricks")
    b.jigsaw(18, FLOOR_Y, 9, "east_up", "royal_wall", "royal_wall", "royal_castle/wings", "minecraft:stone_bricks")
    b.save("royal_castle/keep.nbt")

    b = StructBuilder(13, 14, 13)
    b.foundation("minecraft:stone_bricks", "minecraft:cobblestone")
    b.fill(1, FLOOR_Y, 3, 11, FLOOR_Y + 6, 9, "minecraft:stone_bricks")
    b.fill(2, FLOOR_Y + 1, 4, 10, FLOOR_Y + 5, 8, "minecraft:air")
    b.tower(6, 6, 3, FLOOR_Y + 8, "minecraft:stone_bricks", "minecraft:cobblestone", "minecraft:stone_bricks")
    b.fill(6, FLOOR_Y + 1, 9, 6, FLOOR_Y + 2, 9, "minecraft:air")
    b.chest(6, FLOOR_Y + 1, 6, "castle_vault", "south")
    b.spawn(6, FLOOR_Y + 9, 6, "human_guard")
    b.jigsaw(6, FLOOR_Y, 12, "south_up", "royal_wall", "royal_wall", "minecraft:empty", "minecraft:stone_bricks")
    b.save("royal_castle/wall_tower.nbt")

    b = StructBuilder(13, 14, 13)
    b.foundation("minecraft:stone_bricks", "minecraft:cobblestone")
    b.hollow_box(1, FLOOR_Y, 2, 11, FLOOR_Y + 6, 10, "minecraft:stone_bricks", "minecraft:cobblestone", "minecraft:stone_bricks", "minecraft:stone_bricks")
    b.fill(5, FLOOR_Y + 1, 2, 7, FLOOR_Y + 4, 10, "minecraft:air")
    b.fill(5, FLOOR_Y + 3, 2, 7, FLOOR_Y + 4, 2, "minecraft:iron_bars")
    b.set(4, FLOOR_Y + 3, 11, "minecraft:lantern")
    b.set(8, FLOOR_Y + 3, 11, "minecraft:lantern")
    b.spawn(6, FLOOR_Y + 7, 6, "human_guard")
    b.jigsaw(6, FLOOR_Y, 12, "south_up", "royal_wall", "royal_wall", "minecraft:empty", "minecraft:stone_bricks")
    b.save("royal_castle/gatehouse.nbt")

    # --- 5. Orcish Black Citadel ---
    b = StructBuilder(19, 19, 19)
    b.foundation("minecraft:deepslate_bricks", "minecraft:polished_blackstone_bricks")
    b.hollow_box(3, FLOOR_Y, 3, 15, FLOOR_Y + 11, 15, "minecraft:deepslate_bricks", "minecraft:polished_basalt", "minecraft:blackstone", "minecraft:deepslate_tiles")
    for tx, tz in [(3, 3), (15, 3), (3, 15), (15, 15)]:
        b.tower(tx, tz, 2, FLOOR_Y + 13, "minecraft:deepslate_bricks", "minecraft:basalt", "minecraft:polished_blackstone_wall", "minecraft:soul_lantern")
        b.set(tx, FLOOR_Y + 14, tz, "minecraft:netherrack")
        b.set(tx, FLOOR_Y + 15, tz, "minecraft:fire")
    for gx, gz in [(9, 3), (9, 15), (3, 9), (15, 9)]:
        b.fill(gx - 1 if gz in (3, 15) else gx, FLOOR_Y + 1, gz if gz in (3, 15) else gz - 1,
               gx + 1 if gz in (3, 15) else gx, FLOOR_Y + 4, gz if gz in (3, 15) else gz + 1, "minecraft:air")
    # Warlord Throne
    b.fill(8, FLOOR_Y + 1, 5, 10, FLOOR_Y + 1, 6, f"{MOD_ID}:tungsten_block")
    b.fill(8, FLOOR_Y + 2, 5, 10, FLOOR_Y + 3, 5, "minecraft:red_wool")
    b.chest(9, FLOOR_Y + 1, 4, "castle_vault", "south")
    b.set(6, FLOOR_Y, 6, "minecraft:lava")
    b.set(12, FLOOR_Y, 6, "minecraft:lava")
    b.spawn(9, FLOOR_Y + 1, 8, "orc_warlord")
    b.spawn(6, FLOOR_Y + 1, 11, "orc_shaman")
    b.spawn(12, FLOOR_Y + 1, 11, "orc_grunt")
    b.spawn(9, FLOOR_Y + 1, 13, "orc_grunt")
    b.jigsaw(9, FLOOR_Y, 0, "north_up", "orc_cit_wall", "orc_cit_wall", "orc_citadel/wings", "minecraft:polished_blackstone_bricks")
    b.jigsaw(9, FLOOR_Y, 18, "south_up", "orc_cit_wall", "orc_cit_wall", "orc_citadel/wings", "minecraft:polished_blackstone_bricks")
    b.jigsaw(0, FLOOR_Y, 9, "west_up", "orc_cit_wall", "orc_cit_wall", "orc_citadel/wings", "minecraft:polished_blackstone_bricks")
    b.jigsaw(18, FLOOR_Y, 9, "east_up", "orc_cit_wall", "orc_cit_wall", "orc_citadel/wings", "minecraft:polished_blackstone_bricks")
    b.save("orc_citadel/keep.nbt")

    b = StructBuilder(13, 14, 13)
    b.foundation("minecraft:deepslate_bricks", "minecraft:polished_blackstone_bricks")
    b.tower(6, 6, 3, FLOOR_Y + 8, "minecraft:deepslate_bricks", "minecraft:basalt", "minecraft:blackstone", "minecraft:soul_lantern")
    b.spawn(4, FLOOR_Y + 9, 6, "orc_grunt")
    b.spawn(8, FLOOR_Y + 9, 6, "orc_berserker")
    b.jigsaw(6, FLOOR_Y, 12, "south_up", "orc_cit_wall", "orc_cit_wall", "minecraft:empty", "minecraft:polished_blackstone_bricks")
    b.save("orc_citadel/bastion_wall.nbt")

    b = StructBuilder(13, 13, 13)
    b.foundation("minecraft:deepslate_bricks", "minecraft:blackstone")
    b.hollow_box(2, FLOOR_Y, 2, 10, FLOOR_Y + 5, 10, "minecraft:basalt", "minecraft:deepslate_bricks", "minecraft:blackstone", "minecraft:deepslate_tiles")
    b.fill(5, FLOOR_Y + 1, 10, 7, FLOOR_Y + 3, 10, "minecraft:air")
    b.set(4, FLOOR_Y + 1, 4, f"{MOD_ID}:sulfur_block")
    b.set(8, FLOOR_Y + 1, 4, f"{MOD_ID}:tungsten_ore")
    b.set(6, FLOOR_Y, 6, "minecraft:lava")
    b.chest(6, FLOOR_Y + 1, 3, "orc_camp", "south")
    b.spawn(6, FLOOR_Y + 1, 8, "orc_grunt")
    b.jigsaw(6, FLOOR_Y, 12, "south_up", "orc_cit_wall", "orc_cit_wall", "minecraft:empty", "minecraft:polished_blackstone_bricks")
    b.save("orc_citadel/foundry_wing.nbt")

    # --- 6. Ruined Dragon Bastion ---
    b = StructBuilder(17, 16, 17)
    b.foundation("minecraft:deepslate_bricks", "minecraft:blackstone")
    b.hollow_box(2, FLOOR_Y, 2, 14, FLOOR_Y + 7, 14, "minecraft:cracked_deepslate_bricks", "minecraft:obsidian", "minecraft:polished_blackstone_bricks")
    for gx, gz in [(8, 2), (8, 14), (2, 8), (14, 8)]:
        b.fill(gx - 1 if gz in (2, 14) else gx, FLOOR_Y + 1, gz if gz in (2, 14) else gz - 1,
               gx + 1 if gz in (2, 14) else gx, FLOOR_Y + 4, gz if gz in (2, 14) else gz + 1, "minecraft:air")
    b.fill(7, FLOOR_Y, 7, 9, FLOOR_Y, 9, "minecraft:gold_block")
    b.chest(8, FLOOR_Y + 1, 8, "dragon_hoard", "south")
    b.set(5, FLOOR_Y + 1, 5, f"{MOD_ID}:mana_crystal_block")
    b.set(11, FLOOR_Y + 1, 11, f"{MOD_ID}:mana_crystal_block")
    b.spawn(5, FLOOR_Y + 1, 11, "arcane_golem")
    b.spawn(11, FLOOR_Y + 1, 5, "arcane_golem")
    b.jigsaw(8, FLOOR_Y, 0, "north_up", "bastion_wing", "bastion_wing", "dragon_bastion/wings", "minecraft:blackstone")
    b.jigsaw(8, FLOOR_Y, 16, "south_up", "bastion_wing", "bastion_wing", "dragon_bastion/wings", "minecraft:blackstone")
    b.jigsaw(0, FLOOR_Y, 8, "west_up", "bastion_wing", "bastion_wing", "dragon_bastion/wings", "minecraft:blackstone")
    b.jigsaw(16, FLOOR_Y, 8, "east_up", "bastion_wing", "bastion_wing", "dragon_bastion/wings", "minecraft:blackstone")
    b.save("dragon_bastion/sanctum.nbt")

    b = StructBuilder(13, 12, 13)
    b.foundation("minecraft:deepslate_bricks", "minecraft:blackstone")
    b.tower(6, 6, 3, FLOOR_Y + 5, "minecraft:cracked_deepslate_bricks", "minecraft:obsidian", "minecraft:deepslate_bricks", "minecraft:soul_lantern")
    b.fill(6, FLOOR_Y + 1, 9, 6, FLOOR_Y + 2, 9, "minecraft:air")
    b.chest(6, FLOOR_Y + 1, 6, "castle_vault", "south")
    b.spawn(6, FLOOR_Y + 6, 6, "wyvern")
    b.jigsaw(6, FLOOR_Y, 12, "south_up", "bastion_wing", "bastion_wing", "minecraft:empty", "minecraft:blackstone")
    b.save("dragon_bastion/ruined_wall.nbt")

    # --- 7. Fort Valor (Human Capital City, large modular districts) ---
    b = StructBuilder(23, 15, 23)
    b.foundation("minecraft:stone_bricks", "minecraft:cobblestone")
    b.fill(8, FLOOR_Y, 0, 14, FLOOR_Y, 22, "minecraft:stone_bricks")
    b.fill(0, FLOOR_Y, 8, 22, FLOOR_Y, 14, "minecraft:stone_bricks")
    b.fill(8, FLOOR_Y, 8, 14, FLOOR_Y, 14, "minecraft:polished_andesite")
    b.fill(9, FLOOR_Y, 9, 13, FLOOR_Y, 13, "minecraft:water")
    b.fill(11, FLOOR_Y, 11, 11, FLOOR_Y + 4, 11, "minecraft:stone_bricks")
    b.set(11, FLOOR_Y + 5, 11, "minecraft:beacon")
    # Hunter's Guild Hall corner
    b.hollow_box(1, FLOOR_Y, 1, 7, FLOOR_Y + 5, 7, "minecraft:oak_planks", "minecraft:stone_bricks", "minecraft:spruce_planks", "minecraft:spruce_planks")
    b.fill(4, FLOOR_Y + 1, 7, 4, FLOOR_Y + 2, 7, "minecraft:air")
    b.set(3, FLOOR_Y + 1, 3, f"{MOD_ID}:fabricator")
    b.set(5, FLOOR_Y + 1, 3, f"{MOD_ID}:gunsmith_bench")
    b.chest(3, FLOOR_Y + 1, 5, "castle_vault", "east")
    # Corner watchtowers
    for tx, tz in [(19, 3), (3, 19), (19, 19)]:
        b.tower(tx, tz, 2, FLOOR_Y + 8, "minecraft:stone_bricks", "minecraft:cobblestone", "minecraft:stone_brick_slab")
    b.spawn(4, FLOOR_Y + 1, 5, "human_gunsmith")
    b.spawn(11, FLOOR_Y + 1, 6, "human_guard")
    b.spawn(11, FLOOR_Y + 1, 16, "human_guard")
    b.spawn(6, FLOOR_Y + 1, 11, "human_citizen")
    b.jigsaw(11, FLOOR_Y, 0, "north_up", "valor_dist", "valor_dist", "fort_valor/districts", "minecraft:stone_bricks")
    b.jigsaw(11, FLOOR_Y, 22, "south_up", "valor_dist", "valor_dist", "fort_valor/districts", "minecraft:stone_bricks")
    b.jigsaw(0, FLOOR_Y, 11, "west_up", "valor_dist", "valor_dist", "fort_valor/districts", "minecraft:stone_bricks")
    b.jigsaw(22, FLOOR_Y, 11, "east_up", "valor_dist", "valor_dist", "fort_valor/districts", "minecraft:stone_bricks")
    b.save("fort_valor/plaza.nbt")

    b = StructBuilder(21, 13, 21)
    b.foundation("minecraft:cobblestone", "minecraft:cobblestone")
    b.fill(8, FLOOR_Y, 0, 12, FLOOR_Y, 20, "minecraft:stone_bricks")
    for hx, hz in [(2, 2), (12, 2)]:
        b.hollow_box(hx, FLOOR_Y, hz, hx + 6, FLOOR_Y + 4, hz + 6, "minecraft:oak_planks", "minecraft:spruce_log", "minecraft:spruce_planks", "minecraft:spruce_planks")
        b.fill(hx + 3, FLOOR_Y + 1, hz + 6, hx + 3, FLOOR_Y + 2, hz + 6, "minecraft:air")
        b.pitched_roof(hx - 1, hz - 1, hx + 7, hz + 7, FLOOR_Y + 5, "minecraft:spruce_planks", "minecraft:cobblestone")
    b.chest(4, FLOOR_Y + 1, 4, "castle_vault", "south")
    b.spawn(10, FLOOR_Y + 1, 10, "human_citizen")
    b.spawn(10, FLOOR_Y + 1, 15, "human_citizen")
    b.spawn(15, FLOOR_Y + 1, 12, "human_guard")
    b.jigsaw(10, FLOOR_Y, 0, "north_up", "valor_dist", "valor_dist", "fort_valor/walls", "minecraft:stone_bricks")
    b.jigsaw(10, FLOOR_Y, 20, "south_up", "valor_dist", "valor_dist", "minecraft:empty", "minecraft:stone_bricks")
    b.save("fort_valor/market_district.nbt")

    b = StructBuilder(21, 14, 21)
    b.foundation("minecraft:stone_bricks", "minecraft:cobblestone")
    b.hollow_box(3, FLOOR_Y, 3, 17, FLOOR_Y + 5, 11, "minecraft:stone_bricks", "minecraft:cobblestone", "minecraft:stone_bricks", "minecraft:stone_bricks")
    b.fill(9, FLOOR_Y + 1, 11, 11, FLOOR_Y + 3, 11, "minecraft:air")
    b.chest(6, FLOOR_Y + 1, 5, "castle_vault", "south")
    b.spawn(6, FLOOR_Y + 1, 15, "human_guard")
    b.spawn(10, FLOOR_Y + 1, 15, "human_guard")
    b.spawn(14, FLOOR_Y + 1, 15, "human_guard")
    b.jigsaw(10, FLOOR_Y, 0, "north_up", "valor_dist", "valor_dist", "fort_valor/walls", "minecraft:stone_bricks")
    b.jigsaw(10, FLOOR_Y, 20, "south_up", "valor_dist", "valor_dist", "minecraft:empty", "minecraft:stone_bricks")
    b.save("fort_valor/barracks_district.nbt")

    b = StructBuilder(17, 14, 17)
    b.foundation("minecraft:stone_bricks", "minecraft:cobblestone")
    b.fill(0, FLOOR_Y, 6, 16, FLOOR_Y + 6, 10, "minecraft:stone_bricks")
    b.fill(1, FLOOR_Y + 7, 6, 15, FLOOR_Y + 7, 6, "minecraft:stone_brick_wall")
    b.tower(8, 8, 3, FLOOR_Y + 9, "minecraft:stone_bricks", "minecraft:cobblestone", "minecraft:stone_brick_slab")
    b.spawn(8, FLOOR_Y + 10, 8, "human_guard")
    b.jigsaw(8, FLOOR_Y, 16, "south_up", "valor_dist", "valor_dist", "minecraft:empty", "minecraft:stone_bricks")
    b.save("fort_valor/city_wall.nbt")

    # --- 8. Silverspire (Elven Capital City) ---
    b = StructBuilder(23, 22, 23)
    b.foundation("minecraft:stone_bricks", "minecraft:calcite")
    b.fill(8, FLOOR_Y, 0, 14, FLOOR_Y, 22, "minecraft:smooth_quartz")
    b.fill(0, FLOOR_Y, 8, 22, FLOOR_Y, 14, "minecraft:smooth_quartz")
    b.tower(11, 11, 4, FLOOR_Y + 14, "minecraft:smooth_quartz", "minecraft:quartz_pillar", "minecraft:prismarine_bricks", "minecraft:soul_lantern")
    b.set(11, FLOOR_Y + 15, 11, f"{MOD_ID}:mana_crystal_block")
    b.set(11, FLOOR_Y + 16, 11, "minecraft:sea_lantern")
    b.set(11, FLOOR_Y + 1, 10, f"{MOD_ID}:arcane_replicator")
    b.chest(11, FLOOR_Y + 1, 12, "castle_vault", "north")
    b.fill(10, FLOOR_Y + 1, 15, 12, FLOOR_Y + 3, 15, "minecraft:air")
    b.spawn(11, FLOOR_Y + 1, 18, "elf_archer")
    b.spawn(6, FLOOR_Y + 1, 11, "elf_mage")
    b.spawn(16, FLOOR_Y + 1, 11, "elf_mage")
    b.spawn(11, FLOOR_Y + 1, 4, "elf_citizen")
    b.jigsaw(11, FLOOR_Y, 0, "north_up", "silver_dist", "silver_dist", "silverspire/districts", "minecraft:smooth_quartz")
    b.jigsaw(11, FLOOR_Y, 22, "south_up", "silver_dist", "silver_dist", "silverspire/districts", "minecraft:smooth_quartz")
    b.jigsaw(0, FLOOR_Y, 11, "west_up", "silver_dist", "silver_dist", "silverspire/districts", "minecraft:smooth_quartz")
    b.jigsaw(22, FLOOR_Y, 11, "east_up", "silver_dist", "silver_dist", "silverspire/districts", "minecraft:smooth_quartz")
    b.save("silverspire/grand_spire.nbt")

    b = StructBuilder(21, 16, 21)
    b.foundation("minecraft:stone_bricks", "minecraft:calcite")
    b.tower(5, 6, 3, FLOOR_Y + 9, "minecraft:smooth_quartz", "minecraft:quartz_pillar", "minecraft:prismarine_bricks", "minecraft:soul_lantern")
    b.tower(15, 6, 3, FLOOR_Y + 9, "minecraft:smooth_quartz", "minecraft:quartz_pillar", "minecraft:prismarine_bricks", "minecraft:soul_lantern")
    b.chest(10, FLOOR_Y + 1, 6, "elven_village", "south")
    b.spawn(10, FLOOR_Y + 1, 12, "elf_mage")
    b.spawn(10, FLOOR_Y + 1, 16, "elf_citizen")
    b.jigsaw(10, FLOOR_Y, 0, "north_up", "silver_dist", "silver_dist", "silverspire/walls", "minecraft:smooth_quartz")
    b.jigsaw(10, FLOOR_Y, 20, "south_up", "silver_dist", "silver_dist", "minecraft:empty", "minecraft:smooth_quartz")
    b.save("silverspire/mage_quarter.nbt")

    b = StructBuilder(21, 14, 21)
    b.foundation("minecraft:stone_bricks", f"{MOD_ID}:elven_moss_block")
    b.fill(8, FLOOR_Y, 0, 12, FLOOR_Y, 20, "minecraft:smooth_quartz")
    for px, pz in [(4, 4), (16, 4), (4, 14), (16, 14)]:
        b.fill(px, FLOOR_Y + 1, pz, px, FLOOR_Y + 4, pz, f"{MOD_ID}:silverwood_log")
        b.fill(px - 2, FLOOR_Y + 5, pz - 2, px + 2, FLOOR_Y + 6, pz + 2, f"{MOD_ID}:silverwood_leaves")
    b.chest(10, FLOOR_Y + 1, 10, "castle_vault", "south")
    b.spawn(7, FLOOR_Y + 1, 10, "elf_archer")
    b.spawn(13, FLOOR_Y + 1, 10, "elf_archer")
    b.spawn(10, FLOOR_Y + 1, 6, "elf_citizen")
    b.jigsaw(10, FLOOR_Y, 0, "north_up", "silver_dist", "silver_dist", "silverspire/walls", "minecraft:smooth_quartz")
    b.jigsaw(10, FLOOR_Y, 20, "south_up", "silver_dist", "silver_dist", "minecraft:empty", "minecraft:smooth_quartz")
    b.save("silverspire/sanctuary_gardens.nbt")

    b = StructBuilder(17, 15, 17)
    b.foundation("minecraft:stone_bricks", "minecraft:calcite")
    b.fill(0, FLOOR_Y, 6, 16, FLOOR_Y + 7, 10, "minecraft:smooth_quartz")
    b.tower(8, 8, 3, FLOOR_Y + 10, "minecraft:smooth_quartz", "minecraft:quartz_pillar", "minecraft:prismarine_bricks", "minecraft:soul_lantern")
    b.spawn(8, FLOOR_Y + 11, 8, "elf_archer")
    b.jigsaw(8, FLOOR_Y, 16, "south_up", "silver_dist", "silver_dist", "minecraft:empty", "minecraft:smooth_quartz")
    b.save("silverspire/white_wall.nbt")

    # --- 9. Orcish War City ---
    b = StructBuilder(23, 17, 23)
    b.foundation("minecraft:deepslate_bricks", "minecraft:polished_blackstone_bricks")
    b.fill(8, FLOOR_Y, 8, 14, FLOOR_Y, 14, "minecraft:basalt")
    b.fill(10, FLOOR_Y, 10, 12, FLOOR_Y, 12, "minecraft:lava")
    for tx, tz in [(4, 4), (18, 4), (4, 18), (18, 18)]:
        b.tower(tx, tz, 2, FLOOR_Y + 10, "minecraft:deepslate_bricks", "minecraft:basalt", "minecraft:blackstone", "minecraft:soul_lantern")
        b.set(tx, FLOOR_Y + 11, tz, "minecraft:netherrack")
        b.set(tx, FLOOR_Y + 12, tz, "minecraft:fire")
    b.chest(11, FLOOR_Y + 1, 7, "castle_vault", "south")
    b.spawn(11, FLOOR_Y + 1, 16, "orc_warlord")
    b.spawn(7, FLOOR_Y + 1, 11, "orc_shaman")
    b.spawn(15, FLOOR_Y + 1, 11, "orc_grunt")
    b.spawn(11, FLOOR_Y + 1, 5, "orc_grunt")
    b.jigsaw(11, FLOOR_Y, 0, "north_up", "orc_city_d", "orc_city_d", "orc_war_city/districts", "minecraft:polished_blackstone_bricks")
    b.jigsaw(11, FLOOR_Y, 22, "south_up", "orc_city_d", "orc_city_d", "orc_war_city/districts", "minecraft:polished_blackstone_bricks")
    b.jigsaw(0, FLOOR_Y, 11, "west_up", "orc_city_d", "orc_city_d", "orc_war_city/districts", "minecraft:polished_blackstone_bricks")
    b.jigsaw(22, FLOOR_Y, 11, "east_up", "orc_city_d", "orc_city_d", "orc_war_city/districts", "minecraft:polished_blackstone_bricks")
    b.save("orc_war_city/warlord_plaza.nbt")

    b = StructBuilder(21, 14, 21)
    b.foundation("minecraft:deepslate_bricks", f"{MOD_ID}:scorched_earth_block")
    b.hollow_box(3, FLOOR_Y, 3, 17, FLOOR_Y + 5, 11, "minecraft:deepslate_bricks", "minecraft:basalt", "minecraft:blackstone", "minecraft:deepslate_tiles")
    b.fill(9, FLOOR_Y + 1, 11, 11, FLOOR_Y + 3, 11, "minecraft:air")
    b.set(6, FLOOR_Y + 1, 5, f"{MOD_ID}:oil_shale_ore")
    b.set(14, FLOOR_Y + 1, 5, f"{MOD_ID}:sulfur_block")
    b.chest(10, FLOOR_Y + 1, 5, "orc_camp", "south")
    b.spawn(6, FLOOR_Y + 1, 15, "orc_grunt")
    b.spawn(10, FLOOR_Y + 1, 15, "orc_berserker")
    b.spawn(14, FLOOR_Y + 1, 15, "orc_grunt")
    b.jigsaw(10, FLOOR_Y, 0, "north_up", "orc_city_d", "orc_city_d", "orc_war_city/walls", "minecraft:polished_blackstone_bricks")
    b.jigsaw(10, FLOOR_Y, 20, "south_up", "orc_city_d", "orc_city_d", "minecraft:empty", "minecraft:polished_blackstone_bricks")
    b.save("orc_war_city/foundry_district.nbt")

    b = StructBuilder(21, 15, 21)
    b.foundation("minecraft:deepslate_bricks", "minecraft:polished_blackstone_bricks")
    b.hollow_box(3, FLOOR_Y, 3, 17, FLOOR_Y + 6, 12, f"{MOD_ID}:charred_planks", f"{MOD_ID}:charred_log", "minecraft:blackstone", "minecraft:deepslate_tiles")
    b.fill(9, FLOOR_Y + 1, 12, 11, FLOOR_Y + 3, 12, "minecraft:air")
    b.pitched_roof(2, 2, 18, 13, FLOOR_Y + 7, "minecraft:deepslate_tiles", "minecraft:red_wool")
    b.chest(10, FLOOR_Y + 1, 6, "castle_vault", "south")
    b.spawn(7, FLOOR_Y + 1, 15, "orc_berserker")
    b.spawn(13, FLOOR_Y + 1, 15, "orc_berserker")
    b.spawn(10, FLOOR_Y + 1, 9, "orc_shaman")
    b.jigsaw(10, FLOOR_Y, 0, "north_up", "orc_city_d", "orc_city_d", "orc_war_city/walls", "minecraft:polished_blackstone_bricks")
    b.jigsaw(10, FLOOR_Y, 20, "south_up", "orc_city_d", "orc_city_d", "minecraft:empty", "minecraft:polished_blackstone_bricks")
    b.save("orc_war_city/warchief_hall.nbt")

    b = StructBuilder(17, 14, 17)
    b.foundation("minecraft:deepslate_bricks", "minecraft:polished_blackstone_bricks")
    b.fill(0, FLOOR_Y, 6, 16, FLOOR_Y + 6, 10, "minecraft:deepslate_bricks")
    b.tower(8, 8, 3, FLOOR_Y + 9, "minecraft:deepslate_bricks", "minecraft:basalt", "minecraft:blackstone", "minecraft:soul_lantern")
    b.spawn(8, FLOOR_Y + 10, 8, "orc_grunt")
    b.jigsaw(8, FLOOR_Y, 16, "south_up", "orc_city_d", "orc_city_d", "minecraft:empty", "minecraft:polished_blackstone_bricks")
    b.save("orc_war_city/iron_wall.nbt")

    # --- 10. POI: Blueprint Obelisk (ARK-inspired monolith) ---
    b = StructBuilder(17, 24, 17)
    b.foundation("minecraft:stone_bricks", "minecraft:polished_deepslate")
    # Stepped altar dais
    b.fill(3, FLOOR_Y + 1, 3, 13, FLOOR_Y + 1, 13, "minecraft:stone_bricks")
    # Soaring monolith spire
    b.fill(7, FLOOR_Y + 2, 7, 9, FLOOR_Y + 16, 9, "minecraft:deepslate_bricks")
    b.fill(8, FLOOR_Y + 3, 8, 8, FLOOR_Y + 18, 8, f"{MOD_ID}:mana_crystal_block")
    b.set(8, FLOOR_Y + 19, 8, "minecraft:sea_lantern")
    b.set(8, FLOOR_Y + 20, 8, "minecraft:cyan_stained_glass")
    # Glowing vertical slit seams
    for y in range(FLOOR_Y + 4, FLOOR_Y + 16):
        b.set(8, y, 7, f"{MOD_ID}:mana_crystal_block")
        b.set(8, y, 9, f"{MOD_ID}:mana_crystal_block")
        b.set(7, y, 8, f"{MOD_ID}:mana_crystal_block")
        b.set(9, y, 8, f"{MOD_ID}:mana_crystal_block")
    # Floating ring arch at mid height
    for x in range(4, 13):
        b.set(x, FLOOR_Y + 11, 4, "minecraft:chiseled_stone_bricks")
        b.set(x, FLOOR_Y + 11, 12, "minecraft:chiseled_stone_bricks")
    for z in range(5, 12):
        b.set(4, FLOOR_Y + 11, z, "minecraft:chiseled_stone_bricks")
        b.set(12, FLOOR_Y + 11, z, "minecraft:chiseled_stone_bricks")
    # Corner glowing pedestals
    for px, pz in [(4, 4), (12, 4), (4, 12), (12, 12)]:
        b.set(px, FLOOR_Y + 2, pz, f"{MOD_ID}:mana_crystal_cluster")
    b.chest(8, FLOOR_Y + 2, 5, "obelisk_blueprint", "north")
    b.spawn(5, FLOOR_Y + 2, 8, "arcane_golem")
    b.spawn(11, FLOOR_Y + 2, 8, "arcane_golem")
    b.save("poi/blueprint_obelisk.nbt")

    # --- 11. POI: Dragon Lairs (Fire / Ice / Storm) ---
    lair_specs = [
        ("fire", "minecraft:basalt", "minecraft:obsidian", "minecraft:magma_block", "fire_dragon"),
        ("ice", "minecraft:packed_ice", "minecraft:blue_ice", f"{MOD_ID}:frosted_slate_block", "ice_dragon"),
        ("storm", "minecraft:deepslate", "minecraft:crying_obsidian", "minecraft:amethyst_block", "storm_dragon"),
    ]
    for elem, rim_block, spire_block, vein_block, dragon_entity in lair_specs:
        b = StructBuilder(19, 14, 19)
        b.foundation(rim_block, rim_block)
        cx, cz = 9, 9
        for x in range(19):
            for z in range(19):
                dist = ((x - cx) ** 2 + (z - cz) ** 2) ** 0.5
                if dist < 4.5:
                    b.set(x, FLOOR_Y, z, "minecraft:gold_block" if (x + z) % 2 == 0 else vein_block)
                    b.set(x, FLOOR_Y - 1, z, rim_block)
                elif 6.0 <= dist <= 8.8:
                    h = 2 + ((x * 7 + z * 13) % 4)
                    for dy in range(1, h + 1):
                        b.set(x, FLOOR_Y + dy, z, spire_block if dy >= 3 else rim_block)
        # Cardinal tall spires
        for sx, sz in [(2, 9), (16, 9), (9, 2), (9, 16)]:
            b.fill(sx, FLOOR_Y + 1, sz, sx, FLOOR_Y + 7, sz, spire_block)
            b.set(sx, FLOOR_Y + 8, sz, "minecraft:lightning_rod" if elem == "storm" else vein_block)
        b.chest(9, FLOOR_Y + 1, 6, "dragon_hoard", "south")
        b.spawn(9, FLOOR_Y + 1, 9, dragon_entity)
        b.save(f"poi/dragon_lair_{elem}.nbt")


# ---------------------------------------------------------------------------
# Worldgen JSONs (Processor, Template Pools, Structures, Sets, Tags, Loot)
# ---------------------------------------------------------------------------
def pool_element(template: str, weight: int = 1, projection: str = "rigid", processors: str = f"{MOD_ID}:faction_npc_spawn"):
    return {
        "weight": weight,
        "element": {
            "element_type": "minecraft:single_pool_element",
            "location": f"{MOD_ID}:{template}",
            "projection": projection,
            "processors": processors,
        },
    }


def write_all_jsons():
    # Processor list
    write_json(ROOT / "worldgen/processor_list/faction_npc_spawn.json", {
        "processors": [{"processor_type": f"{MOD_ID}:faction_npc_spawn"}]
    })

    # Template pools
    pools = {
        "human_village/start": [pool_element("human_village/center", 1)],
        "human_village/buildings": [
            pool_element("human_village/cottage", 4),
            pool_element("human_village/gunsmith_shop", 2),
            pool_element("human_village/watchtower", 2),
        ],
        "elven_village/start": [pool_element("elven_village/center", 1)],
        "elven_village/buildings": [
            pool_element("elven_village/pavilion", 4),
            pool_element("elven_village/mage_tower", 2),
            pool_element("elven_village/ranger_post", 2),
        ],
        "orc_camp/start": [pool_element("orc_camp/center", 1)],
        "orc_camp/buildings": [
            pool_element("orc_camp/tent", 4),
            pool_element("orc_camp/shaman_altar", 2),
            pool_element("orc_camp/palisade_tower", 2),
        ],
        "royal_castle/start": [pool_element("royal_castle/keep", 1)],
        "royal_castle/wings": [
            pool_element("royal_castle/wall_tower", 3),
            pool_element("royal_castle/gatehouse", 2),
        ],
        "orc_citadel/start": [pool_element("orc_citadel/keep", 1)],
        "orc_citadel/wings": [
            pool_element("orc_citadel/bastion_wall", 3),
            pool_element("orc_citadel/foundry_wing", 2),
        ],
        "dragon_bastion/start": [pool_element("dragon_bastion/sanctum", 1)],
        "dragon_bastion/wings": [pool_element("dragon_bastion/ruined_wall", 1)],
        "fort_valor/start": [pool_element("fort_valor/plaza", 1)],
        "fort_valor/districts": [
            pool_element("fort_valor/market_district", 3),
            pool_element("fort_valor/barracks_district", 3),
        ],
        "fort_valor/walls": [pool_element("fort_valor/city_wall", 1)],
        "silverspire/start": [pool_element("silverspire/grand_spire", 1)],
        "silverspire/districts": [
            pool_element("silverspire/mage_quarter", 3),
            pool_element("silverspire/sanctuary_gardens", 3),
        ],
        "silverspire/walls": [pool_element("silverspire/white_wall", 1)],
        "orc_war_city/start": [pool_element("orc_war_city/warlord_plaza", 1)],
        "orc_war_city/districts": [
            pool_element("orc_war_city/foundry_district", 3),
            pool_element("orc_war_city/warchief_hall", 3),
        ],
        "orc_war_city/walls": [pool_element("orc_war_city/iron_wall", 1)],
        "poi/blueprint_obelisk": [pool_element("poi/blueprint_obelisk", 1)],
        "poi/dragon_lair_fire": [pool_element("poi/dragon_lair_fire", 1)],
        "poi/dragon_lair_ice": [pool_element("poi/dragon_lair_ice", 1)],
        "poi/dragon_lair_storm": [pool_element("poi/dragon_lair_storm", 1)],
    }
    for name, elements in pools.items():
        write_json(ROOT / f"worldgen/template_pool/{name}.json", {
            "fallback": "minecraft:empty",
            "elements": elements,
        })

    # Biome tags
    biome_tags = {
        "human_settlements": [f"{MOD_ID}:frontier_plains"],
        "elven_settlements": [f"{MOD_ID}:elven_silverwood"],
        "orcish_settlements": [f"{MOD_ID}:orcish_badlands"],
        "dragon_structures": [f"{MOD_ID}:dragon_peaks", f"{MOD_ID}:frostwyrm_tundra"],
        "dragon_lair_fire": [f"{MOD_ID}:dragon_peaks"],
        "dragon_lair_ice": [f"{MOD_ID}:frostwyrm_tundra"],
        "dragon_lair_storm": [f"{MOD_ID}:dragon_peaks", f"{MOD_ID}:arcane_highlands"],
        "blueprint_obelisks": [
            f"{MOD_ID}:frontier_plains",
            f"{MOD_ID}:elven_silverwood",
            f"{MOD_ID}:orcish_badlands",
            f"{MOD_ID}:dragon_peaks",
            f"{MOD_ID}:frostwyrm_tundra",
            f"{MOD_ID}:arcane_highlands",
        ],
    }
    for tag_name, biomes in biome_tags.items():
        write_json(ROOT / f"tags/worldgen/biome/has_structure/{tag_name}.json", {
            "replace": False,
            "values": biomes,
        })

    # Structures (all using iron_and_wyrm:terraced_jigsaw)
    structures = [
        # Villages
        ("human_frontier_village", "human_settlements", "human_village/start", 4, "beard_thin", 64, 8, 20, True),
        ("elven_forest_village", "elven_settlements", "elven_village/start", 4, "beard_thin", 64, 8, 20, True),
        ("orcish_war_camp", "orcish_settlements", "orc_camp/start", 4, "beard_thin", 64, 8, 20, True),
        # Castles
        ("royal_castle", "human_settlements", "royal_castle/start", 5, "beard_box", 80, 6, 28, True),
        ("orcish_black_citadel", "orcish_settlements", "orc_citadel/start", 5, "beard_box", 80, 6, 28, True),
        ("dragon_bastion", "dragon_structures", "dragon_bastion/start", 5, "beard_box", 80, 8, 24, True),
        # Cities
        ("fort_valor", "human_settlements", "fort_valor/start", 6, "beard_box", 96, 8, 34, True),
        ("silverspire", "elven_settlements", "silverspire/start", 6, "beard_box", 96, 8, 34, True),
        ("orcish_war_city", "orcish_settlements", "orc_war_city/start", 6, "beard_box", 96, 8, 34, True),
        # POIs (biome-locked dragon lairs)
        ("blueprint_obelisk", "blueprint_obelisks", "poi/blueprint_obelisk", 1, "beard_box", 48, 10, 12, True),
        ("dragon_lair_fire", "dragon_lair_fire", "poi/dragon_lair_fire", 1, "beard_box", 48, 12, 12, True),
        ("dragon_lair_ice", "dragon_lair_ice", "poi/dragon_lair_ice", 1, "beard_box", 48, 12, 12, True),
        ("dragon_lair_storm", "dragon_lair_storm", "poi/dragon_lair_storm", 1, "beard_box", 48, 12, 12, True),
    ]
    for sname, btag, pool, size, adapt, max_dist, slope, radius, avoid_fluids in structures:
        write_json(ROOT / f"worldgen/structure/{sname}.json", {
            "type": f"{MOD_ID}:terraced_jigsaw",
            "biomes": f"#{MOD_ID}:has_structure/{btag}",
            "step": "surface_structures",
            "terrain_adaptation": adapt,
            "spawn_overrides": {},
            "start_pool": f"{MOD_ID}:{pool}",
            "size": size,
            "start_height": {"absolute": -4},
            "project_start_to_heightmap": "WORLD_SURFACE_WG",
            "max_distance_from_center": max_dist,
            "max_allowed_slope": slope,
            "sample_radius": radius,
            "avoid_fluids": avoid_fluids,
        })

    # Structure Sets (unique salts + exclusion_zone to prevent overlapping settlements)
    structure_sets = {
        "villages": (28, 12, 19401001, (f"{MOD_ID}:cities", 10), [
            ("human_frontier_village", 1),
            ("elven_forest_village", 1),
            ("orcish_war_camp", 1),
        ]),
        "castles": (44, 18, 19401002, (f"{MOD_ID}:cities", 10), [
            ("royal_castle", 1),
            ("orcish_black_citadel", 1),
            ("dragon_bastion", 1),
        ]),
        "cities": (64, 24, 19401003, None, [
            ("fort_valor", 1),
            ("silverspire", 1),
            ("orcish_war_city", 1),
        ]),
        "blueprint_obelisks": (32, 12, 19401004, (f"{MOD_ID}:cities", 8), [
            ("blueprint_obelisk", 1),
        ]),
        "dragon_lairs": (36, 14, 19401005, (f"{MOD_ID}:castles", 6), [
            ("dragon_lair_fire", 2),
            ("dragon_lair_ice", 2),
            ("dragon_lair_storm", 1),
        ]),
    }
    for set_name, (spacing, separation, salt, exclusion, entries) in structure_sets.items():
        placement = {
            "type": "minecraft:random_spread",
            "spacing": spacing,
            "separation": separation,
            "salt": salt,
        }
        if exclusion is not None:
            placement["exclusion_zone"] = {
                "other_set": exclusion[0],
                "chunk_count": exclusion[1],
            }
        write_json(ROOT / f"worldgen/structure_set/{set_name}.json", {
            "structures": [{"structure": f"{MOD_ID}:{s}", "weight": w} for s, w in entries],
            "placement": placement,
        })

    # Chest loot tables
    def item_entry(name, mn, mx, weight=1):
        return {
            "type": "minecraft:item",
            "name": name,
            "weight": weight,
            "functions": [{
                "function": "minecraft:set_count",
                "count": {"type": "minecraft:uniform", "min": mn, "max": mx},
            }],
        }

    loot_tables = {
        "human_village": (3, 5, [
            item_entry(f"{MOD_ID}:lead_ball", 6, 16, 4),
            item_entry(f"{MOD_ID}:sulfur", 3, 8, 3),
            item_entry(f"{MOD_ID}:saltpeter", 3, 8, 3),
            item_entry(f"{MOD_ID}:brass_casing", 4, 12, 3),
            item_entry("minecraft:emerald", 2, 6, 3),
            item_entry("minecraft:iron_ingot", 2, 6, 4),
            item_entry("minecraft:bread", 3, 7, 3),
        ]),
        "elven_village": (3, 5, [
            item_entry(f"{MOD_ID}:raw_mythril", 2, 5, 3),
            item_entry(f"{MOD_ID}:mana_crystal", 2, 6, 4),
            item_entry(f"{MOD_ID}:ammo_50_mythril", 3, 8, 2),
            item_entry(f"{MOD_ID}:mana_cell", 1, 2, 2),
            item_entry("minecraft:emerald", 3, 8, 3),
            item_entry("minecraft:arrow", 8, 20, 4),
        ]),
        "orc_camp": (3, 5, [
            item_entry(f"{MOD_ID}:sulfur", 4, 12, 4),
            item_entry(f"{MOD_ID}:crude_oil", 2, 6, 4),
            item_entry(f"{MOD_ID}:raw_tungsten", 1, 4, 2),
            item_entry(f"{MOD_ID}:smokeless_powder", 3, 8, 3),
            item_entry("minecraft:iron_ingot", 3, 8, 3),
            item_entry(f"{MOD_ID}:dynamite", 1, 3, 2),
        ]),
        "castle_vault": (4, 6, [
            item_entry(f"{MOD_ID}:steel_barrel", 1, 2, 3),
            item_entry(f"{MOD_ID}:gun_receiver", 1, 2, 3),
            item_entry(f"{MOD_ID}:advanced_optics", 1, 1, 2),
            item_entry(f"{MOD_ID}:ammo_556", 12, 32, 4),
            item_entry(f"{MOD_ID}:ammo_762", 8, 24, 4),
            item_entry(f"{MOD_ID}:tungsten_ingot", 2, 6, 3),
            item_entry(f"{MOD_ID}:polymer", 3, 8, 3),
            item_entry("minecraft:emerald", 5, 14, 4),
        ]),
        "obelisk_blueprint": (4, 6, [
            item_entry(f"{MOD_ID}:arcane_core", 1, 2, 2),
            item_entry(f"{MOD_ID}:mana_cell", 2, 5, 3),
            item_entry(f"{MOD_ID}:mana_rod", 2, 4, 3),
            item_entry(f"{MOD_ID}:mythril_ingot", 3, 7, 4),
            item_entry(f"{MOD_ID}:advanced_optics", 1, 2, 3),
            item_entry(f"{MOD_ID}:ammo_50_mythril", 4, 12, 3),
            item_entry("minecraft:diamond", 2, 5, 3),
        ]),
        "dragon_hoard": (5, 8, [
            item_entry("minecraft:gold_ingot", 8, 20, 5),
            item_entry("minecraft:diamond", 3, 8, 4),
            item_entry(f"{MOD_ID}:mythril_ingot", 4, 10, 4),
            item_entry(f"{MOD_ID}:tungsten_ingot", 4, 10, 4),
            item_entry(f"{MOD_ID}:arcane_core", 1, 2, 2),
            item_entry(f"{MOD_ID}:plasma_cell", 1, 3, 2),
            item_entry(f"{MOD_ID}:rocket_ammo", 2, 5, 3),
        ]),
    }
    for lkey, (min_r, max_r, entries) in loot_tables.items():
        write_json(ROOT / f"loot_tables/chests/{lkey}.json", {
            "type": "minecraft:chest",
            "pools": [{
                "rolls": {"type": "minecraft:uniform", "min": min_r, "max": max_r},
                "entries": entries,
            }],
        })


if __name__ == "__main__":
    build_all_nbts()
    write_all_jsons()
    print("Generated Stage 6 .nbt structures, worldgen JSONs, biome tags, and loot tables successfully.")
