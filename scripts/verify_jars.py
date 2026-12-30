"""Check the release files against the tested loader and Minecraft combinations."""

import json
import sys
import tomllib
from pathlib import Path
from zipfile import ZipFile


def verify_jar(path, loader, version, games):
    with ZipFile(path) as jar:
        if loader == "fabric":
            mod = json.loads(jar.read("fabric.mod.json"))
            minecraft = mod["depends"]["minecraft"]
            supported = minecraft if isinstance(minecraft, list) else [minecraft]
        else:
            name = "neoforge.mods.toml" if loader == "neoforge" else "mods.toml"
            metadata = tomllib.loads(jar.read(f"META-INF/{name}").decode())
            mod = next(m for m in metadata["mods"] if m["modId"] == "minecrafttweaks")
            deps = metadata["dependencies"]["minecrafttweaks"]
            minecraft = next(d for d in deps if d["modId"] == "minecraft")
            if minecraft["versionRange"] != f"[{games[0]}]":
                raise SystemExit(f"{path} has Minecraft range {minecraft['versionRange']}")
            supported = [games[0]]
        if mod["version"] != version or sorted(supported) != sorted(games):
            raise SystemExit(f"{path} declares {mod['version']} for {supported}, expected {version} for {games}")


def main(version):
    cells = json.loads(Path(".github/cells.json").read_text())
    jars = {}
    for cell in cells:
        game, loader = cell["minecraft"], cell["loader"]
        target = cell.get("jar", game)
        jars.setdefault((loader, target), []).append(game)

    files = []
    for (loader, target), games in jars.items():
        name = f"minecraft-tweaks-{loader}-{version}+{target}.jar"
        if target not in games or len(set(games)) != len(games):
            raise SystemExit(f"Invalid test list for {name}: {games}")
        verify_jar(Path("dist") / name, loader, f"{version}+{target}", games)
        props = Path(f"versions/{target}/gradle.properties").read_text().splitlines()
        java = next(line.split("=")[1] for line in props if line.startswith("java_version="))
        files.append(dict(jar=name, loader=loader, java=java, games=games))

    if len(list(Path("dist").glob("*.jar"))) != len(files):
        raise SystemExit("Unexpected jars in dist")
    print(json.dumps(files))


if __name__ == "__main__":
    main(sys.argv[1])
