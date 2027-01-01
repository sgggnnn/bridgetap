package com.bridger.momentum;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_97866173;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_69136080;

import java.util.List;
import java.util.Locale;
import org.lwjgl.opengl.GL11;

public class BridgeHUD {
    private static long hudEpoch,preparedEpoch=-1;
    private static C_23014920 preparedFont;
    private static HudFrame preparedHud;
    private static final class HudFrame {
        final String header;
        final List<String> lines;
        final int width, height, lineHeight;
        final JumpCounterOverlay counters;

        HudFrame(String header, List<String> lines, int width, int height, int lineHeight, JumpCounterOverlay counters) {
            this.header = header;
            this.lines = lines;
            this.width = width;
            this.height = height;
            this.lineHeight = lineHeight;
            this.counters = counters;
        }
    }
    private static HudFrame cachedHud(C_23014920 fr){
        if(preparedEpoch!=hudEpoch||preparedFont!=fr){
            preparedHud=prepareHud(fr);
            preparedEpoch=hudEpoch;
            preparedFont=fr;
        }
        return preparedHud;
    }
    private static HudFrame prepareHud(C_23014920 fr){
        if(BridgeTracker.awaitingPlacement())return null;
        List<JumpEntry> entries = BridgeTracker.getEntries();
        if (entries.isEmpty() && !BridgeTracker.isBridging()) {
            return null;
        }

        BridgeTracker.RunStatus status = BridgeTracker.getStatus();
        boolean failed = status == BridgeTracker.RunStatus.FAILED;
        // Both overlays use the same confirmed snapshot, even when coordinates go to chat.
        JumpCounterOverlay counters = BridgeConfig.showJumpCounters && FailureDisplay.header(failed)
                ? JumpCounterOverlay.from(entries) : null;
        if (!BridgeConfig.enabled || BridgeConfig.chatOutput)
            return counters == null ? null : new HudFrame("", java.util.Collections.emptyList(), 0, 0, 0, counters);

        // Header string based on status
        double time = BridgeTracker.getCurrentBridgeTime();
        int jumpCount = BridgeTracker.getJumpCount();
        String axis = BridgeTracker.getCurrentAxis();
        String displayMode = BridgeConfig.displayMode;

        String header;
        if (displayMode.equals("TIME")) {
            String color = status == BridgeTracker.RunStatus.SUCCESS ? "\u00a7a" : status == BridgeTracker.RunStatus.FAILED ? "\u00a7c" : "\u00a7e";
            header = color + String.format(Locale.US, "Time: %.2fs", time);
        } else if (displayMode.equals("COORDS") || displayMode.equals("COORDS_ONLY") || displayMode.equals("LAST_TURN") || displayMode.equals("TICKS")) {
            header = "";
        } else if (status == BridgeTracker.RunStatus.SUCCESS) {
            header = String.format(Locale.US, "\u00a7aSuccess %.2fs %d jumps, axis: %s", time, jumpCount, axis);
        } else if (status == BridgeTracker.RunStatus.FAILED) {
            header = String.format(Locale.US, "\u00a7cFailed %.2fs %d jumps, axis: %s", time, jumpCount, axis);
        } else {
            header = String.format(Locale.US, "\u00a7eBridging %.2fs %d jumps, axis: %s", time, jumpCount, axis);
        }

        if(!FailureDisplay.header(failed))header="";
        List<String> displayLines = new java.util.ArrayList<>();
        if (!displayMode.equals("TIME")||FailureDisplay.onlyTaps(failed)) displayLines.addAll(EntryFormatter.runLines(entries,failed,true));
        if (header.isEmpty() && displayLines.isEmpty())
            return counters == null ? null : new HudFrame(header, displayLines, 0, 0, 0, counters);

        // Calculate box dimensions
        int maxWidth = header.isEmpty() ? 0 : fr.m_09235706(header);
        for (String line : displayLines) {
            int w = HudText.width(fr,line);
            if (w > maxWidth) maxWidth = w;
        }

        int padding = 4;
        int lineHeight = fr.f_30706543 + 2; // 11px per line
        int lineCount = displayLines.size() + (header.isEmpty() ? 0 : 1);
        int totalHeight = lineHeight * lineCount + padding;
        int totalWidth = maxWidth + padding * 2;

        if(!header.isEmpty())header=OverlayStyle.styled(0,OverlayStyle.color(7)+HudText.unformatted(header));
        for(int i=0;i<displayLines.size();i++)displayLines.set(i,OverlayStyle.styled(0,displayLines.get(i)));
        return new HudFrame(header,displayLines,totalWidth,totalHeight,lineHeight,counters);
    }

    private static C_23708450 settingsKey;
    private static C_23708450 layoutKey;
    private static C_23708450 clipKey,profileKey,islandKey;
    private static boolean keyBindingRegistered = false;
    private static long nextCleanup;

    public static void onClientTick() {
        hudEpoch++;
        Minecraft mc = Minecraft.m_20213497();
        if (mc == null || mc.f_58088711 == null) return;
        OneClientIntegration.tick();
        BridgeRuntime.tick();if(!BridgeConfig.modEnabled)return;
        UpdateManager.tick(mc);
        ClientNotificationBridge.tick();
        IslandReplacement.refreshTerrain();
        PlacementAppearance.tick();
        AttemptRandomizer.tick(mc);
        ServerPresets.tick();
        ReplayVideoExport.tick();
        long now=System.currentTimeMillis();if(now>=nextCleanup){nextCleanup=now+60000;ReplayStorage.cleanup(BridgeTracker.history(),now);}

        registerKeys(mc);
        if(!keyBindingRegistered)return;

        // Consume the press even with a screen open; never trigger the UI while typing in chat.
        boolean pressed = settingsKey.m_37810647();
        boolean layoutPressed = layoutKey.m_37810647();
        boolean clipPressed = clipKey.m_37810647();
        boolean profilePressed=profileKey.m_37810647();
        boolean islandPressed=islandKey.m_37810647();
        ClipCapture.tick();
        if (mc.f_70816363 == null) {
            if(profilePressed&&mc.f_28396371!=null)KeybindProfilesScreen.cycle();
            if(islandPressed&&mc.f_28396371!=null)mc.f_28396371.m_83523863(new C_69136080("\u00a7b[BridgeTap] \u00a7f"+IslandToggle.local().press()));
            if(clipPressed)ClipCapture.save();
            if (layoutPressed && ReplaySession.active()) mc.m_52715402(new BridgeLayoutScreen(null));
            else if (pressed) openSettings();
        }
    }

    public static synchronized void registerKeys(Minecraft mc){
        if(mc==null||mc.f_58088711==null||mc.f_25803373==null)return;
        if (!keyBindingRegistered) {
            C_23708450[] keys=BridgeKeyBindings.register(mc.f_58088711,mc.f_25803373.toPath().resolve("options.txt"));
            settingsKey=keys[0];layoutKey=keys[1];clipKey=keys[2];profileKey=keys[3];islandKey=keys[4];keyBindingRegistered=true;
        }
    }

    public static void openSettings() {
        Minecraft mc = Minecraft.m_20213497();
        if (mc != null && mc.f_28396371 != null) mc.m_52715402(ReplayFolderScreen.home());
    }

    public static void render(C_97866173 gui) {
        if(!BridgeConfig.modEnabled)return;
        Minecraft mc = Minecraft.m_20213497();
        if(OneClientIntegration.editing()){OneClientIntegration.renderEditor();return;}
        if (mc != null && mc.f_70816363 instanceof BridgeLayoutScreen) return;
        if (ReplaySession.active()) { ReplaySession.renderHud(); return; }
        if (mc == null || mc.f_28396371 == null || mc.f_26407825 == null) return;
        LiveInputOverlay.render(mc);
        boolean debug = mc.f_58088711 != null && mc.f_58088711.f_63869242;
        boolean coordinates = BridgeConfig.shouldShowHud(debug) && !BridgeConfig.chatOutput;
        boolean counters = BridgeConfig.shouldShowCounters(debug);
        if (!coordinates && !counters) return;

        C_23014920 fr = mc.f_21497584;
        if (fr == null) return;

        HudFrame frame=cachedHud(fr);if(frame==null)return;
        C_43718703 window = new C_43718703(mc);
        if (coordinates && frame.width > 0) drawCoordinates(fr, frame, window);
        if (counters && frame.counters != null) {
            UiCanvas canvas = new MinecraftUiCanvas(fr, HudLayout.COUNTERS);
            frame.counters.render(canvas, window.m_39119333(), window.m_16103615());
        }
    }

    private static void drawCoordinates(C_23014920 fr, HudFrame frame, C_43718703 window) {
        String header=frame.header;List<String> displayLines=frame.lines;int totalWidth=frame.width,totalHeight=frame.height,lineHeight=frame.lineHeight,padding=4;

        float scale = (float)Math.min(BridgeConfig.hudScale,Math.min((window.m_39119333()-8.0)/totalWidth,(window.m_16103615()-8.0)/totalHeight));
        int x = OverlayPlacement.clamp(BridgeConfig.hudX,(int)Math.ceil(totalWidth*scale),window.m_39119333());
        int y = OverlayPlacement.clamp(BridgeConfig.hudY,(int)Math.ceil(totalHeight*scale),window.m_16103615());

        OneClientIntegration.recordSize(0,totalWidth,totalHeight);
        // Anchor at the configured position, then scale the complete HUD layout.
        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y, 0.0F);
        GL11.glScalef(scale, scale, 1.0F);

        // Render background box and border
        C_37925375.m_55305366(); // GlStateManager.enableBlend()

        if (BridgeConfig.backgroundEnabled) {
            C_29058632.m_57734177(0, 0, totalWidth, totalHeight, OverlayStyle.background(0));
            int borderColor = OverlayStyle.part(9);
            C_29058632.m_57734177(0, 0, totalWidth, 1, borderColor);
            C_29058632.m_57734177(0, totalHeight - 1, totalWidth, totalHeight, borderColor);
            C_29058632.m_57734177(0, 0, 1, totalHeight, borderColor);
            C_29058632.m_57734177(totalWidth - 1, 0, totalWidth, totalHeight, borderColor);
        }

        // Draw header
        int textX = padding;
        int textY = padding;
        if (!header.isEmpty()) {
            HudText.drawStyled(0,fr,header, textX, textY, 0xFFFFFF);
            textY += lineHeight;
        }

        for (String line : displayLines) {
            HudText.drawStyled(0,fr,line, textX, textY, 0xFFFFFF);
            textY += lineHeight;
        }

        C_37925375.m_23590488(); // GlStateManager.disableBlend()
        GL11.glPopMatrix();
    }

}
