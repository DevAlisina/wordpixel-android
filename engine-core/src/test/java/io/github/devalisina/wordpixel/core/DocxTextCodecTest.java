package io.github.devalisina.wordpixel.core;
import org.junit.Test;import static org.junit.Assert.*;import java.io.*;import java.util.*;
public class DocxTextCodecTest{
 @Test public void textAndFormattingRoundTrip()throws Exception{RichDocument d=new RichDocument("سلام & hello\nSecond",List.of(new RichDocument.Mark(0,4,"bold","true")),RichDocument.Sheet.a4(),0,false);ByteArrayOutputStream out=new ByteArrayOutputStream();DocxTextCodec.write(d,out);RichDocument copy=DocxTextCodec.read(new ByteArrayInputStream(out.toByteArray()));assertEquals(d.text,copy.text);assertTrue(copy.marks.contains(new RichDocument.Mark(0,4,"bold","true")));assertEquals(d.sheet.width(),copy.sheet.width());}
}
