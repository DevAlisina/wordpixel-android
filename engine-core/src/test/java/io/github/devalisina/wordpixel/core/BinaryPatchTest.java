package io.github.devalisina.wordpixel.core;
import java.io.*;import java.nio.file.Files;import java.util.zip.GZIPOutputStream;import org.junit.Test;import static org.junit.Assert.*;
public class BinaryPatchTest{
 @Test public void exactCopyAndLiteral()throws Exception{File f=File.createTempFile("wptest",".apk");try{Files.write(f.toPath(),new byte[]{1,2,3,4,5});ByteArrayOutputStream packed=new ByteArrayOutputStream();try(DataOutputStream d=new DataOutputStream(new GZIPOutputStream(packed))){d.writeInt(0x57504431);d.writeLong(4);d.writeByte(0);d.writeInt(3);d.writeLong(1);d.writeByte(1);d.writeInt(1);d.writeByte(9);}ByteArrayOutputStream out=new ByteArrayOutputStream();BinaryPatch.apply(f,new ByteArrayInputStream(packed.toByteArray()),out,4);assertArrayEquals(new byte[]{2,3,4,9},out.toByteArray());}finally{f.delete();}}
 @Test(expected=IOException.class) public void rejectsInvalidSize()throws Exception{BinaryPatch.apply(new File("none"),new ByteArrayInputStream(new byte[0]),new ByteArrayOutputStream(),BinaryPatch.MAX_SIZE+1);}
}
