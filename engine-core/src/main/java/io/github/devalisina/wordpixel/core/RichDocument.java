package io.github.devalisina.wordpixel.core;
import java.util.*;
/** Immutable logical UTF-16 document. Physical dimensions use twips; font sizes half-points. */
public final class RichDocument {
 public record Mark(int start,int end,String kind,String value) {
  public Mark { if(start<0||end<=start||kind==null||value==null)throw new IllegalArgumentException("mark"); }
 }
 public record Sheet(int width,int height,int left,int top,int right,int bottom,String header,String footer,boolean numbers,int columns,int columnGap,int gutter,boolean rightBinding,boolean mirror,boolean differentEven,String evenHeader,String evenFooter) {
  public Sheet(int width,int height,int left,int top,int right,int bottom,String header,String footer,boolean numbers){this(width,height,left,top,right,bottom,header,footer,numbers,1,360,0,false,false,false,"","");}
  public Sheet { if(width<1440||height<1440||width>86400||height>86400||left<0||top<0||right<0||bottom<0||width-(long)left-right<720||height-(long)top-bottom<720||header==null||footer==null||evenHeader==null||evenFooter==null||columns<1||columns>4||columnGap<0||columnGap>2880||gutter<0||gutter>4320||(width-(long)left-right-gutter-(columns-1L)*columnGap)<720L*columns)throw new IllegalArgumentException("page geometry"); }
  public int contentWidth(){return width-left-right-gutter;}
  public int columnWidth(){return (contentWidth()-(columns-1)*columnGap)/columns;}
  public int pageLeft(int page){boolean swap=mirror&&(page%2==1);return (swap?right:left)+((rightBinding^swap)?0:gutter);}
  public String pageHeader(int page){return differentEven&&page%2==1?evenHeader:header;}
  public String pageFooter(int page){return differentEven&&page%2==1?evenFooter:footer;}
  public static Sheet a4(){return new Sheet(11906,16838,1134,1134,1134,1134,"","",true);}
 }
 public final Map<String,StyleCatalog.Style> styles; public final String text; public final List<Mark> marks; public final Sheet sheet; public final int direction; public final boolean justify;
 public RichDocument(String text,List<Mark> marks,Sheet sheet,int direction,boolean justify){this(text,marks,sheet,direction,justify,Collections.emptyMap());}
 public RichDocument(String text,List<Mark> marks,Sheet sheet,int direction,boolean justify,Map<String,StyleCatalog.Style> styles){StyleCatalog.validate(styles);this.styles=Collections.unmodifiableMap(new LinkedHashMap<>(styles));this.text=Objects.requireNonNull(text);this.sheet=Objects.requireNonNull(sheet);ArrayList<Mark> copy=new ArrayList<>(marks);for(Mark m:copy)if(m.end()>text.length())throw new IllegalArgumentException("mark bounds");copy.sort(Comparator.comparingInt(Mark::start).thenComparingInt(Mark::end).thenComparing(Mark::kind).thenComparing(Mark::value));this.marks=Collections.unmodifiableList(copy);this.direction=direction;this.justify=justify;}
 public static RichDocument empty(){return new RichDocument("",Collections.emptyList(),Sheet.a4(),0,false);}
 @Override public boolean equals(Object o){if(!(o instanceof RichDocument))return false;RichDocument d=(RichDocument)o;return text.equals(d.text)&&marks.equals(d.marks)&&sheet.equals(d.sheet)&&direction==d.direction&&justify==d.justify&&styles.equals(d.styles);}
 @Override public int hashCode(){return Objects.hash(text,marks,sheet,direction,justify,styles);}
 public int wordCount(){int count=0;boolean word=false;for(int i=0;i<text.length();){int c=text.codePointAt(i);i+=Character.charCount(c);boolean next=Character.isLetterOrDigit(c);if(next&&!word)count++;word=next||word&&Character.getType(c)==Character.NON_SPACING_MARK;}return count;}
 /** Split into paragraph offsets without losing empty paragraphs or final newline. */
 public List<int[]> paragraphs(){List<int[]> result=new ArrayList<>();int start=0;for(int i=0;i<text.length();i++)if(text.charAt(i)=='\n'){result.add(new int[]{start,i+1});start=i+1;}result.add(new int[]{start,text.length()});return result;}
}
