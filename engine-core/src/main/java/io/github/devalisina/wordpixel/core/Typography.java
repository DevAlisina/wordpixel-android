package io.github.devalisina.wordpixel.core;
import java.util.*;
import java.util.function.IntUnaryOperator;
/** Platform-independent typography validation and page-break constraints. */
public final class Typography {
 private Typography(){}
 public static int[] tabStops(String text,float scale){TreeSet<Integer> stops=new TreeSet<>();for(String part:text.split(",")){float value=Float.parseFloat(part.trim());if(!Float.isFinite(value)||value<=0||value>2000)throw new IllegalArgumentException("tab stop");stops.add(Math.max(1,Math.round(value*4/3*scale)));}if(stops.size()>64)throw new IllegalArgumentException("too many tab stops");int[] out=new int[stops.size()];int i=0;for(int stop:stops)out[i++]=stop;return out;}
 private static boolean enabled(RichDocument d,String key,int offset){for(RichDocument.Mark m:d.marks)if(m.kind().equals(key)&&m.start()<=offset&&m.end()>offset)return m.value().equals("true");for(RichDocument.Mark m:d.marks)if(m.kind().equals("named")&&m.start()<=offset&&m.end()>offset)return "true".equals(StyleCatalog.resolve(m.value(),d.styles).get(key));return false;}
 public static int adjustBreak(RichDocument d,int from,int split,int count,IntUnaryOperator start,IntUnaryOperator end){
  if(split<=from||split>=count)return split;int result=split;
  int pos=start.applyAsInt(split);int paragraph=pos;while(paragraph>0&&d.text.charAt(paragraph-1)!='\n'&&d.text.charAt(paragraph-1)!='\f')paragraph--;
  int first=split;while(first>from&&start.applyAsInt(first)>paragraph)first--;
  if(enabled(d,"widow",paragraph)&&first<split){int last=split;while(last+1<count&&end.applyAsInt(last)>0&&end.applyAsInt(last)<=d.text.length()&&d.text.charAt(end.applyAsInt(last)-1)!='\n'&&d.text.charAt(end.applyAsInt(last)-1)!='\f')last++;if(split-first==1&&first>from)result=first;else if(last==split&&split-first>=2&&split-1>from)result=split-1;}
  if(result==split&&first==split&&split>from){int prev=start.applyAsInt(split-1);while(prev>0&&d.text.charAt(prev-1)!='\n'&&d.text.charAt(prev-1)!='\f')prev--;if(enabled(d,"keepNext",prev)){int line=split-1;while(line>from&&start.applyAsInt(line)>prev)line--;if(line>from)result=line;}}
  return result;
 }
}
