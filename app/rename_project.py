import os
import shutil

root_dir = "."
exclude_dirs = {".git", ".gradle", "build", ".aistudio"}

def replace_in_file(filepath):
    try:
        with open(filepath, "r", encoding="utf-8") as f:
            content = f.read()
    except Exception as e:
        return

    new_content = content
    new_content = new_content.replace("LeftMusic", "LeftMusic")
    new_content = new_content.replace("leftmusic", "leftmusic")
    new_content = new_content.replace("LEFTMUSIC", "LEFTMUSIC")

    if new_content != content:
        with open(filepath, "w", encoding="utf-8") as f:
            f.write(new_content)
        print(f"Updated text in: {filepath}")

def main():
    file_paths = []
    dir_paths = []
    for dirpath, dirnames, filenames in os.walk(root_dir):
        if any(ex in dirpath for ex in exclude_dirs):
            continue
        for filename in filenames:
            file_paths.append(os.path.join(dirpath, filename))
        for dirname in dirnames:
            if dirname == "leftmusic":
                dir_paths.append(os.path.join(dirpath, dirname))

    for filepath in file_paths:
        replace_in_file(filepath)

    dir_paths.sort(key=lambda p: len(p.split(os.sep)), reverse=True)
    for dpath in dir_paths:
        parent = os.path.dirname(dpath)
        new_dpath = os.path.join(parent, "leftmusic")
        if os.path.exists(dpath) and not os.path.exists(new_dpath):
            shutil.move(dpath, new_dpath)
            print(f"Renamed directory: {dpath} -> {new_dpath}")

if __name__ == "__main__":
    main()
