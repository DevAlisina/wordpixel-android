package io.github.devalisina.wordpixel.core;
import java.util.*;
/** Bounded snapshot history; immutable values only. */
public final class History<T> {
 private final Deque<T> undo=new ArrayDeque<>(),redo=new ArrayDeque<>(); private T current; private final int limit;
 public History(T initial,int limit){current=Objects.requireNonNull(initial);if(limit<1)throw new IllegalArgumentException();this.limit=limit;}
 public T current(){return current;}
 public void commit(T next){Objects.requireNonNull(next);if(current.equals(next))return;undo.push(current);while(undo.size()>limit)undo.removeLast();current=next;redo.clear();}
 public T undo(){if(!undo.isEmpty()){redo.push(current);current=undo.pop();}return current;}
 public T redo(){if(!redo.isEmpty()){undo.push(current);current=redo.pop();}return current;}
}
