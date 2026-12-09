package io.github.devalisina.wordpixel.core;
import java.util.*;
/** Non-overlapping, UTF-16-offset search without altering document marks. */
public final class DocumentSearch{
 private DocumentSearch(){}
 public record Match(int start,int end){}
 public static List<Match> find(String text,String query,boolean sensitive){List<Match> matches=new ArrayList<>();if(query.isEmpty())return matches;for(int i=0;i<=text.length()-query.length();){if(text.regionMatches(!sensitive,i,query,0,query.length())){matches.add(new Match(i,i+query.length()));i+=query.length();}else i++;}return matches;}
 public static int next(List<Match> matches,int offset,boolean backward){if(matches.isEmpty())return -1;if(backward){for(int i=matches.size()-1;i>=0;i--)if(matches.get(i).start()<offset)return i;return matches.size()-1;}for(int i=0;i<matches.size();i++)if(matches.get(i).start()>=offset)return i;return 0;}
}
