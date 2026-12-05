#!/usr/bin/env python3
"""The Minecraft-ish icons that rain down in the GDI icon effect, drawn 16x16 by hand."""
import random
import sys

sys.path.insert(0, '.work')
from png import write_png

OUT = 'src/main/resources/assets/under_world/textures/gui/'


def blank():
    return [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]


def solid(px, x0, y0, x1, y1, c):
    for y in range(y0, y1):
        for x in range(x0, x1):
            if 0 <= x < 16 and 0 <= y < 16:
                px[y][x] = c


def noise_block(px, palette, seed, x0=0, y0=0, x1=16, y1=16):
    rng = random.Random(seed)
    for y in range(y0, y1):
        for x in range(x0, x1):
            px[y][x] = rng.choice(palette)


def creeper():
    px = blank()
    dark = (32, 58, 32, 255)
    pale = (72, 116, 66, 255)
    noise_block(px, [dark, pale, (48, 86, 46, 255), (60, 100, 54, 255)], 11)
    px[5][4] = (20, 26, 20, 255)
    px[5][5] = (20, 26, 20, 255)
    px[6][4] = (20, 26, 20, 255)
    px[6][5] = (20, 26, 20, 255)
    px[5][10] = (20, 26, 20, 255)
    px[5][11] = (20, 26, 20, 255)
    px[6][10] = (20, 26, 20, 255)
    px[6][11] = (20, 26, 20, 255)
    solid(px, 7, 7, 9, 10, (20, 26, 20, 255))
    solid(px, 6, 8, 10, 10, (20, 26, 20, 255))
    solid(px, 6, 10, 10, 13, (20, 26, 20, 255))
    px[11][6] = (20, 26, 20, 255)
    px[11][9] = (20, 26, 20, 255)
    return px


def grass():
    px = blank()
    noise_block(px, [(96, 60, 40, 255), (116, 74, 48, 255), (80, 48, 32, 255)], 3, 0, 5, 16, 16)
    noise_block(px, [(104, 172, 62, 255), (128, 196, 74, 255), (84, 148, 50, 255)], 4, 0, 0, 16, 5)
    for x in range(16):
        px[5][x] = (84, 148, 50, 255) if x % 3 else (72, 128, 44, 255)
    return px


def diamond():
    px = blank()
    light = (128, 240, 236, 255)
    mid = (68, 208, 206, 255)
    dark = (36, 140, 150, 255)
    shape = [
        "................",
        "................",
        ".....######.....",
        "....######..####",
        "...#######.####.",
        "..#######.####..",
        "..######.####...",
        "..#####.####....",
        "...####.###.....",
        "...#######......",
        "....#####.......",
        "....####........",
        ".....##.........",
    ]
    for y, row in enumerate(shape):
        for x, ch in enumerate(row):
            if ch == '#':
                px[y][x] = light if (x + y) % 7 < 2 else (mid if (x + y) % 5 < 3 else dark)
    return px


def sword():
    px = blank()
    blade = (232, 232, 238, 255)
    edge = (176, 176, 188, 255)
    hilt = (118, 78, 42, 255)
    gold = (226, 190, 70, 255)
    for i in range(10):
        px[4 + i][11 - i] = blade
        px[5 + i][11 - i] = edge
    px[3][11] = blade
    px[4][12] = edge
    solid(px, 11, 3, 14, 6, gold)
    solid(px, 2, 12, 6, 15, gold)
    px[12][3] = hilt
    px[13][4] = hilt
    px[4][13] = hilt
    return px


def heart():
    px = blank()
    red = (206, 44, 54, 255)
    dark = (150, 24, 32, 255)
    hi = (244, 110, 116, 255)
    hearts = [
        ".####...####....",
        "######.######...",
        "#############...",
        "#############...",
        "#############...",
        ".###########....",
        "..#########.....",
        "...#######......",
        "....#####.......",
        ".....#.#........",
    ]
    for y, row in enumerate(hearts):
        for x, ch in enumerate(row):
            if ch == '#':
                px[y + 3][x] = red
    solid(px, 2, 6, 4, 8, hi)
    for x in range(5, 12):
        px[9][x] = dark
    return px


def tnt():
    px = blank()
    noise_block(px, [(200, 58, 46, 255), (176, 46, 38, 255), (219, 78, 62, 255)], 5)
    solid(px, 1, 6, 15, 10, (238, 236, 232, 255))
    for x in range(2, 14, 3):
        solid(px, x, 7, x + 2, 9, (40, 40, 44, 255))
    solid(px, 7, 2, 9, 6, (240, 240, 240, 255))
    return px


def torch():
    px = blank()
    solid(px, 7, 6, 9, 16, (128, 88, 48, 255))
    solid(px, 7, 9, 9, 15, (104, 68, 36, 255))
    solid(px, 6, 3, 10, 7, (252, 214, 96, 255))
    solid(px, 7, 2, 9, 5, (255, 246, 178, 255))
    return px


def apple():
    px = blank()
    red = (206, 46, 46, 255)
    dark = (156, 26, 30, 255)
    hi = (240, 116, 106, 255)
    shape = [
        "...####.....",
        "..######....",
        ".########...",
        "##########..",
        "##########..",
        "##########..",
        ".#########..",
        "..#######...",
        "...#####....",
    ]
    for y, row in enumerate(shape):
        for x, ch in enumerate(row):
            if ch == '#':
                px[y + 4][x + 2] = red
    solid(px, 4, 7, 6, 9, hi)
    for x in range(2, 12):
        px[12][x] = dark
    solid(px, 8, 1, 9, 4, (96, 68, 36, 255))
    px[1][10] = (86, 150, 60, 255)
    px[2][11] = (86, 150, 60, 255)
    px[2][9] = (106, 176, 74, 255)
    return px


def brick():
    px = blank()
    mortar = (206, 202, 196, 255)
    b = [(154, 74, 62, 255), (172, 88, 72, 255), (138, 62, 54, 255)]
    rng = random.Random(9)
    for y in range(16):
        for x in range(16):
            course = y // 4
            off = 0 if course % 2 == 0 else 4
            if y % 4 == 3 or (x + off) % 8 == 0:
                px[y][x] = mortar
            else:
                px[y][x] = rng.choice(b)
    return px


def cobble():
    px = blank()
    pal = [(136, 136, 136, 255), (110, 110, 110, 255), (158, 158, 158, 255), (88, 88, 88, 255)]
    noise_block(px, pal, 21)
    rng = random.Random(22)
    for _ in range(9):
        cx, cy = rng.randint(2, 13), rng.randint(2, 13)
        for d in range(rng.randint(2, 4)):
            px[(cy + d) % 16][(cx + d) % 16] = (74, 74, 74, 255)
    return px


def gold():
    px = blank()
    hi = (252, 232, 132, 255)
    mid = (238, 200, 62, 255)
    dark = (188, 146, 24, 255)
    solid(px, 3, 6, 13, 11, mid)
    solid(px, 4, 5, 12, 7, hi)
    solid(px, 3, 10, 13, 12, dark)
    solid(px, 5, 4, 11, 5, mid)
    return px


def bed():
    px = blank()
    solid(px, 1, 6, 15, 12, (196, 52, 52, 255))
    solid(px, 1, 5, 15, 7, (232, 232, 236, 255))
    solid(px, 1, 11, 15, 13, (150, 34, 36, 255))
    solid(px, 1, 4, 4, 7, (250, 250, 252, 255))
    solid(px, 1, 13, 3, 16, (118, 78, 42, 255))
    solid(px, 13, 13, 15, 16, (118, 78, 42, 255))
    return px


def water():
    px = blank()
    rng = random.Random(31)
    for y in range(16):
        for x in range(16):
            t = (x + y) % 5
            px[y][x] = [(58, 118, 216, 255), (74, 140, 232, 255), (44, 96, 190, 255),
                        (96, 168, 244, 255), (60, 122, 220, 255)][t]
    for _ in range(6):
        cx, cy = rng.randint(1, 13), rng.randint(1, 13)
        solid(px, cx, cy, cx + 2, cy + 1, (140, 196, 250, 255))
    return px


def emerald():
    px = blank()
    mid = (60, 200, 112, 255)
    hi = (130, 240, 166, 255)
    dark = (26, 134, 70, 255)
    shape = [
        "....######......",
        "...########.....",
        "..#########.....",
        ".##########.....",
        ".#########......",
        "..#######.......",
        "...#####........",
        "....###.........",
    ]
    for y, row in enumerate(shape):
        for x, ch in enumerate(row):
            if ch == '#':
                px[y + 4][x + 1] = mid
    solid(px, 5, 6, 7, 9, hi)
    for x in range(3, 11):
        px[10][x] = dark
    return px


def ender_pearl():
    px = blank()
    dark = (38, 96, 108, 255)
    mid = (56, 138, 148, 255)
    glow = (150, 238, 236, 255)
    cx, cy, r = 7.5, 8.5, 6.2
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= r:
                px[y][x] = mid if d > r - 2 else dark
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= r - 2.4:
                px[y][x] = glow if (x - 4) ** 2 + (y - 6) ** 2 < 5 else mid
    return px


def cake():
    px = blank()
    solid(px, 1, 6, 15, 13, (244, 240, 228, 255))
    solid(px, 1, 5, 15, 7, (252, 250, 246, 255))
    solid(px, 1, 12, 15, 14, (206, 160, 112, 255))
    for x in range(2, 15, 3):
        solid(px, x, 3, x + 1, 6, (214, 62, 118, 255))
    return px


def sword_hilt():
    px = blank()
    solid(px, 2, 2, 12, 12, (128, 88, 48, 255))
    return px


ICONS = {
    'creeper': creeper,
    'grass': grass,
    'diamond': diamond,
    'sword': sword,
    'heart': heart,
    'tnt': tnt,
    'torch': torch,
    'apple': apple,
    'brick': brick,
    'cobble': cobble,
    'gold': gold,
    'bed': bed,
    'water': water,
    'emerald': emerald,
    'ender_pearl': ender_pearl,
    'cake': cake,
}


def main():
    for name, fn in ICONS.items():
        write_png(OUT + 'icon_' + name + '.png', 16, 16, fn())
    print('wrote', len(ICONS), 'icons')


if __name__ == '__main__':
    main()
