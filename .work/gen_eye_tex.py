import math, sys
sys.path.insert(0,'.work')
from png import write_png

def eye_sprite(w,h,pupil_frac=0.60):
    px=[[(0,0,0,0) for _ in range(w)] for _ in range(h)]
    cx=(w-1)/2.0; cy=(h-1)/2.0
    for y in range(h):
        for x in range(w):
            nx=(x-cx)/(w*0.5); ny=(y-cy)/(h*0.5)
            d=math.hypot(nx,ny)
            if d<=1.0:
                # almond shape: pure white sclera with a soft pink rim
                rim = d>0.86
                px[y][x]=(238,236,240,255) if not rim else (205,150,165,255)
                if d<pupil_frac:
                    px[y][x]=(10,8,10,255)
                # highlight spots like the reference photo
                if math.hypot(x-(cx-w*0.12), y-(cy-h*0.16))<max(1.2,w*0.05):
                    px[y][x]=(252,252,255,255)
                if math.hypot(x-(cx+w*0.16), y-(cy+h*0.20))<max(0.9,w*0.03):
                    px[y][x]=(190,190,205,255)
    return px

# the eyes: wide almond, big black pupil
write_png('src/main/resources/assets/under_world/textures/entity/the_eyes/the_eyes.png',40,20,eye_sprite(40,20,0.66))
# sky eye: rounder and friendlier
write_png('src/main/resources/assets/under_world/textures/entity/sky_eye/sky_eye.png',24,24,eye_sprite(24,24,0.52))
print('ok')
