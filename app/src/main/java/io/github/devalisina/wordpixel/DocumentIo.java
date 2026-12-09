package io.github.devalisina.wordpixel;
import android.content.*;import android.net.Uri;import android.os.*;import java.io.*;import java.util.concurrent.*;import java.util.function.*;
/** Serial document operations and bounded staging. Provider writes are not guaranteed atomic. */
final class DocumentIo{
 interface Work<T>{T run()throws Exception;}
 interface Writer{void write(OutputStream out)throws Exception;}
 private static final ExecutorService WORKER=Executors.newSingleThreadExecutor();
 private final Context context;private final Handler main=new Handler(Looper.getMainLooper());
 DocumentIo(Context c){context=c.getApplicationContext();}
 <T> void submit(Work<T> work,Consumer<T> success,Consumer<Exception> failure){WORKER.execute(()->{try{T value=work.run();main.post(()->success.accept(value));}catch(Exception e){main.post(()->failure.accept(e));}});}
 void stagedWrite(Uri destination,Writer writer)throws Exception{File staged=File.createTempFile("document-", ".stage",context.getCacheDir());try{try(OutputStream out=new BufferedOutputStream(new FileOutputStream(staged))){writer.write(out);}try(InputStream in=new BufferedInputStream(new FileInputStream(staged));OutputStream out=context.getContentResolver().openOutputStream(destination,"wt")){if(out==null)throw new IOException("Cannot open destination");byte[] data=new byte[32768];int n;while((n=in.read(data))!=-1)out.write(data,0,n);out.flush();}}finally{staged.delete();}}
}
