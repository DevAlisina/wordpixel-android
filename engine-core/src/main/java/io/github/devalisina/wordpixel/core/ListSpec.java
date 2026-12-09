package io.github.devalisina.wordpixel.core;
import java.util.*;
/** List definitions are stored on paragraphs; visible labels are derived, never inserted into text. */
public record ListSpec(int level,String type,String symbol,int start) {
 public ListSpec{if(level<1||level>9||start<1||start>99999||symbol==null||symbol.length()>16||!Arrays.asList("bullet","decimal","lowerAlpha","upperAlpha","lowerRoman","upperRoman","outline").contains(type))throw new IllegalArgumentException("list definition");}
 public String encode(){return "L3|"+level+"|"+type+"|"+start+"|"+symbol;}
 public static ListSpec decode(String value){if(value.startsWith("L3|")){String[] p=value.split("\\|",5);return new ListSpec(Integer.parseInt(p[1]),p[2],p[4],Integer.parseInt(p[3]));}String[] p=value.split("\\|",2);int level=Integer.parseInt(p[0]);String label=p.length==2?p[1]:"•";return new ListSpec(level,label.matches("[0-9]+\\.")?"decimal":"bullet",label.matches("[0-9]+\\.")?"":label,1);}
 private static String alpha(int n){StringBuilder s=new StringBuilder();while(n>0){n--;s.insert(0,(char)('a'+n%26));n/=26;}return s.toString();}
 private static String roman(int n){if(n>3999)return Integer.toString(n);StringBuilder b=new StringBuilder();int[] values={1000,900,500,400,100,90,50,40,10,9,5,4,1};String[] letters={"M","CM","D","CD","C","XC","L","XL","X","IX","V","IV","I"};for(int i=0;i<values.length;i++)while(n>=values[i]){n-=values[i];b.append(letters[i]);}return b.toString();}
 public String label(int[] counters){int n=counters[level-1];switch(type){case "bullet":return symbol.isEmpty()?"•":symbol;case "lowerAlpha":return alpha(n)+".";case "upperAlpha":return alpha(n).toUpperCase(Locale.ROOT)+".";case "lowerRoman":return roman(n).toLowerCase(Locale.ROOT)+".";case "upperRoman":return roman(n)+".";case "outline":StringJoiner j=new StringJoiner(".");for(int i=0;i<level;i++)j.add(Integer.toString(Math.max(1,counters[i])));return j+".";default:return n+".";}}
 public static final class Counter {private final int[] counts=new int[9];private final String[] types=new String[9];public void reset(){Arrays.fill(counts,0);Arrays.fill(types,null);}public String next(ListSpec spec){int i=spec.level-1;if(!spec.type.equals(types[i])){counts[i]=0;types[i]=spec.type;}if(counts[i]==0)counts[i]=spec.start;else counts[i]++;for(int j=i+1;j<9;j++){counts[j]=0;types[j]=null;}return spec.label(counts);}}
}
