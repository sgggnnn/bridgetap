package com.bridger.momentum;

import java.io.File;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_80955943;
import net.minecraft.unmapped.C_85740840;

/** Takes the sky or the sandstone of an installed pack, recolors it and saves it as a small pack of its own. */
public final class SkyOverlayScreen extends BlockScreen {
    private final C_85740840 parent;
    private final boolean sandstone;
    private static final java.util.concurrent.ExecutorService PACK_INDEX=java.util.concurrent.Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"BridgeTap overlay sources");t.setDaemon(true);return t;});
    private java.util.concurrent.CompletableFuture<Map<File,Integer>> compatibleWork;
    private final Map<File,Integer> compatible=new HashMap<>();
    private boolean sourcesReady;
    private void finishSources(){
        if(compatibleWork==null||!compatibleWork.isDone())return;
        try{compatible.clear();compatible.putAll(compatibleWork.join());sourcesReady=true;
            if(selectedPack==null||!compatible.containsKey(selectedPack.file)){
                selectedPack=null;preview=null;previewGeneration++;scan=null;
                for(SkyOverlayCreator.PackEntry p:allPacks)if(compatible.containsKey(p.file)){selectPack(p);break;}
                if(selectedPack==null)previewStatus="No compatible "+(sandstone?"sandstone":"sky")+" packs found. Add one to resourcepacks and refresh.";
            }
            updateFolderView();
        }catch(RuntimeException ex){previewStatus="Could not index packs. Refresh to try again.";}finally{compatibleWork=null;}
    }
    private boolean supported(SkyOverlayCreator.PackEntry pack){return sourcesReady&&compatible.containsKey(pack.file);}

    private static final java.util.concurrent.ExecutorService PREVIEWS=java.util.concurrent.Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"BridgeTap overlay previews");t.setDaemon(true);return t;});
    private boolean recolorEnabled;private int recolorColor=0x8B5CF6;private String colorHex="8B5CF6";private int previewLayer,previewGeneration,loadingGeneration;private long previewChanged;
    private OverlayRecolor.Preview preview;private String previewStatus="Select a source pack to preview its textures.";
    private java.util.concurrent.CompletableFuture<OverlayRecolor.Preview> previewWork;
    private OverlayRecolor.Selection selection;private String selectionPath;
    private OverlayRecolor.Settings recolor(){OverlayRecolor.Settings settings=recolorEnabled?OverlayRecolor.Settings.color(recolorColor):OverlayRecolor.Settings.original();return selectionPath==null?settings:settings.selected(selectionPath,selection);}

    private void previewChanged(){previewGeneration++;previewChanged=System.nanoTime();previewStatus="Updating preview...";}
    private void updatePreview(){
        if(previewWork!=null&&previewWork.isDone()){
            try{OverlayRecolor.Preview ready=previewWork.join();if(loadingGeneration==previewGeneration){preview=ready;previewStatus="";}}
            catch(RuntimeException failure){if(loadingGeneration==previewGeneration){preview=null;Throwable cause=failure;while(cause.getCause()!=null)cause=cause.getCause();previewStatus=cause instanceof java.io.IOException?cause.getMessage():"Could not load this texture preview. Try another layer.";}}
            previewWork=null;
        }
        if(selectedPack!=null&&previewWork==null&&loadingGeneration!=previewGeneration&&System.nanoTime()-previewChanged>120000000L){
            loadingGeneration=previewGeneration;final java.io.File source=selectedPack.file;final boolean red=includeCelestials;final int layer=previewLayer;final OverlayRecolor.Settings settings=recolor();
            final OverlayRecolor.Preview cached=preview!=null&&Math.floorMod(layer,preview.total)==preview.index?preview:null;
            previewWork=java.util.concurrent.CompletableFuture.supplyAsync(()->{try{return cached==null?OverlayRecolor.preview(source,sandstone,red,layer,settings):OverlayRecolor.recolor(cached,settings);}catch(java.io.IOException ex){throw new java.util.concurrent.CompletionException(ex);}},PREVIEWS);
        }
    }
    // ---- Pictures of the panel, rebuilt when the preview changes ----
    private OverlayRecolor.Preview pictured;private java.awt.image.BufferedImage before,after,texture;private java.util.concurrent.CompletableFuture<java.awt.image.BufferedImage> blocksWork;
    private File shownFile;
    private void pictures(int w,int h){
        if(blocksWork!=null&&blocksWork.isDone()){try{after=blocksWork.join();}catch(RuntimeException unreadable){after=null;}blocksWork=null;}
        if(preview==pictured||preview==null||blocksWork!=null)return;pictured=preview;int radius=Math.min(5,UiTheme.radius());
        if(!sandstone){before=PackPictures.framed(PackPictures.sky(preview.original),w,h,radius);after=PackPictures.framed(PackPictures.sky(preview.colored),w,h,radius);return;}
        texture=PackPictures.framed(preview.colored,44,44,0);final File file=selectedPack.file;final OverlayRecolor.Settings settings=recolor();if(!file.equals(shownFile)){shownFile=file;after=null;}
        blocksWork=java.util.concurrent.CompletableFuture.supplyAsync(()->{try{return PackPictures.blocks(file,settings);}catch(java.io.IOException ex){throw new java.util.concurrent.CompletionException(ex);}},PREVIEWS);
    }
    private final List<SkyOverlayCreator.PackEntry> allPacks = new ArrayList<>();
    private final List<SkyOverlayCreator.PackEntry> filteredPacks = new ArrayList<>();
    /** Top folder shown in the list, or "" for all. */
    private static final String[] FOLDER={"",""};
    private final List<String> folders=new ArrayList<>();
    private SkyOverlayCreator.PackEntry selectedPack;
    private String search = "";
    private String overlayName = "";
    private boolean includeCelestials = true;
    private volatile boolean creating = false;
    private volatile int selectedSkyCount = -1;
    private static final int COLUMNS=3,CARD=158,GAP=5;
    private int first;private boolean dragging,activate;
    private String message = "";
    private boolean failed;
    private java.util.concurrent.CompletableFuture<SkyOverlayCreator.CreateResult> creation;
    private java.util.concurrent.CompletableFuture<Integer> scan;

    public SkyOverlayScreen(C_85740840 parent) {
        this(parent, false);
    }

    public SkyOverlayScreen(C_85740840 parent, boolean sandstone) {
        this.parent = parent;
        this.sandstone = sandstone;
        reloadPacks();
    }

    private String outputFolder() { return sandstone ? SandstoneOverlayCreator.OUTPUT_FOLDER : SkyOverlayCreator.OUTPUT_FOLDER; }

    private void reloadPacks() {
        allPacks.clear();
        Minecraft mc = Minecraft.m_20213497();
        if (mc != null) {
            allPacks.addAll(SkyOverlayCreator.listAvailablePacks(mc));
        }
        sourcesReady=false;final List<SkyOverlayCreator.PackEntry> candidates=new ArrayList<>(allPacks);
        compatibleWork=java.util.concurrent.CompletableFuture.supplyAsync(()->{
            Map<File,Integer> found=new HashMap<>();
            for(SkyOverlayCreator.PackEntry p:candidates)try{int count=OverlayRecolor.textures(p.file,sandstone,true).size();if(count>0)found.put(p.file,count);}catch(java.io.IOException|RuntimeException ignored){}
            return found;
        },PACK_INDEX);
        updateFolderView();
    }

    private void selectPack(SkyOverlayCreator.PackEntry pack) {
        if(selectedPack==null||pack==null||!selectedPack.file.equals(pack.file)){selection=null;selectionPath=null;}
        this.selectedPack = pack;
        preview=null;previewLayer=0;previewChanged();
        selectedSkyCount = -1;
        if (pack != null) {
            String name=plain(pack.displayName);this.overlayName=(name.length()>46?name.substring(0,46).trim():name)+(sandstone?" [Sandstone]":" [Sky]");
            final boolean red = includeCelestials;
            scan = java.util.concurrent.CompletableFuture.supplyAsync(() -> {
                try { return sandstone ? SandstoneOverlayCreator.scan(pack.file, red) : pack.skyCount(); }
                catch (Exception ex) { throw new java.util.concurrent.CompletionException(ex); }
            }, ReplaySharing.WORKER);

        }
    }

    private void finishScan() {
        if(scan==null||!scan.isDone())return;
        try {selectedSkyCount=scan.join();if(selectedSkyCount<1)say("No supported textures found in this pack.",true);}
        catch(RuntimeException ex){selectedSkyCount=0;say("This pack cannot be read: its textures are damaged or too large.",true);}
        finally{scan=null;}
    }
    private void say(String text,boolean error){message=text;failed=error;}
    private static String top(SkyOverlayCreator.PackEntry pack){int cut=pack.folderCategory.indexOf('/');return cut<0?pack.folderCategory:pack.folderCategory.substring(0,cut);}
    private void updateFolderView() {
        filteredPacks.clear();folders.clear();String q=search.trim().toLowerCase(Locale.ROOT);int kind=sandstone?1:0;
        for(SkyOverlayCreator.PackEntry p:allPacks)if(supported(p)&&!top(p).isEmpty()&&!folders.contains(top(p)))folders.add(top(p));folders.sort(String.CASE_INSENSITIVE_ORDER);if(sourcesReady&&!folders.contains(FOLDER[kind]))FOLDER[kind]="";
        for(SkyOverlayCreator.PackEntry p:allPacks)if(supported(p)&&(q.isEmpty()?FOLDER[kind].isEmpty()||FOLDER[kind].equals(top(p)):(p.displayName+" "+p.relativePath).toLowerCase(Locale.ROOT).contains(q)))filteredPacks.add(p);
        first=0;
    }

    private void createOverlay(boolean use) {
        if (selectedPack == null || creating) return;
        Minecraft mc = Minecraft.m_20213497();
        if (mc == null || mc.m_21067396() == null) {
            say("Resource packs are not available right now.",true);
            return;
        }
        File packDir = mc.m_21067396().m_08141491();
        if (packDir == null) {
            say("The resource packs folder was not found.",true);
            return;
        }

        creating = true;activate=use;say("",false);

        final File source = selectedPack.file;
        final String title = overlayName;
        final boolean celestial = includeCelestials;
        final OverlayRecolor.Settings colors = recolor();
        creation = java.util.concurrent.CompletableFuture.supplyAsync(
                () -> sandstone ? SandstoneOverlayCreator.createOverlay(source, packDir, title, celestial, colors) : SkyOverlayCreator.createOverlay(source, packDir, title, celestial, colors), ReplaySharing.WORKER);
    }

    private void finishCreation() {
        if (creation == null || !creation.isDone()) return;
        try {
            SkyOverlayCreator.CreateResult res = creation.join();
            if (res.success) {
                boolean on=activate&&SkyOverlayCreator.activateOverlay(Minecraft.m_20213497(),res.outputFile);reloadPacks();
                if(activate&&!on)say("Pack created. Turn it on from Resource packs...",true);else say(on?"Done: your new pack is on.":"Done: saved in "+outputFolder()+".",false);
            } else say(res.message,true);
        } catch (RuntimeException ex) {
            say("The pack could not be created. Your packs were not changed.",true);
        } finally { creation = null; creating = false; }
    }

    private void openFolderLocation() {
        Minecraft mc = Minecraft.m_20213497();
        if (mc != null && mc.m_21067396() != null && mc.m_21067396().m_08141491() != null) {
            try {
                File dir = mc.m_21067396().m_08141491();
                String folder=FOLDER[sandstone?1:0];File sub=new File(dir,folder);if(!folder.isEmpty()&&sub.isDirectory())dir=sub;
                BridgeFileActions.open(dir.toPath());
            } catch (Exception ex) {
                say("The folder could not be opened.",true);
            }
        }
    }

    private int cardHeight(){return sandstone?84:69;}
    private int lines(){return (HIGH-24+GAP)/(cardHeight()+GAP);}
    private int total(){return (filteredPacks.size()+COLUMNS-1)/COLUMNS;}
    @Override protected void paint(){
        finishSources();finishCreation();finishScan();updatePreview();int end=canvasWidth()-16;String kind=sandstone?"sandstone":"sky";
        pageTitle(sandstone?"Sandstone":"Sky","Take the "+kind+" of a pack, change its color, use it with any pack.",end-X-166);
        button("Refresh",end-152,11,68,21,true,false,false,"Reads your resource packs again",()->{PackPictures.clear();say("",false);reloadPacks();});button("Open folder",end-78,11,78,21,true,false,this::openFolderLocation);
        input("search",search,"Search a pack...",X,TOP,200,21,64,value->{search=value;updateFolderView();});
        String[] names=new String[folders.size()+1];names[0]="All folders";for(int i=0;i<folders.size();i++)names[i+1]=folders.get(i);String shown=FOLDER[sandstone?1:0];
        dropdown("folder",shown.isEmpty()?names[0]:shown,names,folders.indexOf(shown)+1,X+206,TOP-3,190,index->{FOLDER[sandstone?1:0]=index==0?"":folders.get(index-1);search="";updateFolderView();});
        if(sourcesReady){String count=filteredPacks.size()+(filteredPacks.size()==1?" pack":" packs");right(count,X+BlockPicker.WIDTH-6,TOP+5,MUTED);}
        gallery();panel(PANEL_X,TOP,panelWidth(),HIGH);details(PANEL_X+10,panelWidth()-20);
    }
    private void gallery(){
        int top=TOP+24,high=cardHeight(),lines=lines();first=Math.max(0,Math.min(first,total()-lines));
        if(filteredPacks.isEmpty()){centered(!sourcesReady?"Reading your resource packs...":search.isEmpty()?"No pack with "+(sandstone?"sandstone":"a sky")+" here.":"No pack matches this search.",X,top+60,BlockPicker.WIDTH,MUTED);return;}
        for(int i=first*COLUMNS;i<Math.min(filteredPacks.size(),(first+lines)*COLUMNS);i++){
            SkyOverlayCreator.PackEntry pack=filteredPacks.get(i);int x=X+i%COLUMNS*(CARD+GAP),y=top+(i/COLUMNS-first)*(high+GAP);boolean on=selectedPack!=null&&selectedPack.file.equals(pack.file),hover=over(x,y,CARD,high);MenuSkin.card(ui,x,y,CARD,high,on,hover);
            java.awt.image.BufferedImage image=PackPictures.card(pack.file,sandstone);
            if(image==null||image==PackPictures.NONE)centered(image==null?"Reading...":"No picture",x,y+(sandstone?24:20),CARD,MUTED);
            else if(sandstone)ui.image(image,x+(CARD-138)/2.0,y+5,138,46,0xFFFFFFFF);else ui.image(framed(image,CARD-8,45),x+4,y+4,CARD-8,45,0xFFFFFFFF);
            packName(pack.displayName,x,y+53,CARD,MenuSkin.cardInk(on));if(sandstone)centered(pack.folderCategory.isEmpty()?"Resource packs":pack.folderCategory,x,y+66,CARD,MUTED);
            if(pack.active){String used="ON";int w=ui.width(used)+8;MenuSkin.popup(ui,x+CARD-w-6,y+6,w,14);text(used,x+CARD-w-2,y+7,GREEN);}
            tooltip(plain(pack.displayName)+(pack.folderCategory.isEmpty()?"":" - "+pack.folderCategory),x,y,CARD,high);region(x,y,CARD,high,()->{focus="";dropdown="";say("",false);selectPack(pack);});
        }
        if(total()>lines){int track=lines*(high+GAP)-GAP,size=Math.max(16,track*lines/total()),x=X+BlockPicker.WIDTH+1;MenuSkin.scrollbar(ui,x,top,track,(track-size)*first/(total()-lines),size);region(x-3,top,10,track,()->{focus="";dragging=true;drag(mouseY);});}
    }
    private final Map<java.awt.image.BufferedImage,java.awt.image.BufferedImage> frames=new LinkedHashMap<java.awt.image.BufferedImage,java.awt.image.BufferedImage>(32,.75f,true){@Override protected boolean removeEldestEntry(Map.Entry<java.awt.image.BufferedImage,java.awt.image.BufferedImage> old){return size()>40;}};
    private java.awt.image.BufferedImage framed(java.awt.image.BufferedImage image,int w,int h){return frames.computeIfAbsent(image,key->PackPictures.framed(key,w,h,Math.min(4,UiTheme.radius())));}
    private void details(int x,int w){
        if(selectedPack==null){int y=TOP+14;for(String line:lines(sourcesReady?previewStatus:"Reading your resource packs...",w)){text(line,x,y,MUTED);y+=13;}return;}
        pictures(w,sandstone?62:68);packName(selectedPack.displayName,x,TOP+8,w,TEXT);
        text("Before",x,TOP+23,MUTED);text("After",x,TOP+107,MUTED);
        if(preview!=null&&preview.total>1){String layer=(sandstone?"Texture ":"Layer ")+(preview.index+1)+" / "+preview.total;right(layer,x+w-38,TOP+23,MUTED);step(x+w-34,TOP+21,-1);step(x+w-16,TOP+21,1);tooltip(preview.path.substring(preview.path.lastIndexOf('/')+1),x+w-38-ui.width(layer),TOP+20,ui.width(layer),14);}
        for(int i=0;i<2;i++){
            int y=TOP+36+i*84;if(sandstone){MenuSkin.well(ui,x,y,w,68);java.awt.image.BufferedImage cubes=i==0?PackPictures.card(selectedPack.file,true):after;if(cubes!=null&&cubes!=PackPictures.NONE)ui.image(cubes,x+4,y+8,156,52,0xFFFFFFFF);java.awt.image.BufferedImage flat=i==0?before(44):texture;if(preview!=null&&flat!=null)ui.image(flat,x+w-50,y+12,44,44,0xFFFFFFFF);}
            else if(preview!=null&&before!=null)ui.image(i==0?before:after,x,y,w,68,0xFFFFFFFF);else MenuSkin.well(ui,x,y,w,68);
        }
        if(preview==null){int y=TOP+50;for(String line:lines(previewStatus,w-16)){text(line,x+8,y,MUTED);y+=12;}}
        int y=TOP+199;MenuSkin.title(ui,"Color",x,y);String keep="Keep original";boolean hover=over(x+w-ui.width(keep)-4,y-3,ui.width(keep)+8,16);right(keep,x+w,y,!recolorEnabled?MUTED:hover?TEXT:UiTheme.KEY);region(x+w-ui.width(keep)-4,y-3,ui.width(keep)+8,16,()->{focus="";recolorEnabled=false;selection=null;selectionPath=null;previewChanged();});
        int[] colors={0xFFFFFF,0xFACC15,0xFB923C,0xEF4444,0xEC4899,0x8B5CF6,0x3B82F6,0x22D3EE,0x10B981,0x84CC16,0xA16207,0x374151};double step=(w+3)/6.0;int radius=Math.min(5,UiTheme.radius());
        for(int i=0;i<colors.length;i++){
            final int color=colors[i];int cx=x+(int)Math.round(i%6*step),cy=y+14+i/6*23,cw=(int)Math.round(step)-3;boolean on=recolorEnabled&&recolorColor==color;
            if(on)MenuSkin.box(ui,cx-2,cy-2,cw+4,24,radius+(radius>0?1:0),UiTheme.BACKGROUND|0xFF000000,TEXT);MenuSkin.box(ui,cx,cy,cw,20,radius,0xFF000000|color,over(cx,cy,cw,20)?TEXT:UiTheme.alpha(0x000000,.35));
            region(cx,cy,cw,20,()->{focus="";recolorColor=color;colorHex=hex(color);recolorEnabled=true;previewChanged();});
        }
        y+=64;MenuSkin.box(ui,x,y,22,21,Math.min(4,UiTheme.radius()),0xFF000000|recolorColor,UiTheme.alpha(0x000000,.35));
        input("recolor-hex",colorHex,"8B5CF6",x+27,y,70,21,6,value->{colorHex=value;if(value.matches("[0-9a-fA-F]{6}")){recolorColor=Integer.parseInt(value,16);recolorEnabled=true;previewChanged();}});
        boolean part=selectionPath!=null;button(part?"All pixels":"Select pixels...",x+102,y,w-102,21,preview!=null,false,false,part?"Colors every texture again":"Colors only a part of this texture",()->{
            if(part){selection=null;selectionPath=null;previewChanged();return;}final OverlayRecolor.Preview source=preview;open(new OverlaySelectionScreen(this,source,recolorColor,null,chosen->{selection=chosen;selectionPath=source.path;recolorEnabled=true;previewChanged();}));});
        y+=28;MenuSkin.divider(ui,x,y,w);option(sandstone?"Include red sandstone":"Include sun and moon","",includeCelestials,x,y+2,w,()->{includeCelestials=!includeCelestials;String title=overlayName;selectPack(selectedPack);overlayName=title;});
        y+=28;MenuSkin.divider(ui,x,y,w);text("Name of the new pack",x,y+6,MUTED);input("overlayName",overlayName,"Name of the new pack",x,y+19,w,21,64,value->overlayName=value);
        boolean ready=selectedSkyCount>0&&!overlayName.trim().isEmpty()&&!creating;y+=46;button(creating?"Creating...":"Create and use now",x,y,w,24,ready,true,false,"",()->createOverlay(true));
        button("Create only",x,y+29,w,21,ready,false,false,"Saves the pack without turning it on",()->createOverlay(false));button("Resource packs...",x,y+55,w,21,true,false,()->open(new C_80955943(this)));
        centered(message.isEmpty()?"Your original pack is never changed.":message,x,TOP+HIGH-14,w,message.isEmpty()?MUTED:failed?RED:GREEN);
    }
    private java.awt.image.BufferedImage flat;private OverlayRecolor.Preview flatOf;
    private java.awt.image.BufferedImage before(int size){if(preview==null)return null;if(flatOf!=preview){flatOf=preview;flat=PackPictures.framed(preview.original,size,size,0);}return flat;}
    private static String hex(int color){return String.format(Locale.ROOT,"%06X",color);}
    private void step(int x,int y,int by){boolean hover=over(x,y,16,15);int ink=hover?TEXT:MUTED,cx=x+8,cy=y+7;ui.polygon(by<0?new double[]{cx+2,cx+2,cx-3}:new double[]{cx-2,cx-2,cx+3},new double[]{cy-4,cy+4,cy},ink);region(x,y,16,15,()->{focus="";previewLayer+=by;previewChanged();});}
    private List<String> lines(String value,int width){List<String> result=new ArrayList<>();String row="";for(String word:value.split(" ")){if(!row.isEmpty()&&ui.width(row+" "+word)>width){result.add(row);row="";}row=row.isEmpty()?word:row+" "+word;}if(!row.isEmpty())result.add(row);return result;}

    // ---- Names of packs, which often carry their own colors ----
    private static final int[] CODES={0x000000,0x3355DD,0x00AA00,0x00AAAA,0xDD3333,0xAA00AA,0xFFAA00,0xAAAAAA,0x777777,0x6677FF,0x55FF55,0x55FFFF,0xFF5555,0xFF55FF,0xFFFF55,0xFFFFFF};
    private static String bare(String name){return name.replaceAll("(?i)\\.zip$","").replaceAll("(?i)\u00a7[k-o]","").replaceAll("^[! ]+|(\u00a7.|\\s)+$","").replaceAll("\\s+"," ");}
    private static String plain(String name){return bare(name).replaceAll("\u00a7.","");}
    private static double light(int rgb){double sum=0;for(int i=0;i<3;i++){double c=(rgb>>(16-8*i)&255)/255.0;sum+=(c<=.03928?c/12.92:Math.pow((c+.055)/1.055,2.4))*(i==0?.2126:i==1?.7152:.0722);}return sum;}
    /** The color of a name, moved towards white or black until it can be read on a card of this style. */
    private static int readable(int rgb,int ink){
        if(rgb==0xFFFFFF||rgb==0)return ink;boolean dark=light(ink)>.3;double back=dark?UiTheme.style()==ThemeManager.Appearance.FROST?light(0x5A7590):light(UiTheme.style()==ThemeManager.Appearance.INVENTORY?0x3E3E3E:0x1C1C24):UiTheme.style()==ThemeManager.Appearance.INVENTORY?light(0x9A9A9A):UiTheme.style()==ThemeManager.Appearance.FROST?light(0xC4D2DE):.95;
        for(double part=0;;part+=.1){int color=UiTheme.blend(0xFF000000|rgb,dark?0xFFFFFFFF:0xFF000000,Math.min(1,part));double own=light(color);if(part>=.9||(dark?(own+.05)/(back+.05):(back+.05)/(own+.05))>=(UiTheme.style()==ThemeManager.Appearance.FROST?3.4:4.5))return color;}
    }
    /** Centered name of a pack in its own colors. */
    private void packName(String name,int x,int y,int w,int ink){
        String value=bare(name);List<String> parts=new ArrayList<>();List<Integer> colors=new ArrayList<>();int color=ink,used=0,room=w-10;StringBuilder part=new StringBuilder();boolean full=false;
        for(int i=0;i<=value.length()&&!full;){
            boolean code=i+1<value.length()&&value.charAt(i)=='\u00a7';
            if(i==value.length()||code){if(part.length()>0){parts.add(part.toString());colors.add(color);used+=ui.width(part.toString());part.setLength(0);}if(!code)break;int index=Character.digit(value.charAt(i+1),16);color=index<0?ink:readable(CODES[index],ink);i+=2;continue;}
            int point=value.codePointAt(i);part.appendCodePoint(point);i+=Character.charCount(point);
            if(used+ui.width(part.toString())>room){while(part.length()>0&&used+ui.width(part+"\u2026")>room)part.setLength(part.offsetByCodePoints(part.length(),-1));part.append('\u2026');parts.add(part.toString());colors.add(color);used+=ui.width(part.toString());full=true;}
        }
        int at=x+(w-used)/2;for(int i=0;i<parts.size();i++){text(parts.get(i),at,y,colors.get(i));at+=ui.width(parts.get(i));}
    }

    private void drag(int y){int lines=lines(),track=lines*(cardHeight()+GAP)-GAP,size=Math.max(16,track*lines/Math.max(1,total()));if(dragging&&total()>lines)first=Math.max(0,Math.min(total()-lines,(int)Math.round((y-TOP-24-size/2.0)*(total()-lines)/Math.max(1,track-size))));}
    @Override public void dragPreview(int x,int y){super.dragPreview(x,y);drag(y);}
    @Override public void releasePreview(){super.releasePreview();dragging=false;}
    @Override protected void scroll(int x,int y,int direction){first+=direction;}
    @Override protected void back(){open(parent);}
}
