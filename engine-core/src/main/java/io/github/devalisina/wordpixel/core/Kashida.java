package io.github.devalisina.wordpixel.core;
import java.util.*;
/** Conservative joining rules for common Persian/Arabic letters. No logical text changes. */
public final class Kashida {
 private Kashida(){}
 private static final String DUAL="بپتثجچحخسشصضطظعغفقکكگلمنهھهیيئ";
 private static final String RIGHT="اآأإٱدذرزژوؤةۀى";
 private static boolean dual(int cp){return DUAL.indexOf(cp)>=0;}
 private static boolean joinsPrevious(int cp){return dual(cp)||RIGHT.indexOf(cp)>=0;}
 public static int[] candidates(CharSequence text,int start,int end){if(start<0||end>text.length()||start>end)throw new IllegalArgumentException("range");List<Integer> out=new ArrayList<>();for(int i=start+1;i<end;i++){char a=text.charAt(i-1),b=text.charAt(i);if(!dual(a)||!joinsPrevious(b))continue;if(a=='ل'&&"اآأإٱ".indexOf(b)>=0)continue;if(i>start+1&&text.charAt(i-2)=='\u200c')continue;if(i+1<end&&text.charAt(i+1)=='\u200c')continue;out.add(i);}int[] result=new int[out.size()];for(int i=0;i<result.length;i++)result[i]=out.get(i);return result;}
 public static final class Projection {
  public final String text;private final int[] forward,reverse;
  private Projection(String text,int[] forward,int[] reverse){this.text=text;this.forward=forward;this.reverse=reverse;}
  public int display(int logical){return forward[Math.max(0,Math.min(forward.length-1,logical))];}
  public int logical(int display){return reverse[Math.max(0,Math.min(reverse.length-1,display))];}
 }
 public static Projection project(String logical,Map<Integer,Integer> insertions){int[] forward=new int[logical.length()+1];StringBuilder text=new StringBuilder();List<Integer> reverse=new ArrayList<>();reverse.add(0);for(int i=0;i<=logical.length();i++){int count=insertions.getOrDefault(i,0);if(count<0||count>8)throw new IllegalArgumentException("elongation");for(int j=0;j<count;j++){text.append('\u0640');reverse.add(i);}forward[i]=text.length();if(i<logical.length()){text.append(logical.charAt(i));reverse.add(i+1);}}int[] map=new int[reverse.size()];for(int i=0;i<map.length;i++)map[i]=reverse.get(i);return new Projection(text.toString(),forward,map);}
}
