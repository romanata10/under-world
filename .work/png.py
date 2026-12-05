import zlib, struct

def read_png(path):
    d = open(path,'rb').read()
    assert d[:8] == b'\x89PNG\r\n\x1a\n'
    pos = 8; idat = b''; w=h=bd=ct=None; plte=None; trns=None
    while pos < len(d):
        ln = struct.unpack('>I', d[pos:pos+4])[0]; typ = d[pos+4:pos+8]
        data = d[pos+8:pos+8+ln]; pos += 12+ln
        if typ == b'IHDR':
            w,h,bd,ct,comp,filt,inter = struct.unpack('>IIBBBBB', data)
            assert inter == 0, 'interlaced unsupported'
        elif typ == b'PLTE': plte = data
        elif typ == b'tRNS': trns = data
        elif typ == b'IDAT': idat += data
        elif typ == b'IEND': break
    raw = zlib.decompress(idat)
    ch = {0:1,2:3,3:1,4:2,6:4}[ct]
    bpp = max(1, ch*bd//8)
    stride = (w*ch*bd + 7)//8
    out = bytearray(); prev = bytearray(stride)
    p = 0
    for y in range(h):
        f = raw[p]; p += 1
        line = bytearray(raw[p:p+stride]); p += stride
        if f == 1:
            for i in range(bpp, stride): line[i] = (line[i] + line[i-bpp]) & 255
        elif f == 2:
            for i in range(stride): line[i] = (line[i] + prev[i]) & 255
        elif f == 3:
            for i in range(stride):
                a = line[i-bpp] if i >= bpp else 0
                line[i] = (line[i] + ((a + prev[i]) >> 1)) & 255
        elif f == 4:
            for i in range(stride):
                a = line[i-bpp] if i >= bpp else 0
                b = prev[i]; c = prev[i-bpp] if i >= bpp else 0
                pp = a+b-c; pa=abs(pp-a); pb=abs(pp-b); pc=abs(pp-c)
                pr = a if (pa<=pb and pa<=pc) else (b if pb<=pc else c)
                line[i] = (line[i] + pr) & 255
        out += line; prev = line
    # to RGBA rows
    def px(x,y):
        if ct == 3:
            idx = out[y*stride + x]
            r,g,b = plte[idx*3:idx*3+3]; a = trns[idx] if trns and idx < len(trns) else 255
            return (r,g,b,a)
        if ct == 6: o = y*stride + x*4; return tuple(out[o:o+4])
        if ct == 2: o = y*stride + x*3; return tuple(out[o:o+3]) + (255,)
        if ct == 0: v = out[y*stride+x]; return (v,v,v,255)
        if ct == 4: o = y*stride+x*2; return (out[o],out[o],out[o],out[o+1])
    return w,h,px
