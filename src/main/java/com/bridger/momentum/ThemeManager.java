package com.bridger.momentum;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Local menu style settings, independent of replay data and OneClient configuration. */
public final class ThemeManager {
    public enum Appearance {
        FROST("Frost"),MIDNIGHT("Midnight"),PAPER("Paper"),INVENTORY("Inventory"),CLASSIC("Classic"),NOIR("Noir"),EXPLORER("Slate"),WAYPOINTS("Carbon");
        public final String title;
        Appearance(String title){this.title=title;}
        /** Styles that were replaced keep their players on the closest new one. */
        private static Appearance read(String name,Appearance fallback){
            switch(name){
                case "DARK_GLASS":return FROST;case "LIGHT_GLASS":return PAPER;case "OLED":return NOIR;case "VANILLA":return CLASSIC;
                default:return choice(Appearance.class,name,fallback);
            }
        }
        /** The other styles keep fixed colors. */
        public boolean colored(){return this==FROST||this==MIDNIGHT||this==PAPER||this==NOIR;}
        /** Styles that exist in a light and in a dark mode. */
        public boolean modes(){return this==FROST||this==MIDNIGHT||this==PAPER||this==INVENTORY;}
        /** Mode of the style before the player changes it. */
        boolean lightFirst(){return this==PAPER||this==INVENTORY;}
        /** Styles that show the blurred world behind them. */
        public boolean blurred(){return this==FROST||this==CLASSIC;}
    }
    /** Accent of the previous styles. It was written to every file, so it is not a choice of the player. */
    private static final int FORMER_ACCENT=0xFFFF6B00;
    public static final class Settings {
        public final Appearance appearance;
        /** Chosen accent, or 0 for the one of the style. */
        public final int accent;
        public final int blurRadius,tint;
        /** Styles the player moved to their other mode. Each style remembers its own. */
        private final Set<Appearance> switched;
        public Settings(Appearance appearance,int accent,int blur,int tint){this(appearance,accent,blur,tint,Collections.<Appearance>emptySet());}
        private Settings(Appearance appearance,int accent,int blur,int tint,Set<Appearance> switched){
            this.switched=switched;this.appearance=appearance==null?Appearance.EXPLORER:appearance;this.accent=accent==0?0:0xFF000000|accent;blurRadius=clamp(blur,0,30);this.tint=clamp(tint,30,95);
        }
        public static Settings defaults(){return new Settings(Appearance.EXPLORER,0,14,66);}
        public Settings appearance(Appearance value){return new Settings(value,accent,blurRadius,tint,switched);}
        public Settings accent(int value){return new Settings(appearance,value==0?0:0xFF000000|value,blurRadius,tint,switched);}
        public Settings blur(int value){return new Settings(appearance,accent,value,tint,switched);}
        public Settings tint(int value){return new Settings(appearance,accent,blurRadius,value,switched);}
        /** Whether a style is shown with dark text on light surfaces. */
        public boolean light(Appearance style){return style.lightFirst()!=switched.contains(style);}
        /** Puts the current style in light or dark mode. Styles with a single look do not change. */
        public Settings light(boolean value){
            if(!appearance.modes())return this;EnumSet<Appearance> next=EnumSet.noneOf(Appearance.class);next.addAll(switched);if(value==appearance.lightFirst())next.remove(appearance);else next.add(appearance);
            return new Settings(appearance,accent,blurRadius,tint,Collections.unmodifiableSet(next));
        }
        int accentOr(int own){return accent==0?own:accent;}
        public boolean blurEnabled(){return appearance.blurred()&&blurRadius>0;}
        public int effectiveBlur(){return !blurEnabled()?0:appearance==Appearance.CLASSIC?Math.max(1,Math.round(blurRadius*.6f)):Math.min(30,Math.round(blurRadius*1.35f));}
    }
    private static int clamp(int value,int low,int high){return Math.max(low,Math.min(high,value));}
    private static final class Local {static final ThemeManager INSTANCE=new ThemeManager(Paths.get("config/bridgetap/bridgeglass-theme.json"));}
    public static ThemeManager local(){return Local.INSTANCE;}
    private final Path file;private volatile Settings current=Settings.defaults();private boolean dirty;private long lastChange;private String status="";
    public ThemeManager(Path file){this.file=file;load();}
    public Settings current(){return current;}
    public String status(){return status;}
    public synchronized void set(Settings value){if(value==null)throw new IllegalArgumentException("Missing theme");current=value;dirty=true;lastChange=System.nanoTime();status="Preview updated. Changes save automatically.";}
    private static <T extends Enum<T>> T choice(Class<T> type,String value,T fallback){try{return Enum.valueOf(type,value);}catch(IllegalArgumentException|NullPointerException invalid){return fallback;}}
    private static String string(JsonObject json,String key,String fallback){try{return json.get(key).getAsString();}catch(RuntimeException invalid){return fallback;}}
    private static int number(JsonObject json,String key,int fallback){try{double value=json.get(key).getAsDouble();return Double.isFinite(value)?(int)Math.max(Integer.MIN_VALUE,Math.min(Integer.MAX_VALUE,value)):fallback;}catch(RuntimeException invalid){return fallback;}}
    private static Set<Appearance> modes(JsonObject json){
        EnumSet<Appearance> switched=EnumSet.noneOf(Appearance.class);if(!json.has("modes")||!json.get("modes").isJsonObject())return switched;JsonObject modes=json.getAsJsonObject("modes");
        for(Appearance style:Appearance.values())if(style.modes()&&string(modes,style.name(),"").equals(style.lightFirst()?"DARK":"LIGHT"))switched.add(style);return Collections.unmodifiableSet(switched);
    }
    private void load(){
        if(!Files.isRegularFile(file)){migrate();return;}
        try{
            if(Files.size(file)>16384)throw new IOException("Theme too large");
            JsonElement parsed=new JsonParser().parse(new String(Files.readAllBytes(file),StandardCharsets.UTF_8));if(!parsed.isJsonObject())throw new IOException("Expected object");JsonObject json=parsed.getAsJsonObject();
            if(number(json,"version",1)!=1)throw new IOException("Unsupported theme version");Settings d=Settings.defaults();String hex=string(json,"accent","");if(hex.startsWith("#"))hex=hex.substring(1);
            int accent=hex.matches("[0-9a-fA-F]{6}")?0xFF000000|(int)Long.parseLong(hex,16):0;if(!json.has("tint")&&accent==FORMER_ACCENT)accent=0;
            String saved=string(json,"appearance","");current=new Settings(Appearance.read(saved,d.appearance),accent,number(json,"blurRadius",d.blurRadius),number(json,"tint",d.tint),modes(json));
            if(!saved.equals(current.appearance.name()))dirty=true;
            // Files from before the Explorer style move to it once; the other choices are kept.
            if(!json.has("explorer")){current=current.appearance(Appearance.EXPLORER);dirty=true;}
        }catch(IOException|RuntimeException|StackOverflowError invalid){status="Invalid theme settings; defaults are active.";}
    }
    private void migrate(){
        Path previous=file.resolveSibling("polyglass-theme.json");
        if(!previous.equals(file)&&Files.isRegularFile(previous)){ThemeManager old=new ThemeManager(previous);if(old.status.isEmpty()){current=old.current;dirty=true;return;}}
        Path legacy=file.resolveSibling("menu-theme.properties");try{
            if(!Files.isRegularFile(legacy)||Files.size(legacy)>65536)return;Properties p=new Properties();try(InputStream in=Files.newInputStream(legacy)){p.load(in);}String hex=p.getProperty("accent","");
            if(hex.matches("[0-9a-fA-F]{6}")){int color=Integer.parseInt(hex,16);if(color!=0xFF851B&&color!=0xFF6B00)current=current.accent(color);dirty=true;}
        }catch(IOException|IllegalArgumentException ignored){}
    }
    public synchronized void tick(){if(dirty&&System.nanoTime()-lastChange>500000000L)try{flush();}catch(IOException ex){status="Could not save theme settings.";}}
    public synchronized void flush()throws IOException{
        if(!dirty)return;Settings s=current;JsonObject json=new JsonObject();json.addProperty("version",1);json.addProperty("explorer",true);json.addProperty("appearance",s.appearance.name());json.addProperty("accent",s.accent==0?"":String.format(Locale.ROOT,"#%06X",s.accent&0xFFFFFF));json.addProperty("blurRadius",s.blurRadius);json.addProperty("tint",s.tint);
        JsonObject modes=new JsonObject();for(Appearance style:Appearance.values())if(style.modes())modes.addProperty(style.name(),s.light(style)?"LIGHT":"DARK");json.add("modes",modes);
        byte[] bytes=new GsonBuilder().setPrettyPrinting().create().toJson(json).getBytes(StandardCharsets.UTF_8);Path target=file.toAbsolutePath();Files.createDirectories(target.getParent());Path temp=Files.createTempFile(target.getParent(),"bridgeglass-",".tmp");
        try{Files.write(temp,bytes);try{Files.move(temp,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException unsupported){Files.move(temp,target,StandardCopyOption.REPLACE_EXISTING);}dirty=false;status="Theme saved.";}finally{Files.deleteIfExists(temp);}
    }
}
