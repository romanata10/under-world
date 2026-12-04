import math, sys
sys.path.insert(0, '.work')
from png import write_png

def blank(w,h,c=(0,0,0,0)):
    return [[c for _ in range(w)] for _ in range(h)]

# 1. flash mob effect icon (18x18): white blinding burst on pale blue
w=h=18
px=blank(w,h,(0,0,0,0))
cx=cy=8.5
for y in range(h):
    for x in range(w):
        d=math.hypot(x-cx,y-cy)
        if d<8.6:
            t=max(0.0,1.0-d/8.6)
            v=int(170+85*t)
            px[y][x]=(v,v,255,int(255*min(1.0,0.25+1.6*t)))
for i in range(6):
    a=math.radians(i*30)
    for r in range(0,9):
        x=int(round(cx+math.cos(a)*r)); y=int(round(cy+math.sin(a)*r))
        if 0<=x<w and 0<=y<h:
            px[y][x]=(255,255,255,255)
write_png('src/main/resources/assets/under_world/textures/mob_effect/flash.png',w,h,px)

# 2. item texture: eye (16x16)
w=h=16
px=blank(w,h)
for y in range(h):
    for x in range(w):
        nx=(x-7.5)/7.0; ny=(y-7.5)/5.6
        d=math.hypot(nx,ny)
        if d<1.0:
            # sclera pink -> iris black -> white highlight
            pink=(226,168,182,255)
            px[y][x]=pink
            if d<0.72:
                px[y][x]=(14,10,12,255)
            if math.hypot((x-6.5),(y-6.0))<1.5:
                px[y][x]=(245,245,250,255)
            if math.hypot((x-9.6),(y-8.2))<0.9:
                px[y][x]=(200,200,215,255)
        elif d<1.12:
            px[y][x]=(120,36,52,200)
write_png('src/main/resources/assets/under_world/textures/item/eye.png',w,h,px)
print('ok')
