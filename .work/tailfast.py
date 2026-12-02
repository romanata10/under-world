"""Fast tail FK check: does a tail pose pass through the torso?"""
import math, json, sys

SEGS = [(1.9, 2.9, 0.95), (4.8, 2.9, 0.8), (7.7, 2.8, 0.65), (10.5, 2.4, 0.5)]
PLUG = (12.9, 2.4)
PIVOT_Y = 11.8
BODY = (-4.3, 10.9, -2.5, 4.3, 30.9, 2.2)


def rot_yz(v, deg):
    a = math.radians(deg)
    y, z = v
    return (y * math.cos(a) - z * math.sin(a), y * math.sin(a) + z * math.cos(a))


def rot_xy(v, deg):
    a = math.radians(deg)
    x, y = v
    return (x * math.cos(a) - y * math.sin(a), x * math.sin(a) + y * math.cos(a))


def sample(pitches, yaws, n=8):
    out = []
    cur = (0.0, PIVOT_Y, 1.9)
    d = (0.0, 0.0, 1.0)
    for i, (pz, ln, half) in enumerate(SEGS):
        dy, dz = rot_yz((d[1], d[2]), pitches[i])
        dx, _ = rot_xy((d[0], dy), yaws[i])
        d = (dx, dy, dz)
        for k in range(1, n + 1):
            f = k / n
            out.append((cur[0] + d[0] * ln * f, cur[1] + d[1] * ln * f, cur[2] + d[2] * ln * f))
        cur = (cur[0] + d[0] * ln, cur[1] + d[1] * ln, cur[2] + d[2] * ln)
    for k in range(1, 6):
        out.append((cur[0] + d[0] * PLUG[1] * k / 5, cur[1] + d[1] * PLUG[1] * k / 5,
                    cur[2] + d[2] * PLUG[1] * k / 5))
    return out, cur


def inside(p):
    x, y, z = p
    return (BODY[0] + 0.5 < x < BODY[3] - 0.5 and BODY[1] < y < BODY[4]
            and BODY[2] + 0.4 < z < BODY[5] - 0.4)


def evaluate(pitches, yaws):
    pts, tip = sample(pitches, yaws)
    return {'hit': any(inside(p) for p in pts), 'tip': tip}


def at(frames, t):
    ks = sorted((float(k), v) for k, v in frames.items())
    if t <= ks[0][0]:
        return ks[0][1]
    if t >= ks[-1][0]:
        return ks[-1][1]
    for i in range(len(ks) - 1):
        if ks[i][0] <= t <= ks[i + 1][0]:
            f = (t - ks[i][0]) / (ks[i + 1][0] - ks[i][0])
            f = f * f * (3 - 2 * f)
            a, b = ks[i][1], ks[i + 1][1]
            return [a[j] + (b[j] - a[j]) * f for j in range(3)]


ANIMS = '/home/user/under-world/src/main/resources/assets/under_world/animations/entity/worker.animation.json'


def check(a, steps=41):
    b = a['bones']
    length = a.get('animation_length', 1.5)
    bad = []
    for i in range(steps):
        t = length * i / (steps - 1)
        pitch = [at(b[f'tail_{k}']['rotation'], t)[0] for k in (1, 2, 3, 4)]
        yaw = [at(b[f'tail_{k}']['rotation'], t)[1] for k in (1, 2, 3, 4)]
        if evaluate(pitch, yaw)['hit']:
            bad.append(round(t, 3))
    return bad


if __name__ == '__main__':
    d = json.load(open(ANIMS))['animations']
    for name, anim in d.items():
        if 'tail_1' not in anim.get('bones', {}):
            continue
        print(f'{name:18s}', check(anim))
