package io.github.devalisina.wordpixel.core;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
public class FontMetadataTest {
 @Test public void referenceRoundTrip(){FontRef f=new FontRef("font.ttc",2,"wght=650.0000,wdth=90.0000");assertEquals(f,FontRef.parse(f.encode()));assertEquals("'wght' 650.0000,'wdth' 90.0000",f.settings());assertEquals(2,f.withAsset("new.ttc").face());assertEquals("sans-serif",FontRef.parse("sans-serif").encode());}
 @Test(expected=IllegalArgumentException.class) public void rejectsTraversal(){FontRef.parse("../font.ttf");}
 @Test public void readsMinimalSfnt()throws Exception{File f=File.createTempFile("font",".ttf");try{try(DataOutputStream o=new DataOutputStream(new FileOutputStream(f))){o.writeInt(0x00010000);o.writeShort(1);o.write(new byte[6]);o.writeInt(0x4f532f32);o.writeInt(0);o.writeInt(28);o.writeInt(10);o.writeInt(0);o.writeShort(650);o.writeShort(5);o.writeShort(2);}FontMetadata.Face face=FontMetadata.read(f).get(0);assertEquals(650,face.weight());assertEquals(2,face.embeddingFlags());}finally{f.delete();}}
 @Test(expected=IOException.class) public void rejectsTruncatedFont()throws Exception{File f=File.createTempFile("bad",".ttf");try{FontMetadata.read(f);}finally{f.delete();}}
 @Test public void checksHistoryReferences(){History<String> h=new History<>("font",3);h.commit("other");assertTrue(h.any("font"::equals));h.undo();assertTrue(h.any("other"::equals));}
}
