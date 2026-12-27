package com.patel.calculator;

import android.app.*;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.text.TextUtils;
import org.json.JSONArray;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root, historyBox, keypad;
    TextView expression, display;
    ScrollView historyScroll;
    String input="0";
    boolean dark=false, scientific=false, fresh=true;
    ArrayList<String> history=new ArrayList<>();
    int bg,fg,accent,muted,line;
    int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    int color(String s){return Color.parseColor(s);}
    void colors(){
        bg=color(dark?"#171717":"#FFFFFF");
        fg=color(dark?"#F5F5F5":"#171717");
        accent=color("#FF7938");
        muted=color(dark?"#777777":"#C8C8C8");
        line=color(dark?"#3A3A3A":"#E2E2E2");
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        dark=getPreferences(0).getBoolean("dark",false);
        scientific=getPreferences(0).getBoolean("sci",false);
        loadHistory();
        build();
    }
    void build(){
        colors();
        root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);
        root.setPadding(dp(24),dp(4),dp(24),dp(8));
        setContentView(root);

        // Recent calculations occupy the upper display area, like MIUI Calculator.
        LinearLayout upper=new LinearLayout(this);
        upper.setOrientation(LinearLayout.VERTICAL);
        upper.setGravity(Gravity.BOTTOM|Gravity.RIGHT);
        root.addView(upper,new LinearLayout.LayoutParams(-1,0,0.95f));

        LinearLayout utility=new LinearLayout(this);
        utility.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        upper.addView(utility,new LinearLayout.LayoutParams(-1,dp(28)));
        TextView theme=smallIcon(dark?"☀":"☾");
        utility.addView(theme,new LinearLayout.LayoutParams(dp(42),-1));
        theme.setOnClickListener(v->{dark=!dark;getPreferences(0).edit().putBoolean("dark",dark).apply();build();});
        TextView hist=smallIcon("◷");
        utility.addView(hist,new LinearLayout.LayoutParams(dp(42),-1));
        hist.setOnClickListener(v->showHistory());

        historyScroll=new ScrollView(this);
        historyScroll.setFillViewport(false);
        historyScroll.setVerticalScrollBarEnabled(false);
        upper.addView(historyScroll,new LinearLayout.LayoutParams(-1,0,1));
        historyBox=new LinearLayout(this);
        historyBox.setOrientation(LinearLayout.VERTICAL);
        historyBox.setGravity(Gravity.BOTTOM|Gravity.RIGHT);
        historyScroll.addView(historyBox,new ScrollView.LayoutParams(-1,-2));
        renderHistory();

        LinearLayout current=new LinearLayout(this);
        current.setOrientation(LinearLayout.VERTICAL);
        current.setGravity(Gravity.BOTTOM|Gravity.RIGHT);
        current.setPadding(0,dp(4),0,dp(18));
        root.addView(current,new LinearLayout.LayoutParams(-1,0,0.58f));
        expression=new TextView(this);
        expression.setTextColor(muted);
        expression.setTextSize(31);
        expression.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        expression.setSingleLine(true);
        expression.setEllipsize(TextUtils.TruncateAt.START);\n        expression.setText(input);
        current.addView(expression,new LinearLayout.LayoutParams(-1,dp(48)));
        display=new TextView(this);
        display.setText(input);
        display.setTextColor(fg);
        display.setTextSize(55);
        display.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        display.setSingleLine(true);
        display.setEllipsize(TextUtils.TruncateAt.START);
        current.addView(display,new LinearLayout.LayoutParams(-1,dp(82)));

        View divider=new View(this);
        divider.setBackgroundColor(line);
        LinearLayout.LayoutParams divp=new LinearLayout.LayoutParams(-1,dp(1));
        divp.bottomMargin=dp(12);
        root.addView(divider,divp);

        keypad=new LinearLayout(this);
        keypad.setOrientation(LinearLayout.VERTICAL);
        root.addView(keypad,new LinearLayout.LayoutParams(-1,0,1.70f));
        buildKeys();
    }
    TextView smallIcon(String s){
        TextView t=new TextView(this);t.setText(s);t.setTextColor(accent);t.setTextSize(22);t.setGravity(Gravity.CENTER);return t;
    }
    void renderHistory(){
        historyBox.removeAllViews();
        int count=Math.min(history.size(),8);
        for(int i=count-1;i>=0;i--){
            String h=history.get(i);
            TextView t=new TextView(this);
            t.setText(h.replace(" = ","\n= "));
            t.setTextColor(muted);t.setTextSize(21);
            t.setGravity(Gravity.RIGHT);
            t.setLineSpacing(dp(2),1f);
            t.setPadding(0,dp(5),0,dp(5));
            historyBox.addView(t,new LinearLayout.LayoutParams(-1,-2));
        }
        historyScroll.post(()->historyScroll.fullScroll(View.FOCUS_DOWN));
    }
    void buildKeys(){
        String[][] rows=scientific?
            new String[][]{{"sin","cos","tan","√"},{"ln","log","π","e"},{"C","⌫","%","÷"},{"7","8","9","×"},{"4","5","6","−"},{"1","2","3","+"},{"SCI","0",".","="}}:
            new String[][]{{"C","⌫","%","÷"},{"7","8","9","×"},{"4","5","6","−"},{"1","2","3","+"},{"SCI","0",".","="}};
        for(String[] row:rows){
            LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER);
            keypad.addView(r,new LinearLayout.LayoutParams(-1,0,1));
            for(String s:row){
                FrameLayout cell=new FrameLayout(this);
                LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-1,1);
                cp.setMargins(dp(1),dp(1),dp(1),dp(1));r.addView(cell,cp);
                TextView b=new TextView(this);
                b.setText(s.equals("SCI")?(scientific?"↙":"↗"):s);
                b.setGravity(Gravity.CENTER);
                b.setTextSize(s.equals("=")?35:(s.length()>2?21:32));
                b.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));
                boolean orange=Arrays.asList("C","⌫","%","÷","×","−","+","SCI").contains(s);
                b.setTextColor(s.equals("=")?Color.WHITE:(orange?accent:fg));
                if(s.equals("=")){
                    GradientDrawable shape=new GradientDrawable();shape.setColor(accent);shape.setShape(GradientDrawable.OVAL);b.setBackground(shape);
                    FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(dp(62),dp(62),Gravity.CENTER);cell.addView(b,bp);
                }else{
                    cell.addView(b,new FrameLayout.LayoutParams(-1,-1));
                }
                b.setOnClickListener(v->press(s));
            }
        }
    }
    void press(String s){
        try{
            if(s.equals("SCI")){scientific=!scientific;getPreferences(0).edit().putBoolean("sci",scientific).apply();build();return;}
            if(s.equals("C")){input="0";expression.setText("");fresh=true;}
            else if(s.equals("⌫")){if(!fresh)input=input.length()>1?input.substring(0,input.length()-1):"0";}
            else if(s.equals("=")){
                double val=new Parser(input).parse();
                String result=fmt(val);
                String old=input;
                expression.setText(old);
                input=result;
                history.add(0,old+" = "+result);
                if(history.size()>100)history.remove(history.size()-1);
                saveHistory();renderHistory();fresh=true;
            }else if(s.equals("±")){
                if(input.startsWith("-"))input=input.substring(1);else if(!input.equals("0"))input="-"+input;fresh=false;
            }else if(s.equals("π"))input=append("pi");
            else if(s.equals("e"))input=append("e");
            else if(Arrays.asList("sin","cos","tan","ln","log","√").contains(s))input=append((s.equals("√")?"sqrt":s)+"(");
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
    String fmt(double d){
        if(Double.isNaN(d)||Double.isInfinite(d))return "Error";
        if(Math.abs(d)<1e12&&d==Math.rint(d))return String.valueOf((long)d);
        return String.format(Locale.US,"%.10g",d);
    }
    void saveHistory(){JSONArray a=new JSONArray();for(String h:history)a.put(h);getPreferences(0).edit().putString("history",a.toString()).apply();}
    void loadHistory(){try{JSONArray a=new JSONArray(getPreferences(0).getString("history","[]"));for(int i=0;i<a.length();i++)history.add(a.getString(i));}catch(Exception ignored){}}
    void showHistory(){
        if(history.isEmpty()){new AlertDialog.Builder(this).setTitle("History").setMessage("No calculations yet").setPositiveButton("OK",null).show();return;}
        String[] items=history.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("Calculation history").setItems(items,(d,w)->{
            String h=items[w];int p=h.lastIndexOf(" = ");input=p>=0?h.substring(p+3):h;
            expression.setText(" ");display.setText(input);fresh=true;
        }).setNeutralButton("Clear history",(d,w)->{history.clear();saveHistory();renderHistory();})
        .setNegativeButton("Close",null).show();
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
            if(p<s.length()&&Character.isLetter(s.charAt(p))){
                int st=p;while(p<s.length()&&Character.isLetter(s.charAt(p)))p++;
                String n=s.substring(st,p);if(n.equals("pi"))return Math.PI;if(n.equals("e"))return Math.E;
                if(!eat('('))throw new RuntimeException();double x=expr();if(!eat(')'))throw new RuntimeException();
                switch(n){case "sin":return Math.sin(Math.toRadians(x));case "cos":return Math.cos(Math.toRadians(x));case "tan":return Math.tan(Math.toRadians(x));case "sqrt":return Math.sqrt(x);case "ln":return Math.log(x);case "log":return Math.log10(x);default:throw new RuntimeException();}
            }
            int st=p;while(p<s.length()&&(Character.isDigit(s.charAt(p))||s.charAt(p)=='.'))p++;
            if(st==p)throw new RuntimeException();return Double.parseDouble(s.substring(st,p));
        }
    }
}