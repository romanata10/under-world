#!/usr/bin/env python3
"""The Windows 7 Aero windows of the desktop scare events, drawn by hand.

image-61 (Notepad) and image-62 (explorer.exe error) are *references*: they fix the layout,
the palette and the proportions. No pixel of the photographs ends up in these files - the glass
title bar, the red close button, the menu strip, the scrollbar and the red X badge are all drawn
here with rectangles and lines.
"""
import sys

sys.path.insert(0, '.work')
from png import write_png

OUT = 'src/main/resources/assets/under_world/textures/gui/'

# --- the Aero glass palette of the reference -----------------------------------------------
GLASS_HI = (238, 247, 253, 255)
GLASS_MID = (196, 226, 246, 255)
GLASS_LOW = (150, 199, 233, 255)
GLASS_EDGE = (110, 160, 200, 255)
FRAME = (60, 68, 78, 255)
WHITE = (255, 255, 255, 255)
PAPER = (255, 255, 255, 255)
GREY_TEXT = (60, 60, 60, 255)
RED_BTN = (214, 74, 62, 255)
RED_BTN_HI = (236, 116, 104, 255)
BLUE_BTN = (222, 239, 251, 255)
BLUE_BTN_EDGE = (120, 170, 205, 255)


def canvas(w, h, colour=(0, 0, 0, 0)):
    return [[colour for _ in range(w)] for _ in range(h)]


def rect(px, x0, y0, x1, y1, colour):
    for y in range(max(0, y0), min(len(px), y1)):
        row = px[y]
        for x in range(max(0, x0), min(len(row), x1)):
            row[x] = colour


def frame(px, x0, y0, x1, y1, colour):
    rect(px, x0, y0, x1, y0 + 1, colour)
    rect(px, x0, y1 - 1, x1, y1, colour)
    rect(px, x0, y0, x0 + 1, y1, colour)
    rect(px, x1 - 1, y0, x1, y1, colour)


def hline(px, x0, x1, y, colour):
    rect(px, x0, y, x1, y + 1, colour)


def vline(px, x0, y0, y1, colour):
    rect(px, x0, y0, x0 + 1, y1, colour)


def aero_title(px, x0, y0, x1, y1):
    """A vertical glass gradient with the thin highlight the reference has along the top."""
    h = max(1, y1 - y0)
    for i in range(h):
        t = i / float(h)
        if t < 0.45:
            r = int(GLASS_HI[0] + (GLASS_MID[0] - GLASS_HI[0]) * t / 0.45)
            g = int(GLASS_HI[1] + (GLASS_MID[1] - GLASS_HI[1]) * t / 0.45)
            b = int(GLASS_HI[2] + (GLASS_MID[2] - GLASS_HI[2]) * t / 0.45)
        else:
            k = (t - 0.45) / 0.55
            r = int(GLASS_MID[0] + (GLASS_LOW[0] - GLASS_MID[0]) * k)
            g = int(GLASS_MID[1] + (GLASS_LOW[1] - GLASS_MID[1]) * k)
            b = int(GLASS_MID[2] + (GLASS_LOW[2] - GLASS_MID[2]) * k)
        hline(px, x0, x1, y0 + i, (r, g, b, 255))
    hline(px, x0, x1 - x0 and x1 or x1, y0, GLASS_HI)
    hline(px, x0 + 1, x1 - 1, y0 + 1, (250, 253, 255, 255))


def notepad():
    """The Notepad window of image-61: glass title bar, menu strip, white page, scrollbar."""
    w, h = 240, 132
    px = canvas(w, h)
    # outer soft frame -> the window body
    rect(px, 1, 1, w - 1, h - 1, (252, 253, 255, 255))
    frame(px, 0, 0, w, h, FRAME)

    # title bar (the reference is about a seventh of the height)
    aero_title(px, 2, 2, w - 2, 20)
    frame(px, 1, 1, w - 1, 21, GLASS_EDGE)

    # the notepad icon: a small sheet with a folded corner and a blue curl
    rect(px, 8, 6, 19, 17, (250, 252, 255, 255))
    frame(px, 7, 5, 20, 18, (150, 160, 170, 255))
    for i in range(3):
        hline(px, 10, 17, 9 + i * 2, (160, 175, 190, 255))
    rect(px, 5, 12, 9, 18, (70, 120, 190, 255))

    # the caption itself is drawn at runtime with the game font, so this area stays clear

    # the three title-bar buttons, the close one red with a white X
    for i, bx in enumerate((w - 86, w - 62, w - 38)):
        by = 5
        colour = RED_BTN if i == 2 else (240, 246, 252, 255)
        rect(px, bx, by, bx + 22, by + 13, colour)
        frame(px, bx, by, bx + 22, by + 13, GLASS_EDGE if i < 2 else (150, 40, 34, 255))
        if i == 0:
            hline(px, bx + 6, bx + 16, by + 7, (90, 100, 112, 255))
        elif i == 1:
            frame(px, bx + 6, by + 4, bx + 16, by + 10, (90, 100, 112, 255))
        else:
            for d in range(3, 10):
                px[by + d][bx + 6 + d] = WHITE
                px[by + d][bx + 16 - d] = WHITE
            rect(px, bx + 1, by + 1, bx + 21, by + 3, RED_BTN_HI)

    # menu strip
    rect(px, 2, 22, w - 2, 33, (247, 249, 251, 255))
    frame(px, 1, 21, w - 1, 34, (200, 208, 216, 255))
    # File / Edit / Format / View / Help are drawn at runtime as well

    # the page
    rect(px, 2, 35, w - 2, h - 2, PAPER)
    frame(px, 1, 34, w - 1, h - 1, (200, 208, 216, 255))

    # the scrollbar on the right, with the little top and bottom arrows
    sbx = w - 14
    rect(px, sbx, 35, w - 2, h - 2, (240, 243, 246, 255))
    frame(px, sbx - 1, 34, w - 1, h - 1, (190, 198, 208, 255))
    for y0, up in ((38, True), (h - 16, False)):
        rect(px, sbx + 1, y0, w - 3, y0 + 11, (236, 240, 245, 255))
        frame(px, sbx + 1, y0, w - 3, y0 + 11, (170, 180, 192, 255))
        for d in range(4):
            y = y0 + 3 + d if up else y0 + 8 - d
            hline(px, sbx + 4 + d, w - 6 - d, y, (90, 100, 112, 255))
    return px


def error_dialog():
    """The explorer.exe error of image-62: glass bar, Send Feedback, grey body, red X, OK."""
    w, h = 240, 116
    px = canvas(w, h)
    rect(px, 1, 1, w - 1, h - 1, (252, 253, 255, 255))
    frame(px, 0, 0, w, h, FRAME)

    aero_title(px, 2, 2, w - 2, 20)
    frame(px, 1, 1, w - 1, 21, GLASS_EDGE)

    # the same red X badge in the top-left corner of the bar
    rect(px, 5, 5, 19, 19, (236, 240, 245, 255))
    frame(px, 5, 5, 19, 19, (170, 180, 192, 255))
    for i in range(9):
        px[8 + i][8 + i] = (190, 40, 34, 255)
        px[8 + i][16 - i] = (190, 40, 34, 255)

    # "explorer.exe" and "Send Feedback" are drawn at runtime
    hline(px, w - 96, w - 40, 17, (90, 100, 112, 255))

    # the close button
    bx = w - 34
    rect(px, bx, 5, bx + 22, by_end(18), RED_BTN)
    frame(px, bx, 5, bx + 22, 18, (150, 40, 34, 255))
    for d in range(3, 10):
        px[5 + d][bx + 6 + d] = WHITE
        px[5 + d][bx + 16 - d] = WHITE

    # grey body
    rect(px, 2, 21, w - 2, h - 2, (243, 245, 247, 255))
    frame(px, 1, 20, w - 1, h - 1, (170, 180, 192, 255))

    # the big red X in its white disc
    cx, cy, r = 34, 52, 22
    for y in range(cy - r, cy + r):
        for x in range(cx - r, cx + r):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= r:
                px[y][x] = (250, 250, 252, 255)
            if d <= r - 1:
                px[y][x] = (253, 253, 255, 255)
    for y in range(cy - r, cy + r):
        for x in range(cx - r, cx + r):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if abs(d - r) < 1.2:
                px[y][x] = (200, 205, 212, 255)
    # the red ring and the white X inside it
    for y in range(cy - 17, cy + 17):
        for x in range(cx - 17, cx + 17):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= 17:
                px[y][x] = (196, 42, 36, 255)
            if d <= 15:
                px[y][x] = (214, 56, 48, 255)
    for i in range(-9, 10):
        for t in (-1, 0, 1):
            px[cy + i][cx + i + t] = (252, 252, 252, 255)
            px[cy + i][cx - i + t] = (252, 252, 252, 255)

    # "System call failed." is drawn at runtime
    hline(px, 66, 168, 53, (150, 158, 168, 255))

    # the OK button, glass blue
    bx0, by0, bx1, by1 = w - 70, h - 30, w - 20, h - 12
    rect(px, bx0, by0, bx1, by1, (222, 239, 251, 255))
    frame(px, bx0, by0, bx1, by1, (120, 165, 200, 255))
    rect(px, bx0 + 1, by0 + 1, bx1 - 1, by0 + 4, (240, 250, 255, 255))
    # the "OK" label is drawn at runtime
    return px


def by_end(v):
    return v


def main():
    write_png(OUT + 'win7_notepad.png', 240, 132, notepad())
    write_png(OUT + 'win7_error.png', 240, 116, error_dialog())
    print('wrote win7_notepad.png and win7_error.png')


if __name__ == '__main__':
    main()
