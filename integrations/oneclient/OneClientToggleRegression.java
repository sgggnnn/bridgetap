import com.bridger.momentum.oneclient.OneClientConfig;
import org.polyfrost.oneconfig.api.config.v1.annotations.MasterToggle;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;
public final class OneClientToggleRegression {
 public static void main(String[] args)throws Exception{
  java.lang.reflect.Field field=OneClientConfig.class.getField("modEnabled");
  if(field.getType()!=boolean.class||field.getAnnotation(MasterToggle.class)==null||field.getAnnotation(Switch.class)==null)throw new AssertionError("Missing native OneClient master card switch");
  if(!field.getAnnotation(Switch.class).title().equals("Enable BridgeTap"))throw new AssertionError("Master switch label");
  java.lang.reflect.Field counters=OneClientConfig.class.getField("showJumpCounters");
  Switch setting=counters.getAnnotation(Switch.class);
  if(counters.getType()!=boolean.class||setting==null||!"HUD".equals(setting.category())||!"4B & Speed Tap counters".equals(setting.title()))
   throw new AssertionError("Missing native 4B and Speed Tap switch");
  java.lang.reflect.Field labels=OneClientConfig.class.getField("showCounterLabels");
  Switch labelSwitch=labels.getAnnotation(Switch.class);
  if(labels.getType()!=boolean.class||labelSwitch==null||!"HUD".equals(labelSwitch.category())||!"Show counter labels".equals(labelSwitch.title()))
   throw new AssertionError("Missing native counter labels switch");
  java.lang.reflect.Field sync=OneClientConfig.class.getDeclaredField("SYNC_FIELDS");
  sync.setAccessible(true);
  for(String name:new String[]{"jumpAnglePreviousTick","showYawLabel","replayJumpPressOnly","scrollLabels","angleOnFlatOnly"}){
   java.lang.reflect.Field hudField=OneClientConfig.class.getField(name);
   Switch option=hudField.getAnnotation(Switch.class);
   if(hudField.getType()!=boolean.class||option==null||!"HUD".equals(option.category())||
      !java.util.Arrays.asList((String[])sync.get(null)).contains(name))
    throw new AssertionError("Missing native HUD switch or callback: "+name);
  }
  java.lang.reflect.Field limit=OneClientConfig.class.getField("maxLabels");
  org.polyfrost.oneconfig.api.config.v1.annotations.Number range=limit.getAnnotation(org.polyfrost.oneconfig.api.config.v1.annotations.Number.class);
  if(limit.getType()!=int.class||range==null||!"HUD".equals(range.category())||range.min()!=1||range.max()!=50||
     !java.util.Arrays.asList((String[])sync.get(null)).contains("maxLabels"))
   throw new AssertionError("Missing native label limit or callback");
  System.out.println("PASS: native OneConfig switches for the mod, counters, label scrolling, jump angles and replay Space presses");
 }
}
