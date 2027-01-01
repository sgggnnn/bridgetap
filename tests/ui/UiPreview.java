import com.bridger.momentum.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

/** Renders the real screen paint paths with Minecraft's bitmap font, without GL. */
public final class UiPreview implements UiCanvas {
    private final BufferedImage image;
    private final BufferedImage font;
    private final boolean modern;
    static String textureArchive;
    private static final java.util.Map<String,BufferedImage> textures=new java.util.HashMap<>();
    private static BufferedImage texture(String name){
        BufferedImage source=textures.get(name);if(source!=null||textureArchive==null)return source;
        try(ZipFile archive=new ZipFile(textureArchive)){java.util.zip.ZipEntry entry=archive.getEntry("assets/"+name.replace(':','/'));if(entry!=null){source=ImageIO.read(archive.getInputStream(entry));textures.put(name,source);}}catch(Exception ignored){}return source;
    }
    public void sprite(String name,double u0,double v0,double u1,double v1,double x,double y,double w,double h,int tint){
        BufferedImage source=texture(name);if(source==null){UiCanvas.super.sprite(name,u0,v0,u1,v1,x,y,w,h,tint);return;}int iw=source.getWidth(),ih=source.getHeight(),sx=(int)Math.round(u0*iw),sy=(int)Math.round(v0*ih),sw=(int)Math.round(u1*iw)-sx,sh=(int)Math.round(v1*ih)-sy;if(sw<=0||sh<=0)return;
        BufferedImage part=new BufferedImage(sw,sh,BufferedImage.TYPE_INT_ARGB);for(int i=0;i<sh;i++)for(int j=0;j<sw;j++){int c=source.getRGB(sx+j,sy+i),r=((c>>16)&255)*((tint>>16)&255)/255,g=((c>>8)&255)*((tint>>8)&255)/255,b=(c&255)*(tint&255)/255;part.setRGB(j,i,(c&0xFF000000)|(r<<16)|(g<<8)|b);}
        graphics.drawImage(part,new AffineTransform(w/sw,0,0,h/sh,x,y),null);
    }
    public void texturedPolygon(double[] px,double[] py,String texture,int tint){
        BufferedImage source=textures.get(texture);
        if(source==null&&textureArchive!=null)try(ZipFile archive=new ZipFile(textureArchive)){String path="assets/"+texture.replace(':','/');java.util.zip.ZipEntry entry=archive.getEntry(path);if(entry!=null){source=ImageIO.read(archive.getInputStream(entry));textures.put(texture,source);}}catch(Exception ignored){}
        if(source==null){polygon(px,py,tint);return;}
        BufferedImage colored=new BufferedImage(source.getWidth(),source.getHeight(),BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<source.getHeight();y++)for(int x=0;x<source.getWidth();x++){int c=source.getRGB(x,y),r=((c>>16)&255)*((tint>>16)&255)/255,g=((c>>8)&255)*((tint>>8)&255)/255,b=(c&255)*(tint&255)/255;colored.setRGB(x,y,(c&0xFF000000)|(r<<16)|(g<<8)|b);}
        Graphics2D draw=(Graphics2D)graphics.create();java.awt.geom.Path2D face=new java.awt.geom.Path2D.Double();face.moveTo(px[0],py[0]);for(int i=1;i<4;i++)face.lineTo(px[i],py[i]);face.closePath();draw.clip(face);
        AffineTransform transform=new AffineTransform((px[1]-px[0])/source.getWidth(),(py[1]-py[0])/source.getWidth(),(px[3]-px[0])/source.getHeight(),(py[3]-py[0])/source.getHeight(),px[0],py[0]);draw.drawImage(colored,transform,null);draw.dispose();
    }

    private final Graphics2D graphics;
    private final int[] palette={0,0x0000AA,0x00AA00,0x00AAAA,0xAA0000,0xAA00AA,0xFFAA00,0xAAAAAA,0x555555,0x5555FF,0x55FF55,0x55FFFF,0xFF5555,0xFF55FF,0xFFFF55,0xFFFFFF};
    UiPreview(BufferedImage font){this(font,false);}
    UiPreview(BufferedImage font,boolean modern){this(font,modern,860,500);}
    UiPreview(BufferedImage font,boolean modern,int width,int height){this.font=font;this.modern=modern;image=new BufferedImage(width,height,BufferedImage.TYPE_INT_ARGB);graphics=image.createGraphics();graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);}
    private float density=1;
    /** A 1920x1080 window, with the canvas placed and scaled as in the game. */
    static UiPreview window(BufferedImage font,BridgeScreen menu,int width,int height)throws Exception{
        UiPreview screen=new UiPreview(font,!UiTheme.pixel(),1920,1080);boolean layout=menu instanceof BridgeLayoutScreen;java.lang.reflect.Method size=BridgeScreen.class.getDeclaredMethod("scale"),left=BridgeScreen.class.getDeclaredMethod("originX",float.class),top=BridgeScreen.class.getDeclaredMethod("originY",float.class);size.setAccessible(true);left.setAccessible(true);top.setAccessible(true);float scale=layout?Math.min(960f/width,540f/height):(Float)size.invoke(menu);screen.density=2*scale;
        screen.rect(0,0,1920,1080,0xFF24384A);screen.graphics.scale(screen.density,screen.density);screen.graphics.translate(layout?(int)((960/scale-width)/2):(Integer)left.invoke(menu,scale),layout?(int)((540/scale-height)/2):(Integer)top.invoke(menu,scale));return screen;
    }
    /** Island pictures use the same client textures as the scenes. */
    static{IslandImages.source=path->{if(textureArchive==null)return null;try(ZipFile archive=new ZipFile(textureArchive)){java.util.zip.ZipEntry entry=archive.getEntry("assets/"+path.replace(':','/'));if(entry==null)return null;byte[] bytes=new byte[(int)entry.getSize()];try(java.io.DataInputStream in=new java.io.DataInputStream(archive.getInputStream(entry))){in.readFully(bytes);}return new java.io.ByteArrayInputStream(bytes);}};}
    public void image(BufferedImage source,double x,double y,double w,double h,int tint){if(source==null)return;Graphics2D draw=(Graphics2D)graphics.create();draw.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);draw.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,(tint>>>24)/255f));draw.drawImage(source,new AffineTransform(w/source.getWidth(),0,0,h/source.getHeight(),x,y),null);draw.dispose();}
    public float pixelDensity(){return density;}
    public void polygon(double[] x,double[] y,int color){if(density==1){UiCanvas.super.polygon(x,y,color);return;}java.awt.geom.Path2D shape=new java.awt.geom.Path2D.Double();shape.moveTo(x[0],y[0]);for(int i=1;i<x.length;i++)shape.lineTo(x[i],y[i]);shape.closePath();graphics.setColor(new Color(color,true));graphics.fill(shape);}
    private static void size(BridgeScreen screen,int width,int height)throws Exception{String[] names={"f_05230747","f_07021018"};for(int i=0;i<2;i++){java.lang.reflect.Field field=BridgeScreen.class.getSuperclass().getDeclaredField(names[i]);field.setAccessible(true);field.setInt(screen,i==0?width:height);}}
    static UiPreview explorer(BridgeScreen screen,BufferedImage font,String name)throws Exception{
        java.lang.reflect.Method wide=BridgeScreen.class.getDeclaredMethod("canvasWidth"),high=BridgeScreen.class.getDeclaredMethod("canvasHeight");wide.setAccessible(true);high.setAccessible(true);
        boolean layout=screen instanceof BridgeLayoutScreen;if(!layout)size(screen,960,540);
        try{UiPreview canvas=window(font,screen,(Integer)wide.invoke(screen),(Integer)high.invoke(screen));screen.drawPreview(canvas,-10,-10);ImageIO.write(canvas.image,"png",Paths.get(name+".png").toFile());return canvas;}finally{if(!layout)size(screen,0,0);}
    }
    public void roundedRect(double x,double y,double w,double h,double radius,int color){Graphics2D draw=(Graphics2D)graphics.create();draw.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);draw.setColor(new Color(color,true));draw.fill(new java.awt.geom.RoundRectangle2D.Double(x,y,w,h,radius*2,radius*2));draw.dispose();}
    public void glassRect(double x,double y,double w,double h,double radius,int fill,int border,float reflection){roundedRect(x,y,w,h,radius,fill);Graphics2D draw=(Graphics2D)graphics.create();draw.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);draw.setStroke(new BasicStroke(1));draw.setColor(new Color(border,true));draw.draw(new java.awt.geom.RoundRectangle2D.Double(x+.5,y+.5,w-1,h-1,radius*2,radius*2));draw.dispose();}
    public void rect(int x,int y,int w,int h,int color){graphics.setColor(new Color(color,true));graphics.fillRect(x,y,w,h);}
    /** Place of a character in Minecraft's font picture, which follows an old DOS table. */
    private static int glyph(char c){return c=='\u00b0'?248:c=='\u2026'?'.':c<256?c:'?';}
    private int charWidth(char c){if(c==' ')return 4;int code=glyph(c),x=(code%16)*8,y=(code/16)*8;for(int col=7;col>=0;col--)for(int row=0;row<8;row++)if((font.getRGB(x+col,y+row)>>>24)>0)return col+2;return 2;}
    public int width(String s){if(modern)return MenuTypography.width(s);int result=0;boolean bold=false;for(int i=0;i<s.length();i++){if(s.charAt(i)=='\u00a7'&&i+1<s.length()){char code=s.charAt(++i);bold=code=='l'||bold&&code>'f'&&code!='r';continue;}result+=charWidth(s.charAt(i))+(bold?1:0);}return result;}
    public void text(String s,int x,int y,int color){textScaled(s,x,y,color,1);}
    public void textScaled(String s,int x,int y,int color,float scale){
        if(modern){
            float cursor=x;graphics.setFont(MenuTypography.SMALL.deriveFont(12*scale));graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            for(HudText.Span span:HudText.spans(s,color)){graphics.setColor(new Color(span.color,true));graphics.drawString(span.text,cursor,y+graphics.getFontMetrics().getAscent());for(int i=0;i<span.text.length();i++)cursor+=MenuTypography.advance(span.text.charAt(i))*scale;}return;
        }
        int cursor=0,tint=color;boolean bold=false;
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);if(c=='\u00a7'&&i+1<s.length()){char style=s.charAt(++i);int code=Character.digit(style,16);bold=style=='l'||bold&&style>'f'&&style!='r';if(code>=0)tint=0xFF000000|palette[code];continue;}
            int code=glyph(c);BufferedImage glyph=new BufferedImage(8,8,BufferedImage.TYPE_INT_ARGB);
            for(int row=0;row<8;row++)for(int col=0;col<8;col++){int a=font.getRGB((code%16)*8+col,(code/16)*8+row)>>>24;glyph.setRGB(col,row,(a<<24)|(tint&0xFFFFFF));}
            AffineTransform t=new AffineTransform();t.translate(x+cursor*scale,y);t.scale(scale,scale);graphics.drawImage(glyph,t,null);if(bold){t.translate(1,0);graphics.drawImage(glyph,t,null);cursor++;}cursor+=charWidth(c);
        }
    }
    private void save(String name)throws Exception{
        BufferedImage larger=new BufferedImage(image.getWidth()*2,image.getHeight()*2,BufferedImage.TYPE_INT_ARGB);Graphics2D g=larger.createGraphics();g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);g.drawImage(image,0,0,image.getWidth()*2,image.getHeight()*2,null);g.dispose();ImageIO.write(larger,"png",Paths.get(name+".png").toFile());
    }
    /** Finds controls by their visible text, so tests do not depend on fixed coordinates. */
    static final class Labels implements UiCanvas {
        private final BufferedImage font;final List<Object[]> drawn=new ArrayList<>();
        Labels(BufferedImage font){this.font=font;}
        public void rect(int x,int y,int w,int h,int c){}
        public void text(String s,int x,int y,int c){drawn.add(new Object[]{HudText.unformatted(s),x,y});}
        public void textScaled(String s,int x,int y,int c,float scale){text(s,x,y,c);}
        public int width(String s){return new UiPreview(font,false,1,1).width(s);}
        static int[] find(BridgeScreen screen,BufferedImage font,String label){return find(screen,font,label,0,9999);}
        static int[] find(BridgeScreen screen,BufferedImage font,String label,int left,int right){
            Labels canvas=new Labels(font);screen.drawPreview(canvas,-10,-10);
            // Popups are drawn last, so the last match is the one on top.
            for(int i=canvas.drawn.size()-1;i>=0;i--)if(matches((String)canvas.drawn.get(i)[0],label)&&(Integer)canvas.drawn.get(i)[1]>=left&&(Integer)canvas.drawn.get(i)[1]<right)return new int[]{(Integer)canvas.drawn.get(i)[1]+2,(Integer)canvas.drawn.get(i)[2]+3};
            throw new AssertionError("Not on screen: "+label);
        }
        private static boolean matches(String drawn,String label){if(UiTheme.style()==ThemeManager.Appearance.NOIR&&drawn.equals(label.toUpperCase(java.util.Locale.ROOT)))return true;return drawn.equals(label)||drawn.length()>4&&drawn.endsWith("\u2026")&&label.startsWith(drawn.substring(0,drawn.length()-1));}
        /** The filter button of the library is an icon, so it has no label to click. */
        static void filter(ReplayFolderScreen screen)throws Exception{java.lang.reflect.Method open=ReplayFolderScreen.class.getDeclaredMethod("menu",String.class,int.class,int.class);open.setAccessible(true);open.invoke(screen,"filter",16,46);}
        static void all(ReplayFolderScreen screen)throws Exception{java.lang.reflect.Method go=ReplayFolderScreen.class.getDeclaredMethod("go",String.class);go.setAccessible(true);go.invoke(screen,ReplayFolders.ALL);}
        static void click(BridgeScreen screen,BufferedImage font,String label){int[] at=find(screen,font,label);screen.clickPreview(at[0],at[1],0);}
        static boolean shows(BridgeScreen screen,BufferedImage font,String label){try{find(screen,font,label);return true;}catch(AssertionError missing){return false;}}
    }
    private static UiPreview render(BridgeScreen screen,BufferedImage font,String name)throws Exception{if(!(screen instanceof ReplayFolderScreen))return explorer(screen,font,name);UiPreview canvas=new UiPreview(font,!UiTheme.pixel(),ReplayFolderScreen.VIEW_WIDTH,ReplayFolderScreen.VIEW_HEIGHT);screen.drawPreview(canvas,-10,-10);canvas.save(name);return canvas;}
    public static void main(String[] args)throws Exception{
        textureArchive=args[0];testDetectionIntegration();
        if(ReplayFolders.local().autoServers())ReplayFolders.local().toggleAutoServers();
        BufferedImage font;try(ZipFile z=new ZipFile(args[0])){font=ImageIO.read(z.getInputStream(z.getEntry("assets/minecraft/textures/font/ascii.png")));}
        List<ReplayData.Block> blocks=Arrays.asList(new ReplayData.Block(0,69,0,1,0,0),new ReplayData.Block(0,74,31,1,0,0),new ReplayData.Block(0,69,1,24,0,0,true),new ReplayData.Block(0,74,30,24,0,1,true));
        ReplayData data=new ReplayData(Arrays.asList(new ReplayData.Frame(.5,70,.5),new ReplayData.Frame(.5,75,31.5)),blocks,false);
        for(int i=9;i>=0;i--){
            BridgeTracker.history().add(i%4==0?"FAILED":"SUCCESS",3.85+i*.12,7+i%3,i%2==0?"X":"Z",Arrays.asList("1.0 Flat: .504 +.n/a (3t)","5b Late: .460 -.044 (9t)","Tap Speed #2: .541 +.081 (9t)","Turn: .216 +.475 (15t)","Plates-1t: .260","Plates: .102"),data,"mc.example.net");
            RunHistory.Run run=BridgeTracker.history().recent().get(0);BridgeTracker.history().rename(run,i==0?"Opening / 1.0 Flat to 5b Late":i==1?"Evening practice / clean run":"Bridge practice "+(i+1));
            if(i%3==0)BridgeTracker.history().toggleFavorite(run);
        }
        RunHistory.Run bookmarked=BridgeTracker.history().recent().get(0);ReplayBookmarks marks=new ReplayBookmarks(java.nio.file.Paths.get("config/bridgetap/replay-bookmarks"),bookmarked.id);marks.add("Opening / check flat",4,80);marks.add("Tap speed #1",13,80);marks.add("Turn position",61,80);ReplayBookmarksScreen bookmarkScreen=new ReplayBookmarksScreen(null,bookmarked);render(bookmarkScreen,font,"replay-bookmarks");bookmarkScreen.clickPreview(80,132,0);render(bookmarkScreen,font,"replay-bookmark-selected");
        List<ReplayData.Frame> autoFrames=new ArrayList<>();for(int i=0;i<7;i++)autoFrames.add(new ReplayData.Frame(0,i%2==0?64:64.42,0,0,0,0,0,false,i%2==0,0,0,0,0,0));RunHistory autoHistory=new RunHistory(java.nio.file.Paths.get("auto-bookmark-preview"));autoHistory.add("SUCCESS",.3,3,"Z",Collections.emptyList(),new ReplayData(autoFrames,Collections.emptyList(),false));ReplayBookmarksScreen autoScreen=new ReplayBookmarksScreen(null,autoHistory.recent().get(0));java.lang.reflect.Field autoFuture=ReplayBookmarksScreen.class.getDeclaredField("jumps");autoFuture.setAccessible(true);((java.util.concurrent.CompletableFuture<?>)autoFuture.get(autoScreen)).get(5,java.util.concurrent.TimeUnit.SECONDS);render(autoScreen,font,"automatic-jump-bookmarks");autoScreen.clickPreview(80,132,0);render(autoScreen,font,"automatic-jump-selected");
        BridgeHistoryScreen library=new BridgeHistoryScreen();render(library,font,"library");
        FailureDisplayScreen failedDisplay=new FailureDisplayScreen(null);render(failedDisplay,font,"failed-bridge-display");failedDisplay.clickPreview(80,340,0);if(!"FAIL_TAPS_ONLY".equals(BridgeConfig.failedDisplay))throw new AssertionError("Failed-run display option not selected");BridgeConfig.failedDisplay="ALL";
        library.clickPreview(700,110,0);render(library,font,"filters");
        library.clickPreview(200,225,0);render(library,font,"axis-options");library.clickPreview(200,294,0);
        render(library,font,"filter-selection");library.clickPreview(600,365,0);render(library,font,"filtered");
        if(!"Z".equals(BridgeConfig.replayAxis))throw new AssertionError("Filter click target did not map to Z");
        library.clickPreview(450,110,0);render(library,font,"sort-options");library.clickPreview(440,158,0);render(library,font,"sorted");
        if(!"FASTEST".equals(BridgeConfig.replaySort))throw new AssertionError("Sort dropdown did not select time ascending");
        library.clickPreview(610,110,0);render(library,font,"descending");if(!"SLOWEST".equals(BridgeConfig.replaySort))throw new AssertionError("Sort direction did not change");
        render(new KeybindProfilesScreen(null),font,"keybind-profiles");render(new ReplayStorageScreen(null),font,"replay-storage");render(new PlacementAppearanceScreen(null),font,"modern-block-import");
        java.lang.reflect.Field createdField=RunHistory.Run.class.getField("created");createdField.setAccessible(true);int statsDay=0;for(RunHistory.Run stat:BridgeTracker.history().recent()){long savedCreated=stat.created;createdField.setLong(stat,System.currentTimeMillis()-(statsDay++%5)*60000L);StatsTracker.record(stat);createdField.setLong(stat,savedCreated);}StatsTracker.request("",null,BridgeStats.Period.TODAY);long statsWait=System.nanoTime()+5000000000L;while((StatsTracker.view()==null||!StatsTracker.current()||StatsTracker.view().totals.attempts<5)&&System.nanoTime()<statsWait)Thread.sleep(10);render(new StatisticsScreen(null),font,"statistics");
        BridgeSettingsScreen settings=new BridgeSettingsScreen();render(settings,font,"settings");Labels.click(settings,font,"Detection");render(settings,font,"detection");Labels.click(settings,font,"Pre-jump coordinate (jump -1t)");render(settings,font,"pre-jump-velocity-enabled");if(!BridgeConfig.showBridgeVelocity)throw new AssertionError("Pre-jump velocity toggle did not enable");Labels.click(settings,font,"Pre-jump coordinate (jump -1t)");
        Labels.click(settings,font,"Both axes + X-Z difference");render(settings,font,"both-axes-enabled");if(!BridgeConfig.showBothAxes)throw new AssertionError("Both axes toggle did not enable");Labels.click(settings,font,"Both axes + X-Z difference");
        Labels.click(settings,font,"Jump viewing angle (yaw)");render(settings,font,"jump-angle-enabled");if(!BridgeConfig.showJumpAngle)throw new AssertionError("Jump angle toggle did not enable");
        Labels.click(settings,font,"Jump angle 1 tick earlier");Labels.click(settings,font,"Show Yaw label");render(settings,font,"jump-angle-previous-tick");
        if(!BridgeConfig.jumpAnglePreviousTick||BridgeConfig.showYawLabel||!BridgeConfig.showJumpAngle)throw new AssertionError("Jump angle controls are not independent");
        Labels.click(settings,font,"Jump angle 1 tick earlier");Labels.click(settings,font,"Show Yaw label");Labels.click(settings,font,"Jump viewing angle (yaw)");
        Labels.click(settings,font,"Show angle on flats only");render(settings,font,"angle-on-flat-only");if(!BridgeConfig.angleOnFlatOnly)throw new AssertionError("Angle on flats toggle did not enable");Labels.click(settings,font,"Show angle on flats only");
        UpdateManager.installed="1.7.3";UpdateManager.release=new UpdateRelease("1.8.0","BridgeTap-1.8.0-OneClient.jar",new String(new char[64]).replace('\0','a'),100,false);
        UpdateManager.state=UpdateManager.State.AVAILABLE;render(new UpdateScreen(null),font,"update-available");
        UpdateManager.state=UpdateManager.State.DOWNLOADING;UpdateManager.downloaded=50;render(new UpdateScreen(null),font,"update-downloading");
        UpdateManager.state=UpdateManager.State.READY;render(new UpdateScreen(null),font,"update-restart");
        UpdateManager.state=UpdateManager.State.FAILED;UpdateManager.error="Downloaded update checksum mismatch";render(new UpdateScreen(null),font,"update-checksum-error");UpdateManager.state=UpdateManager.State.IDLE;
        BridgeColorsScreen colors=new BridgeColorsScreen();render(colors,font,"colors");colors.clickPreview(65,145,0);render(colors,font,"color-selected");colors.clickPreview(530,150,0);
        if(!"4".equals(BridgeConfig.colors[1]))throw new AssertionError("Swatch click did not update selected coordinate color");BridgeConfig.colors[1]="e";
        colors.clickPreview(65,335,0);colors.clickPreview(530,150,0);render(colors,font,"velo-color-selected");
        if(!"4".equals(BridgeConfig.colors[10])||!"e".equals(BridgeConfig.colors[1]))throw new AssertionError("Velo swatch is unreachable or overwrites coordinates");BridgeConfig.colors[10]="7";
        for(int part:new int[]{11,12,13,14}){colors.clickPreview(65,115+part*22,0);colors.clickPreview(530,150,0);render(colors,font,"new-color-"+part);if(!"4".equals(BridgeConfig.colors[part]))throw new AssertionError("New color is unreachable: "+part);}BridgeConfig.colors[11]="a";BridgeConfig.colors[12]="c";BridgeConfig.colors[13]="7";BridgeConfig.colors[14]="e";
        colors.clickPreview(242,89,0);render(colors,font,"technique-colors-page-1");for(int part=15;part<30;part++){colors.clickPreview(65,115+(part-15)*22,0);colors.clickPreview(530,150,0);render(colors,font,"technique-colors-selected");if(!"4".equals(BridgeConfig.colors[part]))throw new AssertionError("Technique color unreachable: "+part);BridgeConfig.colors[part]="b";}
        colors.clickPreview(242,89,0);render(colors,font,"technique-colors-page-2");for(int part=30;part<33;part++){colors.clickPreview(65,115+(part-30)*22,0);colors.clickPreview(530,150,0);render(colors,font,"technique-colors-last");if(!"4".equals(BridgeConfig.colors[part]))throw new AssertionError("Last technique color unreachable: "+part);BridgeConfig.colors[part]="b";}
        BridgeLayoutScreen layout=new BridgeLayoutScreen(settings);render(layout,font,"layout");int before=BridgeConfig.hudX;
        layout.clickPreview(15,15,0);layout.dragPreview(140,195);layout.releasePreview();render(layout,font,"layout-dragged");
        if(BridgeConfig.hudX<=before||BridgeConfig.hudY<=10)throw new AssertionError("Studio drag did not update both coordinates");
        java.lang.reflect.Field boundField=BridgeLayoutScreen.class.getDeclaredField("bounds");boundField.setAccessible(true);int[] b=((int[][])boundField.get(layout))[0];
        java.lang.reflect.Field sceneScale=BridgeLayoutScreen.class.getDeclaredField("sceneScale"),sceneX=BridgeLayoutScreen.class.getDeclaredField("sceneX"),sceneY=BridgeLayoutScreen.class.getDeclaredField("sceneY");
        sceneScale.setAccessible(true);sceneX.setAccessible(true);sceneY.setAccessible(true);float scale=sceneScale.getFloat(layout);
        int handleX=sceneX.getInt(layout)+Math.round(b[0]*scale)+Math.round(b[2]*scale),handleY=sceneY.getInt(layout)+Math.round(b[1]*scale)+Math.round(b[3]*scale);
        double oldScale=BridgeConfig.hudScale;layout.clickPreview(handleX,handleY,0);layout.dragPreview(handleX+30,handleY+18);layout.releasePreview();
        if(BridgeConfig.hudScale<=oldScale)throw new AssertionError("Lower-right handle did not resize the selected overlay");render(layout,font,"layout-resized");
        java.lang.reflect.Method key=BridgeLayoutScreen.class.getDeclaredMethod("key",int.class);key.setAccessible(true);key.invoke(layout,15);
        render(layout,font,"layout-fullscreen");b=((int[][])boundField.get(layout))[0];
        layout.clickPreview(b[0]+5,b[1]+5,0);layout.dragPreview(859,499);layout.releasePreview();render(layout,font,"layout-bottom-right");
        b=((int[][])boundField.get(layout))[0];
        if(b[0]+b[2]!=860||b[1]+b[3]!=500)throw new AssertionError("HUD cannot reach the bottom-right screen edges behind the hidden inspector");
        layout.clickPreview(b[0]+5,b[1]+5,0);layout.dragPreview(0,0);layout.releasePreview();render(layout,font,"layout-top-left");
        b=((int[][])boundField.get(layout))[0];
        if(b[0]!=0||b[1]!=0)throw new AssertionError("HUD cannot reach the top-left screen edges");
        // Select keystrokes through the floating inspector, then drag to a screen corner.
        key.invoke(layout,15);render(layout,font,"layout-inspector");layout.clickPreview(650,125,0);render(layout,font,"layout-inputs");
        java.lang.reflect.Field selection=BridgeLayoutScreen.class.getDeclaredField("selected");selection.setAccessible(true);
        if(selection.getInt(layout)!=2)throw new AssertionError("Floating inspector did not select recorded inputs");
        key.invoke(layout,15);render(layout,font,"layout-inputs-fullscreen");b=((int[][])boundField.get(layout))[2];
        layout.clickPreview(b[0]+5,b[1]+5,0);layout.dragPreview(859,499);layout.releasePreview();render(layout,font,"layout-inputs-bottom-right");
        b=((int[][])boundField.get(layout))[2];
        if(b[0]+b[2]!=860||b[1]+b[3]!=500)throw new AssertionError("Recorded inputs cannot reach the bottom-right screen edges");
        java.lang.reflect.Method current=BridgeHistoryScreen.class.getDeclaredMethod("current");current.setAccessible(true);RunHistory.Run selectedRun=(RunHistory.Run)current.invoke(library);
        String folderId=ReplayFolders.local().create("Training bridges");ReplayFolderScreen folders=new ReplayFolderScreen(library,selectedRun);render(folders,font,"replay-folders");
        java.lang.reflect.Field managerRows=ReplayFolderScreen.class.getDeclaredField("rows");managerRows.setAccessible(true);
        Labels.click(folders,font,"Actions...");Labels.click(folders,font,"Move to folder...");Labels.click(folders,font,"Training bridges");render(folders,font,"replay-folder-moved");
        if(!ReplayFolders.local().folderOf(selectedRun.id).equals(folderId))throw new AssertionError("Moving a replay did not update its folder");
        java.lang.reflect.Method openFolder=ReplayFolderScreen.class.getDeclaredMethod("go",String.class);openFolder.setAccessible(true);openFolder.invoke(folders,folderId);render(folders,font,"library-folder");
        if(((List<?>)managerRows.get(folders)).size()!=1)throw new AssertionError("Selecting a folder did not show its contents");
        IslandLibrary.save(new IslandTemplate("Practice island",1,1,1,0,64,0,Arrays.asList(new IslandTemplate.Block(0,0,0,"minecraft:sandstone",0))),"saved");
        IslandScreen islands=new IslandScreen(library,selectedRun);render(islands,font,"my-islands-first-open");
        java.lang.reflect.Field islandTab=IslandScreen.class.getDeclaredField("tab");islandTab.setAccessible(true);if(islandTab.getInt(islands)!=0||!IslandLibrary.list("defaults").isEmpty())throw new AssertionError("A fresh installation must open My islands without bundled islands");
        TestIslands.paired("Practice gap").write(IslandLibrary.folder("defaults").resolve("Practice gap.btisland"));islands=new IslandScreen(library,selectedRun);render(islands,font,"default-islands");if(islandTab.getInt(islands)!=4)throw new AssertionError("Islands kept from an earlier version are not shown");
        java.lang.reflect.Field islandKey=IslandScreen.class.getDeclaredField("choosingKey");islandKey.setAccessible(true);java.lang.reflect.Method islandTyped=BridgeScreen.class.getDeclaredMethod("m_29116903",char.class,int.class);islandTyped.setAccessible(true);
        Labels.click(islands,font,"Key: None");render(islands,font,"island-shortcut");if(!islandKey.getBoolean(islands))throw new AssertionError("Key button did not open the island shortcut dialog");
        islandTyped.invoke(islands,(char)27,1);render(islands,font,"island-shortcut-cancelled");if(islandKey.getBoolean(islands))throw new AssertionError("Escape did not close the island shortcut dialog");
        java.util.Set<Path> originals=new java.util.HashSet<>(IslandLibrary.list("saved"));
        Labels.click(islands,font,"Practice gap");Labels.click(islands,font,"More...");render(islands,font,"island-more");Labels.click(islands,font,"Save a copy");render(islands,font,"default-island-saved-copy");
        if(islandTab.getInt(islands)!=0||IslandLibrary.list("saved").size()!=originals.size()+1)throw new AssertionError("Save a copy did not select a personal copy");
        Path defaultCopy=IslandLibrary.list("saved").stream().filter(p->!originals.contains(p)).findFirst().orElseThrow(()->new AssertionError("Missing copied island"));
        if(!IslandTemplate.read(defaultCopy).name.equals("Practice gap"))throw new AssertionError("Copied wrong default island");IslandLibrary.delete(defaultCopy,"saved");
        Labels.click(islands,font,"Refresh");render(islands,font,"default-copy-removed");
        Labels.click(islands,font,"My islands");render(islands,font,"island-scenery");
        Labels.click(islands,font,"More...");Labels.click(islands,font,"Rename");render(islands,font,"island-rename");java.lang.reflect.Field renameText=IslandScreen.class.getDeclaredField("renameText");renameText.setAccessible(true);renameText.set(islands,"Renamed scenery");render(islands,font,"island-rename-edited");Labels.click(islands,font,"Save name");render(islands,font,"island-renamed");
        if(!IslandTemplate.read(IslandLibrary.list("saved").get(0)).name.equals("Renamed scenery"))throw new AssertionError("Rename island button did not save the new name");
        Labels.click(islands,font,"More...");Labels.click(islands,font,"Delete");render(islands,font,"island-delete-confirm");Labels.click(islands,font,"Cancel");render(islands,font,"island-delete-cancel");if(IslandLibrary.list("saved").size()!=1)throw new AssertionError("Cancel deleted the island");
        Labels.click(islands,font,"More...");Labels.click(islands,font,"Delete");render(islands,font,"island-delete-confirmed");Labels.click(islands,font,"Delete island");render(islands,font,"island-empty");if(!IslandLibrary.list("saved").isEmpty())throw new AssertionError("Delete island button did not remove the selected template");
        Labels.click(islands,font,"From a replay");render(islands,font,"island-copy-from-replay");if(islandTab.getInt(islands)!=1)throw new AssertionError("From replay tab no longer accessible");
        render(new IslandCopyScreen(islands),font,"island-copy-selection");
        java.lang.reflect.Field activeIsland=IslandOverlay.class.getDeclaredField("active"),islandParts=IslandOverlay.class.getDeclaredField("parts");activeIsland.setAccessible(true);islandParts.setAccessible(true);
        IslandTemplate pairedScenery=new IslandTemplate("Paired scenery",22,1,1,0,64,0,Arrays.asList(new IslandTemplate.Block(0,0,0,"minecraft:stone",0),new IslandTemplate.Block(21,0,0,"minecraft:stone",0)),0,1,0,true);activeIsland.set(null,pairedScenery);islandParts.set(null,new IslandParts(pairedScenery));IslandOverlay.resetFinish();
        IslandPlacementScreen placement=new IslandPlacementScreen(islands);render(placement,font,"island-placement-simple");placement.clickPreview(730,335,0);render(placement,font,"island-placement-controls");placement.clickPreview(730,90,0);render(placement,font,"island-part-menu");placement.clickPreview(730,143,0);render(placement,font,"island-finish-controls");
        placement.clickPreview(817,190,0);if(IslandOverlay.gap()!=21)throw new AssertionError("Finish gap plus button did not move the arrival island");
        render(placement,font,"island-gap-adjusted");placement.clickPreview(760,190,0);render(placement,font,"island-gap-focused");java.lang.reflect.Method typed=BridgeScreen.class.getDeclaredMethod("m_29116903",char.class,int.class);typed.setAccessible(true);
        typed.invoke(placement,'\0',14);typed.invoke(placement,'\0',14);render(placement,font,"island-gap-empty");typed.invoke(placement,'2',3);typed.invoke(placement,'8',9);render(placement,font,"island-gap-28");
        if(IslandOverlay.gap()!=28)throw new AssertionError("Typing the finish distance did not apply it");placement.clickPreview(780,330,0);render(placement,font,"island-rotated");if(IslandOverlay.rotation()!=90)throw new AssertionError("Rotate island button did not change orientation");placement.clickPreview(730,90,0);render(placement,font,"island-start-menu");placement.clickPreview(730,163,0);render(placement,font,"island-start-controls");placement.clickPreview(817,227,0);if(IslandOverlay.startHeight()!=1||IslandOverlay.finishHeight()!=0)throw new AssertionError("Start height control also moved the finish island");render(placement,font,"island-start-moved");IslandOverlay.disable();
        render(ReplayFolderScreen.home(),font,"replay-library-home");
        ReplayFolderScreen successful=ReplayFolderScreen.home();Labels.all(successful);Labels.filter(successful);render(successful,font,"replay-status-menu");Labels.click(successful,font,"Successes");render(successful,font,"replay-status-success");
        for(RunHistory.Run run:(List<RunHistory.Run>)managerRows.get(successful))if(!run.status.equals("SUCCESS"))throw new AssertionError("Successful-only filter contains a failed bridge");if(!BridgeConfig.replayStatus.equals("SUCCESS"))throw new AssertionError("Successful filter was not persisted");Labels.filter(successful);Labels.click(successful,font,"Clear filters");successful.m_47002234();BridgeConfig.replayStatus="ALL";
        BridgeTracker.history().importReplay(BridgeTracker.history().exportReplay(selectedRun));ReplayFolderScreen importedOnly=ReplayFolderScreen.home();Labels.all(importedOnly);Labels.filter(importedOnly);Labels.click(importedOnly,font,"Imported");render(importedOnly,font,"replay-source-imported");List<RunHistory.Run> imports=(List<RunHistory.Run>)managerRows.get(importedOnly);if(imports.size()!=1||!imports.get(0).isImported())throw new AssertionError("Imported-only filter did not isolate the imported replay");if(!BridgeConfig.replaySource.equals("IMPORTED"))throw new AssertionError("Import filter was not persisted");Labels.filter(importedOnly);Labels.click(importedOnly,font,"Clear filters");importedOnly.m_47002234();BridgeConfig.replaySource="ALL";
        render(new BridgeReplayDetailsScreen(folders,selectedRun),font,"expanded-bridge-coordinates");
        BridgeTracker.history().add("SUCCESS",3.95,4,"Z",Collections.emptyList(),new ReplayData(Arrays.asList(new ReplayData.Frame(.5,65,.5),new ReplayData.Frame(.5,68,29.5)),Arrays.asList(new ReplayData.Block(0,64,0,1,0,0,false),new ReplayData.Block(0,67,29,1,0,0,false),new ReplayData.Block(0,64,1,24,0,0,true),new ReplayData.Block(0,67,28,24,0,1,true)),false),"mcplayhd.net");ReplayFolderScreen modeLibrary=ReplayFolderScreen.home();Labels.all(modeLibrary);Labels.filter(modeLibrary);Labels.click(modeLibrary,font,ServerMode.Filter.SHORT.label);render(modeLibrary,font,"replay-mode-short");List<RunHistory.Run> modeRows=(List<RunHistory.Run>)managerRows.get(modeLibrary);if(modeRows.size()!=1||modeRows.get(0).mode()!=ServerMode.Mode.SHORT||!BridgeConfig.replayMode.equals("SHORT"))throw new AssertionError("Short-mode filter did not isolate the matching McPlay replay");BridgeConfig.replayMode="ALL";

        ReplayVideoExportScreen videoExport=new ReplayVideoExportScreen(folders,selectedRun);render(videoExport,font,"replay-video-export");videoExport.clickPreview(500,181,0);render(videoExport,font,"replay-video-fps");videoExport.clickPreview(500,255,0);java.lang.reflect.Field videoFps=ReplayVideoExportScreen.class.getDeclaredField("fps");videoFps.setAccessible(true);if(videoFps.getInt(videoExport)!=120)throw new AssertionError("Replay video rate dropdown did not select 120 FPS");render(videoExport,font,"replay-video-120");UiPreview exportHud=new UiPreview(font);exportHud.rect(0,0,860,500,0xFF243847);ReplayVideoOverlay.paint(exportHud,860,500,new ReplayData.Frame(1.4,66.1,8.9,0,0,0,0,false,false,0,0,0,24,0,new ReplayData.TickStats(1|4|16|256,0,0,0,1,0,7,12,0,.01,.08,.28)),"Opening / 1.0 Flat to 5b Late",.9,3.85,ReplayVideoOptions.defaults());exportHud.save("replay-video-keystrokes");ReplayVideoOverlay.ending(exportHud,860,500,"3.950");exportHud.save("replay-video-result");RunHistory.Run failedRun=BridgeTracker.history().recent().stream().filter(r->r.status.equals("FAILED")).findFirst().orElse(selectedRun);render(new ReplayFailureScreen(folders,failedRun),font,"replay-failure-analysis");

        IslandPresets.local().save("My bridge layout",pairedScenery,new IslandLayout(0,0,0,0,0,0,8,2,0,1,false));render(new IslandPresetsScreen(library),font,"island-presets");
        IslandPresets.Preset sharedPreset=IslandPresets.local().list().get(0);Path sharedFile=IslandPresetArchive.export(sharedPreset);Files.copy(sharedFile,IslandPresetArchive.folder("imports").resolve(sharedFile.getFileName()));IslandPresetImportScreen presetImport=new IslandPresetImportScreen(new IslandPresetsScreen(library));render(presetImport,font,"island-preset-import");int presetCount=IslandPresets.local().list().size();presetImport.clickPreview(710,155,0);if(IslandPresets.local().list().size()!=presetCount+1)throw new AssertionError("Preset import button did not create the shared layout");render(presetImport,font,"island-preset-imported");

        Files.createDirectories(Paths.get("config"));Files.write(Paths.get("config","bridgetap-clips.properties"),new byte[]{102,112,115,61,92,117,88,88,88,88});
        ClipScreen clips=new ClipScreen(library);render(clips,font,"video-clips");
        if(ClipCapture.fps()!=15||ClipCapture.seconds()!=30||ClipCapture.height()!=720)throw new AssertionError("Malformed clip preferences did not fall back to defaults");
        clips.clickPreview(150,181,0);render(clips,font,"video-buffer-on");if(!ClipCapture.enabled())throw new AssertionError("Video buffer toggle did not enable capture");
        clips.clickPreview(150,181,0);if(ClipCapture.enabled())throw new AssertionError("Video buffer toggle did not stop capture");
        clips.clickPreview(700,181,0);render(clips,font,"microphone-enabled");if(!ClipCapture.microphone())throw new AssertionError("Microphone option did not enable");clips.clickPreview(700,181,0);if(ClipCapture.microphone())throw new AssertionError("Microphone option did not disable");
        render(clips,font,"video-buffer-off");clips.clickPreview(350,230,0);render(clips,font,"video-frame-rates");clips.clickPreview(350,349,0);
        if(ClipCapture.fps()!=60)throw new AssertionError("60 FPS menu option did not change capture rate");
        render(clips,font,"video-60fps");clips.clickPreview(350,230,0);render(clips,font,"video-frame-rates-120");clips.clickPreview(350,371,0);
        if(ClipCapture.fps()!=120)throw new AssertionError("120 FPS menu option did not change capture rate");
        render(clips,font,"video-120fps");
        render(new PlacementAppearanceScreen(library),font,"block-appearance");
        UiPreview inputs=new UiPreview(font);inputs.rect(0,0,860,500,0xFF101722);ReplayInputOverlay.paint(new ScaledUiCanvas(inputs,50,30,3),0,0,new ReplayData.TickStats(1|4|16|256,0,0,0,0,0,0,0,0,0,0,0));inputs.save("inputs");
        ReplayShareScreen shareScreen=new ReplayShareScreen(folders,selectedRun);java.lang.reflect.Field preparingShare=ReplayShareScreen.class.getDeclaredField("preparing");preparingShare.setAccessible(true);((java.util.concurrent.CompletableFuture<?>)preparingShare.get(shareScreen)).get(10,java.util.concurrent.TimeUnit.SECONDS);render(shareScreen,font,"share-privacy-preview");
        Path portable=BridgeTracker.history().exportReplay(selectedRun);BridgeImportScreen replayImport=new BridgeImportScreen(new BridgeHistoryScreen(),folders);java.lang.reflect.Method readImport=BridgeImportScreen.class.getDeclaredMethod("read",Path.class);readImport.setAccessible(true);readImport.invoke(replayImport,portable);java.lang.reflect.Field readingImport=BridgeImportScreen.class.getDeclaredField("reading");readingImport.setAccessible(true);((java.util.concurrent.CompletableFuture<?>)readingImport.get(replayImport)).get(10,java.util.concurrent.TimeUnit.SECONDS);int beforeImport=BridgeTracker.history().saved().size();render(replayImport,font,"share-import-preview");if(BridgeTracker.history().saved().size()!=beforeImport)throw new AssertionError("Import preview saved without confirmation");replayImport.clickPreview(600,379,0);java.lang.reflect.Field addingImport=BridgeImportScreen.class.getDeclaredField("adding");addingImport.setAccessible(true);RunHistory.Run confirmedImport=(RunHistory.Run)((java.util.concurrent.CompletableFuture<?>)addingImport.get(replayImport)).get(10,java.util.concurrent.TimeUnit.SECONDS);render(replayImport,font,"share-import-confirmed");if(!ReplayFolders.local().label(ReplayFolders.local().folderOf(confirmedImport.id)).equals("Imported"))throw new AssertionError("Confirmed import folder missing");
        System.out.println("PASS: real screen previews, explicit import confirmation, filter/sort hit targets, color selection and HUD dragging without GL");
    }
    private static void testDetectionIntegration()throws Exception{
        java.lang.reflect.Method jump=BridgeTracker.class.getDeclaredMethod("recordJump",double.class,double.class,double.class,int.class,double.class);jump.setAccessible(true);
        for(int ticks:new int[]{3,4}){
            BridgeTracker.reset();BridgeConfig.preferredAxis="AUTO";
            java.lang.reflect.Field startZ=BridgeTracker.class.getDeclaredField("startZ");startZ.setAccessible(true);startZ.setDouble(null,.5);
            // Coordinates and columns from recorded 5b and 6b lates.
            for(int n=0;n<ticks;n++)PlacementEvidence.record(n,n,0,n+1,.5);jump.invoke(null,ticks==3?3.352:4.177,70.0,.5,ticks,1.20);
            if(!"X".equals(BridgeTracker.getCurrentAxis()))throw new AssertionError("AUTO axis detection ignored a short opening on X");
            if(!BridgeTracker.getEntries().get(0).getLabel().equals(ticks==3?"1.0 Flat":"1.05 Flat"))throw new AssertionError("Tracker did not use the opening flat rule");
            for(int n=0;n<2;n++)PlacementEvidence.record(ticks+3+n,ticks+n,0,ticks+n+1,.5);
            jump.invoke(null,ticks==3?5.326:6.160,71.0,.5,ticks+9,1.20);
            if(!BridgeTracker.getEntries().get(1).getLabel().equals(ticks==3?"5b Late":"6b Late"))throw new AssertionError("Tracker missed a late opening");
            if(!BridgeTracker.getEntries().get(0).getLabel().equals("Jump"))throw new AssertionError("The takeoff of a late is still labelled as a flat");
            for(int n=2;n<5;n++)PlacementEvidence.record(ticks+10+n,ticks+n,0,ticks+n+1,.5);
            jump.invoke(null,ticks==3?8.326:9.160,72.0,.5,ticks+18,1.20);
            if(!BridgeTracker.getEntries().get(2).getLabel().startsWith("Tap Speed"))throw new AssertionError("A later speed was mislabeled as an opening late");
        }
        for(int speedTicks:new int[]{9,10}){BridgeTracker.reset();BridgeConfig.preferredAxis="X";PlacementEvidence.record(1,0,0,1,.5);jump.invoke(null,.5,70.0,.5,3,1.20);for(int n=1;n<=4;n++)PlacementEvidence.record(3+n,n,0,n+1,.5);jump.invoke(null,4.2,71.0,.5,3+speedTicks,1.20);if(!BridgeTracker.getEntries().get(1).getLabel().equals(speedTicks==9?"4b Tap Speed #1":"4b Hold Speed #1"))throw new AssertionError("Tracker did not classify the 4b tap/hold speed");
            // The next jump places three columns but crosses four block edges.
            for(int n=5;n<=7;n++)PlacementEvidence.record(3+speedTicks+n-4,n,0,n+1,.5);jump.invoke(null,8.05,72.0,.5,3+2*speedTicks,1.20);if(BridgeTracker.getEntries().get(2).getLabel().startsWith("4b"))throw new AssertionError("Tracker mislabeled a three-column speed as 4b");
            if(!BridgeTracker.getEntries().get(0).getLabel().equals("1.0 Flat"))throw new AssertionError("A real flat lost its label");}
        BridgeTracker.reset();BridgeConfig.preferredAxis="AUTO";
        System.out.println("PASS: tracker integration for 1.0/1.05 flats, 5b/6b lates, 4b speeds and opening-only labels");
    }
}
