#!/usr/bin/env python3
"""Hand-drawn pixel-art textures for v2.16.0.

The uploaded pictures are REFERENCES and nothing else: they decide the colours, the shapes
and the layout. Every texture below is drawn pixel by pixel in Minecraft's own style - a
photograph squeezed down to 16x16 turns into muddy noise, which is why none of them is a crop.
"""
import math
import os
import random
import sys

sys.path.insert(0, '.work')
from png import write_png

TEX = 'src/main/resources/assets/under_world/textures'
TRANSPARENT = (0, 0, 0, 0)


def save(rel, rows):
    path = f'{TEX}/{rel}'
    os.makedirs(os.path.dirname(path), exist_ok=True)
    write_png(path, len(rows[0]), len(rows), rows)
    print('wrote', rel, f'{len(rows[0])}x{len(rows)}')


def blank(w, h, rgba=TRANSPARENT):
    return [[rgba for _ in range(w)] for _ in range(h)]


def mixc(a, b, t):
    t = 0.0 if t < 0.0 else (1.0 if t > 1.0 else t)
    return (int(a[0] + (b[0] - a[0]) * t), int(a[1] + (b[1] - a[1]) * t),
            int(a[2] + (b[2] - a[2]) * t), int(a[3] + (b[3] - a[3]) * t))


def shade(c, k):
    return (max(0, min(255, int(c[0] * k))), max(0, min(255, int(c[1] * k))),
            max(0, min(255, int(c[2] * k))), c[3])


# --------------------------------------------------------------------------- 16x16 helpers

def clumps(w, h, palette, seed, weights=None, grow=2):
    """Flat colours in little 2-pixel clumps - how Minecraft does grass, dirt and wool.

    Picking a tone per pixel gives television static; picking it per clump gives a surface.
    """
    rng = random.Random(seed)
    rows = [[None] * w for _ in range(h)]
    cell = {}
    for y in range(h):
        for x in range(w):
            key = (x // grow, y // grow)
            if key not in cell:
                cell[key] = rng.choices(palette, weights)[0] if weights else rng.choice(palette)
            rows[y][x] = cell[key]
    # a sprinkle of single-pixel flecks on top, so it is not too regular
    for y in range(h):
        for x in range(w):
            if rng.random() < 0.18:
                rows[y][x] = rng.choices(palette, weights)[0] if weights else rng.choice(palette)
    return rows


def border(rows, colour, sides=(0, 1, 2, 3)):
    h = len(rows)
    w = len(rows[0])
    for x in range(w):
        if 0 in sides:
            rows[0][x] = colour
        if 2 in sides:
            rows[h - 1][x] = colour
    for y in range(h):
        if 3 in sides:
            rows[y][0] = colour
        if 1 in sides:
            rows[y][w - 1] = colour
    return rows


# --------------------------------------------------------------------------- house in plains
# reference image-55: a hard flat field of bright mown green, furrow seams running away from
# the viewer, one pale gravel track, one white house with a red roof on the horizon.

GREEN_LIGHT = (146, 196, 78, 255)
GREEN = (124, 176, 58, 255)
GREEN_DARK = (100, 150, 44, 255)
GREEN_SEAM = (74, 112, 34, 255)
SOIL = (110, 86, 52, 255)


def grass_top():
    """Mown field: flat green with a faint darker stripe down every fourth column.

    Vanilla maps texture u to world x and v to world z, so a stripe that is constant in v and
    changes with x runs north-south - straight away from the viewer, as in the picture.
    """
    rows = clumps(16, 16, [GREEN_LIGHT, GREEN, GREEN_DARK, GREEN], 11,
                  weights=[3, 6, 3, 4], grow=2)
    for x in range(16):
        if x % 4 == 0:
            for y in range(16):
                rows[y][x] = mixc(rows[y][x], GREEN_SEAM, 0.55)
        elif x % 4 == 1:
            for y in range(16):
                rows[y][x] = mixc(rows[y][x], GREEN_LIGHT, 0.22)
    return rows


def grass_side():
    """Grass on top, earth below, with a ragged edge - the standard Minecraft grass side."""
    rows = clumps(16, 16, [GREEN, GREEN_LIGHT, GREEN_DARK], 13, weights=[5, 3, 4], grow=2)
    dirt_rows = clumps(16, 16, [(124, 94, 62, 255), (108, 80, 52, 255),
                               (140, 108, 70, 255), (94, 70, 46, 255)], 17,
                       weights=[5, 4, 3, 2], grow=2)
    rng = random.Random(19)
    edge = []
    for x in range(16):
        edge.append(3 + (1 if rng.random() < 0.45 else 0))
    for y in range(16):
        for x in range(16):
            if y <= edge[x]:
                c = rows[y][x]
                if y == edge[x]:
                    c = mixc(c, GREEN_DARK, 0.5)
                elif y == edge[x] - 1 and rng.random() < 0.4:
                    c = mixc(c, GREEN_LIGHT, 0.3)
                rows[y][x] = c
            else:
                d = dirt_rows[y][x]
                rows[y][x] = mixc(d, (78, 58, 38, 255), 0.25) if y == edge[x] + 1 else d
    return rows


def furrow():
    """A ploughed seam: dark soil down the middle, green shoulders, running along v (north)."""
    rows = clumps(16, 16, [GREEN_DARK, GREEN, (86, 122, 40, 255)], 23,
                  weights=[4, 3, 3], grow=2)
    soil = clumps(16, 16, [SOIL, (94, 72, 44, 255), (124, 100, 60, 255)], 29,
                  weights=[4, 3, 2], grow=2)
    for y in range(16):
        for x in range(16):
            d = abs(x - 7.5)
            if d <= 2.2:
                rows[y][x] = soil[y][x]
            elif d <= 3.6:
                rows[y][x] = mixc(rows[y][x], (66, 92, 38, 255), 0.55)
            elif d <= 5.0:
                rows[y][x] = mixc(rows[y][x], GREEN_SEAM, 0.30)
    # a couple of turned clods so the seam is not a perfect band
    for (x, y) in [(6, 3), (9, 7), (7, 12), (10, 14), (5, 9)]:
        rows[y][x] = (86, 64, 38, 255)
    return rows


def dirt():
    return clumps(16, 16, [(124, 94, 62, 255), (108, 80, 52, 255),
                           (140, 108, 70, 255), (92, 68, 44, 255)], 31,
                  weights=[6, 4, 3, 2], grow=2)


def track():
    """The pale gravel track: two faint wheel ruts, gravel between them."""
    palette = [(186, 172, 134, 255), (170, 156, 120, 255), (202, 190, 154, 255),
               (150, 136, 102, 255)]
    rows = clumps(16, 16, palette, 37, weights=[5, 5, 3, 2], grow=2)
    for y in range(16):
        for x in range(16):
            if x in (3, 4, 11, 12):
                rows[y][x] = mixc(rows[y][x], (132, 122, 92, 255), 0.45)
            if x in (7, 8) and y % 5 == 0:
                rows[y][x] = (208, 198, 164, 255)
    return rows


# --------------------------------------------------------------------------- endless mountains
# reference image-15: soft olive grassland, hazy violet-blue distance.

def mountain_grass_top():
    return clumps(16, 16, [(126, 140, 74, 255), (140, 152, 84, 255),
                           (110, 124, 62, 255), (150, 160, 96, 255)], 41,
                  weights=[6, 3, 4, 1], grow=2)


def mountain_grass_side():
    rows = clumps(16, 16, [(126, 140, 74, 255), (140, 152, 84, 255), (110, 124, 62, 255)],
                  43, weights=[6, 3, 4], grow=2)
    soil = clumps(16, 16, [(120, 106, 72, 255), (104, 92, 62, 255), (136, 122, 84, 255)],
                  47, weights=[5, 4, 2], grow=2)
    rng = random.Random(53)
    edge = [3 + (1 if rng.random() < 0.5 else 0) for _ in range(16)]
    for y in range(16):
        for x in range(16):
            if y > edge[x]:
                rows[y][x] = soil[y][x]
    return rows


# --------------------------------------------------------------------------- sky house
# reference image-56 / image-58: cream corridor, deep blotchy blue carpet, tiled ceiling.

def cream_wall():
    """Painted cream wall with a faint shadow line at the skirting."""
    rows = clumps(16, 16, [(238, 233, 216, 255), (244, 240, 226, 255),
                           (230, 224, 205, 255), (234, 228, 210, 255)], 59,
                  weights=[5, 3, 3, 4], grow=4)
    for x in range(16):
        rows[15][x] = (214, 206, 186, 255)
        rows[14][x] = mixc(rows[14][x], (222, 214, 194, 255), 0.5)
    return rows


def blue_carpet():
    """Deep blue wool with lighter and near-black blotches, exactly the corridor carpet."""
    palette = [(38, 104, 190, 255), (52, 128, 214, 255), (24, 76, 152, 255),
               (86, 166, 232, 255), (18, 54, 118, 255)]
    rows = clumps(16, 16, palette, 61, weights=[5, 4, 3, 2, 2], grow=2)
    rng = random.Random(67)
    for _ in range(10):
        cx, cy = rng.randint(0, 15), rng.randint(0, 15)
        tone = rng.choice([(96, 176, 240, 255), (16, 48, 108, 255)])
        for dy in (-1, 0, 1):
            for dx in (-1, 0, 1):
                if rng.random() < 0.6:
                    rows[(cy + dy) % 16][(cx + dx) % 16] = tone
    return rows


def ceiling_tile():
    """One suspended-ceiling tile per block: white panel, grey fixing grid on two edges."""
    rows = clumps(16, 16, [(242, 242, 236, 255), (236, 236, 230, 255), (248, 248, 242, 255)],
                  71, weights=[5, 4, 3], grow=4)
    for i in range(16):
        rows[15][i] = (198, 198, 192, 255)
        rows[i][15] = (204, 204, 198, 255)
        rows[0][i] = (222, 222, 216, 255) if i % 2 == 0 else rows[0][i]
        rows[i][0] = (226, 226, 220, 255) if i % 2 == 0 else rows[i][0]
    return rows


def sky_window():
    """The framed photograph of sky that hangs where a window should be."""
    rows = blank(16, 16)
    for y in range(16):
        t = y / 15.0
        base = mixc((54, 118, 208, 255), (126, 180, 240, 255), t * 0.8)
        for x in range(16):
            rows[y][x] = base
    clouds = [(4, 4, 2.1), (5, 5, 1.6), (11, 8, 1.8), (12, 7, 1.3), (7, 12, 1.5)]
    for (cx, cy, r) in clouds:
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - cx, (y - cy) * 1.25)
                if d < r:
                    rows[y][x] = mixc(rows[y][x], (250, 252, 255, 255), min(1.0, (r - d) / 1.1))
    # thick white frame, brighter on the top and left
    for i in range(16):
        rows[0][i] = (252, 252, 250, 255)
        rows[1][i] = (247, 247, 244, 255)
        rows[15][i] = (208, 208, 204, 255)
        rows[i][0] = (252, 252, 250, 255)
        rows[i][1] = (247, 247, 244, 255)
        rows[i][15] = (208, 208, 204, 255)
    return rows


def sky_frame_side():
    """The white painted frame of the sky picture, as seen edge-on from the corridor."""
    rows = clumps(16, 16, [(248, 248, 246, 255), (238, 238, 234, 255), (228, 228, 224, 255)],
                  73, weights=[5, 4, 3], grow=4)
    for i in range(16):
        rows[0][i] = (252, 252, 250, 255)
        rows[15][i] = (206, 206, 202, 255)
    return rows


# --------------------------------------------------------------------------- teleporter
# reference image-60: thick dark-red slabs climbing through cloud, black-and-white landings.

RED_LIGHT = (186, 58, 58, 255)
RED = (150, 32, 36, 255)
RED_DARK = (110, 18, 24, 255)
RED_DEEP = (84, 12, 18, 255)


def red_slab():
    rows = clumps(16, 16, [RED, (162, 38, 42, 255), (138, 26, 30, 255), (172, 46, 48, 255)],
                  83, weights=[5, 4, 3, 2], grow=2)
    for x in range(16):
        rows[0][x] = RED_LIGHT
        rows[1][x] = mixc(rows[1][x], (172, 46, 48, 255), 0.5)
        rows[15][x] = RED_DEEP
    for y in range(16):
        rows[y][15] = mixc(rows[y][15], RED_DARK, 0.5)
    return rows


def red_slab_side():
    """The vertical face of the same slab: darker, with the lit lip at the very top."""
    rows = clumps(16, 16, [(112, 20, 26, 255), (96, 14, 20, 255), (128, 26, 32, 255)],
                  89, weights=[5, 4, 3], grow=2)
    for x in range(16):
        rows[0][x] = (158, 34, 38, 255)
        rows[1][x] = (136, 26, 30, 255)
        rows[15][x] = (74, 10, 14, 255)
    return rows


def checker_white():
    rows = clumps(16, 16, [(240, 240, 234, 255), (232, 232, 226, 255), (246, 246, 240, 255)],
                  91, weights=[5, 4, 3], grow=4)
    for i in range(16):
        rows[15][i] = (204, 204, 198, 255)
        rows[i][15] = (210, 210, 204, 255)
    return rows


def checker_black():
    rows = clumps(16, 16, [(30, 30, 34, 255), (22, 22, 26, 255), (44, 44, 50, 255)],
                  97, weights=[5, 4, 3], grow=4)
    for i in range(16):
        rows[0][i] = (56, 56, 62, 255)
        rows[i][0] = (50, 50, 56, 255)
        rows[15][i] = (16, 16, 20, 255)
    return rows


def sky_light():
    """A lit fluorescent ceiling panel: white diffuser, warm tube glow, grey bezel."""
    rows = clumps(16, 16, [(252, 252, 246, 255), (246, 246, 238, 255), (238, 238, 230, 255)],
                  79, weights=[5, 3, 2], grow=2)
    for i in range(16):
        rows[0][i] = (196, 196, 190, 255)
        rows[15][i] = (204, 204, 198, 255)
        rows[i][0] = (196, 196, 190, 255)
        rows[i][15] = (204, 204, 198, 255)
    # two bright tubes down the panel
    for y in range(2, 14):
        for x in (3, 4, 7, 8, 11, 12):
            rows[y][x] = (255, 255, 250, 255) if x in (4, 8, 12) else (250, 246, 228, 255)
    return rows


# --------------------------------------------------------------------------- the eye
# reference image-54: a wide almond, pale pink bloodshot sclera, one enormous black pupil,
# a thin dark limbal ring, a tiny hard white highlight. Drawn, never sampled.

SCLERA_LIGHT = (246, 234, 236, 255)
SCLERA = (232, 198, 206, 255)
SCLERA_PINK = (208, 158, 174, 255)
SCLERA_EDGE = (176, 116, 136, 255)
BLOOD = (172, 52, 72, 255)
BLOOD_DARK = (134, 28, 50, 255)
LIMBAL = (58, 16, 26, 255)
LID = (92, 30, 44, 255)
PUPIL = (9, 6, 10, 255)
PUPIL_SOFT = (22, 14, 22, 255)
HILITE = (252, 250, 255, 255)


def _almond(u, v):
    """0 at the centre, 1 on the outline. Pointed corners, a slightly heavier upper lid."""
    top = 1.05 if v < 0 else 0.95
    return abs(u) ** 1.42 + (abs(v) / top) ** 2.35


def _almond_shell(w, h):
    """Common geometry of the reference eye: an almond with a hole for the pupil."""
    cx = (w - 1) / 2.0
    cy = (h - 1) / 2.0
    rx = w / 2.0
    ry = h / 2.0
    prx = rx * 0.60
    pry = ry * 0.86
    return cx, cy, rx, ry, prx, pry


def _almond_inside(x, y, cx, cy, rx, ry):
    return _almond((x - cx) / rx, (y - cy) / ry) <= 1.0


def the_eyes_tex(w=64, h=32):
    """The sclera of the reference eye: pale pink, bloodshot corners, dark lid line.

    The pupil is NOT in this texture - it is a separate sprite that the renderer slides
    toward whoever is looking, so the eye follows you. This layer is the eyeball itself.
    """
    rows = blank(w, h)
    cx, cy, rx, ry, prx, pry = _almond_shell(w, h)

    for y in range(h):
        for x in range(w):
            if not _almond_inside(x, y, cx, cy, rx, ry):
                continue
            u = (x - cx) / rx
            v = (y - cy) / ry
            pd = math.hypot((x - cx) / prx, (y - cy) / pry)
            edge = _almond(u, v)
            if pd < 1.0:
                # inside the pupil socket the eyeball is in shadow, almost black
                rows[y][x] = mixc(SCLERA_EDGE, PUPIL, 0.80 if pd < 0.95 else 0.55)
                continue
            s = min(1.0, (pd - 1.0) / 1.25)
            if s < 0.30:
                c = SCLERA_LIGHT
            elif s < 0.62:
                c = SCLERA
            elif s < 0.85:
                c = SCLERA_PINK
            else:
                c = SCLERA_EDGE
            corner = max(0.0, (abs(u) - 0.52) / 0.48)
            if corner > 0.0:
                amount = corner * corner * (0.60 if u < 0 else 0.46)
                c = mixc(c, BLOOD if s > 0.5 else SCLERA_PINK, amount)
            if v < -0.55:
                c = mixc(c, LID, min(0.55, (-v - 0.55) * 1.3))
            if edge > 0.90:
                c = mixc(c, SCLERA_EDGE, 0.35)
            rows[y][x] = c

    def vein(x0, y0, dx, dy, length, wobble, rng, tone):
        x, y = x0, y0
        for i in range(length):
            x += dx
            y += dy + math.sin(i * 0.5 + wobble) * 0.55
            ix, iy = int(round(x)), int(round(y))
            if not (0 <= ix < w and 0 <= iy < h) or not _almond_inside(ix, iy, cx, cy, rx, ry):
                break
            pd = math.hypot((ix - cx) / prx, (iy - cy) / pry)
            if pd < 1.02:
                break
            rows[iy][ix] = tone
            if rng.random() < 0.20 and 0 <= iy + 1 < h \
                    and _almond_inside(ix, iy + 1, cx, cy, rx, ry):
                rows[iy + 1][ix] = mixc(rows[iy + 1][ix], tone, 0.45)

    rng = random.Random(7)
    for side in (-1, 1):
        for k in range(4):
            vein(cx + side * rx * 0.94, cy + (k - 1.5) * ry * 0.36,
                 -side * 0.95, 0.06 * (1 if k % 2 else -1), int(rx * 0.62),
                 k * 1.3, rng, BLOOD if k % 2 == 0 else BLOOD_DARK)
    for k in range(2):
        vein(cx + (k - 0.5) * rx * 0.9, cy + ry * 0.72, -0.2 if k else 0.2, -0.9,
             int(ry * 0.35), k * 2.1, rng, BLOOD_DARK)

    # limbal ring around the pupil socket
    for y in range(h):
        for x in range(w):
            if not _almond_inside(x, y, cx, cy, rx, ry):
                continue
            pd = math.hypot((x - cx) / prx, (y - cy) / pry)
            if 1.0 <= pd <= 1.10:
                rows[y][x] = mixc(rows[y][x], LIMBAL, 0.72)
            elif 1.10 < pd <= 1.16:
                rows[y][x] = mixc(rows[y][x], LIMBAL, 0.30)

    # the pupil: one enormous black hole with a soft lower edge, as in the photograph
    for y in range(h):
        for x in range(w):
            if not _almond_inside(x, y, cx, cy, rx, ry):
                continue
            pd = math.hypot((x - cx) / prx, (y - cy) / pry)
            if pd <= 0.90:
                rows[y][x] = PUPIL
            elif pd <= 1.0:
                rows[y][x] = PUPIL if pd < 0.96 else PUPIL_SOFT

    # lid line around the whole almond
    for y in range(h):
        for x in range(w):
            if not _almond_inside(x, y, cx, cy, rx, ry):
                continue
            if not (_almond_inside(x - 1, y, cx, cy, rx, ry) and _almond_inside(x + 1, y, cx, cy, rx, ry)
                    and _almond_inside(x, y - 1, cx, cy, rx, ry) and _almond_inside(x, y + 1, cx, cy, rx, ry)):
                rows[y][x] = mixc(rows[y][x], LIMBAL, 0.80)

    # two highlights: one hard block upper-left, one small speck upper-right
    hx = int(round(cx - prx * 0.42))
    hy = int(round(cy - pry * 0.34))
    for (dx, dy) in [(0, 0), (1, 0), (0, 1), (1, 1)]:
        if 0 <= hx + dx < w and 0 <= hy + dy < h:
            rows[hy + dy][hx + dx] = HILITE
    if 0 <= hy - 1 < h and 0 <= hx + 1 < w:
        rows[hy - 1][hx + 1] = mixc(rows[hy - 1][hx + 1], HILITE, 0.5)
    sx = int(round(cx + prx * 0.46))
    sy = int(round(cy - pry * 0.30))
    if 0 <= sx < w and 0 <= sy < h:
        rows[sy][sx] = mixc(rows[sy][sx], HILITE, 0.9)
    return rows


def the_eyes_glow(w=32, h=16):
    """The emissive pass: black where the eye is not, pale where it catches the light.

    Vanilla draws emissive layers additively, so anything black here simply disappears - the
    pupil stays a hole and the sclera shines.
    """
    rows = the_eyes_tex(w, h)
    out = blank(w, h)
    for y in range(h):
        for x in range(w):
            c = rows[y][x]
            # only the sclera glows; the pupil is a hole, and everything outside is clear
            if c[3] == 0 or (c[0] < 70 and c[1] < 70):
                continue
            out[y][x] = (min(255, int(c[0] * 1.06) + 10), min(255, int(c[1] * 1.02) + 8),
                         min(255, int(c[2]) + 8), 150)
    return out


def sky_eye_tex(size=32):
    """The same eye cut to a circle: dark rim, bloodshot sclera, red iris ring, huge pupil."""
    rows = blank(size, size)
    c = (size - 1) / 2.0
    r = size / 2.0
    pr = r * 0.66
    for y in range(size):
        for x in range(size):
            d = math.hypot(x - c, y - c) / r
            if d > 1.0:
                continue
            pd = math.hypot(x - c, y - c) / pr
            if pd < 0.86:
                rows[y][x] = PUPIL
            elif pd < 0.97:
                rows[y][x] = mixc(PUPIL, LIMBAL, (pd - 0.86) / 0.11)
            elif pd < 1.06:
                rows[y][x] = mixc(LIMBAL, (150, 40, 58, 255), (pd - 0.97) / 0.09)
            elif pd < 1.34:
                # iris: crimson ring that pales outwards
                t = (pd - 1.06) / 0.28
                rows[y][x] = mixc((158, 44, 62, 255), (206, 120, 130, 255), t)
            elif d < 0.90:
                t = (d - 0.62) / 0.28
                rows[y][x] = mixc(SCLERA_PINK, SCLERA_LIGHT, t)
            elif d < 0.95:
                rows[y][x] = SCLERA_EDGE
            else:
                rows[y][x] = LIMBAL
    # veins in the sclera ring
    rng = random.Random(23)
    for k in range(9):
        ang = k * (math.tau / 9) + 0.3
        x = c + math.cos(ang) * r * 0.97
        y = c + math.sin(ang) * r * 0.97
        for i in range(int(r * 0.26)):
            x -= math.cos(ang)
            y -= math.sin(ang) + math.sin(i * 0.6 + k) * 0.3
            ix, iy = int(round(x)), int(round(y))
            if not (0 <= ix < size and 0 <= iy < size):
                break
            d = math.hypot(ix - c, iy - c) / r
            if d < 0.88:
                break
            rows[iy][ix] = BLOOD if rng.random() < 0.6 else BLOOD_DARK
    hx = int(round(c - size * 0.13))
    hy = int(round(c - size * 0.16))
    for (dx, dy) in [(0, 0), (1, 0), (0, 1), (1, 1)]:
        if 0 <= hx + dx < size and 0 <= hy + dy < size:
            rows[hy + dy][hx + dx] = HILITE
    if 0 <= hx + 3 < size:
        rows[hy + 1][hx + 3] = mixc(rows[hy + 1][hx + 3], HILITE, 0.7)
    return rows


def sky_eye_glow(size=32):
    rows = sky_eye_tex(size)
    out = blank(size, size)
    for y in range(size):
        for x in range(size):
            c = rows[y][x]
            if c[3] == 0 or (c[0] < 70 and c[1] < 70):
                continue
            out[y][x] = (min(255, c[0] + 12), min(255, c[1] + 8), min(255, c[2] + 8), 150)
    return out


def item_eye_tex(size=16):
    """The Eye item: the same round eye, drawn to fill the icon at 16x16."""
    rows = sky_eye_tex(size)
    # a touch more contrast so it still reads at inventory size
    out = []
    for row in rows:
        line = []
        for c in row:
            if c[3] == 0:
                line.append(TRANSPARENT)
            elif c[0] < 40 and c[1] < 40:
                line.append(PUPIL)
            else:
                line.append(c)
        out.append(line)
    return out


# --------------------------------------------------------------------------- the star
# not from a photograph: a small drawn four-point sparkle, the way Minecraft draws stars.

def star_core(size=32):
    rows = blank(size, size)
    c = (size - 1) / 2.0
    for y in range(size):
        for x in range(size):
            dx = abs(x - c) / c
            dy = abs(y - c) / c
            # four-point sparkle: a narrow diamond plus long thin rays
            d = dx + dy
            ray = (dx < 0.09 and dy < 0.95) or (dy < 0.09 and dx < 0.95)
            if d < 0.30:
                rows[y][x] = (255, 255, 255, 255)
            elif d < 0.46:
                rows[y][x] = (255, 252, 226, 255)
            elif d < 0.62:
                rows[y][x] = (255, 240, 176, 210)
            elif ray:
                fade = 1.0 - max(dx, dy)
                rows[y][x] = (255, 248, 208, int(40 + 180 * max(0.0, fade)))
    return rows


def star_halo(size=32):
    """A soft round glow, drawn in rings of decreasing alpha."""
    rows = blank(size, size)
    c = (size - 1) / 2.0
    r = size / 2.0
    for y in range(size):
        for x in range(size):
            d = math.hypot(x - c, y - c) / r
            if d > 1.0:
                continue
            a = int(150 * (1.0 - d) ** 2.1)
            if a <= 3:
                continue
            tone = mixc((255, 252, 232, 255), (246, 236, 190, 255), d)
            rows[y][x] = (tone[0], tone[1], tone[2], a)
    return rows


def star_sparkle(size=32):
    """Eight thin rays, rotated in game so the star twinkles."""
    rows = blank(size, size)
    c = (size - 1) / 2.0
    r = size / 2.0
    for y in range(size):
        for x in range(size):
            dx = x - c
            dy = y - c
            d = math.hypot(dx, dy) / r
            if d > 1.0 or d < 0.24:
                continue
            ang = math.atan2(dy, dx)
            ray = abs(math.sin(ang * 4.0))
            if ray > 0.965:
                a = int(200 * (1.0 - d) ** 1.4)
                if a > 6:
                    rows[y][x] = (255, 250, 214, a)
    return rows


def main():
    # the eye - drawn from the reference, never sampled from it
    save('entity/the_eyes/the_eyes.png', the_eyes_tex(64, 32))
    save('entity/the_eyes/the_eyes_glow.png', the_eyes_glow(32, 16))
    save('entity/sky_eye/sky_eye.png', sky_eye_tex(32))
    save('entity/sky_eye/sky_eye_glow.png', sky_eye_glow(32))
    save('item/eye.png', item_eye_tex(16))
    save('item/eye_big.png', item_eye_tex(32))

    # the star, drawn as a sparkle rather than a white disc
    save('entity/star/star_core.png', star_core(32))
    save('entity/star/star_halo.png', star_halo(32))
    save('entity/star/star_sparkle.png', star_sparkle(32))

    # house in plains
    save('block/field_grass_top.png', grass_top())
    save('block/field_grass_side.png', grass_side())
    save('block/field_dirt.png', dirt())
    save('block/field_furrow.png', furrow())
    save('block/field_track.png', track())

    # endless mountains
    save('block/mountain_grass_block.png', mountain_grass_top())
    save('block/mountain_grass_side.png', mountain_grass_side())

    # sky house
    save('block/sky_house_wall.png', cream_wall())
    save('block/sky_house_carpet.png', blue_carpet())
    save('block/sky_house_ceiling.png', ceiling_tile())
    save('block/sky_house_window.png', sky_window())
    save('block/sky_house_frame.png', sky_frame_side())
    save('block/sky_house_light.png', sky_light())

    # teleporter
    save('block/teleporter_step.png', red_slab())
    save('block/teleporter_step_side.png', red_slab_side())
    save('block/teleporter_checker_white.png', checker_white())
    save('block/teleporter_checker_black.png', checker_black())


if __name__ == '__main__':
    main()
