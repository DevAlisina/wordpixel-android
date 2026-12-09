package io.github.devalisina.wordpixel;
import android.app.AlertDialog;import android.content.*;import android.net.Uri;import java.util.*;import org.json.*;
/** Persistent SAF document references; no broad storage permission. */
final class RecentDocuments {
 private final Context context;private final SharedPreferences prefs;RecentDocuments(Context c){context=c;prefs=c.getSharedPreferences("documents",Context.MODE_PRIVATE);}
 Uri current(){String v=prefs.getString("current",null);return v==null?null:Uri.parse(v);}
 void setCurrent(Uri uri){prefs.edit().putString("current",uri==null?null:uri.toString()).apply();}
 record Entry(Uri uri,String name,long timestamp){}
 List<Entry> entries(){List<Entry> out=new ArrayList<>();JSONArray entries=read();for(int i=0;i<entries.length();i++){JSONObject o=entries.optJSONObject(i);if(o!=null&&!o.optString("uri").isEmpty())out.add(new Entry(Uri.parse(o.optString("uri")),o.optString("name","Untitled"),o.optLong("time",0)));}return out;}
 void remove(Uri uri){JSONArray old=read(),next=new JSONArray();for(int i=0;i<old.length();i++){JSONObject o=old.optJSONObject(i);if(o!=null&&!uri.toString().equals(o.optString("uri")))next.put(o);}prefs.edit().putString("recent",next.toString()).apply();}
 private JSONArray read(){try{return new JSONArray(prefs.getString("recent","[]"));}catch(JSONException e){return new JSONArray();}}
 void add(Uri uri,String name){JSONArray old=read(),next=new JSONArray();try{JSONObject item=new JSONObject();item.put("uri",uri.toString());item.put("name",name);item.put("time",System.currentTimeMillis());next.put(item);for(int i=0;i<old.length()&&next.length()<30;i++){JSONObject entry=old.optJSONObject(i);if(entry!=null&&!uri.toString().equals(entry.optString("uri")))next.put(entry);}prefs.edit().putString("recent",next.toString()).apply();setCurrent(uri);}catch(JSONException ignored){}}
 void show(java.util.function.Consumer<Uri> open){JSONArray entries=read();List<String> names=new ArrayList<>();List<Uri> uris=new ArrayList<>();for(int i=0;i<entries.length();i++){JSONObject item=entries.optJSONObject(i);if(item!=null&&!item.optString("uri").isEmpty()){names.add(item.optString("name","Untitled"));uris.add(Uri.parse(item.optString("uri")));}}AlertDialog.Builder b=new AlertDialog.Builder(context).setTitle("Recent documents").setNegativeButton("Close",null).setNeutralButton("Clear history",(d,w)->prefs.edit().remove("recent").apply());if(names.isEmpty())b.setMessage("No recent documents");else b.setItems(names.toArray(new String[0]),(d,i)->open.accept(uris.get(i)));b.show();}
}
