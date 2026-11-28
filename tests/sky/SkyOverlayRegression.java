import com.bridger.momentum.SkyOverlayCreator;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class SkyOverlayRegression {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("Running SkyOverlayRegression...");

        // 1. Path detection
        check(SkyOverlayCreator.isSkyPath("assets/minecraft/optifine/sky/world0/sky1.properties", true), "OptiFine sky properties not recognized");
        check(SkyOverlayCreator.isSkyPath("assets/minecraft/mcpatcher/sky/world0/sky1.png", true), "MCPatcher sky png not recognized");
        check(SkyOverlayCreator.isSkyPath("optifine/sky/world0/cloud.png", true), "Short optifine sky path not recognized");
        check(SkyOverlayCreator.isSkyPath("assets/minecraft/textures/environment/sun.png", true), "Sun not recognized when celestials enabled");
        check(!SkyOverlayCreator.isSkyPath("assets/minecraft/textures/environment/sun.png", false), "Sun should not be recognized when celestials disabled");
        check(!SkyOverlayCreator.isSkyPath("assets/minecraft/textures/blocks/dirt.png", true), "Dirt texture false positive");
        check(!SkyOverlayCreator.isSkyPath("pack.mcmeta", true), "pack.mcmeta false positive");

        // 2. Path normalization
        check(SkyOverlayCreator.normalizeSkyPath("optifine/sky/world0/sky1.properties").equals("assets/minecraft/optifine/sky/world0/sky1.properties"), "Failed to normalize optifine sky");
        check(SkyOverlayCreator.normalizeSkyPath("textures/environment/sun.png").equals("assets/minecraft/textures/environment/sun.png"), "Failed to normalize sun path");

        // 3. Mock ZIP pack extraction
        Path tempDir = Files.createTempDirectory("bt-sky-test-");
        File mockPackZip = tempDir.resolve("TestPack.zip").toFile();
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(mockPackZip))) {
            addEntry(zos, "pack.mcmeta", "{\"pack\":{\"pack_format\":1,\"description\":\"Original\"}}");
            addEntry(zos, "pack.png", "fake-icon-bytes");
            addEntry(zos, "assets/minecraft/textures/blocks/stone.png", "stone-texture");
            addEntry(zos, "assets/minecraft/optifine/sky/world0/sky1.properties", "fade=true\nsource=./sky1.png");
            addEntry(zos, "assets/minecraft/optifine/sky/world0/sky1.png", "sky-image-data");
            addEntry(zos, "assets/minecraft/mcpatcher/sky/world0/night.png", "night-image-data");
            addEntry(zos, "assets/minecraft/textures/environment/sun.png", "sun-image-data");
        }

        SkyOverlayCreator.ScanResult scan = SkyOverlayCreator.scanPack(mockPackZip, true);
        check(scan.count == 4, "Expected 4 sky files, found: " + scan.count);
        check(scan.hasCelestials, "Expected celestials detected");

        File outDir = tempDir.resolve("resourcepacks").toFile();
        SkyOverlayCreator.CreateResult result = SkyOverlayCreator.createOverlay(mockPackZip, outDir, "Test Sky Overlay", true);
        check(result.success, "Overlay creation failed: " + result.message);
        check(result.filesCount == 4, "Expected 4 extracted files, got: " + result.filesCount);
        check(result.outputFile != null && result.outputFile.exists(), "Output zip file does not exist");
        check(result.outputFile.getParentFile().getName().equals(SkyOverlayCreator.OUTPUT_FOLDER), "Generated sky was not filed in its dedicated directory");
        byte[] originalOverlay = Files.readAllBytes(result.outputFile.toPath());
        SkyOverlayCreator.CreateResult duplicate = SkyOverlayCreator.createOverlay(mockPackZip, outDir, "Test Sky Overlay", true);
        check(duplicate.success && !duplicate.outputFile.equals(result.outputFile), "Same-name sky overwrote an existing overlay");
        check(Arrays.equals(originalOverlay, Files.readAllBytes(result.outputFile.toPath())), "Existing sky was changed");

        // Inspect output zip
        Set<String> entries = new HashSet<>();
        try (ZipFile zip = new ZipFile(result.outputFile)) {
            Enumeration<? extends ZipEntry> en = zip.entries();
            while (en.hasMoreElements()) {
                entries.add(en.nextElement().getName());
            }
        }
        check(entries.contains("pack.mcmeta"), "pack.mcmeta missing in overlay zip");
        check(entries.contains("pack.png"), "pack.png missing in overlay zip");
        check(entries.contains("assets/minecraft/optifine/sky/world0/sky1.properties"), "sky properties missing in overlay");
        check(entries.contains("assets/minecraft/optifine/sky/world0/sky1.png"), "sky texture missing in overlay");
        check(entries.contains("assets/minecraft/mcpatcher/sky/world0/night.png"), "mcpatcher sky texture missing");
        check(entries.contains("assets/minecraft/textures/environment/sun.png"), "sun texture missing in overlay");
        check(!entries.contains("assets/minecraft/textures/blocks/stone.png"), "stone block leaked into sky overlay");

        // 4. Folder pack extraction
        Path mockPackFolder = tempDir.resolve("FolderPack");
        Files.createDirectories(mockPackFolder.resolve("optifine/sky/world0"));
        Files.write(mockPackFolder.resolve("optifine/sky/world0/day.png"), "day-sky".getBytes(StandardCharsets.UTF_8));
        Files.createDirectories(mockPackFolder.resolve("textures/blocks"));
        Files.write(mockPackFolder.resolve("textures/blocks/grass.png"), "grass".getBytes(StandardCharsets.UTF_8));

        SkyOverlayCreator.CreateResult folderRes = SkyOverlayCreator.createOverlay(mockPackFolder.toFile(), outDir, "Folder Sky", true);
        check(folderRes.success, "Folder overlay creation failed: " + folderRes.message);
        check(folderRes.filesCount == 1, "Expected 1 file from folder pack, got: " + folderRes.filesCount);

        try (ZipFile zip = new ZipFile(folderRes.outputFile)) {
            check(zip.getEntry("assets/minecraft/optifine/sky/world0/day.png") != null, "Folder pack sky was not normalized to assets/minecraft/");
            check(zip.getEntry("assets/minecraft/textures/blocks/grass.png") == null, "Grass leaked into overlay");
        }

        // 5. Empty sky pack behavior
        Path emptyPackFolder = tempDir.resolve("EmptyPack");
        Files.createDirectories(emptyPackFolder.resolve("textures/blocks"));
        Files.write(emptyPackFolder.resolve("textures/blocks/glass.png"), "glass".getBytes(StandardCharsets.UTF_8));
        SkyOverlayCreator.CreateResult emptyRes = SkyOverlayCreator.createOverlay(emptyPackFolder.toFile(), outDir, "Empty Sky", true);
        check(!emptyRes.success, "Empty pack should report failure");

        // 6. Subfolder resource pack detection
        Path subfolderRoot = tempDir.resolve("SubfolderRoot");
        Files.createDirectories(subfolderRoot.resolve("PvP/Bedwars"));
        Files.createDirectories(subfolderRoot.resolve("ExtractedPack/assets"));
        Files.write(subfolderRoot.resolve("ExtractedPack/pack.mcmeta"), "{}".getBytes(StandardCharsets.UTF_8));
        Files.write(subfolderRoot.resolve("root.zip"), "mock-zip".getBytes(StandardCharsets.UTF_8));
        Files.write(subfolderRoot.resolve("PvP/pack1.zip"), "mock-zip-1".getBytes(StandardCharsets.UTF_8));
        Files.write(subfolderRoot.resolve("PvP/Bedwars/pack2.zip"), "mock-zip-2".getBytes(StandardCharsets.UTF_8));
        Files.write(subfolderRoot.resolve("PvP/readme.txt"), "text-file".getBytes(StandardCharsets.UTF_8));

        List<File> discovered = new ArrayList<>();
        SkyOverlayCreator.findPacksRecursively(subfolderRoot.toFile(), discovered, 0);
        check(discovered.size() == 4, "Expected 4 packs discovered in subfolders, found: " + discovered.size());
        Set<String> names = new HashSet<>();
        for (File f : discovered) names.add(f.getName());
        check(names.contains("root.zip"), "root.zip missing");
        check(names.contains("pack1.zip"), "pack1.zip missing");
        check(names.contains("pack2.zip"), "pack2.zip missing");
        check(names.contains("ExtractedPack"), "ExtractedPack folder missing");
        check(!names.contains("readme.txt"), "readme.txt should not be treated as a pack");

        // 7. Structured folder tree and prefix tests
        SkyOverlayCreator.FolderNode tree = SkyOverlayCreator.buildFolderTree(subfolderRoot.toFile(), Collections.emptySet());
        check(tree.totalPacks == 4, "Expected tree total packs to be 4, got: " + tree.totalPacks);
        check(tree.packs.size() == 2, "Expected 2 root packs (root.zip and ExtractedPack), got: " + tree.packs.size());
        check(tree.subfolders.size() == 1, "Expected 1 root subfolder (PvP), got: " + tree.subfolders.size());
        SkyOverlayCreator.FolderNode pvp = SkyOverlayCreator.findNode(tree, "PvP");
        check(pvp != null && pvp.name.equals("PvP"), "PvP folder node not found");
        check(pvp.packs.size() == 1 && pvp.packs.get(0).displayName.equals("pack1.zip"), "pack1.zip in PvP not found");
        check(pvp.subfolders.size() == 1, "Expected 1 subfolder under PvP (Bedwars)");

        SkyOverlayCreator.FolderNode bedwars = SkyOverlayCreator.findNode(tree, "PvP/Bedwars");
        check(bedwars != null && bedwars.name.equals("Bedwars"), "Bedwars folder node not found");
        check(bedwars.packs.size() == 1 && bedwars.packs.get(0).displayName.equals("pack2.zip"), "pack2.zip in Bedwars not found");

        check(SkyOverlayCreator.getFolderPrefix(subfolderRoot.toFile(), subfolderRoot.resolve("PvP/Bedwars/pack2.zip").toFile()).equals("PvP/Bedwars"), "Prefix should be PvP/Bedwars");
        check(SkyOverlayCreator.getFolderPrefix(subfolderRoot.toFile(), subfolderRoot.resolve("root.zip").toFile()) == null, "Root pack should not have a folder prefix");

        // Clean up temp files
        try {
            Files.walk(tempDir)
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        } catch (Exception ignored) {}

        System.out.println("PASS: SkyOverlayRegression - Custom sky detection, folder/zip extraction, normalization, overlay creation, recursive subfolder pack discovery and structured folder hierarchy verified.");
    }

    private static void addEntry(ZipOutputStream zos, String name, String content) throws IOException {
        zos.putNextEntry(new ZipEntry(name));
        zos.write(content.getBytes(StandardCharsets.UTF_8));
        zos.closeEntry();
    }
}
