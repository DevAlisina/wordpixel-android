package io.github.devalisina.wordpixel.core;
import java.util.*;
/** Drawing resource, physical size, paragraph anchoring and local drawing layer. */
public record DrawingSpec(String content,int widthTwips,int heightTwips,int rotation,int fill,int stroke,boolean crop,String wrap,int xTwips,int yTwips,int z,String group) {
 public DrawingSpec(String content,int widthTwips,int heightTwips,int rotation,int fill,int stroke,boolean crop){this(content,widthTwips,heightTwips,rotation,fill,stroke,crop,"INLINE",0,0,0,"");}
 public DrawingSpec{Objects.requireNonNull(content);Objects.requireNonNull(group);if(widthTwips<240||widthTwips>86400||heightTwips<0||heightTwips>86400||rotation<0||rotation>359||!Arrays.asList("INLINE","SQUARE","BEHIND","FRONT").contains(wrap)||xTwips<0||xTwips>86400||yTwips<0||yTwips>86400||z< -100000||z>100000||!group.matches("[a-zA-Z0-9-]{0,64}"))throw new IllegalArgumentException("drawing geometry");}
 public static DrawingSpec defaults(String kind,String content){return new DrawingSpec(content,kind.equals("shape")?2100:6000,kind.equals("shape")?1350:kind.equals("box")?975:0,0,0x00000000,0xff426b9c,false);}
 public String encode(){return "D3;"+widthTwips+";"+heightTwips+";"+rotation+";"+fill+";"+stroke+";"+(crop?1:0)+";"+wrap+";"+xTwips+";"+yTwips+";"+z+";"+group+";"+content;}
 public static DrawingSpec decode(String kind,String value){if(value.startsWith("D3;")){String[] a=value.split(";",13);if(a.length!=13)throw new IllegalArgumentException("drawing data");return new DrawingSpec(a[12],Integer.parseInt(a[1]),Integer.parseInt(a[2]),Integer.parseInt(a[3]),Integer.parseInt(a[4]),Integer.parseInt(a[5]),a[6].equals("1"),a[7],Integer.parseInt(a[8]),Integer.parseInt(a[9]),Integer.parseInt(a[10]),a[11]);}if(!value.startsWith("D2;"))return defaults(kind,value);String[] a=value.split(";",8);if(a.length!=8)throw new IllegalArgumentException("drawing data");return new DrawingSpec(a[7],Integer.parseInt(a[1]),Integer.parseInt(a[2]),Integer.parseInt(a[3]),Integer.parseInt(a[4]),Integer.parseInt(a[5]),a[6].equals("1"));}
 public DrawingSpec withContent(String value){return new DrawingSpec(value,widthTwips,heightTwips,rotation,fill,stroke,crop,wrap,xTwips,yTwips,z,group);}
 public DrawingSpec withSize(int w,int h){return new DrawingSpec(content,w,h,rotation,fill,stroke,crop,wrap,xTwips,yTwips,z,group);}
 public DrawingSpec withPlacement(String mode,int x,int y,int layer,String id){return new DrawingSpec(content,widthTwips,heightTwips,rotation,fill,stroke,crop,mode,x,y,layer,id);}
}
