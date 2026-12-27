import com.bridger.momentum.*;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import org.polyfrost.oneconfig.api.hud.v1.OneConfigHudWrapper;

public final class OneClientIntegrationRegression {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static OneConfigHudWrapper wrapper(int type, Method bridge) {
        Class<?> api = OneConfigHudWrapper.class;
        return (OneConfigHudWrapper) Proxy.newProxyInstance(api.getClassLoader(), new Class<?>[]{api},
                (self, method, args) -> bridge.invoke(null, type, self, method, args));
    }

    public static void main(String[] args) throws Exception {
        Method bridge = OneClientIntegration.class.getDeclaredMethod("invoke", int.class, Object.class, Method.class, Object[].class);
        bridge.setAccessible(true);
        OneConfigHudWrapper[] huds = new OneConfigHudWrapper[HudLayout.COUNT];
        check(huds.length == 4, "Expected four OneConfig HUDs");
        for (int i = 0; i < huds.length; i++) {
            OneConfigHudWrapper hud = huds[i] = wrapper(i, bridge);
            check(hud.getId().equals("bridgetap-" + i), "Changed HUD ID");
            check(hud.getModId().equals("bridgetap-oneconfig.json"), "Wrong provider");
            check(hud.getResizeAxes() != null && hud.getSupportsScale(), "Missing resize policy");
            hud.setX(100 + i);
            hud.setY(60 + i);
            hud.setScale(1 + i * .25f);
            hud.setHidden(true);
            check(hud.getHidden(), "HUD visibility mismatch");
            hud.setHidden(false);
            OneClientIntegration.recordSize(i, 100 + i, 50 + i);
        }

        OneConfigHudWrapper coords = huds[0], counters = huds[3];
        check(coords.getName().equals("Bridge coordinates") && counters.getName().equals("4B & Speed Tap counters"),
                "Mislabelled editor entries");
        counters.onDragStart();
        counters.setX(327);
        counters.setY(14);
        counters.setScale(.75f);
        counters.onDragEnd();
        BridgeConfig.counterHudX = BridgeConfig.counterHudY = 0;
        BridgeConfig.counterHudScale = 1;
        BridgeConfig.load();
        check(counters.getX() == 327 && counters.getY() == 14 && counters.getScale() == .75f,
                "Drag not saved to the counter layout");
        check(counters.getScaledWidth() == 103 * .75f && counters.getScaledHeight() == 53 * .75f,
                "Counter bounds mismatch");
        for (int i = 0; i < 3; i++) {
            OneConfigHudWrapper hud = huds[i];
            check(hud.getX() == 100 + i && hud.getY() == 60 + i && hud.getScale() == 1 + i * .25f,
                    "Counter drag changed HUD " + i);
            check(hud.getScaledWidth() == (100 + i) * hud.getScale(), "Bounds mismatch");
        }
        check(!coords.getHidden() && !counters.getHidden(), "Cannot display both live HUDs");
        counters.setHidden(true);
        check(!coords.getHidden() && counters.getHidden(), "Counters also hid coordinates");
        counters.setHidden(false);
        coords.setHidden(true);
        coords.setX(57);
        coords.setY(104);
        coords.setScale(2);
        check(coords.getHidden() && !counters.getHidden() && counters.getX() == 327
                && counters.getY() == 14 && counters.getScale() == .75f, "Coordinates changed counters");
        System.out.println("PASS: four OneConfig HUDs, concurrent visibility, independent drag, scale, bounds and persistence");
    }
}
