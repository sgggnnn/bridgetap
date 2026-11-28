#!/usr/bin/env python3
"""Re-theme the bundled Default geometry; keep every position and attachment point."""
import gzip
import io
import struct
from pathlib import Path

root = Path(__file__).resolve().parents[1]
folder = root / 'src/main/resources/assets/bridgetap/islands/defaults'
source = io.BytesIO(gzip.decompress((folder / 'Default.btisland').read_bytes()))

def integer():
    return struct.unpack('>i', source.read(4))[0]

def utf():
    return source.read(struct.unpack('>H', source.read(2))[0]).decode('utf-8')

assert (integer(), integer()) == (0x42544953, 4)
assert utf() == 'Default'
geometry = source.read(9 * 4 + 1)
count = integer()
blocks = []
for _ in range(count):
    position = source.read(6)
    x, y, z = struct.unpack('>HHH', position)
    key = utf()
    meta, part = source.read(2)
    seed = (x * 31 + y * 17 + z * 13) % 23
    if key in ('minecraft:stone', 'minecraft:cobblestone', 'minecraft:dirt', 'minecraft:sand'):
        key = 'modern:basalt' if seed < 4 else 'modern:gilded_blackstone' if seed == 4 else 'modern:blackstone'
        meta = 0
    elif key in ('minecraft:clay', 'minecraft:stained_hardened_clay', 'minecraft:prismarine', 'minecraft:stonebrick', 'minecraft:grass'):
        key = 'modern:cracked_polished_blackstone_bricks' if seed < 5 else 'modern:chiseled_polished_blackstone' if seed == 5 else 'modern:polished_blackstone_bricks'
        meta = 0
    elif key in ('minecraft:stone_brick_stairs', 'minecraft:stone_stairs'):
        key = 'minecraft:nether_brick_stairs'  # Keep facing and upside-down flags.
    elif key == 'minecraft:stone_slab':
        meta = (meta & 8) | 6  # Nether brick slab, original upper/lower half.
    elif key == 'minecraft:stained_glass_pane':
        key, meta = 'minecraft:iron_bars', 0
    elif key == 'minecraft:cobblestone_wall':
        key, meta = 'minecraft:nether_brick_fence', 0
    elif key in ('minecraft:wool', 'minecraft:planks'):
        key, meta = ('minecraft:gold_block' if seed < 6 else 'modern:crying_obsidian'), 0
    elif key in ('minecraft:tallgrass', 'minecraft:sapling', 'minecraft:red_flower'):
        key, meta = 'modern:crimson_roots', 0
    elif key == 'minecraft:carpet':
        meta = 14
    blocks.append((position, key, meta, part))
assert not source.read()
out = io.BytesIO()
out.write(struct.pack('>ii', 0x42544953, 4))
name = b'Bastion'
out.write(struct.pack('>H', len(name)) + name + geometry + struct.pack('>i', count))
for position, key, meta, part in blocks:
    encoded = key.encode('utf-8')
    out.write(position + struct.pack('>H', len(encoded)) + encoded + bytes((meta, part)))
target = folder.parent / 'examples' / 'Bastion.btisland'
target.parent.mkdir(parents=True, exist_ok=True)
target.write_bytes(gzip.compress(out.getvalue(), mtime=0))
print(f'Created {target.name}: {count} blocks, original Default geometry preserved')
