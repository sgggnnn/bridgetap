package com.bridger.momentum;
import java.awt.image.BufferedImage;import java.io.*;import java.nio.file.*;import java.util.*;import java.util.zip.*;import javax.imageio.ImageIO;
public final class OverlaySelectionRegression {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static BitSet cells(OverlaySelectionScreen s)throws Exception{java.lang.reflect.Field f=s.getClass().getDeclaredField("cells");f.setAccessible(true);return (BitSet)f.get(s);}
 static class Canvas implements UiCanvas {public void rect(int x,int y,int w,int h,int c){}public void text(String s,int x,int y,int c){}public int width(String s){return s.length()*6;}public void textScaled(String s,int x,int y,int c,float scale){}public void image(BufferedImage b,double x,double y,double w,double h,int c){}}
 static byte[] bytes(BufferedImage image)throws Exception{ByteArrayOutputStream out=new ByteArrayOutputStream();ImageIO.write(image,"png",out);return out.toByteArray();}
 public static void main(String[] args)throws Exception{
  BufferedImage image=new BufferedImage(4,4,BufferedImage.TYPE_INT_ARGB);for(int y=0;y<4;y++)for(int x=0;x<4;x++)image.setRGB(x,y,x<2?0x80FFFFFF:0xFF808080);
  BitSet bits=new BitSet();bits.set(0);OverlayRecolor.Selection mask=new OverlayRecolor.Selection(4,4,bits);bits.set(1);check(mask.count()==1,"Selection shares mutable bits");
  String path="assets/minecraft/textures/block/sandstone.png";OverlayRecolor.Settings settings=OverlayRecolor.Settings.color(0x0000FF).selected(path,mask);BufferedImage edited=OverlayRecolor.apply(image,settings);
  check(edited.getRGB(0,0)==0x800000FF&&edited.getRGB(1,0)==image.getRGB(1,0),"Mask changed unselected pixels or alpha");
  check(mask.includes(1,1,8,8)&&!mask.includes(2,0,8,8),"Export selection scale mismatch");
  check(settings.forTexture("assets/minecraft/textures/blocks/sandstone_normal.png").active(),"Modern sandstone alias lost its selection");check(!settings.forTexture("assets/minecraft/textures/blocks/sandstone_top.png").active(),"Mask leaked into other textures");
  Path root=Files.createTempDirectory("selection-export"),pack=root.resolve("pack.zip"),out=Files.createDirectories(root.resolve("out"));byte[] original=bytes(image);
  try(ZipOutputStream zip=new ZipOutputStream(Files.newOutputStream(pack))){for(String name:new String[]{path,"assets/minecraft/textures/block/sandstone_top.png"}){zip.putNextEntry(new ZipEntry(name));zip.write(original);zip.closeEntry();}}
  SkyOverlayCreator.CreateResult result=SandstoneOverlayCreator.createOverlay(pack.toFile(),out.toFile(),"Selected",true,settings);check(result.success,result.message);
  try(ZipFile zip=new ZipFile(result.outputFile)){BufferedImage selected=ImageIO.read(zip.getInputStream(zip.getEntry("assets/minecraft/textures/blocks/sandstone_normal.png")));check(selected.getRGB(0,0)==0x800000FF&&selected.getRGB(1,0)==0x80FFFFFF,"Export differs from selected preview");ByteArrayOutputStream copy=new ByteArrayOutputStream();InputStream in=zip.getInputStream(zip.getEntry("assets/minecraft/textures/blocks/sandstone_top.png"));byte[] buf=new byte[1024];int n;while((n=in.read(buf))!=-1)copy.write(buf,0,n);in.close();check(Arrays.equals(original,copy.toByteArray()),"Unselected layer bytes changed");}
  OverlayRecolor.Preview preview=new OverlayRecolor.Preview(image,path,0,1,OverlayRecolor.Settings.original());OverlaySelectionScreen screen=new OverlaySelectionScreen(null,preview,0x0000FF,null,value->{});Canvas canvas=new Canvas();
  screen.drawPreview(canvas,-1,-1);screen.clickPreview(200,200,0);screen.releasePreview();check(cells(screen).cardinality()==1,"Brush did not select one cell");
  screen.drawPreview(canvas,-1,-1);screen.clickPreview(800,285,0);screen.drawPreview(canvas,-1,-1);screen.clickPreview(200,200,0);screen.dragPreview(470,450);screen.releasePreview();check(cells(screen).cardinality()==9,"Rectangle drag selection mismatch");
  screen.drawPreview(canvas,-1,-1);screen.clickPreview(800,464,0);check(cells(screen).cardinality()==1,"Undo failed");screen.drawPreview(canvas,-1,-1);screen.clickPreview(980,510,0);check(cells(screen).isEmpty(),"Clear failed");
  screen.drawPreview(canvas,-1,-1);screen.clickPreview(800,322,0);screen.drawPreview(canvas,-1,-1);screen.clickPreview(200,200,0);check(cells(screen).cardinality()==8,"Similar color selection mismatch");screen.drawPreview(canvas,-1,-1);screen.clickPreview(980,464,0);check(cells(screen).cardinality()==8&&!cells(screen).get(0),"Invert failed");
  System.out.println("PASS: immutable masks, scaled regions, exact unselected pixels/alpha/layers, modern export aliases, brush/rectangle/color selection, undo/clear/invert");
 }
}
