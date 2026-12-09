package io.github.devalisina.wordpixel.core;
import java.util.Objects;
/** Physical drawing properties. Content is a shape name, resource ID or text-box content. */
public record DrawingSpec(String content,int widthTwips,int heightTwips,int rotation,int fill,int stroke,boolean crop) {
 public DrawingSpec {Objects.requireNonNull(content);if(widthTwips<240||widthTwips>86400||heightTwips<0||heightTwips>86400||rotation<0||rotation>359)throw new IllegalArgumentException("drawing geometry");}
 public static DrawingSpec defaults(String kind,String content){return new DrawingSpec(content,kind.equals("shape")?2100:6000,kind.equals("shape")?1350:kind.equals("box")?975:0,0,0x00000000,0xff426b9c,false);}
 public String encode(){return "D2;"+widthTwips+";"+heightTwips+";"+rotation+";"+fill+";"+stroke+";"+(crop?1:0)+";"+content;}
 public static DrawingSpec decode(String kind,String value){if(!value.startsWith("D2;"))return defaults(kind,value);String[] a=value.split(";",8);if(a.length!=8)throw new IllegalArgumentException("drawing data");return new DrawingSpec(a[7],Integer.parseInt(a[1]),Integer.parseInt(a[2]),Integer.parseInt(a[3]),Integer.parseInt(a[4]),Integer.parseInt(a[5]),a[6].equals("1"));}
 public DrawingSpec withContent(String value){return new DrawingSpec(value,widthTwips,heightTwips,rotation,fill,stroke,crop);}
}
