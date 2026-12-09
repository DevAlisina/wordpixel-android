package io.github.devalisina.wordpixel.core;
import java.io.*;import java.security.*;import java.util.zip.GZIPInputStream;
/** WPD1: gzip stream of bounded copy/literal instructions. Exact output, including APK signature. */
public final class BinaryPatch {
 private BinaryPatch(){}
 public static final long MAX_SIZE=128L*1024*1024;
 public static void apply(File old,InputStream patch,OutputStream out,long expectedSize)throws IOException{
  if(expectedSize<1||expectedSize>MAX_SIZE||old.length()>MAX_SIZE)throw new IOException("Invalid APK size");
  try(RandomAccessFile source=new RandomAccessFile(old,"r");DataInputStream in=new DataInputStream(new BufferedInputStream(new GZIPInputStream(patch)))){
   if(in.readInt()!=0x57504431||in.readLong()!=expectedSize)throw new IOException("Invalid patch header");
   byte[] buffer=new byte[32768];long written=0;while(written<expectedSize){
    int op=in.readUnsignedByte(),length=in.readInt();if(length<=0||length>expectedSize-written)throw new IOException("Invalid patch length");
    if(op==0){long offset=in.readLong();if(offset<0||offset>source.length()-length)throw new IOException("Invalid copy range");source.seek(offset);}
    else if(op!=1)throw new IOException("Unknown patch operation");
    for(int remaining=length;remaining>0;){int n=Math.min(remaining,buffer.length);if(op==0)source.readFully(buffer,0,n);else in.readFully(buffer,0,n);out.write(buffer,0,n);remaining-=n;}
    written+=length;
   }if(in.read()!=-1)throw new IOException("Trailing patch data");
  }
 }
 public static String sha256(File f)throws IOException{try{MessageDigest digest=MessageDigest.getInstance("SHA-256");try(InputStream in=new BufferedInputStream(new FileInputStream(f))){byte[] buffer=new byte[32768];for(int n;(n=in.read(buffer))!=-1;)digest.update(buffer,0,n);}StringBuilder s=new StringBuilder(64);for(byte b:digest.digest())s.append(String.format(java.util.Locale.ROOT,"%02x",b&255));return s.toString();}catch(NoSuchAlgorithmException e){throw new IOException(e);}}
}
