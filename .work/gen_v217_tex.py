#!/usr/bin/env python3
"""Textures for the 2.17.0 Sky House brick wing, drawn from reference image-4.

Nothing here reads the reference file: the photograph only fixes the colours and the
layout - dark crimson glazed brick with white mortar, a mustard-brown carpet, a white
pressed-tin ceiling - and every pixel is drawn by hand.
"""
import random
import sys

sys.path.insert(0, '.work')
from png import write_png

OUT = 'src/main/resources/assets/under_world/textures/block/'

BRICK = [
    (122, 16, 22, 255),
    (146, 26, 30, 255),
    (104, 12, 18, 255),
    (160, 38, 40, 255),
    (88, 10, 16, 255),
]
MORTAR = [(214, 212, 208, 255), (198, 196, 192, 255), (224, 222, 218, 255)]


def sky_house_brick():
    """Running-bond brick: four courses, every other course offset by half a brick."""
    rows = [[MORTAR[1] for _ in range(16)] for _ in range(16)]
    rng = random.Random(2171)
    # horizontal mortar joints every fourth row
    joints = {3, 7, 11, 15}
    for y in range(16):
        offset = 0 if (y // 4) % 2 == 0 else 4
        for x in range(16):
            if y in joints:
                rows[y][x] = MORTAR[rng.choice([0, 1, 2])]
                continue
            # vertical joints: one every eight columns, shifted per course
            local = (x + offset) % 8
            if local == 0:
                rows[y][x] = MORTAR[rng.choice([0, 2])]
                continue
            base = BRICK[(x + offset) // 8 % len(BRICK)]
            # glazed speckle so the brick is not flat
            j = rng.random()
            if j < 0.14:
                base = BRICK[4]
            elif j > 0.90:
                base = BRICK[3]
            rows[y][x] = base
    # a darker top edge on each course reads as a shadow under the brick above
    for y in (2, 6, 10, 14):
        for x in range(16):
            if rows[y][x][0] > 80:
                rows[y][x] = BRICK[4]
    return rows


def sky_house_ceiling():
    """White pressed tin: a raised border, a rosette in the middle, symmetric spandrels."""
    rows = [[(246, 246, 242, 255) for _ in range(16)] for _ in range(16)]
    edge = (196, 196, 190, 255)
    shade = (220, 220, 214, 255)
    deep = (172, 172, 166, 255)
    for i in range(16):
        rows[0][i] = edge
        rows[i][0] = edge
        rows[15][i] = deep
        rows[i][15] = deep
        rows[1][i] = shade
        rows[i][1] = shade
        rows[14][i] = shade
        rows[i][14] = shade
    # symmetric corner spandrels: a small quarter rosette in each corner
    for cx, cy, sx, sy in ((3, 3, 1, 1), (12, 3, -1, 1), (3, 12, 1, -1), (12, 12, -1, -1)):
        for dx, dy in ((0, 0), (1, 0), (0, 1), (2, 1), (1, 2)):
            rows[cy + dy * sy][cx + dx * sx] = shade
        rows[cy][cx] = edge
    # central raised rosette
    cx = cy = 7.5
    for y in range(2, 14):
        for x in range(2, 14):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d < 1.2:
                rows[y][x] = edge
            elif d < 2.4:
                rows[y][x] = (252, 252, 248, 255)
            elif d < 3.4:
                rows[y][x] = shade
            elif d < 4.4:
                rows[y][x] = (236, 236, 230, 255)
    return rows


def sky_house_carpet_gold():
    """The mustard carpet of image-4: flat sand with darker fibre clumps."""
    palette = [
        (176, 138, 62, 255),
        (190, 152, 74, 255),
        (160, 122, 50, 255),
        (206, 170, 92, 255),
        (140, 104, 40, 255),
    ]
    rng = random.Random(2172)
    rows = [[palette[0] for _ in range(16)] for _ in range(16)]
    for y in range(16):
        for x in range(16):
            rows[y][x] = palette[rng.choices(range(5), weights=[5, 4, 3, 2, 2])[0]]
    # clumps: short runs that read as worn fibre
    for _ in range(16):
        x = rng.randrange(16)
        y = rng.randrange(16)
        tone = rng.choice(palette)
        for d in range(rng.randint(2, 4)):
            rows[(y + d) % 16][(x + (d % 2)) % 16] = tone
    for _ in range(8):
        x, y = rng.randrange(16), rng.randrange(16)
        for dy in (-1, 0, 1):
            for dx in (-1, 0, 1):
                if rng.random() < 0.55:
                    rows[(y + dy) % 16][(x + dx) % 16] = (120, 88, 34, 255)
    return rows


def main():
    write_png(OUT + 'sky_house_brick.png', 16, 16, sky_house_brick())
    write_png(OUT + 'sky_house_carpet_gold.png', 16, 16, sky_house_carpet_gold())
    write_png(OUT + 'sky_house_ceiling.png', 16, 16, sky_house_ceiling())
    print('wrote sky_house_brick, sky_house_carpet_gold, sky_house_ceiling')


if __name__ == '__main__':
    main()
