import os
from PIL import Image, ImageDraw

size = 512
img = Image.new("RGBA", (size, size), (255, 255, 255, 255))
draw = ImageDraw.Draw(img)

MAGENTA = (208, 24, 144, 255)
DARK_MAGENTA = (107, 0, 69, 255)
WHITE = (255, 255, 255, 255)

def scale(coords):
    return [(int(x * 512 / 108), int(y * 512 / 108)) for x, y in coords]

w_coords = [
    (4,8), (20,8), (27,52), (34,28), (40,52), (47,8), (54,8),
    (61,8), (68,52), (75,28), (81,52), (88,8), (104,8),
    (88,72), (75,72), (67,46), (54,72), (41,72), (33,46), (20,72)
]
draw.polygon(scale(w_coords), fill=MAGENTA)

face_coords = [
    (46,20), (44,30), (46,38), (49,45), (54,46), (59,45), (62,38), (64,30), (62,20),
    (60,16), (54,15), (48,16)
]
draw.polygon(scale(face_coords), fill=WHITE)

hair_coords = [(48,10), (54,5), (60,10), (63,14), (62,20), (60,16), (54,15), (48,16), (46,20), (45,14)]
draw.polygon(scale(hair_coords), fill=WHITE)

# "1" rect
draw.rectangle([scale([(20, 78)])[0][0], scale([(20, 78)])[0][1], scale([(25, 98)])[0][0], scale([(25, 98)])[0][1]], fill=DARK_MAGENTA)

# First "0"
draw.ellipse([scale([(18, 78)])[0][0], scale([(18, 78)])[0][1], scale([(40, 98)])[0][0], scale([(40, 98)])[0][1]], fill=DARK_MAGENTA)
draw.ellipse([scale([(23, 83)])[0][0], scale([(23, 83)])[0][1], scale([(35, 93)])[0][0], scale([(35, 93)])[0][1]], fill=WHITE)

# Second "0"
draw.ellipse([scale([(34, 78)])[0][0], scale([(34, 78)])[0][1], scale([(56, 98)])[0][0], scale([(56, 98)])[0][1]], fill=DARK_MAGENTA)
draw.ellipse([scale([(39, 83)])[0][0], scale([(39, 83)])[0][1], scale([(51, 93)])[0][0], scale([(51, 93)])[0][1]], fill=WHITE)

# Female symbol ♀ circle
draw.ellipse([scale([(57, 78)])[0][0], scale([(57, 78)])[0][1], scale([(79, 94)])[0][0], scale([(79, 94)])[0][1]], fill=DARK_MAGENTA)
draw.ellipse([scale([(61, 82)])[0][0], scale([(61, 82)])[0][1], scale([(75, 90)])[0][0], scale([(75, 90)])[0][1]], fill=WHITE)

# Vertical line & crossbar of ♀
draw.rectangle([scale([(66, 94)])[0][0], scale([(66, 94)])[0][1], scale([(70, 104)])[0][0], scale([(70, 104)])[0][1]], fill=DARK_MAGENTA)
draw.rectangle([scale([(61, 99)])[0][0], scale([(61, 99)])[0][1], scale([(75, 102)])[0][0], scale([(75, 102)])[0][1]], fill=DARK_MAGENTA)

os.makedirs("app/src/main/res/drawable", exist_ok=True)
# img.convert("RGB").save("app/src/main/res/drawable/wim100_logo.png")

sizes = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192
}

for folder, size_px in sizes.items():
    dir_path = f"app/src/main/res/{folder}"
    os.makedirs(dir_path, exist_ok=True)
    resized = img.convert("RGB").resize((size_px, size_px), Image.Resampling.LANCZOS)
    resized.save(os.path.join(dir_path, "ic_launcher.png"))
    resized.save(os.path.join(dir_path, "ic_launcher_round.png"))
    resized.save(os.path.join(dir_path, "ic_launcher_foreground.png"))

print("Pillow logo generated successfully!")
