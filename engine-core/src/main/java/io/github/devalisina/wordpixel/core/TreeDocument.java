package io.github.devalisina.wordpixel.core;
import java.util.*;
/** Persistent paragraph tree. Nodes have local UTF-16 ranges and can be shared between revisions. */
public final class TreeDocument {
 public record Paragraph(String text,List<RichDocument.Mark> marks){public Paragraph{Objects.requireNonNull(text);marks=Collections.unmodifiableList(new ArrayList<>(marks));for(RichDocument.Mark m:marks)if(m.end()>text.length())throw new IllegalArgumentException("local mark");}}
 public record Section(RichDocument.Sheet sheet,List<Paragraph> paragraphs){public Section{paragraphs=Collections.unmodifiableList(new ArrayList<>(paragraphs));}}
 public final Section section;public final int direction;public final boolean justify;public final Map<String,StyleCatalog.Style> styles;
 private RichDocument projection;
 private TreeDocument(Section section,int direction,boolean justify,Map<String,StyleCatalog.Style> styles){this.section=section;this.direction=direction;this.justify=justify;this.styles=Collections.unmodifiableMap(new LinkedHashMap<>(styles));}
 public static TreeDocument from(RichDocument doc,TreeDocument previous){
  List<Paragraph> nodes=new ArrayList<>();List<RichDocument.Mark> active=new ArrayList<>();int mark=0;
  for(int[] range:doc.paragraphs()){int a=range[0],b=range[1];active.removeIf(m->m.end()<=a);while(mark<doc.marks.size()&&doc.marks.get(mark).start()<b){RichDocument.Mark m=doc.marks.get(mark++);if(m.end()>a)active.add(m);}List<RichDocument.Mark> local=new ArrayList<>();for(RichDocument.Mark m:active)if(m.end()>a&&m.start()<b)local.add(new RichDocument.Mark(Math.max(a,m.start())-a,Math.min(b,m.end())-a,m.kind(),m.value()));local.sort(Comparator.comparingInt(RichDocument.Mark::start).thenComparingInt(RichDocument.Mark::end).thenComparing(RichDocument.Mark::kind).thenComparing(RichDocument.Mark::value));nodes.add(new Paragraph(doc.text.substring(a,b),local));}
  if(previous!=null){List<Paragraph> old=previous.section.paragraphs();int prefix=0;while(prefix<Math.min(old.size(),nodes.size())&&old.get(prefix).equals(nodes.get(prefix))){nodes.set(prefix,old.get(prefix));prefix++;}int i=old.size()-1,j=nodes.size()-1;while(i>=prefix&&j>=prefix&&old.get(i).equals(nodes.get(j))){nodes.set(j,old.get(i));i--;j--;}}
  TreeDocument next=new TreeDocument(new Section(doc.sheet,nodes),doc.direction,doc.justify,doc.styles);next.projection=doc;return next;
 }
 public RichDocument flatten(){if(projection==null){StringBuilder text=new StringBuilder();List<RichDocument.Mark> marks=new ArrayList<>();for(Paragraph p:section.paragraphs()){int offset=text.length();text.append(p.text());for(RichDocument.Mark m:p.marks())marks.add(new RichDocument.Mark(offset+m.start(),offset+m.end(),m.kind(),m.value()));}projection=new RichDocument(text.toString(),marks,section.sheet(),direction,justify,styles);}return projection;}
 public TreeDocument withStyles(Map<String,StyleCatalog.Style> catalog){StyleCatalog.validate(catalog);return new TreeDocument(section,direction,justify,catalog);}
 @Override public boolean equals(Object o){return o instanceof TreeDocument&&flatten().equals(((TreeDocument)o).flatten());}
 @Override public int hashCode(){return flatten().hashCode();}
}
