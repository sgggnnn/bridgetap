import com.bridger.momentum.*;
import java.nio.file.*;
import java.awt.image.BufferedImage;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;
public final class IslandMaterialsPreview {
    public static void main(String[] args)throws Exception{
        Class.forName("net.minecraft.init.Bootstrap").getMethod("func_151354_b").invoke(null);
        BufferedImage font;try(ZipFile zip=new ZipFile(args[0])){font=ImageIO.read(zip.getInputStream(zip.getEntry("assets/minecraft/textures/font/ascii.png")));}
        Path sample=Files.createTempFile("bastion-preview-",".btisland");IslandTemplate island;try(java.io.InputStream in=IslandMaterialsPreview.class.getResourceAsStream("/assets/bridgetap/islands/examples/Bastion.btisland")){Files.copy(in,sample,StandardCopyOption.REPLACE_EXISTING);island=IslandTemplate.read(sample);}finally{Files.deleteIfExists(sample);}
        IslandMaterialsScreen screen=new IslandMaterialsScreen(new IslandScreen(null),island);
        java.lang.reflect.Field blockCatalog=ModernAppearance.class.getDeclaredField("catalog");blockCatalog.setAccessible(true);blockCatalog.set(null,new ModernBlockCatalog(Paths.get(args[1])));
        UiPreview canvas=new UiPreview(font);screen.drawPreview(canvas,-10,-10);java.lang.reflect.Method save=UiPreview.class.getDeclaredMethod("save",String.class);save.setAccessible(true);save.invoke(canvas,"island-materials");
        java.lang.reflect.Field palette=IslandMaterialsScreen.class.getDeclaredField("island");palette.setAccessible(true);
        screen.clickPreview(700,210,0);IslandTemplate edited=(IslandTemplate)palette.get(screen);if(edited==island||!IslandMaterials.palette(edited).contains("modern:polished_blackstone_bricks"))throw new AssertionError("Replace material button did not edit the island");
        screen.drawPreview(canvas,-10,-10);save.invoke(canvas,"island-materials-edited");
        int count=IslandLibrary.list("saved").size();screen.clickPreview(700,405,0);if(IslandLibrary.list("saved").size()!=count+1)throw new AssertionError("Save action did not add a personal island");
        System.out.println("PASS: material screen paints and its replace action edits the selected island");
    }
}
