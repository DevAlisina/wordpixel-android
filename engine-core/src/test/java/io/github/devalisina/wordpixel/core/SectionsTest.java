package io.github.devalisina.wordpixel.core;
import java.util.*;import org.junit.Test;import static org.junit.Assert.*;
public class SectionsTest{
 @Test public void differentGeometry(){RichDocument.Sheet a=RichDocument.Sheet.a4(),b=new RichDocument.Sheet(8391,11906,720,720,720,720,"second","",true);RichDocument d=new RichDocument("one\f\ntwo",List.of(new RichDocument.Mark(3,4,"section",Sections.encode(b)),new RichDocument.Mark(5,8,"bold","true")),a,0,false);List<Sections.Part> p=Sections.split(d);assertEquals(2,p.size());assertEquals("one",p.get(0).document().text);assertEquals("two",p.get(1).document().text);assertEquals(b,p.get(1).document().sheet);assertEquals(new RichDocument.Mark(0,3,"bold","true"),p.get(1).document().marks.get(0));assertEquals(b,Sections.activeSheet(d,6));}
}
