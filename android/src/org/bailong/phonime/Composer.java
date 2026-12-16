package org.bailong.phonime;
import java.util.*;
/** Keeps the phonetic sequence locally; the editor receives only the chosen spelling. */
public final class Composer {
    public interface Sink {
        void put(String text);
        void backward();
        void enter();
    }
    private final Sink sink;
    private final ArrayList<String> units=new ArrayList<>();
    private Lexicon lexicon;
    private int capital=0;
    private List<Lexicon.Match> matches=Collections.emptyList();
    public Composer(Sink sink){this.sink=sink;}
    public void setLexicon(Lexicon l){lexicon=l;refresh();}
    public String code(){StringBuilder s=new StringBuilder();for(String v:units)s.append(v);return s.toString();}
    public String display(){StringBuilder s=new StringBuilder();for(String v:units)s.append(Keys.symbol(v));return s.toString();}
    public void setCapital(int c){capital=c%3;}
    public int capital(){return capital;}
    public String casing(String value){
        if(value.isEmpty()||capital==0)return value;
        if(capital==1)return value.substring(0,1).toUpperCase(Locale.ROOT)+value.substring(1);
        return value.toUpperCase(Locale.ROOT);
    }
    public void clear(){units.clear();matches=Collections.emptyList();}
    public void reset(){clear();capital=0;}
    public void add(String code){
        Keys.symbol(code);
        if(units.size()>=40)return;
        units.add(code);refresh();
    }
    private void refresh(){matches=lexicon==null?Collections.<Lexicon.Match>emptyList():lexicon.search(code());}
    public List<Lexicon.Match> results(){return matches;}
    public boolean active(){return !units.isEmpty();}
    public boolean choose(int index,boolean trailingSpace){
        if(index<0||index>=matches.size())return false;
        sink.put(casing(matches.get(index).word)+(trailingSpace?" ":""));
        clear();if(capital==1)capital=0;return true;
    }
    public void space(){if(active())choose(0,true);else sink.put(" ");}
    public void literal(String text){
        if(active()&&!choose(0,false))return;
        sink.put(casing(text));if(capital==1&&Character.isLetter(text.charAt(0)))capital=0;
    }
    public void enter(){if(active())choose(0,false);else sink.enter();}
    public void backspace(){
        if(!active()){sink.backward();return;}
        units.remove(units.size()-1);refresh();
    }
}
