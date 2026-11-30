import os
from PIL import Image

src_path = "public/assets/aistudio/file_00000000fd8c8208bfe46a1e54a0d37e_44fc2b83.png"
if not os.path.exists(src_path):
    print("Source icon not found at", src_path)
    exit(1)

img = Image.open(src_path).convert("RGBA")

# Sizes for Android mipmap densities
densities = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192
}

for density, size in densities.append if hasattr(densities, 'append') else densities.items():
    folder = os.path.join("app", "src", "main", "res", density)
    os.makedirs(folder, exist_ok=True)
    resized = img.resize((size, size), Image.Resampling.LANCZOS)
    resized.save(os.path.join(folder, "ic_launcher.png"), "PNG")
    resized.save(os.path.join(folder, "ic_launcher_round.png"), "PNG")
    print(f"Generated {density} ({size}x{size})")

# Also save drawable version
drawable_folder = os.path.join("app", "src", "main", "res", "drawable")
os.makedirs(drawable_folder, exist_ok=True)
img.resize((512, 512), Image.Resampling.LANCZOS).save(os.path.join(drawable_folder, "ic_app_icon.png"), "PNG")
print("Saved drawable/ic_app_icon.png")
