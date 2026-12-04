import math, sys, random
sys.path.insert(0,'.work')
from png import write_png

# star: bright white core with a soft halo, 16x16
random.seed(7)
w=h=16
px=[[(0,0,0,0) for _ in range(w)] for _ in range(h)]
cx=cy=7.5
for y in range(h):
    for x in range(w):
        d=math.hypot(x-cx,y-cy)
        if d<7.2:
            a=int(255*max(0.0,1.0-(d/7.2))**1.6)
            px[y][x]=(255,255,255,a)
# four rays
for r in range(2,8):
    for (dx,dy) in ((1,0),(-1,0),(0,1),(0,-1)):
        x,y=int(cx+dx*r),int(cy+dy*r)
        if 0<=x<w and 0<=y<h:
            px[y][x]=(255,255,255,220)
write_png('src/main/resources/assets/under_world/textures/block/star_light.png',w,h,px)

# sky spring: water-like tile
w=h=16
px=[[(0,0,0,0) for _ in range(w)] for _ in range(h)]
for y in range(h):
    for x in range(w):
        n=(math.sin(x*0.9+y*1.7)+math.cos(x*1.6-y*0.8))*0.5
        t=0.5+0.5*n
        r=int(30+40*t); g=int(90+90*t); b=int(190+55*t)
        px[y][x]=(r,g,b,205)
write_png('src/main/resources/assets/under_world/textures/block/sky_spring.png',w,h,px)
print('ok')
