package com.bridger.momentum.mixin;
import com.bridger.momentum.*;
import net.minecraft.unmapped.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(C_03140863.class)
public final class ReplayExportHandMixin {
 // Vanilla reads hideGUI in renderHand(FI)V. OptiFine turns that method into a
 // delegate of its own renderHand(FIZZZ)V overload (unmapped OptiFine name, kept
 // as-is under Forge), so the read moves there; "renderHand*" matches every
 // such overload whatever its descriptor. Lunar/ReplayMod can also replace this
 // read. require=0: when no target survives, keep the host's hand rendering and
 // never abort startup (BridgeTap 1.9.0 crashed with OptiFine M5 here).
 @Redirect(method={"m_38540407","renderHand*"},at=@At(value="FIELD",target="Lnet/minecraft/unmapped/C_76792751;f_06955029:Z",opcode=180),require=0)
 private boolean bridgetap$exportHand(C_76792751 settings){return ReplayVideoPresentation.hideHand(settings.f_06955029,ReplayVideoExport.active()&&ReplaySession.rendering(),ReplaySession.povLocked());}
}
