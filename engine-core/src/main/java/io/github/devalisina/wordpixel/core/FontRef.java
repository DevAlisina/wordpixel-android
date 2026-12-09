package io.github.devalisina.wordpixel.core;
import java.util.*;
/** Persistent font resource reference; old plain file IDs remain valid. */
public record FontRef(String asset,int face,String axes) {
 public FontRef {if(asset==null||!asset.matches("[a-zA-Z0-9_.-]{1,160}")||asset.equals(".")||asset.equals("..")||face<0||face>127||axes==null||axes.length()>2048)throw new IllegalArgumentException("font reference");if(!axes.isEmpty()&&!axes.matches("[A-Za-z0-9 ]{4}=-?[0-9]+(?:\\.[0-9]+)?(?:,[A-Za-z0-9 ]{4}=-?[0-9]+(?:\\.[0-9]+)?)*"))throw new IllegalArgumentException("variation axes");}
 public static FontRef parse(String value){String[] p=value.split("\\|",3);return new FontRef(p[0],p.length>1?Integer.parseInt(p[1]):0,p.length>2?p[2]:"");}
 public String encode(){return face==0&&axes.isEmpty()?asset:asset+"|"+face+"|"+axes;}
 public FontRef withAsset(String id){return new FontRef(id,face,axes);}
 public String settings(){StringJoiner out=new StringJoiner(",");if(!axes.isEmpty())for(String v:axes.split(","))out.add("'"+v.substring(0,4)+"' "+v.substring(5));return out.toString();}
}
