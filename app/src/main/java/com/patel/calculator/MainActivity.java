package com.patel.calculator;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root, grid, top;
    TextView display, expression;
    String input = "0";
    boolean dark = true, scientific = false, fresh = true;
    ArrayList<String> history = new ArrayList<>();
    int bg, fg, key, accent;
    public void onCreate(Bundle b) { super.onCreate(b); dark=getPreferences(0).getBoolean("dark",true); build(); }
    int c(String s){ return android.graphics.Color.parseColor(s); }
    void colors(){ bg=c(dark?"#101014":"#F5F3FA"); fg=c(dark?"#F5F2FA":"#191620"); key=c(dark?"#24232B":"#E8E3F0"); accent=c("#8065D8"); }
    void build(){
        colors(); root=new LinearLayout(this); root.setOrientation(1); root.setPadding(18,18,18,12); root.setBackgroundColor(bg); setContentView(root);
        top=new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL); root.addView(top,new LinearLayout.LayoutParams(-1,52));
        TextView brand=label("PATEL",18,accent); brand.setTypeface(null,Typeface.BOLD); top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        addTop("SCI",()->{scientific=!scientific; build();});
        addTop(dark?"☀":"☾",()->{dark=!dark;getPreferences(0).edit().putBoolean("dark",dark).apply();build();});
        addTop("↺",()->showHistory());
        expression=label("",16,c(dark?"#AAA5B5":"#777080")); expression.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL); root.addView(expression,new LinearLayout.LayoutParams(-1,0,1));
        display=label(input,42,fg); display.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL); display.setSingleLine(true); display.setTextSize(42); root.addView(display,new LinearLayout.LayoutParams(-1,76));
        TextView mode=label(scientific?"SCIENTIFIC MODE":"STANDARD MODE",11,accent); mode.setPadding(2,8,2,12); root.addView(mode);
        grid=new LinearLayout(this); grid.setOrientation(1); root.addView(grid,new LinearLayout.LayoutParams(-1,0,3));
        String[][] rows= scientific ? new String[][]{{"sin","cos","tan","√","(" ,")"},{"ln","log","π","e","x²","÷"},{"7","8","9","DEL","AC","×"},{"4","5","6","%","!","−"},{"1","2","3","+/-","+","+"},{"0",".","Ans","="}} :
            new String[][]{{"AC","DEL","%","÷"},{"7","8","9","×"},{"4","5","6","−"},{"1","2","3","+"},{"+/-","0",".","="}};
        for(String[] row:rows){ LinearLayout line=new LinearLayout(this); line.setGravity(Gravity.CENTER); grid.addView(line,new LinearLayout.LayoutParams(-1,0,1)); for(String s:row){ Button b=new Button(this); b.setText(s); b.setAllCaps(false); b.setTextSize(18); b.setTextColor(s.equals("=")?-1:fg); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(s.equals("=")?accent:(isOp(s)?c(dark?"#393247":"#DCD4EC"):key))); b.setOnClickListener(v->press(s)); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1); p.setMargins(4,4,4,4); line.addView(b,p); } }
    }
    boolean isOp(String s){return Arrays.asList("AC","DEL","%","÷","×","−","+","=","sin","cos","tan","√","ln","log","π","e","x²","!","(",")","+/-","Ans").contains(s);}
    TextView label(String t,int size,int color){ TextView v=new TextView(this);v.setText(t);v.setTextSize(size);v.setTextColor(color);return v;}
    void addTop(String t,Runnable r){ TextView v=label(t,15,fg);v.setGravity(Gravity.CENTER);top.addView(v,new LinearLayout.LayoutParams(48,-1));v.setOnClickListener(w->r.run());}
    void refresh(){display.setText(input); }
    void press(String s){
        try{
            if(s.equals("AC")){input="0";expression.setText("");fresh=true;}
            else if(s.equals("DEL")){input=input.length()>1?input.substring(0,input.length()-1):"0";}
            else if(s.equals("=")){double val=new Parser(input).parse(); expression.setText(input+" ="); input=fmt(val); history.add(expression.getText()+" "+input); fresh=true;}
            else if(s.equals("+/-")){input=input.startsWith("-")?input.substring(1):"-"+input;}
            else if(s.equals("Ans")){if(!history.isEmpty())input=history.get(history.size()-1).replaceAll("^.* = ","");}
            else if(s.equals("π")) input=append("pi");
            else if(s.equals("e")) input=append("e");
            else if(Arrays.asList("sin","cos","tan","ln","log","√").contains(s)) input=append((s.equals("√")?"sqrt":s)+"(");
            else if(s.equals("x²")) input=append("^2");
            else if(s.equals("!")) input=append("!");
            else if(s.equals("%")) input=append("%");
            else input=append(s.equals("÷")?"/":s.equals("×")?"*":s.equals("−")?"-":s);
        }catch(Exception ex){input="Error";fresh=true;}
        refresh();
    }
    String append(String s){if(input.equals("Error")||fresh){input="0";fresh=false;} if(input.equals("0")&&!s.equals(".")&&!s.equals(")"))return s; return input+s;}
    String fmt(double d){if(Double.isNaN(d)||Double.isInfinite(d))return "Error"; if(Math.abs(d)<1e12&&d==Math.rint(d))return String.valueOf((long)d);return String.format(Locale.US,"%.10g",d);}
    void showHistory(){String[] a=history.toArray(new String[0]);new AlertDialog.Builder(this).setTitle("Calculation history").setItems(a,(d,w)->{input=a[w].substring(a[w].lastIndexOf(" = ")+3);refresh();}).setNegativeButton("Close",null).setPositiveButton("Clear",(d,w)->{history.clear();}).show();}
    class Parser{
        String s;int p=0;Parser(String x){s=x.replace("×","*").replace("÷","/").replace("−","-").replace(" ","");}
        boolean eat(char c){if(p<s.length()&&s.charAt(p)==c){p++;return true;}return false;}
        double parse(){double x=expr();if(p<s.length())throw new RuntimeException();return x;}
        double expr(){double x=term();while(true){if(eat('+'))x+=term();else if(eat('-'))x-=term();else return x;}}
        double term(){double x=power();while(true){if(eat('*'))x*=power();else if(eat('/'))x/=power();else if(eat('%'))x/=100;else return x;}}
        double power(){double x=unary();if(eat('^'))x=Math.pow(x,power());if(eat('!')){int n=(int)x;if(n<0||n>170)throw new RuntimeException();double z=1;for(int i=2;i<=n;i++)z*=i;x=z;}return x;}
        double unary(){if(eat('+'))return unary();if(eat('-'))return -unary();return atom();}
        double atom(){
            if(eat('(')){double x=expr();if(!eat(')'))throw new RuntimeException();return x;}
            if(p<s.length()&&Character.isLetter(s.charAt(p))){int st=p;while(p<s.length()&&Character.isLetter(s.charAt(p)))p++;String n=s.substring(st,p);if(n.equals("pi"))return Math.PI;if(n.equals("e"))return Math.E;if(!eat('('))throw new RuntimeException();double x=expr();if(!eat(')'))throw new RuntimeException();switch(n){case "sin":return Math.sin(Math.toRadians(x));case "cos":return Math.cos(Math.toRadians(x));case "tan":return Math.tan(Math.toRadians(x));case "sqrt":case "√":return Math.sqrt(x);case "ln":return Math.log(x);case "log":return Math.log10(x);default:throw new RuntimeException();}}
            int st=p;while(p<s.length()&&(Character.isDigit(s.charAt(p))||s.charAt(p)=='.'))p++;if(st==p)throw new RuntimeException();return Double.parseDouble(s.substring(st,p));
        }
    }
}
