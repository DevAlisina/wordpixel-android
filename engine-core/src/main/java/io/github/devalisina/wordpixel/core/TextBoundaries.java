package io.github.devalisina.wordpixel.core;
import java.text.BreakIterator;
import java.util.Locale;
/** Logical UTF-16 boundaries; never split surrogate pairs, combining marks or joined emoji. */
public final class TextBoundaries {
 private TextBoundaries(){}
 private static boolean extension(int cp){int t=Character.getType(cp);return t==Character.NON_SPACING_MARK||t==Character.COMBINING_SPACING_MARK||t==Character.ENCLOSING_MARK||cp==0xfe0f||cp==0xfe0e||cp>=0x1f3fb&&cp<=0x1f3ff;}
 private static boolean boundary(CharSequence s,int p){if(p<=0||p>=s.length())return true;if(Character.isLowSurrogate(s.charAt(p))&&Character.isHighSurrogate(s.charAt(p-1)))return false;int a=Character.codePointBefore(s,p),b=Character.codePointAt(s,p);if(extension(b)||a==0x200d||b==0x200d||a=='\r'&&b=='\n')return false;if(a>=0x1f1e6&&a<=0x1f1ff&&b>=0x1f1e6&&b<=0x1f1ff){int n=0,q=p;while(q>0){int c=Character.codePointBefore(s,q);if(c<0x1f1e6||c>0x1f1ff)break;n++;q-=Character.charCount(c);}return n%2==0;}return true;}
 public static int floor(CharSequence s,int p){p=Math.max(0,Math.min(s.length(),p));while(!boundary(s,p))p--;return p;}
 public static int ceil(CharSequence s,int p){p=Math.max(0,Math.min(s.length(),p));while(!boundary(s,p))p++;return p;}
 public static int[] word(String s,int p){p=floor(s,p);if(s.isEmpty())return new int[]{0,0};BreakIterator iterator=BreakIterator.getWordInstance(Locale.ROOT);iterator.setText(s);int a=iterator.preceding(Math.min(s.length(),p+1));int b=iterator.following(p);return new int[]{floor(s,a<0?0:a),ceil(s,b<0?s.length():b)};}
}
