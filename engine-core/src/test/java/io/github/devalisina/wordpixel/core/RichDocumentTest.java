package io.github.devalisina.wordpixel.core;
import org.junit.Test;import static org.junit.Assert.*;import java.io.*;import java.util.*;
public class RichDocumentTest {
 @Test public void roundTrip()throws Exception{RichDocument d=new RichDocument("سلام Java\n",Arrays.asList(new RichDocument.Mark(0,4,"bold","true")),RichDocument.Sheet.a4(),1,true);ByteArrayOutputStream b=new ByteArrayOutputStream();DocumentCodec.write(d,b);assertEquals(d,DocumentCodec.read(new ByteArrayInputStream(b.toByteArray())));assertEquals(2,d.wordCount());assertEquals(2,d.paragraphs().size());}
 @Test(expected=IllegalArgumentException.class) public void badRange(){new RichDocument("a",Arrays.asList(new RichDocument.Mark(0,2,"bold","true")),RichDocument.Sheet.a4(),0,false);}
 @Test(expected=IOException.class) public void corruptFile()throws Exception{DocumentCodec.read(new ByteArrayInputStream(new byte[]{0,0,0,0}));}
}
