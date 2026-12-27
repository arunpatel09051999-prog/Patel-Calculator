package com.patel.calculator;

import android.app.*;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import android.content.res.ColorStateList;
import org.json.JSONArray;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root, top, grid;
    TextView display, expression, modeLabel;
    String input="0", lastAnswer="0";
    boolean dark=true, scientific=false, fresh=true;
    ArrayList<String> history=new ArrayList<>();
    int bg,fg,key,accent,muted;
    public void onCreate(Bundle b){super.onCreate(b);dark=getPreferences(0).getBoolean("dark",true);scientific=getPreferences(0).getBoolean("sci",false);loadHistory();build();}
    int c(String s){return android.graphics.Color.parseColor(s);}
    void colors(){bg=c(dark?"#101014":"#F5F3FA");fg=c(dark?"#F7F4FC":"#191620");key=c(dark?"#24232B":"#E8E3F0");accent=c("#8065D8");muted=c(dark?"#AAA5B5":"#777080");}
    int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    void build(){
        colors(); root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(12),dp(8),dp(12),dp(8));root.setBackgroundColor(bg);setContentView(root);
        top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);root.addView(top,new LinearLayout.LayoutParams(-1,dp(44)));
        TextView brand=txt("PATEL",20,accent);brand.setTypeface(null,Typeface.BOLD);top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        topButton(scientific?"STANDARD":"SCIENTIFIC",()->{scientific=!scientific;getPreferences(0).edit().putBoolean("sci",scientific).apply();build();},true);
        topButton(dark?"☀":"☾",()->{dark=!dark;getPreferences(0).edit().putBoolean("dark",dark).apply();build();},false);
        topButton("HISTORY",this::showHistory,false);
        LinearLayout screen=new LinearLayout(this);screen.setOrientation(1);screen.setGravity(Gravity.BOTTOM);screen.setPadding(dp(8),dp(8),dp(8),dp(8));
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(132));sp.setMargins(0,dp(8),0,dp(8));root.addView(screen,sp);
        expression=txt("",16,muted);expression.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);screen.addView(expression,new LinearLayout.LayoutParams(-1,dp(34)));
        display=txt(input,44,fg);display.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);display.setSingleLine(true);display.setEllipsize(android.text.TextUtils.TruncateAt.START);screen.addView(display,new LinearLayout.LayoutParams(-1,dp(76)));
        modeLabel=txt(scientific?"SCIENTIFIC MODE":"STANDARD MODE",12,accent);modeLabel.setPadding(dp(4),dp(4),dp(4),dp(8));root.addView(modeLabel);
        grid=new LinearLayout(this);grid.setOrientation(1);root.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
        String[][] rows=scientific?new String[][]{{"sin","cos","tan","√"},{"ln","log","π","e"},{"x²","^","(",")"},{"7","8","9","÷"},{"4","5","6","×"},{"1","2","3","−"},{"AC","0","DEL","+"},{"+/-",".","%","="}}:
        new String[][]{{"AC","DEL","%","÷"},{"7","8","9","×"},{"4","5","6","−"},{"1","2","3","+"},{"+/-","0",".","="}};
        for(String[] row:rows){LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER);grid.addView(line,new LinearLayout.LayoutParams(-1,0,1));for(String s:row){
            TextView b=txt(s,20,fg);b.setGravity(Gravity.CENTER);b.setTypeface(null,Typeface.MEDIUM);b.setBackgroundTintList(null);
            boolean op=isOp(s);int color=s.equals("=")?accent:(op?c(dark?"#393247":"#DCD4EC"):key);b.setBackground(round(color,dp(12)));
            if(s.equals("="))b.setTextColor(-1);
            b.setOnClickListener(v->press(s));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1);p.setMargins(dp(3),dp(3),dp(3),dp(3));line.addView(b,p);
        }}
    }
    android.graphics.drawable.GradientDrawable round(int color,int radius){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}
    TextView txt(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
    void topButton(String s,Runnable r,boolean wide){TextView t=txt(s,wide?12:16,fg);t.setGravity(Gravity.CENTER);top.addView(t,new LinearLayout.LayoutParams(wide?dp(92):dp(52),-1));t.setOnClickListener(v->r.run());}
    boolean isOp(String s){return Arrays.asList("AC","DEL","%","÷","×","−","+","=","sin","cos","tan","√","ln","log","π","e","x²","^","(",")","+/-").contains(s);}
    void press(String s){
        try{
            if(s.equals("AC")){input="0";expression.setText("");fresh=true;}
            else if(s.equals("DEL")){if(!fresh)input=input.length()>1?input.substring(0,input.length()-1):"0";}
            else if(s.equals("=")){double val=new Parser(input).parse();String result=fmt(val);expression.setText(input+" =");input=result;lastAnswer=result;history.add(0,expression.getText()+" "+result);if(history.size()>100)history.remove(history.size()-1);saveHistory();fresh=true;}
            else if(s.equals("+/-")){if(input.startsWith("-"))input=input.substring(1);else if(!input.equals("0"))input="-"+input;fresh=false;}
            else if(s.equals("π"))input=append("pi");
            else if(s.equals("e"))input=append("e");
            else if(Arrays.asList("sin","cos","tan","ln","log","√").contains(s))input=append((s.equals("√")?"sqrt":s)+"(");
            else if(s.equals("x²"))input=append("^2");
            else if(s.equals("%"))input=append("%");
            else input=append(s.equals("÷")?"/":s.equals("×")?"*":s.equals("−")?"-":s);
        }catch(Exception ex){input="Error";fresh=true;}
        display.setText(input);
    }
    String append(String s){
        if(input.equals("Error")){input="0";fresh=true;}
        if(fresh){if("+-*/^".contains(s)){fresh=false;return input+s;}input="0";fresh=false;}
        if(input.equals("0")&&!s.equals(".")&&!s.equals(")")&&!s.equals("%"))return s;
        return input+s;
    }
    String fmt(double d){if(Double.isNaN(d)||Double.isInfinite(d))return "Error";if(Math.abs(d)<1e12&&d==Math.rint(d))return String.valueOf((long)d);return String.format(Locale.US,"%.10g",d);}
    void saveHistory(){JSONArray a=new JSONArray();for(String h:history)a.put(h);getPreferences(0).edit().putString("history",a.toString()).apply();}
    void loadHistory(){try{JSONArray a=new JSONArray(getPreferences(0).getString("history","[]"));for(int i=0;i<a.length();i++)history.add(a.getString(i));if(!history.isEmpty())lastAnswer=history.get(0).substring(history.get(0).lastIndexOf(" = ")+3);}catch(Exception ignored){}}
    void showHistory(){
        if(history.isEmpty()){new AlertDialog.Builder(this).setTitle("History").setMessage("No calculations yet").setPositiveButton("OK",null).show();return;}
        String[] items=history.toArray(new String[0]);new AlertDialog.Builder(this).setTitle("Calculation history").setItems(items,(d,w)->{String h=items[w];input=h.substring(h.lastIndexOf(" = ")+3);expression.setText("History result");display.setText(input);fresh=true;})
        .setNeutralButton("Clear history",(d,w)->{history.clear();saveHistory();}).setNegativeButton("Close",null).show();
    }
    class Parser{
        String s;int p=0;Parser(String x){s=x.replace("×","*").replace("÷","/").replace("−","-").replace(" ","");}
        boolean eat(char c){if(p<s.length()&&s.charAt(p)==c){p++;return true;}return false;}
        double parse(){double x=expr();if(p<s.length())throw new RuntimeException();return x;}
        double expr(){double x=term();while(true){if(eat('+'))x+=term();else if(eat('-'))x-=term();else return x;}}
        double term(){double x=power();while(true){if(eat('*'))x*=power();else if(eat('/'))x/=power();else if(eat('%'))x/=100;else return x;}}
        double power(){double x=unary();if(eat('^'))x=Math.pow(x,power());return x;}
        double unary(){if(eat('+'))return unary();if(eat('-'))return -unary();return atom();}
        double atom(){
            if(eat('(')){double x=expr();if(!eat(')'))throw new RuntimeException();return x;}
            if(p<s.length()&&Character.isLetter(s.charAt(p))){int st=p;while(p<s.length()&&Character.isLetter(s.charAt(p)))p++;String n=s.substring(st,p);if(n.equals("pi"))return Math.PI;if(n.equals("e"))return Math.E;if(!eat('('))throw new RuntimeException();double x=expr();if(!eat(')'))throw new RuntimeException();switch(n){case "sin":return Math.sin(Math.toRadians(x));case "cos":return Math.cos(Math.toRadians(x));case "tan":return Math.tan(Math.toRadians(x));case "sqrt":return Math.sqrt(x);case "ln":return Math.log(x);case "log":return Math.log10(x);default:throw new RuntimeException();}}
            int st=p;while(p<s.length()&&(Character.isDigit(s.charAt(p))||s.charAt(p)=='.'))p++;if(st==p)throw new RuntimeException();return Double.parseDouble(s.substring(st,p));
        }
    }
}