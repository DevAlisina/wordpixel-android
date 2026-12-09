package io.github.devalisina.wordpixel;
import android.content.*;import android.net.Uri;import android.util.AtomicFile;import io.github.devalisina.wordpixel.core.*;import java.io.*;import java.util.*;import org.json.*;
final class DraftLibrary{
 record Entry(String id,String name,long time,Uri uri,boolean saved){}
 record Loaded(Entry entry,RichDocument document){}
 private final File directory;private final SharedPreferences prefs;
 DraftLibrary(Context c){directory=new File(c.getFilesDir(),"drafts");directory.mkdirs();prefs=c.getSharedPreferences("draft_library",0);}
 String active(){return prefs.getString("active",null);}
 void active(String id){prefs.edit().putString("active",id).apply();}
 String create(){String id=UUID.randomUUID().toString();active(id);return id;}
 private AtomicFile file(String id){if(id==null||!id.matches("[a-fA-F0-9-]{36}"))throw new IllegalArgumentException("Invalid draft ID");return new AtomicFile(new File(directory,id+".bin"));}
 synchronized List<Entry> entries(){List<Entry> out=new ArrayList<>();for(Map.Entry<String,?> item:prefs.getAll().entrySet()){if(!item.getKey().startsWith("draft:")||!(item.getValue() instanceof String))continue;try{JSONObject j=new JSONObject((String)item.getValue());String id=item.getKey().substring(6);if(!file(id).getBaseFile().exists())continue;String uri=j.optString("uri","");out.add(new Entry(id,j.optString("name","Untitled"),j.optLong("time",0),uri.isEmpty()?null:Uri.parse(uri),j.optBoolean("saved",false)));}catch(Exception ignored){}}out.sort(Comparator.comparingLong(Entry::time).reversed());return out;}
 synchronized Loaded load(String id)throws IOException{Entry entry=null;for(Entry e:entries())if(e.id().equals(id)){entry=e;break;}if(entry==null)throw new IOException("Draft unavailable");try(InputStream in=file(id).openRead()){return new Loaded(entry,DocumentCodec.read(in));}}
 synchronized void save(String id,String name,Uri uri,boolean saved,RichDocument doc)throws IOException{AtomicFile atomic=file(id);FileOutputStream out=null;try{out=atomic.startWrite();DocumentCodec.write(doc,out);atomic.finishWrite(out);out=null;JSONObject j=new JSONObject();j.put("name",name);j.put("uri",uri==null?"":uri.toString());j.put("saved",saved);j.put("time",System.currentTimeMillis());prefs.edit().putString("draft:"+id,j.toString()).apply();}catch(Exception e){if(out!=null)atomic.failWrite(out);throw new IOException("Draft save failed",e);}}
 synchronized void remove(String id){file(id).delete();prefs.edit().remove("draft:"+id).apply();}
}
