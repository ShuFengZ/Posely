"""
Posely 图标定稿生成器。

输出：
- preview_*.png          各尺寸预览（自查用）
- ic_launcher_background.xml  自适应图标背景层（径向渐变）
- ic_launcher_foreground.xml  前景层（白色人物）
- ic_launcher_monochrome.xml  主题图标单色层
"""
import math
import os
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.abspath(os.path.join(HERE, "..", "..", "app", "src", "main", "res"))
S = 108.0

# ---- 背景：径向渐变 ----
RAD_CENTER = (44, 208, 184)   # #2CD0B8
RAD_EDGE = (7, 74, 70)        # #074A46
RAD_CX, RAD_CY = 0.42, 0.34

# ---- 人物：单手叉腰站姿 ----
FIG = [
    ("circle", (54.4, 26.2, 7.0)),
    ("poly", [(54.2, 36.5), (53.8, 48.0)], 11.2),                 # 胸廓
    ("poly", [(53.8, 47.0), (53.6, 57.0)], 9.4),                  # 腰胯
    ("poly", [(47.9, 40.6), (60.5, 40.0)], 5.9),                  # 肩线
    ("poly", [(47.9, 40.6), (40.4, 49.4), (47.6, 55.6)], 4.9),    # 左手叉腰
    ("poly", [(60.5, 40.0), (64.2, 49.6), (63.2, 56.4)], 4.9),    # 右臂
    ("poly", [(51.8, 56.5), (49.8, 81.0)], 5.6),                  # 左腿
    ("poly", [(56.0, 56.5), (58.4, 81.0)], 5.6),                  # 右腿
]

# 自适应图标安全区：把整体收一点，避免被圆形遮罩切到头顶
FIT_SCALE = 0.93
FIT_PIVOT = (54.0, 52.0)


def fit_shapes(shapes, scale, pivot):
    px, py = pivot
    out = []
    for shape in shapes:
        if shape[0] == "circle":
            cx, cy, r = shape[1]
            out.append(("circle", (px + (cx - px) * scale, py + (cy - py) * scale, r * scale)))
        else:
            pts = [(px + (x - px) * scale, py + (y - py) * scale) for x, y in shape[1]]
            out.append(("poly", pts, shape[2] * scale))
    return out


FIG_FIT = fit_shapes(FIG, FIT_SCALE, FIT_PIVOT)


def lerp(c1, c2, t):
    return tuple(int(a + (b - a) * t) for a, b in zip(c1, c2))


def render(size, bg=True, shapes=None):
    shapes = FIG_FIT if shapes is None else shapes
    k = size / S
    im = Image.new("RGB", (size, size), RAD_EDGE)
    if bg:
        px = im.load()
        ox, oy = size * RAD_CX, size * RAD_CY
        maxd = math.hypot(max(ox, size - ox), max(oy, size - oy))
        for y in range(size):
            for x in range(size):
                t = min(1.0, math.hypot(x - ox, y - oy) / maxd) ** 0.85
                px[x, y] = lerp(RAD_CENTER, RAD_EDGE, t)
    im = im.convert("RGBA")
    d = ImageDraw.Draw(im)
    for shape in shapes:
        if shape[0] == "circle":
            cx, cy, r = shape[1]
            d.ellipse([(cx - r) * k, (cy - r) * k, (cx + r) * k, (cy + r) * k], fill=(255, 255, 255, 255))
        else:
            pts = [(x * k, y * k) for x, y in shape[1]]
            w = shape[2] * k
            if len(pts) > 1:
                d.line(pts, fill=(255, 255, 255, 255), width=int(round(w)), joint="curve")
            for p in pts:
                d.ellipse([p[0] - w / 2, p[1] - w / 2, p[0] + w / 2, p[1] + w / 2], fill=(255, 255, 255, 255))
    return im


def fmt(v):
    s = f"{v:.2f}".rstrip("0").rstrip(".")
    return s if s else "0"


def circle_path(cx, cy, r):
    return (f"M{fmt(cx - r)},{fmt(cy)}"
            f"a{fmt(r)},{fmt(r)} 0 1,0 {fmt(2 * r)},0"
            f"a{fmt(r)},{fmt(r)} 0 1,0 {fmt(-2 * r)},0Z")


def poly_path(pts):
    head = f"M{fmt(pts[0][0])},{fmt(pts[0][1])}"
    return head + "".join(f"L{fmt(x)},{fmt(y)}" for x, y in pts[1:])


def foreground_xml():
    body = []
    for shape in FIG_FIT:
        if shape[0] == "circle":
            body.append(
                f'    <path\n'
                f'        android:fillColor="#FFFFFFFF"\n'
                f'        android:pathData="{circle_path(*shape[1])}" />'
            )
        else:
            body.append(
                f'    <path\n'
                f'        android:fillColor="#00000000"\n'
                f'        android:strokeColor="#FFFFFFFF"\n'
                f'        android:strokeWidth="{fmt(shape[2])}"\n'
                f'        android:strokeLineCap="round"\n'
                f'        android:strokeLineJoin="round"\n'
                f'        android:pathData="{poly_path(shape[1])}" />'
            )
    return (
        '<?xml version="1.0" encoding="utf-8"?>\n'
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
        '    android:width="108dp"\n'
        '    android:height="108dp"\n'
        '    android:viewportWidth="108"\n'
        '    android:viewportHeight="108">\n'
        + "\n".join(body) + "\n"
        '</vector>\n'
    )


def background_xml():
    hex_c = "#%02X%02X%02X" % RAD_CENTER
    hex_e = "#%02X%02X%02X" % RAD_EDGE
    cx = S * RAD_CX
    cy = S * RAD_CY
    radius = math.hypot(max(cx, S - cx), max(cy, S - cy))
    return (
        '<?xml version="1.0" encoding="utf-8"?>\n'
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
        '    xmlns:aapt="http://schemas.android.com/aapt"\n'
        '    android:width="108dp"\n'
        '    android:height="108dp"\n'
        '    android:viewportWidth="108"\n'
        '    android:viewportHeight="108">\n'
        '    <path android:pathData="M0,0h108v108h-108z">\n'
        '        <aapt:attr name="android:fillColor">\n'
        '            <gradient\n'
        '                android:type="radial"\n'
        f'                android:centerX="{fmt(cx)}"\n'
        f'                android:centerY="{fmt(cy)}"\n'
        f'                android:gradientRadius="{fmt(radius)}"\n'
        f'                android:startColor="{hex_c}"\n'
        f'                android:endColor="{hex_e}" />\n'
        '        </aapt:attr>\n'
        '    </path>\n'
        '</vector>\n'
    )


if __name__ == "__main__":
    # 预览
    render(512).save(os.path.join(HERE, "final_512.png"))
    render(192).save(os.path.join(HERE, "final_192.png"))
    render(144).save(os.path.join(HERE, "final_144.png"))
    render(96).save(os.path.join(HERE, "final_96.png"))
    render(72).save(os.path.join(HERE, "final_72.png"))
    # 仅前景（透明底），检查安全区
    render(432, bg=False).save(os.path.join(HERE, "final_foreground.png"))

    os.makedirs(os.path.join(RES, "drawable"), exist_ok=True)
    with open(os.path.join(RES, "drawable", "ic_launcher_foreground.xml"), "w", encoding="utf-8") as f:
        f.write(foreground_xml())
    with open(os.path.join(RES, "drawable", "ic_launcher_monochrome.xml"), "w", encoding="utf-8") as f:
        f.write(foreground_xml())
    with open(os.path.join(RES, "drawable", "ic_launcher_background.xml"), "w", encoding="utf-8") as f:
        f.write(background_xml())
    print("已生成预览与 drawable XML")
