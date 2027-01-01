package com.bridger.momentum;

import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.*;

/** Island gallery: choose an island by its picture, preview it in the world, then confirm. */
public final class IslandScreen extends BridgeScreen {
    private final C_85740840 parent;
    private List<Path> files=Collections.emptyList();private int tab,page,selected;private boolean defaults;
    private String name="",message="Stand on your start island, choose an island here, then click Place island.";
    private final Map<Path,String> names=new HashMap<>();
    private final Map<Path,IslandTemplate> loaded=new HashMap<>();
    private final Set<Path> invalid=new HashSet<>();
    private ReplayData replay;private RunHistory.Run replayRun;private String replayLabel="No replay selected";
    private boolean choosingKey;private Path deleting,renaming;private String renameText="";private final Map<Path,String> pictures=new HashMap<>();
    public IslandScreen(C_85740840 parent){this.parent=parent;replay=ReplaySession.recording();if(replay!=null)replayLabel=ReplaySession.recordingName();run(()->defaults=!IslandLibrary.list("defaults").isEmpty());tab=defaults?4:0;refresh();}
    public IslandScreen(C_85740840 parent,RunHistory.Run run){this(parent);if(replay==null&&run!=null){replayRun=run;replayLabel=run.displayName();}}
    private interface Operation{void run()throws Exception;}
    private void run(Operation op){try{op.run();}catch(Exception ex){message=ex.getMessage()==null?"Operation failed":ex.getMessage();}}
    private String kind(){return tab==4?"defaults":tab==3?"imports":"saved";}
    private void refresh(){run(()->{
        IslandLibrary.nameLegacyExports();
        Path old=selected<files.size()?files.get(selected):null;files=IslandLibrary.list(kind());names.clear();loaded.clear();invalid.clear();pictures.clear();IslandImages.refresh();
        for(Path file:files){
            try{names.put(file,IslandTemplate.readName(file));}catch(Exception ex){names.put(file,"Unreadable island");}
            try{pictures.put(file,file+"|"+Files.getLastModifiedTime(file).toMillis());}catch(java.io.IOException ex){pictures.put(file,file.toString());}
        }
        files.sort(Comparator.comparing(p->names.get(p),String.CASE_INSENSITIVE_ORDER));selected=Math.max(0,files.indexOf(old));show();
    });}
    private IslandTemplate current()throws Exception{
        if(selected<0||selected>=files.size())throw new IllegalArgumentException("Choose an island first");Path file=files.get(selected);
        if(invalid.contains(file))throw new IllegalArgumentException("This island file cannot be read. You can delete it.");
        if(!loaded.containsKey(file))try{loaded.put(file,IslandTemplate.read(file));}catch(Exception ex){invalid.add(file);throw ex;}
        return loaded.get(file);
    }
    private static final int CARD=179,CARD_HEIGHT=186,GAP=8,TOP=66;
    private int columns(){return Math.max(1,(canvasWidth()-30+GAP)/(CARD+GAP));}
    private int perPage(){return columns()*2;}
    private int pages(){return Math.max(1,(files.size()+perPage()-1)/perPage());}
    /** Opens the page of the selected island. */
    private void show(){page=selected/perPage();}
    private void switchTab(int value){tab=value;focus="";deleting=null;refresh();}
    private void selectSaved(Path file){tab=0;refresh();selected=Math.max(0,files.indexOf(file));show();}
    public void copiedFile(Path file,String status){selectSaved(file);message=status;}
    private void place()throws Exception{
        IslandTemplate template=current();boolean fitted=IslandOverlay.beginAutoPreview(template);IslandOverlay.libraryFile(files.get(selected));if(fitted){IslandOverlay.confirm();open(null);}else open(new IslandPlacementScreen(this));
    }
    private void randomIsland()throws Exception{AttemptRandomizer.toggleIslands(kind());message=AttemptRandomizer.status();}
    private void reapplyCurrent(){run(()->{AttemptRandomizer.toggleReapply();message=AttemptRandomizer.status();});}
    private void copyBoth()throws Exception{
        if(replay==null&&replayRun!=null)replay=BridgeTracker.history().replay(replayRun);
        String title=name.trim().isEmpty()?(replayLabel.length()>45?replayLabel.substring(0,45):replayLabel)+" - Both islands":name;
        Path file=IslandLibrary.save(IslandOverlay.bothFromReplay(title,replay),"saved");selectSaved(file);message="Both islands saved together, preserving their gap and height. Click Place island when ready.";
    }
    @Override protected int canvasHeight(){return MenuTabs.BASE;}
    @Override protected int canvasWidth(){return fillWidth(MenuTabs.BASE,770,1500);}
    @Override protected UiCanvas content(UiCanvas canvas){return UiTheme.pixel()?canvas:new CompactTextCanvas(canvas,.78f,-1);}
    @Override protected boolean keyboardNavigation(){return true;}
    private static final int X=14;
    private int right(){return canvasWidth()-16;}
    private void title(String value,int x,int y,int color){if(UiTheme.explorer())text("\u00a7l"+value,x,y,color);else ui.strongText(value,x,y,color,1);}
    private int titleWidth(String value){return MenuSkin.strongWidth(ui,value);}
    private void card(int x,int y,int w,int h,boolean on,boolean hover){MenuSkin.card(ui,x,y,w,h,on,hover);}
    @Override protected void paint(){
        int right=right();title("Islands",X,8,UiTheme.LIGHT);clipped(message,X,20,right-X-150,MUTED);
        button("Import",right-132,10,60,20,true,tab==3,()->switchTab(3));button("Refresh",right-64,10,64,20,true,false,()->{refresh();message="Island list updated.";});
        MenuSkin.divider(ui,X,34,right-X);
        int x=X;if(defaults)x=section("Default islands",4,x);x=section("My islands",0,x);x=section("From a replay",1,x);x=section("Select blocks",2,x);if(tab==3)section("Import folder",3,x);
        if(tab==1)copyReplay();else if(tab==2)copyRegion();else library();
        if(dropdown.equals("more"))moreMenu();if(deleting!=null)deleteModal();if(renaming!=null)renameModal();if(choosingKey)keyModal();
    }
    private int section(String title,int value,int x){
        int w=ui.width(title);boolean on=tab==value;text(title,x,42,on||over(x-4,38,w+8,20)?TEXT:MUTED);if(on)MenuSkin.underline(ui,x,55,w);
        region(x-4,38,w+8,20,()->{focus="";if(tab!=value)switchTab(value);});return x+w+18;
    }
    private void library(){
        int right=right(),columns=columns(),cards=perPage(),width=right-X+GAP;page=Math.max(0,Math.min(page,pages()-1));
        if(pages()>1){String count=(page+1)+" / "+pages();button("<",right-88,40,20,18,page>0,false,()->turn(-1));button(">",right-20,40,20,18,page<pages()-1,false,()->turn(1));text(count,right-44-ui.width(count)/2,43,MUTED);}
        if(files.isEmpty())empty();
        for(int i=page*cards;i<Math.min(files.size(),(page+1)*cards);i++){int column=(i-page*cards)%columns,at=X+column*width/columns;island(i,at,TOP+(i-page*cards)/columns*(CARD_HEIGHT+GAP),X+(column+1)*width/columns-GAP-at);}
        MenuSkin.divider(ui,X,456,right-X);IslandTemplate island=null;String error="";if(!files.isEmpty())try{island=current();}catch(Exception ex){error=ex.getMessage()==null?"This island cannot be read.":ex.getMessage();}
        int random=ui.width("Random island")+56;if(tab!=3)toggle("Random island",AttemptRandomizer.islands(),right-random,458,random,()->run(this::randomIsland));
        if(!error.isEmpty())clipped(error,X,464,right-X-160,RED);
        else if(island!=null){title(island.name,X,464,TEXT);int at=X+titleWidth(island.name)+14;clipped(island.width+" x "+island.height+" x "+island.depth+" - "+island.blocks.size()+" blocks"+(island.bothIslands?", both islands":""),at,464,right-160-at,MUTED);}
        actions(island);
    }
    private void actions(IslandTemplate island){
        int y=486,right=right(),more=66,remove=60,key=78,materials=74,adjust=104,x=X;boolean ready=island!=null;final Path file=files.isEmpty()?null:files.get(selected);
        if(tab==3){
            int place=right-X-more-materials-adjust-3*GAP;
            button("Import island",x,y,place,20,ready,true,()->run(()->{Path imported=IslandLibrary.importFile(file);selectSaved(imported);message="Imported. Click Place island to see it in the world.";}));x+=place+GAP;
            button("Open folder",x,y,adjust,20,true,false,this::folder);x+=adjust+GAP;
            button("Materials",x,y,materials,20,ready,false,()->open(new IslandMaterialsScreen(this,island)));
        }else{
            int place=right-X-more-remove-key-materials-adjust-5*GAP;
            button("Place island",x,y,place,20,ready,true,()->run(this::place));x+=place+GAP;
            button("Preview / Adjust",x,y,adjust,20,ready,false,()->run(()->{IslandOverlay.beginAutoPreview(current());IslandOverlay.libraryFile(file);open(new IslandPlacementScreen(this));}));x+=adjust+GAP;
            button("Materials",x,y,materials,20,ready,false,false,"Replace the blocks of this island.",()->open(new IslandMaterialsScreen(this,island)));x+=materials+GAP;
            button("Key: "+BridgeKeyBindings.label(settings(),BridgeKeyBindings.TOGGLE_ISLAND),x,y,key,20,true,false,false,"Shortcut to place the last island again. Press it again in game to remove the island.",()->choosingKey=true);x+=key+GAP;
            dangerButton("Remove",x,y,remove,20,IslandOverlay.enabled(),IslandOverlay.enabled()?"Removes the placed island. Saved files are unchanged.":"No island is placed.",()->{IslandOverlay.disable();message="Placed island removed. Saved files are unchanged.";});
        }
        button("More...",right-more,y,more,20,true,false,()->dropdown="more");
    }
    private void turn(int step){int next=Math.max(0,Math.min(pages()-1,page+step));if(next!=page){page=next;selected=page*perPage();}}
    private void island(int index,int x,int y,int w){
        final Path file=files.get(index);boolean on=index==selected,placed=IslandOverlay.enabled()&&IslandOverlay.isFrom(file);String id=pictures.get(file);card(x,y,w,CARD_HEIGHT,on,over(x,y,w,CARD_HEIGHT));
        java.awt.image.BufferedImage image=IslandImages.island(id,()->IslandTemplate.read(file));
        if(image!=null)picture(image,x+6,y+7,w-12,CARD_HEIGHT-31);else centered(IslandImages.failed(id)?"This file cannot be read":"Drawing...",x,y+CARD_HEIGHT/2-14,w,IslandImages.failed(id)?RED:MenuSkin.cardInk(on));
        centered(names.get(file),x,y+CARD_HEIGHT-17,w,MenuSkin.cardInk(on));
        if(placed){String label="Placed";int bw=ui.width(label)+8;ui.roundedRect(x+w-bw-5,y+5,bw,13,UiTheme.radius()>0?4:0,0xFF2D602F);text(label,x+w-bw-1,y+6,0xFFD9F5DB);}
        region(x,y,w,CARD_HEIGHT,()->{focus="";selected=index;});
    }
    private void centered(String value,int x,int y,int w,int color){int width=Math.min(w-12,ui.width(value));clipped(value,x+(w-width)/2,y,w-10,color);}
    private void empty(){
        int w=right()-X;centered(tab==3?"Put .btisland files in the import folder, then click Refresh.":tab==0?"Your saved islands will appear here.":"No island found.",X,200,w,MUTED);
        if(tab==0)button("Copy an island from a replay",X+w/2-110,222,220,20,true,true,()->switchTab(1));else if(tab==3)button("Open folder",X+w/2-60,222,120,20,true,true,this::folder);
    }
    private void folder(){run(()->{message=BridgeFileActions.open(IslandLibrary.folder(kind()));});}
    private void moreMenu(){
        List<String> labels=new ArrayList<>();List<String> hints=new ArrayList<>();List<Runnable> does=new ArrayList<>();final Path file=files.isEmpty()?null:files.get(selected);IslandTemplate found=null;if(file!=null)try{found=current();}catch(Exception unreadable){}final IslandTemplate island=found;
        if(island!=null&&tab==4){labels.add("Save a copy");hints.add("Adds this island to My islands, where you can rename it.");does.add(()->run(()->{Path copy=IslandLibrary.save(island,"saved");selectSaved(copy);message="Copy saved in My islands.";}));}
        if(island!=null&&tab==0){labels.add("Rename");hints.add("");does.add(()->{renaming=file;renameText=island.name;});}
        if(island!=null&&tab!=3){labels.add("Export");hints.add("Writes a file you can send to a friend.");does.add(()->run(()->{Path made=IslandLibrary.save(island,"exports");message="Exported: "+made.getFileName()+" / islands/exports";}));}
        if(file!=null&&tab!=4){labels.add("Delete");hints.add("");does.add(()->deleting=file);}
        if(tab!=3){labels.add("Open folder");hints.add("");does.add(this::folder);}
        labels.add("Auto reapply: "+(AttemptRandomizer.reapply()?"ON":"OFF"));hints.add("Places the same island again at the next attempt.");does.add(this::reapplyCurrent);
        labels.add("Focus: "+(IslandReplacement.focus()?"ON":"OFF"));hints.add("Shows only the placed island and your own blocks.");does.add(IslandReplacement::toggleFocus);
        int w=150,row=20,h=labels.size()*row+6,x=right()-w,y=482-h;region(0,0,canvasWidth(),canvasHeight(),()->dropdown="");
        popupBox(x,y,w,h);
        for(int i=0;i<labels.size();i++){
            final Runnable action=does.get(i);int ry=y+3+i*row;if(over(x,ry,w,row)){if(dark())ui.rect(x+3,ry,w-6,row,UiTheme.SELECTED);else MenuSkin.popupRow(ui,x+3,ry,w-6,row,true);}
            text(labels.get(i),x+10,ry+4,labels.get(i).equals("Delete")?RED:TEXT);region(x,ry,w,row,()->{dropdown="";action.run();});if(over(x,ry,w,row)&&!hints.get(i).isEmpty()){
                // Beside the menu, so it never hides the next entries.
                int hw=ui.width(hints.get(i))+16,hx=Math.max(4,x-hw-4);popupBox(hx,ry,hw,row);text(hints.get(i),hx+8,ry+4,MUTED);
            }
        }
    }
    private void copyReplay(){
        int w=right()-X;card(X,TOP,w,174,false,false);int x=X+16,inner=w-32;title("Copy the islands of a replay",x,TOP+14,TEXT);
        text("Selected replay",x,TOP+40,MUTED);clipped(replay==null&&replayRun==null?"None: choose a replay in the Replays tab first.":replayLabel,x+110,TOP+40,inner-110,replay==null&&replayRun==null?RED:ACCENT);
        text("Name (optional)",x,TOP+67,MUTED);input("name",name,"Name of the new island",x+110,TOP+62,inner-110,20,64,value->name=value);
        button("Copy both islands",x,TOP+98,inner,20,replay!=null||replayRun!=null,true,()->run(this::copyBoth));
        text("Saves both islands as one scene in My islands. Nothing is placed or replaced.",x,TOP+134,MUTED);
        text("Only the terrain stored in the recording can be copied, without the bridge.",x,TOP+152,MUTED);
    }
    private void copyRegion(){
        int w=right()-X;card(X,TOP,w,166,false,false);int x=X+16;title("Copy blocks of the world",x,TOP+14,TEXT);
        text("The selection editor shows exactly what you are copying.",x,TOP+40,MUTED);text("Let it find the island, drag and resize the box, or pick two corners.",x,TOP+58,MUTED);
        button("Select an island in the world",x,TOP+84,w-32,20,true,true,()->open(new IslandCopyScreen(this)));text("Right-drag to look around. Save island confirms the copy, Escape cancels.",x,TOP+120,MUTED);text("The original island is never changed.",x,TOP+138,MUTED);
    }
    private static C_76792751 settings(){Minecraft mc=Minecraft.m_20213497();return mc==null?null:mc.f_58088711;}
    private void assignKey(int code){choosingKey=false;run(()->{
        boolean shared=BridgeKeyBindings.assign(settings(),BridgeKeyBindings.TOGGLE_ISLAND,code);String key=BridgeKeyBindings.label(settings(),BridgeKeyBindings.TOGGLE_ISLAND);
        message=code==0?"Island shortcut removed.":shared?key+" is already used by another control. Choose another key to avoid a conflict.":"Press "+key+" in game to apply the last placed island, and again to remove it.";
    });}
    private static boolean dark(){return UiTheme.waypoints()||UiTheme.explorer();}
    private void popupBox(int x,int y,int w,int h){if(dark())MenuSkin.box(ui,x,y,w,h,0,0xFF0E1114,BORDER);else MenuSkin.popup(ui,x,y,w,h);}
    /** Centered dialog. Returns its top left corner. */
    private int[] modal(String title,int w,int h){
        rect(0,0,canvasWidth(),canvasHeight(),dark()?0xBB080E18:0x90000000);region(0,0,canvasWidth(),canvasHeight(),()->{});int x=(canvasWidth()-w)/2,y=(canvasHeight()-h)/2-20;
        popupBox(x,y,w,h);title(title,x+16,y+14,TEXT);return new int[]{x+16,y};
    }
    private void keyModal(){
        int w=340;int[] at=modal("Island shortcut",w,128);int x=at[0],y=at[1],half=(w-40)/2;text("Press a key...",x,y+36,ACCENT);
        text("It places the last island again. Press it again",x,y+56,MUTED);text("in game to remove the island.",x,y+70,MUTED);
        button("Cancel",x,y+96,half,20,true,false,()->choosingKey=false);button("Remove shortcut",x+half+8,y+96,half,20,true,false,()->assignKey(0));
    }
    @Override protected boolean shortcut(int key,boolean control){if(!choosingKey)return false;if(key!=0)assignKey(key);return true;}
    private void deleteModal(){
        final Path target=deleting;int w=340;int[] at=modal("Delete this island?",w,110);int x=at[0],y=at[1],half=(w-40)/2;
        clipped(names.getOrDefault(target,"Selected island"),x,y+36,w-32,ACCENT);text("This removes the saved island file.",x,y+52,MUTED);
        button("Cancel",x,y+78,half,20,true,false,()->deleting=null);
        dangerButton("Delete island",x+half+8,y+78,half,20,true,"",()->run(()->{IslandLibrary.delete(target,kind());if(IslandOverlay.isFrom(target))IslandOverlay.disable();deleting=null;refresh();message="Island deleted.";}));
    }
    private void renameModal(){
        int w=340;int[] at=modal("Rename island",w,106);int x=at[0],y=at[1],half=(w-40)/2;input("rename-island",renameText,"Island name",x,y+38,w-32,20,64,value->renameText=value);
        button("Cancel",x,y+74,half,20,true,false,()->renaming=null);
        button("Save name",x+half+8,y+74,half,20,!renameText.trim().isEmpty(),true,()->run(()->{Path target=renaming;IslandLibrary.rename(target,renameText);IslandOverlay.renameLabel(target,renameText);renaming=null;refresh();selected=Math.max(0,files.indexOf(target));show();message="Island renamed.";}));
    }
    @Override protected void scroll(int x,int y,int direction){if(tab!=1&&tab!=2&&deleting==null&&renaming==null&&!choosingKey)turn(direction);}
    @Override protected void key(int key){
        if(tab==1||tab==2||files.isEmpty()||deleting!=null||renaming!=null||!dropdown.isEmpty())return;
        int step=key==203?-1:key==205?1:key==200?-columns():key==208?columns():0;if(step==0||selected+step<0||selected+step>=files.size())return;selected+=step;show();
    }
    @Override protected boolean escapeModal(){if(choosingKey){choosingKey=false;return true;}if(renaming!=null){renaming=null;return true;}if(deleting!=null){deleting=null;return true;}return false;}
    @Override protected void back(){open(parent);}
}
