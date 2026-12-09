package io.github.devalisina.wordpixel.core;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Bounded reader for SFNT/OpenType metadata, including each face in a TTC. */
public final class FontMetadata {
 public record Axis(String tag,float min,float defaultValue,float max) {}
 public record Face(int index,String family,String style,int weight,boolean italic,int embeddingFlags,List<Axis> axes) {}
 private record Table(long offset,long length) {}
 private FontMetadata(){}
 public static List<Face> read(File file)throws IOException{
  try(RandomAccessFile in=new RandomAccessFile(file,"r")){
   if(in.length()<12)throw new IOException("Truncated font");
   int magic=in.readInt(); List<Long> offsets=new ArrayList<>();
   if(magic==0x74746366){in.readInt();long n=u32(in);if(n<1||n>128||12+4*n>in.length())throw new IOException("Invalid collection");for(int i=0;i<n;i++)offsets.add(u32(in));}
   else offsets.add(0L);
   List<Face> faces=new ArrayList<>();for(int i=0;i<offsets.size();i++)faces.add(face(in,offsets.get(i),i));return Collections.unmodifiableList(faces);
  }
 }
 private static long u32(RandomAccessFile in)throws IOException{return Integer.toUnsignedLong(in.readInt());}
 private static void range(RandomAccessFile in,long o,long n)throws IOException{if(o<0||n<0||o>in.length()||n>in.length()-o)throw new IOException("Invalid font offset");}
 private static Face face(RandomAccessFile in,long off,int index)throws IOException{
  range(in,off,12);in.seek(off);int magic=in.readInt();if(magic!=0x00010000&&magic!=0x4f54544f&&magic!=0x74727565&&magic!=0x74797031)throw new IOException("Unsupported font signature");
  int n=in.readUnsignedShort();if(n<1||n>512)throw new IOException("Invalid table count");range(in,off+12,16L*n);in.seek(off+12);
  Map<Integer,Table> tables=new HashMap<>();for(int i=0;i<n;i++){int tag=in.readInt();in.readInt();long p=u32(in),len=u32(in);range(in,p,len);tables.put(tag,new Table(p,len));}
  Map<Integer,String> names=new HashMap<>();Map<Integer,Integer> scores=new HashMap<>();
  Table name=tables.get(0x6e616d65);if(name!=null&&name.length>=6){in.seek(name.offset);in.readUnsignedShort();int count=in.readUnsignedShort(),storage=in.readUnsignedShort();if(count>4096||6L+12L*count>name.length)throw new IOException("Invalid name records");
   for(int j=0;j<count;j++){in.seek(name.offset+6+12L*j);int platform=in.readUnsignedShort(),encoding=in.readUnsignedShort(),language=in.readUnsignedShort(),id=in.readUnsignedShort(),len=in.readUnsignedShort(),p=in.readUnsignedShort();if(id!=1&&id!=2&&id!=16&&id!=17)continue;if(len==0||len>4096||storage+(long)p+len>name.length)continue;
    int score=platform==3?(language==0x409?5:4):platform==0?3:platform==1?1:0;if(score==0||score<=scores.getOrDefault(id,0))continue;byte[] b=new byte[len];in.seek(name.offset+storage+p);in.readFully(b);String s=new String(b,platform==1?StandardCharsets.ISO_8859_1:StandardCharsets.UTF_16BE).replace("\u0000","").trim();if(!s.isEmpty()){names.put(id,s);scores.put(id,score);}
   }
  }
  int weight=400,flags=0;boolean italic=false;Table os=tables.get(0x4f532f32);if(os!=null&&os.length>=10){in.seek(os.offset+4);weight=Math.max(1,Math.min(1000,in.readUnsignedShort()));in.skipBytes(2);flags=in.readUnsignedShort();if(os.length>=64){in.seek(os.offset+62);italic=(in.readUnsignedShort()&1)!=0;}}
  String style=names.getOrDefault(17,names.getOrDefault(2,"Regular"));italic|=style.toLowerCase(Locale.ROOT).contains("italic")||style.toLowerCase(Locale.ROOT).contains("oblique");
  List<Axis> axes=new ArrayList<>();Table fv=tables.get(0x66766172);if(fv!=null&&fv.length>=16){in.seek(fv.offset+4);int start=in.readUnsignedShort();in.readUnsignedShort();int count=in.readUnsignedShort(),size=in.readUnsignedShort();if(count>64||size<20||start+(long)count*size>fv.length)throw new IOException("Invalid variation axes");
   for(int j=0;j<count;j++){in.seek(fv.offset+start+(long)j*size);byte[] tag=new byte[4];in.readFully(tag);String t=new String(tag,StandardCharsets.US_ASCII);float min=in.readInt()/65536f,def=in.readInt()/65536f,max=in.readInt()/65536f;if(t.matches("[A-Za-z0-9 ]{4}")&&min<=def&&def<=max)axes.add(new Axis(t,min,def,max));}
  }
  return new Face(index,names.getOrDefault(16,names.getOrDefault(1,"Unknown family")),style,weight,italic,flags,Collections.unmodifiableList(axes));
 }
}
