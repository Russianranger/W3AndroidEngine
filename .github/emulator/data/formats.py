"""Writers for the few file formats the placeholder data needs. Everything they write is made up here."""
import struct

def slk(rows, key):
    """A table: rows of dicts, the key's column first."""
    columns = [key]
    for row in rows:
        for name in row:
            if name not in columns:
                columns.append(name)
    out = ['ID;PWXL;N;E', 'B;X%d;Y%d;D0' % (len(columns), len(rows) + 1)]
    def cell(x, y, value):
        if isinstance(value, bool):
            value = int(value)
        out.append('C;X%d;Y%d;K%s' % (x, y, value if isinstance(value, (int, float)) else '"%s"' % value))
    for x, name in enumerate(columns):
        cell(x + 1, 1, name)
    for y, row in enumerate(rows):
        for x, name in enumerate(columns):
            if name in row:
                cell(x + 1, y + 2, row[name])
    out.append('E')
    return ('\r\n'.join(out) + '\r\n').encode('latin-1')

def ini(sections):
    out = []
    for name, values in sections.items():
        out.append('[%s]' % name)
        for key, value in values.items():
            out.append('%s=%s' % (key, value))
        out.append('')
    return ('\r\n'.join(out) + '\r\n').encode('utf-8')

def blp(color, size=64, border=None, alpha=255):
    """A flat texture (r, g, b), with a border of another color if one is given."""
    palette = bytearray()
    colors = [color, border or color]
    for i in range(256):
        r, g, b = colors[min(i, 1)]
        palette += bytes((b, g, r, 0))
    levels, side = [], size
    while side >= 1:
        rim = max(1, side // 12) if border else 0
        pixels = bytes(1 if border and (x < rim or y < rim or x >= side - rim or y >= side - rim) else 0
                       for y in range(side) for x in range(side))
        levels.append(pixels + bytes([alpha]) * (side * side))
        side //= 2
    head = 4 + 6 * 4 + 32 * 4 + 1024
    offsets, sizes, at = [], [], head
    for level in levels:
        offsets.append(at); sizes.append(len(level)); at += len(level)
    offsets += [0] * (16 - len(offsets)); sizes += [0] * (16 - len(sizes))
    return (b'BLP1' + struct.pack('<6I', 1, 8, size, size, 4, 1) + struct.pack('<16I', *offsets)
            + struct.pack('<16I', *sizes) + bytes(palette) + b''.join(levels))

def _text(value, length):
    return value.encode('latin-1')[:length - 1].ljust(length, b'\0')

def _chunk(tag, data):
    return tag.encode() + struct.pack('<I', len(data)) + data

def _box(x0, y0, z0, x1, y1, z1):
    corners = {(0, 0, 0): 0}
    vertices, normals, uvs, faces = [], [], [], []
    lo, hi = (x0, y0, z0), (x1, y1, z1)
    for axis in range(3):
        for side in (0, 1):
            normal = [0, 0, 0]; normal[axis] = 1 if side else -1
            a, b = [i for i in range(3) if i != axis]
            base = len(vertices)
            for u, v in ((0, 0), (1, 0), (1, 1), (0, 1)):
                point = [0, 0, 0]
                point[axis] = hi[axis] if side else lo[axis]
                point[a] = hi[a] if u else lo[a]
                point[b] = hi[b] if v else lo[b]
                vertices.append(point); normals.append(normal); uvs.append((u, v))
            order = (0, 1, 2, 0, 2, 3)
            faces += [base + i for i in (order if (side == 1) != (axis == 1) else reversed(order))]
    return vertices, normals, uvs, faces

def mdx(name, boxes, textures, sequences, attachments=()):
    """
    boxes: (x0, y0, z0, x1, y1, z1, texture index); textures: a path, or a number for a replaceable (1 the team color);
    sequences: (name, milliseconds, looping)
    """
    lo = [min(b[i] for b in boxes) for i in range(3)]; hi = [max(b[i + 3] for b in boxes) for i in range(3)]
    radius = max(map(abs, lo + hi)) * 1.8
    bounds = struct.pack('<7f', radius, *lo, *hi)
    seqs, at = b'', 100
    for title, length, looping in sequences:
        seqs += _text(title, 80) + struct.pack('<IIfIfI', at, at + length, 0, 0 if looping else 1, 0, 0) + bounds
        at += length + 100
    layers = b''
    for i in range(len(textures)):
        layer = struct.pack('<IIIiIf', 0, 0, i, -1, 0, 1.0)
        layer = struct.pack('<I', len(layer) + 4) + layer
        material = struct.pack('<II', 0, 0) + b'LAYS' + struct.pack('<I', 1) + layer
        layers += struct.pack('<I', len(material) + 4) + material
    texs = b''
    for texture in textures:
        texs += struct.pack('<I', texture if isinstance(texture, int) else 0) + _text('' if isinstance(texture, int) else texture, 260) + struct.pack('<I', 3)
    geosets = b''
    for box in boxes:
        v, n, uv, f = _box(*box[:6])
        g = b'VRTX' + struct.pack('<I', len(v)) + b''.join(struct.pack('<3f', *p) for p in v)
        g += b'NRMS' + struct.pack('<I', len(n)) + b''.join(struct.pack('<3f', *p) for p in n)
        g += b'PTYP' + struct.pack('<II', 1, 4) + b'PCNT' + struct.pack('<II', 1, len(f))
        g += b'PVTX' + struct.pack('<I', len(f)) + b''.join(struct.pack('<H', i) for i in f)
        g += b'GNDX' + struct.pack('<I', len(v)) + bytes(len(v))
        g += b'MTGC' + struct.pack('<II', 1, 1) + b'MATS' + struct.pack('<II', 1, 0)
        g += struct.pack('<III', box[6], 0, 0) + bounds + struct.pack('<I', len(sequences)) + bounds * len(sequences)
        g += b'UVAS' + struct.pack('<I', 1) + b'UVBS' + struct.pack('<I', len(uv)) + b''.join(struct.pack('<2f', *p) for p in uv)
        geosets += struct.pack('<I', len(g) + 4) + g
    node = _text('Root', 80) + struct.pack('<IiI', 0, -1, 256)
    bones = struct.pack('<I', len(node) + 4) + node + struct.pack('<ii', -1, -1)
    pivots = struct.pack('<3f', 0, 0, 0)
    atch = b''
    for i, (title, z) in enumerate(attachments):
        node = _text(title, 80) + struct.pack('<IiI', i + 1, 0, 2048)
        body = struct.pack('<I', len(node) + 4) + node + _text('', 260) + struct.pack('<I', i)
        atch += struct.pack('<I', len(body) + 4) + body
        pivots += struct.pack('<3f', 0, 0, z)
    model = _text(name, 80) + _text('', 260) + bounds + struct.pack('<I', 150)
    out = b'MDLX' + _chunk('VERS', struct.pack('<I', 800)) + _chunk('MODL', model)
    if sequences:
        out += _chunk('SEQS', seqs)
    out += _chunk('MTLS', layers) + _chunk('TEXS', texs) + _chunk('GEOS', geosets) + _chunk('BONE', bones)
    if atch:
        out += _chunk('ATCH', atch)
    return out + _chunk('PIVT', pivots)

def w3e(tiles, tileset='L', grounds=('Ldrt', 'Lgrs'), cliffs=('CLdi',)):
    """A flat square of tiles by tiles, its middle at 0, 0; a chequered ground so that movement is seen."""
    side = tiles + 1
    out = b'W3E!' + struct.pack('<I', 11) + tileset.encode() + struct.pack('<I', 0)
    out += struct.pack('<I', len(grounds)) + b''.join(g.encode() for g in grounds)
    out += struct.pack('<I', len(cliffs)) + b''.join(c.encode() for c in cliffs)
    out += struct.pack('<II', side, side) + struct.pack('<ff', -tiles * 64.0, -tiles * 64.0)
    for y in range(side):
        for x in range(side):
            out += struct.pack('<HHBBB', 8192, 8192, (x // 4 + y // 4) % 2, 0, 2)
    return out

def w3i(name, tiles, players):
    """players: (number, 1 user / 2 computer, name, x, y)"""
    z = lambda s: s.encode() + b'\0'
    half = tiles * 64.0 - 512
    out = struct.pack('<III', 25, 1, 6059) + z(name) + z('test') + z('A made-up map') + z('Any')
    out += struct.pack('<8f', -half, -half, half, half, -half, half, half, -half) + struct.pack('<4I', 4, 4, 4, 4)
    out += struct.pack('<II', tiles - 8, tiles - 8) + struct.pack('<I', 0x0010 | 0x8000) + b'L' + struct.pack('<i', -1)
    out += z('') + z('') + z('') + z('') + struct.pack('<I', 0) + z('') + z('') + z('') + z('')
    out += struct.pack('<I', 0) + struct.pack('<fff', 0, 0, 0) + bytes((0, 0, 0, 255)) + struct.pack('<I', 0) + z('') + b'\0' + bytes((255, 255, 255, 255))
    out += struct.pack('<I', len(players))
    for number, kind, title, x, y in players:
        out += struct.pack('<IIII', number, kind, 1, 1) + z(title) + struct.pack('<ff', x, y) + struct.pack('<II', 0, 0)
    out += struct.pack('<I', 1) + struct.pack('<II', 0, 0xFFFFFFFF) + z('Force 1')
    return out + struct.pack('<IIII', 0, 0, 0, 0)

def wpm(tiles):
    """Every cell can be walked, flown over and built on; a rim of the map's margin cannot be walked."""
    side = tiles * 4
    out = b'MP3W' + struct.pack('<III', 0, side, side)
    rim = 16
    return out + bytes(0x02 if rim <= x < side - rim and rim <= y < side - rim and False else
                       (0x40 if rim <= x < side - rim and rim <= y < side - rim else 0x0A)
                       for y in range(side) for x in range(side))
