package io.github.devalisina.wordpixel.core;
import java.util.*;import org.junit.Test;import static org.junit.Assert.*;
public class CellFormatTest{
 @Test public void roundTrip(){CellFormat f=new CellFormat(0xff001122,0xffeeeeee,0xff123456,14,true,false,"Center",2);TableModel t=new TableModel(1,1,List.of(new TableModel.Cell(0,0,1,1,"سلام",f)));assertEquals(t.cells,TableModel.decode(t.encode()).cells);}
 @Test public void oldTable(){assertEquals(CellFormat.normal(),TableModel.decode("T2;1;1;1;0;0;1;1;1;x").at(0,0).format());}
 @Test public void mergeRetainsFormat(){CellFormat f=new CellFormat(0xff000000,0xffeeeeee,0xff000000,14,true,false,"Start",1);TableModel t=new TableModel(1,2,List.of(new TableModel.Cell(0,0,1,1,"A",f),new TableModel.Cell(0,1,1,1,"B")));assertEquals(f,t.merge(0,0,0,1).at(0,0).format());}
}
