package io.github.devalisina.wordpixel.core;
import java.util.*;
/** Built-in named paragraph styles. Direct formatting is a separate layer. */
public final class StyleCatalog {
 public record Style(String id,String basedOn,Map<String,String> properties){public Style{if(id==null||id.trim().isEmpty()||id.length()>100||properties==null||properties.size()>64)throw new IllegalArgumentException("style");properties=Collections.unmodifiableMap(new LinkedHashMap<>(properties));}}
 private static final Map<String,Style> STYLES;
 static{Map<String,Style> s=new LinkedHashMap<>();s.put("Normal",new Style("Normal",null,map("size","12","bold","false","italic","false")));s.put("Title",new Style("Title","Normal",map("size","28","bold","true","nextStyle","Normal")));s.put("Heading 1",new Style("Heading 1","Normal",map("size","22","bold","true","nextStyle","Normal")));s.put("Heading 2",new Style("Heading 2","Normal",map("size","18","bold","true","nextStyle","Normal")));s.put("Quote",new Style("Quote","Normal",map("italic","true")));STYLES=Collections.unmodifiableMap(s);}
 private static Map<String,String> map(String... entries){Map<String,String> m=new LinkedHashMap<>();for(int i=0;i<entries.length;i+=2)m.put(entries[i],entries[i+1]);return Collections.unmodifiableMap(m);}
 public static Collection<Style> definitions(){return STYLES.values();}
 public static Map<String,String> resolve(String id){return resolve(id,Collections.emptyMap());}
 public static Map<String,Style> all(Map<String,Style> custom){Map<String,Style> result=new LinkedHashMap<>(STYLES);result.putAll(custom);return Collections.unmodifiableMap(result);}
 public static void validate(Map<String,Style> custom){if(custom.size()>256)throw new IllegalArgumentException("Too many styles");Map<String,Style> all=all(custom);for(Map.Entry<String,Style> e:custom.entrySet()){if(!e.getKey().equals(e.getValue().id()))throw new IllegalArgumentException("Style ID mismatch");if(e.getValue().basedOn()!=null&&!all.containsKey(e.getValue().basedOn()))throw new IllegalArgumentException("Unknown base style");String next=e.getValue().properties().get("nextStyle");if(next!=null&&!all.containsKey(next))throw new IllegalArgumentException("Unknown following style");resolve(e.getKey(),custom);}}
 public static Map<String,String> resolve(String id,Map<String,Style> custom){Map<String,Style> all=all(custom);Map<String,String> out=new LinkedHashMap<>();Deque<Style> stack=new ArrayDeque<>();Set<String> visited=new HashSet<>();String at=all.containsKey(id)?id:"Normal";while(at!=null){if(!visited.add(at))throw new IllegalArgumentException("Circular style inheritance");Style s=all.get(at);if(s==null)throw new IllegalArgumentException("Unknown style");stack.push(s);at=s.basedOn();}while(!stack.isEmpty())out.putAll(stack.pop().properties());return Collections.unmodifiableMap(out);}
 public static String following(String id,Map<String,Style> custom){Style s=all(custom).get(id);if(s==null)return "Normal";return s.properties().getOrDefault("nextStyle",id);}
 private StyleCatalog(){}
}
