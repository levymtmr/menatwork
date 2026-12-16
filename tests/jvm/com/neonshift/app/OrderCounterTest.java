package com.neonshift.app;
import android.content.Context;import org.json.*;import java.time.LocalDate;
public class OrderCounterTest{
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[]args)throws Exception{
  Context c=new Context();OrderCounter counter=new OrderCounter(c);LocalDate day=LocalDate.of(2026,12,16),tomorrow=day.plusDays(1);
  check(counter.snapshot(day).getInt("total")==0);counter.change("small",false,day);counter.change("medium",false,day);counter.change("large",false,day);counter.change("large",false,day);
  JSONObject saved=new OrderCounter(c).snapshot(day);check(saved.getInt("total")==4&&saved.getInt("small")==1&&saved.getInt("medium")==1&&saved.getInt("large")==2);check(saved.getBoolean("canUndo"));
  counter.change("",true,day);check(counter.snapshot(day).getInt("total")==3);check(!counter.snapshot(day).getBoolean("canUndo"));counter.change("",true,day);check(counter.snapshot(day).getInt("total")==3);
  check(counter.snapshot(tomorrow).getInt("total")==0);check(!counter.snapshot(tomorrow).getBoolean("canUndo"));check(counter.snapshot(tomorrow).getJSONArray("history").getJSONObject(0).getInt("total")==3);
  counter.change("small",false,tomorrow);check(counter.snapshot(day).getInt("total")==3);check(counter.snapshot(tomorrow).getInt("total")==1);check(counter.snapshot(tomorrow).getJSONArray("history").getJSONObject(0).getString("date").equals(tomorrow.toString()));
  try{counter.change("wrong",false,tomorrow);throw new AssertionError();}catch(IllegalArgumentException expected){}check(counter.snapshot(tomorrow).getInt("total")==1);
  for(int n=0;n<30;n++)counter.change("medium",false,tomorrow);check(new OrderCounter(c).snapshot(tomorrow).getInt("total")==31);
  System.out.println("PASS: order sizes, repeated adds, durable counts, undo once, midnight rollover, history, invalid size and restart.");
 }
}
