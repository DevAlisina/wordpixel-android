package io.github.devalisina.wordpixel.core;
import java.util.*;
/** Packs measured line heights into pages; oversized lines occupy a page alone. */
public final class Pagination {
 public record Slice(int start,int end){}
 public static List<Slice> pack(int[] heights,int available){if(available<=0)throw new IllegalArgumentException();List<Slice> out=new ArrayList<>();int start=0;long used=0;for(int i=0;i<heights.length;i++){if(heights[i]<=0)throw new IllegalArgumentException();if(i>start && used+heights[i]>available){out.add(new Slice(start,i));start=i;used=0;}used+=heights[i];}out.add(new Slice(start,heights.length));return List.copyOf(out);}
}
