package io.github.devalisina.wordpixel.core;
import java.util.*;
/** Structured projection for future WordprocessingML adapters. Offsets refer to the logical buffer. */
public final class DocumentTree {
 public record Run(int start,int end,String text,Map<String,String> properties){}
 public record Paragraph(int start,int end,Map<String,String> properties,List<Run> runs){}
 public record Section(RichDocument.Sheet page,List<Paragraph> paragraphs){}
 private static boolean paragraphKind(String k){return k.equals("align")||k.equals("indent")||k.equals("line")||k.equals("list")||k.equals("named")||k.equals("direction")||k.equals("before")||k.equals("after")||k.equals("firstIndent")||k.equals("tabs")||k.equals("widow")||k.equals("keepNext");}
 public static Section project(RichDocument d){List<Paragraph> paragraphs=new ArrayList<>();for(int[] p:d.paragraphs()){int a=p[0],b=p[1];Map<String,String> props=new LinkedHashMap<>();TreeSet<Integer> boundaries=new TreeSet<>();boundaries.add(a);boundaries.add(b);List<RichDocument.Mark> local=new ArrayList<>();for(RichDocument.Mark m:d.marks)if(m.start()<b&&m.end()>a){if(paragraphKind(m.kind()))props.put(m.kind(),m.value());else{local.add(m);boundaries.add(Math.max(a,m.start()));boundaries.add(Math.min(b,m.end()));}}List<Run> runs=new ArrayList<>();Integer prev=null;for(int point:boundaries){if(prev!=null&&point>prev){Map<String,String> format=new LinkedHashMap<>();for(RichDocument.Mark m:local)if(m.start()<=prev&&m.end()>=point)format.put(m.kind(),m.value());runs.add(new Run(prev,point,d.text.substring(prev,point),Collections.unmodifiableMap(format)));}prev=point;}paragraphs.add(new Paragraph(a,b,Collections.unmodifiableMap(props),Collections.unmodifiableList(runs)));}return new Section(d.sheet,Collections.unmodifiableList(paragraphs));}
 private DocumentTree(){}
}
