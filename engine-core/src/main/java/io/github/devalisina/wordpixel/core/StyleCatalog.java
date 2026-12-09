package io.github.devalisina.wordpixel.core;
import java.util.*;
/** Built-in named paragraph styles. Direct formatting is a separate layer. */
public final class StyleCatalog {
 public record Style(String id,String basedOn,Map<String,String> properties){}
 private static final Map<String,Style> STYLES;
 static{Map<String,Style> s=new LinkedHashMap<>();s.put("Normal",new Style("Normal",null,map("size","12","bold","false","italic","false")));s.put("Title",new Style("Title","Normal",map("size","28","bold","true")));s.put("Heading 1",new Style("Heading 1","Normal",map("size","22","bold","true")));s.put("Heading 2",new Style("Heading 2","Normal",map("size","18","bold","true")));s.put("Quote",new Style("Quote","Normal",map("italic","true")));STYLES=Collections.unmodifiableMap(s);}
 private static Map<String,String> map(String... entries){Map<String,String> m=new LinkedHashMap<>();for(int i=0;i<entries.length;i+=2)m.put(entries[i],entries[i+1]);return Collections.unmodifiableMap(m);}
 public static Collection<Style> definitions(){return STYLES.values();}
 public static Map<String,String> resolve(String id){Style s=STYLES.get(id);if(s==null)s=STYLES.get("Normal");Map<String,String> resolved=new LinkedHashMap<>();if(s.basedOn()!=null)resolved.putAll(resolve(s.basedOn()));resolved.putAll(s.properties());return Collections.unmodifiableMap(resolved);}
 private StyleCatalog(){}
}
