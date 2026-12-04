#!/usr/bin/env python3
"""Contact sheets for eyeballing the generated textures."""
import sys

sys.path.insert(0, '.work')
from png import read_png, write_png

TEX = 'src/main/resources/assets/under_world/textures'


def sheet(paths, scale, out, cols=4, bg=(26, 26, 32, 255), pad=8):
    tiles = [read_png(f'{TEX}/{p}') for p in paths]
    cell_w = max(t[0] for t in tiles) * scale
    cell_h = max(t[1] for t in tiles) * scale
    rowsn = (len(tiles) + cols - 1) // cols
    W = cols * (cell_w + pad) + pad
    H = rowsn * (cell_h + pad) + pad
    canvas = [[bg for _ in range(W)] for _ in range(H)]
    for i, (w, h, rows) in enumerate(tiles):
        cx = pad + (i % cols) * (cell_w + pad)
        cy = pad + (i // cols) * (cell_h + pad)
        for y in range(h * scale):
            for x in range(w * scale):
                c = rows[y // scale][x // scale]
                if c[3] == 0:
                    continue
                base = canvas[cy + y][cx + x]
                a = c[3] / 255.0
                canvas[cy + y][cx + x] = (
                    int(c[0] * a + base[0] * (1 - a)),
                    int(c[1] * a + base[1] * (1 - a)),
                    int(c[2] * a + base[2] * (1 - a)), 255)
    write_png(out, W, H, canvas)
    print('wrote', out, f'{W}x{H}')


blocks = [
    'block/field_grass_top.png', 'block/field_grass_side.png', 'block/field_furrow.png',
    'block/field_track.png', 'block/field_dirt.png',
    'block/mountain_grass_block.png', 'block/mountain_grass_side.png',
    'block/sky_house_wall.png', 'block/sky_house_carpet.png', 'block/sky_house_ceiling.png',
    'block/sky_house_window.png', 'block/sky_house_frame.png',
    'block/teleporter_step.png', 'block/teleporter_step_side.png',
    'block/teleporter_checker_white.png', 'block/teleporter_checker_black.png',
]

if __name__ == '__main__':
    sheet(blocks, 8, '.work/preview_blocks.png', cols=4)
    sheet(['entity/the_eyes/the_eyes.png'], 8, '.work/preview_eye.png', cols=1)
    sheet(blocks, 3, '.work/preview_blocks_small.png', cols=8)
    sheet(['entity/sky_eye/sky_eye.png', 'item/eye.png', 'item/eye_big.png'], 8,
          '.work/preview_eye_round.png', cols=3)
    sheet(['entity/star/star_core.png', 'entity/star/star_halo.png',
           'entity/star/star_sparkle.png'], 8, '.work/preview_star.png', cols=3)
    sheet(['entity/the_eyes/the_eyes_glow.png', 'entity/sky_eye/sky_eye_glow.png'], 8,
          '.work/preview_glow.png', cols=2)
