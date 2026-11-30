import os
import shutil

exclude_dirs = {".git", ".gradle", "build", ".aistudio", ".build-outputs", "intermediates"}

def clean_and_merge():
    # 1. First, merge contents of any leftmusic directories into leftmusic directories
    for root, dirs, files in os.walk(".", topdown=False):
        if any(ex in root for ex in exclude_dirs):
            continue
        if "leftmusic" in os.path.basename(root).lower():
            # Find corresponding leftmusic path
            target_root = root.lower().replace("leftmusic", "leftmusic")
            if root != target_root:
                os.makedirs(target_root, exist_ok=True)
                for f in files:
                    src_f = os.path.join(root, f)
                    dst_f = os.path.join(target_root, f)
                    if os.path.exists(dst_f):
                        os.remove(dst_f)
                    shutil.move(src_f, dst_f)
                    print(f"Moved file: {src_f} -> {dst_f}")
                for d in dirs:
                    src_d = os.path.join(root, d)
                    dst_d = os.path.join(target_root, d)
                    if os.path.exists(src_d) and not os.path.exists(dst_d):
                        shutil.move(src_d, dst_d)
                        print(f"Moved dir: {src_d} -> {dst_d}")

    # 2. Remove remaining leftmusic directories
    for root, dirs, files in os.walk(".", topdown=False):
        if any(ex in root for ex in exclude_dirs):
            continue
        if "leftmusic" in os.path.basename(root).lower():
            try:
                shutil.rmtree(root)
                print(f"Removed old leftmusic dir: {root}")
            except Exception as e:
                print(f"Could not remove {root}: {e}")

    # 3. Text replacement across all files
    for root, dirs, files in os.walk("."):
        if any(ex in root for ex in exclude_dirs):
            continue
        for file in files:
            fp = os.path.join(root, file)
            try:
                with open(fp, "r", encoding="utf-8") as f:
                    content = f.read()
            except:
                continue
            new_content = content.replace("LeftMusic", "LeftMusic").replace("leftmusic", "leftmusic").replace("LEFTMUSIC", "LEFTMUSIC")
            if new_content != content:
                with open(fp, "w", encoding="utf-8") as f:
                    f.write(new_content)
                print(f"Updated text in: {fp}")

if __name__ == "__main__":
    clean_and_merge()
