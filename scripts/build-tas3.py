"""Rebuild the HUD, jump tracking and playback timeline against the local TAS3 edition."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import zipfile

ROOT = Path(__file__).resolve().parents[1]
INTEGRATION = ROOT / "integrations/oneclient"
PACKAGE = Path("com/bridger/momentum")
BASE = "BridgeTap-1.10.1-TAS3-OneClient.jar"
SHA256 = "375936ef47ed2ff682302cd06b1656448d01aeac53d1041d7e9228097ac6f57f"
SOURCES = ("BridgeConfig", "BridgeSettingsScreen", "BridgeHUD", "BridgeLayoutScreen",
           "BridgeTracker", "BridgeDetection", "PlacementEvidence", "RespawnDetector", "JumpAngle", "EntryFormatter", "ReplayTimeline",
           "JumpCounterOverlay", "OneClientIntegration", "HudLayout", "OverlayStyle", "DefaultIslands",
           "BridgeKeyBindings", "AttemptRandomizer", "ServerPresets", "IslandScreen", "IslandToggle",
           "RunHistory", "ReplayStorage", "ReplayStorageScreen", "ReplayCoordinates", "ReplayTas", "ReplayFolderScreen", "ReplayToolsScreen",
           "ReplayBrowserModel", "ReplayBrowserPreferences", "BridgeScreen", "FadedUiCanvas", "PixelUiCanvas",
           "ExplorerUiCanvas", "WaypointsMenu", "MenuTabs", "BridgeTutorialScreen", "BlockTools", "IslandImages", "MenuImageRenderer", "CompactTextCanvas", "ReplayVideoExportScreen", "UiTheme", "ThemeManager", "BridgeGlassScreen", "MenuThemeScreen", "BridgeRenameScreen", "ReplayBookmarksScreen",
           "BridgeImportScreen", "IslandMaterialsScreen", "KeybindProfilesScreen",
           "MenuSkin", "ShadowUiCanvas", "UiCanvas", "MinecraftUiCanvas", "ScaledUiCanvas", "BridgeColorsScreen",
           "BlockIcons", "BlockList", "BlockPicker", "BlockScenes", "BlockScreen", "PackPictures", "OverlayRecolor",
           "PlacementAppearanceScreen", "IslandMaterials", "SkyOverlayScreen")
# Classes of the base edition that the new menu styles replace.
REMOVED = ("VanillaMenu", "VanillaUiCanvas")
LANG = "assets/bridgetap/lang/en_US.lang"
ISLANDS = "assets/bridgetap/islands/defaults"


def pick(folder, pattern):
    matches = sorted(folder.glob(pattern))
    if not matches:
        raise FileNotFoundError(f"Missing {pattern} in {folder}")
    return matches[-1]


def build(args, work):
    profile = args.oneclient / "clusters" / args.profile
    metadata = args.oneclient / "metadata"
    base = args.base or ROOT / "local" / BASE
    if not base.exists() and not args.base:
        base = profile / "mods" / BASE
    if hashlib.sha256(base.read_bytes()).hexdigest() != SHA256:
        raise ValueError("This build requires the original BridgeTap 1.10.1 TAS3 OneClient JAR.")
    javac = args.java_home / "bin/javac.exe" if args.java_home else pick(metadata / "java", "**/bin/javac.exe")
    client = pick(profile / ".fabric/remappedJars", "minecraft-1.8.9-*/client-intermediary.jar")
    lwjgl = pick(metadata / "libraries", "**/lwjgl-2.*.jar")
    gson = pick(metadata / "libraries", "com/google/code/gson/gson/2.8.0/gson-2.8.0.jar")
    deps = work / "deps"
    for pattern in ("OneConfig-1.8.9-ornithe-*.jar", "fabric-language-kotlin-*.jar"):
        mod = pick(profile / "mods", pattern)
        subprocess.run([sys.executable, INTEGRATION / "extract-deps.py", mod, deps], check=True)

    # The settings, jump tracker and formatter have local changes absent from GitHub.
    # Apply those changes only to the temporary sources for the TAS3 edition.
    files = [ROOT / "src/main/java" / PACKAGE / (name + ".java") for name in SOURCES]
    for adapter in ("OneClientConfig", "NativeHudStyles"):
        files.append(INTEGRATION / "java" / PACKAGE / "oneclient" / (adapter + ".java"))
    files.append(INTEGRATION / "tas3" / PACKAGE / "SectionBlocksScreen.java")
    for source in files:
        (work / source.name).write_text(source.read_text(encoding="utf-8"), encoding="utf-8", newline="\n")
    subprocess.run(["git", "-c", "core.autocrlf=false", "apply", "--no-index",
                    "--directory=" + work.relative_to(ROOT).as_posix(), INTEGRATION / "tas3-settings.patch"],
                   cwd=ROOT, check=True)
    classes = work / "classes"
    cp = os.pathsep.join(map(str, (base, client, lwjgl, gson, deps / "*")))
    subprocess.run([javac, "--release", "8", "-encoding", "UTF-8", "-proc:none", "-Xlint:-options",
                    "-cp", cp, "-d", classes, *sorted(work.glob("*.java"))], check=True)
    updates = {p.relative_to(classes).as_posix(): p.read_bytes() for p in classes.rglob("*.class")}
    updates["fabric.mod.json"] = (ROOT / "src/main/resources/fabric.mod.json").read_bytes()
    updates[LANG] = (ROOT / "src/main/resources" / LANG).read_bytes()
    for island in sorted((ROOT / "src/main/resources" / ISLANDS).glob("*.btisland")):
        updates[f"{ISLANDS}/{island.name}"] = island.read_bytes()
    version = json.loads(updates["fabric.mod.json"])["version"]
    built = work / "counters.jar"
    with zipfile.ZipFile(base) as original, zipfile.ZipFile(built, "w", zipfile.ZIP_DEFLATED) as result:
        for item in original.infolist():
            if item.filename.startswith(str(PACKAGE.as_posix()) + "/") and item.filename.split("/")[-1].split(".")[0].split("$")[0] in REMOVED:
                continue
            result.writestr(item, updates.pop(item.filename, original.read(item)))
        for name, data in updates.items():
            result.writestr(name, data)
    with zipfile.ZipFile(built) as jar:
        if jar.testzip() is not None or len(jar.namelist()) != len(set(jar.namelist())):
            raise ValueError("Invalid JAR entries")
    target = args.output or ROOT / "dist/tas3" / f"BridgeTap-{version}-OneClient.jar"
    target.parent.mkdir(parents=True, exist_ok=True)
    built.replace(target)
    print(target)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--oneclient", required=True, type=Path, help="OneClient data directory")
    parser.add_argument("--profile", default="1.8.9 Fabric")
    parser.add_argument("--java-home", type=Path, help="Optional JDK override (21+)")
    parser.add_argument("--base", type=Path, help="Original TAS3 JAR")
    parser.add_argument("--output", type=Path, help="Write a test JAR here instead of the release name in dist/tas3")
    options = parser.parse_args()
    (ROOT / "build").mkdir(exist_ok=True)
    with tempfile.TemporaryDirectory(prefix="tas3-", dir=ROOT / "build") as directory:
        build(options, Path(directory))
