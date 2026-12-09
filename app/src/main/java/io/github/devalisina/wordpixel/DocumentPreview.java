package io.github.devalisina.wordpixel;
import android.content.Context;import android.graphics.*;import android.net.Uri;import android.util.AtomicFile;import java.io.*;import java.security.MessageDigest;
final class DocumentPreview{
 private final File directory;DocumentPreview(Context c){directory=new File(c.getCacheDir(),"previews");directory.mkdirs();}
 private File file(Uri uri){try{byte[] bytes=MessageDigest.getInstance("SHA-256").digest(uri.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));StringBuilder b=new StringBuilder();for(byte x:bytes)b.append(String.format(java.util.Locale.ROOT,"%02x",x&255));return new File(directory,b+".png");}catch(Exception e){throw new IllegalStateException(e);}}
 Bitmap get(Uri uri){return BitmapFactory.decodeFile(file(uri).getPath());}
 void write(Uri uri,PrintLayout layout)throws IOException{if(layout.pages.isEmpty())return;float scale=Math.min(120f/layout.width(0),160f/layout.height(0));Bitmap b=Bitmap.createBitmap(Math.max(1,Math.round(layout.width(0)*scale)),Math.max(1,Math.round(layout.height(0)*scale)),Bitmap.Config.ARGB_8888);try{Canvas c=new Canvas(b);c.scale(scale,scale);layout.draw(c,0,false);AtomicFile file=new AtomicFile(file(uri));FileOutputStream out=null;try{out=file.startWrite();if(!b.compress(Bitmap.CompressFormat.PNG,100,out))throw new IOException("Preview compression failed");file.finishWrite(out);out=null;}finally{if(out!=null)file.failWrite(out);}}finally{b.recycle();}}
}
