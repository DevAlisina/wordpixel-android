package io.github.devalisina.wordpixel.core;
import java.io.*;import java.util.*;
/** Section boundaries are logical markers; each section has its own immutable sheet geometry. */
public final class Sections{
 private Sections(){}
 public record Part(int start,int end,RichDocument document){}
 public static String encode(RichDocument.Sheet sheet){try{ByteArrayOutputStream out=new ByteArrayOutputStream();DocumentCodec.write(new RichDocument("",Collections.emptyList(),sheet,0,false),out);return Base64.getEncoder().encodeToString(out.toByteArray());}catch(IOException e){throw new IllegalArgumentException("Section settings",e);}}
 public static RichDocument.Sheet decode(String value){if(value.length()>65536)throw new IllegalArgumentException("Section settings too large");try{return DocumentCodec.read(new ByteArrayInputStream(Base64.getDecoder().decode(value))).sheet;}catch(IOException|IllegalArgumentException e){throw new IllegalArgumentException("Section settings",e);}}
 public static RichDocument.Mark activeMark(RichDocument doc,int position){RichDocument.Mark selected=null;for(RichDocument.Mark mark:doc.marks)if(mark.kind().equals("section")&&mark.start()<position&&mark.start()<doc.text.length()&&doc.text.charAt(mark.start())=='\f'){try{decode(mark.value());selected=mark;}catch(IllegalArgumentException ignored){}}return selected;}
 public static RichDocument.Sheet activeSheet(RichDocument doc,int position){RichDocument.Mark mark=activeMark(doc,position);return mark==null?doc.sheet:decode(mark.value());}
 public static List<Part> split(RichDocument doc){List<Part> result=new ArrayList<>();RichDocument.Sheet sheet=doc.sheet;int from=0;for(RichDocument.Mark mark:doc.marks){if(!mark.kind().equals("section")||mark.start()<from||doc.text.charAt(mark.start())!='\f')continue;RichDocument.Sheet next;try{next=decode(mark.value());}catch(IllegalArgumentException e){continue;}result.add(part(doc,from,mark.start(),sheet));from=mark.start()+1;if(from<doc.text.length()&&doc.text.charAt(from)=='\n')from++;sheet=next;}result.add(part(doc,from,doc.text.length(),sheet));return result;}
 private static Part part(RichDocument d,int a,int b,RichDocument.Sheet sheet){List<RichDocument.Mark> marks=new ArrayList<>();for(RichDocument.Mark m:d.marks){if(m.kind().equals("section")||m.end()<=a||m.start()>=b)continue;marks.add(new RichDocument.Mark(Math.max(a,m.start())-a,Math.min(b,m.end())-a,m.kind(),m.value()));}return new Part(a,b,new RichDocument(d.text.substring(a,b),marks,sheet,d.direction,d.justify,d.styles));}
}
