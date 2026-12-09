package io.github.devalisina.wordpixel.core;
import java.util.*;
/** Logical document; positions are UTF-16 offsets. Page dimensions are twips. */
public final class Document {
 public enum Direction { AUTO, LTR, RTL }
 public enum Alignment { START, CENTER, END, JUSTIFY }
 public record Page(int width, int height, int margin) { public Page { if(margin<0 || width<=2L*margin || height<=2L*margin) throw new IllegalArgumentException("Invalid page"); } public static Page a4(){return new Page(11906,16838,1134);} }
 public record Style(String family, int halfPoints, boolean bold, boolean italic, boolean underline, int color) { public Style { Objects.requireNonNull(family); if(halfPoints<2 || halfPoints>400) throw new IllegalArgumentException("Font size"); } public static Style normal(){return new Style("",24,false,false,false,0xff202124);} }
 public record Run(String text, Style style) { public Run { Objects.requireNonNull(text); Objects.requireNonNull(style); if(text.contains("\n")) throw new IllegalArgumentException("Paragraph boundary"); } }
 public interface Block {}
 public record Paragraph(List<Run> runs, Direction direction, Alignment alignment, String styleId) implements Block { public Paragraph { runs=List.copyOf(runs); Objects.requireNonNull(direction); Objects.requireNonNull(alignment); Objects.requireNonNull(styleId); } public String text(){StringBuilder b=new StringBuilder(); for(Run r:runs)b.append(r.text()); return b.toString();} }
 public record Section(Page page, List<Block> blocks) { public Section { Objects.requireNonNull(page); blocks=List.copyOf(blocks); } }
 private final List<Section> sections;
 public Document(List<Section> sections){this.sections=List.copyOf(sections); if(sections.isEmpty())throw new IllegalArgumentException("No sections");}
 public List<Section> sections(){return sections;}
 public static Document plain(String text){List<Block> blocks=new ArrayList<>(); for(String line:text.split("\n",-1))blocks.add(new Paragraph(List.of(new Run(line,Style.normal())),Direction.AUTO,Alignment.START,"Normal"));return new Document(List.of(new Section(Page.a4(),blocks)));}
 public String text(){StringJoiner j=new StringJoiner("\n");for(Section s:sections)for(Block b:s.blocks())if(b instanceof Paragraph p)j.add(p.text());return j.toString();}
}
