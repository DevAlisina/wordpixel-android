package io.github.devalisina.wordpixel.core;
import java.io.*;import java.util.*;import org.junit.Test;import static org.junit.Assert.*;
public class PageGeometryTest{
 @Test public void mirroredGutterAndColumns(){RichDocument.Sheet s=new RichDocument.Sheet(12000,16000,1000,1000,1200,1000,"odd","footer",true,2,300,500,true,true,true,"even","other");assertEquals(4500,s.columnWidth());assertEquals(1000,s.pageLeft(0));assertEquals(1700,s.pageLeft(1));assertEquals("even",s.pageHeader(1));}
 @Test public void codecRoundTrip()throws Exception{RichDocument.Sheet s=new RichDocument.Sheet(12000,16000,1000,1000,1200,1000,"odd","footer",true,2,300,500,true,true,true,"even","other");RichDocument d=new RichDocument("text",List.of(),s,0,false);ByteArrayOutputStream b=new ByteArrayOutputStream();DocumentCodec.write(d,b);assertEquals(d,DocumentCodec.read(new ByteArrayInputStream(b.toByteArray())));}
}
