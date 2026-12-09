package io.github.devalisina.wordpixel.core;
/** Editor transaction boundary; platform text buffers are projections of the current revision. */
public final class DocumentSession {
 private final History<TreeDocument> history;
 public DocumentSession(RichDocument initial,int limit){history=new History<>(TreeDocument.from(initial,null),limit);}
 public boolean canUndo(){return history.canUndo();}
 public boolean canRedo(){return history.canRedo();}
 public TreeDocument tree(){return history.current();}
 public RichDocument document(){return tree().flatten();}
 public void commit(RichDocument next){history.commit(TreeDocument.from(next,tree()));}
 public void replace(TreeDocument.Region region,RichDocument local){replace(region,local,false);}
 public void replace(TreeDocument.Region region,RichDocument local,boolean coalesce){history.commit(tree().replace(region,local),coalesce);}
 public RichDocument undo(){return history.undo().flatten();}
 public RichDocument redo(){return history.redo().flatten();}
 public boolean any(java.util.function.Predicate<RichDocument> test){return history.any(t->test.test(t.flatten()));}
}
