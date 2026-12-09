package io.github.devalisina.wordpixel.core;
/** Window size in dp, not physical display pixels. Document metrics remain independent. */
public final class AdaptiveUi {
 private AdaptiveUi(){}
 public enum Density { COMPACT, STANDARD, LARGE }
 public enum Placement { AUTO, TOP, BOTTOM }
 public record Metrics(int icon,int touch,int padding,int text,int caption,int row){}
 public record Policy(int width,int height,boolean compact,boolean collapse,boolean sidePanels,boolean hideRulers,boolean bottom,int primarySlots,int paletteColumns){}
 public static Metrics metrics(Density d,float fontScale){int icon=d==Density.COMPACT?20:d==Density.LARGE?28:24,touch=d==Density.LARGE?56:48,pad=d==Density.COMPACT?4:d==Density.LARGE?12:8,text=d==Density.COMPACT?12:d==Density.LARGE?16:14;float scale=Math.max(1,Math.min(3,fontScale));return new Metrics(icon,touch,pad,text,text-2,Math.max(touch,(int)Math.ceil(text*scale*1.6+12)));}
 public static Policy resolve(int width,int height,float fontScale,Density density,Placement placement,boolean keyboard,boolean preferredCompact){Metrics m=metrics(density,fontScale);width=Math.max(1,width);height=Math.max(1,height);boolean shortWindow=height<360;boolean compact=preferredCompact||width<360||fontScale>=1.5f||shortWindow;boolean collapse=keyboard||height<260;boolean bottom=placement==Placement.BOTTOM||placement==Placement.AUTO&&width<360&&!keyboard;int slots=Math.max(0,Math.min(6,(width-Math.max(96,(int)(72*Math.max(1,fontScale)))-m.touch())/m.touch()));return new Policy(width,height,compact,collapse,width>=600&&!shortWindow,height<440||keyboard,bottom,slots,Math.max(1,Math.min(8,(width-24)/(m.touch()+4))));}
}
