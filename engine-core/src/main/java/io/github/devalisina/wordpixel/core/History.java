package io.github.devalisina.wordpixel.core;
import java.util.*;
/** Bounded snapshot history; immutable values only. */
public final class History<T> {
 private final Deque<T> undo=new ArrayDeque<>(),redo=new ArrayDeque<>(); private T current; private final int limit;
 public History(T initial,int limit){current=Objects.requireNonNull(initial);if(limit<1)throw new IllegalArgumentException();this.limit=limit;}
 public boolean canUndo(){return !undo.isEmpty();}
 public boolean canRedo(){return !redo.isEmpty();}
 public T current(){return current;}
 public boolean any(java.util.function.Predicate<T> predicate){if(predicate.test(current))return true;for(T x:undo)if(predicate.test(x))return true;for(T x:redo)if(predicate.test(x))return true;return false;}
 public void commit(T next){commit(next,false);}
 public void commit(T next,boolean coalesce){Objects.requireNonNull(next);if(current.equals(next))return;if(!coalesce||undo.isEmpty()||!redo.isEmpty())undo.push(current);while(undo.size()>limit)undo.removeLast();current=next;redo.clear();}
 public T undo(){if(!undo.isEmpty()){redo.push(current);current=undo.pop();}return current;}
 public T redo(){if(!redo.isEmpty()){undo.push(current);current=redo.pop();}return current;}
}
