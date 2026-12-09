package io.github.devalisina.wordpixel.core;
public record CellFormat(int foreground,int background,int border,int size,boolean bold,boolean italic,String align,int borderWidth) {
 public CellFormat {if(size<6||size>72||borderWidth<0||borderWidth>8||!(align.equals("Start")||align.equals("Center")||align.equals("End")))throw new IllegalArgumentException("cell format");}
 public static CellFormat normal(){return new CellFormat(0xff000000,0x00000000,0xff426b9c,9,false,false,"Start",1);}
 public String encode(){return foreground+","+background+","+border+","+size+","+(bold?1:0)+","+(italic?1:0)+","+align+","+borderWidth;}
 public static CellFormat decode(String value){String[] p=value.split(",",-1);if(p.length!=8)throw new IllegalArgumentException("cell format");return new CellFormat(Integer.parseInt(p[0]),Integer.parseInt(p[1]),Integer.parseInt(p[2]),Integer.parseInt(p[3]),p[4].equals("1"),p[5].equals("1"),p[6],Integer.parseInt(p[7]));}
}
