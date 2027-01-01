package com.bridger.momentum;

import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.function.*;

/** The tools listed on the left of every Islands & blocks menu. BridgeScreen draws the list. */
final class BlockTools {
    static final class Tool{
        final String id,title;final Supplier<String> state;final Supplier<BufferedImage> icon;final Function<BridgeScreen,BridgeScreen> menu;
        Tool(String id,String title,Supplier<String> state,Supplier<BufferedImage> icon,Function<BridgeScreen,BridgeScreen> menu){this.id=id;this.title=title;this.state=state;this.icon=icon;this.menu=menu;}
    }
    /** Column width in bar units. */
    static final int WIDTH=190;
    static final List<Tool> ALL=new ArrayList<>();
    static{
        ALL.add(new Tool("islands","Islands",BlockTools::island,BlockTools::islandIcon,home->home));
        ALL.add(new Tool("presets","Presets",BlockTools::presets,BlockTools::presetIcon,IslandPresetsScreen::new));
        ALL.add(new Tool("blocks","Placed blocks",BlockTools::placed,()->BlockIcons.icon(PlacementAppearance.enabled()?BlockList.find(PlacementAppearance.block(),PlacementAppearance.metadata()):BlockList.find("minecraft:sandstone",2)),PlacementAppearanceScreen::new));
        ALL.add(new Tool("sky","Sky",()->"Recolor a pack",BlockTools::sky,SkyOverlayScreen::new));
        ALL.add(new Tool("sandstone","Sandstone",()->"Recolor a pack",()->BlockIcons.icon(BlockList.find("minecraft:red_sandstone",2)),home->new SkyOverlayScreen(home,true)));
    }
    /** Tool a menu belongs to, or "" for a menu without the list. */
    static String of(BridgeScreen screen){
        switch(screen.getClass().getSimpleName()){
            case "IslandScreen":case "IslandMaterialsScreen":return "islands";
            case "IslandPresetsScreen":case "IslandPresetImportScreen":return "presets";
            case "PlacementAppearanceScreen":return "blocks";
            case "SectionBlocksScreen":return "sections";
            case "SkyOverlayScreen":return sandstone(screen)?"sandstone":"sky";
            default:return "";
        }
    }
    /** True for a menu opened from the one its tool shows. */
    static boolean nested(BridgeScreen screen){String name=screen.getClass().getSimpleName();return name.equals("IslandMaterialsScreen")||name.equals("IslandPresetImportScreen");}
    /** The same class makes both overlays, and the OneClient edition ships its own build of it. */
    private static java.lang.reflect.Field kind;
    private static boolean sandstone(BridgeScreen screen){try{if(kind==null){kind=SkyOverlayScreen.class.getDeclaredField("sandstone");kind.setAccessible(true);}return kind.getBoolean(screen);}catch(ReflectiveOperationException ex){return false;}}

    private static String island(){return IslandOverlay.enabled()&&IslandOverlay.activeTemplate()!=null?IslandOverlay.activeTemplate().name+" placed":"Nothing placed";}
    private static BufferedImage islandIcon(){
        IslandTemplate active=IslandOverlay.enabled()?IslandOverlay.activeTemplate():null;
        return active==null?BlockIcons.icon(BlockList.find("minecraft:grass",0)):IslandImages.island("active:"+System.identityHashCode(active)+":"+active.name,()->active);
    }
    private static String placed(){return AttemptRandomizer.blocks()?"Random block":PlacementAppearance.enabled()?BlockList.find(PlacementAppearance.block(),PlacementAppearance.metadata()).name:"Normal blocks";}
    /** The preset folder is read again only after it changed. */
    private static final Path PRESETS=Paths.get("config","bridgetap","island-presets");
    private static long presetsRead=-1,presetsChecked;private static int presetCount;private static IslandPresets.Preset presetFirst;
    private static void readPresets(){
        long now=System.nanoTime();if(presetsChecked!=0&&now-presetsChecked<500000000L)return;presetsChecked=now;
        try{long changed=Files.isDirectory(PRESETS)?Files.getLastModifiedTime(PRESETS).toMillis():0;if(changed==presetsRead)return;presetsRead=changed;List<IslandPresets.Preset> list=changed==0?Collections.<IslandPresets.Preset>emptyList():IslandPresets.local().list();presetCount=list.size();presetFirst=list.isEmpty()?null:list.get(0);}
        catch(Exception ex){presetCount=0;presetFirst=null;}
    }
    private static String presets(){readPresets();return presetCount==0?"No saved layout":presetCount==1?"1 saved layout":presetCount+" saved layouts";}
    private static BufferedImage presetIcon(){readPresets();IslandPresets.Preset first=presetFirst;return first==null?BlockIcons.icon(BlockList.find("minecraft:planks",0)):IslandImages.island("preset:"+first.id,first::template);}

    private static BufferedImage sky;
    private static BufferedImage sky(){
        if(sky!=null)return sky;int size=56;BufferedImage image=new BufferedImage(size,size,BufferedImage.TYPE_INT_ARGB);int[] colors={0xFF261E54,0xFFD66876,0xFFFFBE78};
        for(int y=0;y<size;y++){double t=y/(double)(size-1)*2;int color=0xFF000000|UiTheme.blend(colors[t<1?0:1],colors[t<1?1:2],t<1?t:t-1);for(int x=0;x<size;x++)image.setRGB(x,y,color);}
        int[][] clouds={{6,28,18},{12,24,10},{32,34,16},{36,38,16},{2,44,12},{24,47,12}};for(int[] c:clouds)for(int y=c[1];y<c[1]+4;y++)for(int x=c[0];x<Math.min(size,c[0]+c[2]);x++)image.setRGB(x,y,0xFF000000|UiTheme.blend(image.getRGB(x,y),0xFFFFD6C8,.5));
        return sky=image;
    }
    private BlockTools(){}
}
