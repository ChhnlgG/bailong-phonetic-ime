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
    private boolean fuzzy=true,contextual=true;
    private String[] left=new String[0];
    public boolean fuzzy(){return fuzzy;}
    public void fuzzy(boolean enabled){fuzzy=enabled;refresh();}
    public boolean contextual(){return contextual;}
    public void contextual(boolean enabled){contextual=enabled;if(!enabled)left=new String[0];refresh();}
    public void left(String[] words){left=contextual&&words!=null?words.clone():new String[0];refresh();}
    public boolean addBoundary(){
        if(units.isEmpty()||units.get(units.size()-1).equals(";")||Collections.frequency(units,";")>=3||units.size()>=39)return false;
        units.add(";");refresh();return true;
    }
    private List<Lexicon.Match> matches=Collections.emptyList();
    public Composer(Sink sink){this.sink=sink;}
    public void setLexicon(Lexicon l){lexicon=l;refresh();}
    public String code(){StringBuilder s=new StringBuilder();for(String v:units)s.append(v);return s.toString();}
    public String display(){StringBuilder s=new StringBuilder();for(String v:units)s.append(v.equals(";")?" | ":Keys.symbol(v));return s.toString();}
    public void setCapital(int c){capital=c%3;}
    public int capital(){return capital;}
    public String casing(String value){
        if(value.isEmpty()||capital==0)return value;
        if(capital==1)return value.substring(0,1).toUpperCase(Locale.ROOT)+value.substring(1);
        return value.toUpperCase(Locale.ROOT);
    }
    public void clear(){units.clear();left=new String[0];matches=Collections.emptyList();}
    public void reset(){clear();capital=0;}
    public void add(String code){
        Keys.symbol(code);
        if(units.size()>=40)return;
        units.add(code);refresh();
    }
    private void refresh(){matches=lexicon==null?Collections.<Lexicon.Match>emptyList():lexicon.search(code(),left,fuzzy,contextual);}
    public List<Lexicon.Match> results(){return matches;}
    public boolean active(){return !units.isEmpty();}
    public boolean choose(int index,boolean trailingSpace){
        if(index<0||index>=matches.size())return false;
        sink.put(casing(matches.get(index).word)+(trailingSpace?" ":""));
        clear();if(capital==1)capital=0;return true;
    }
    private boolean firstCanAutoCommit(){return !matches.isEmpty()&&matches.get(0).kind!=Lexicon.Match.Kind.FUZZY;}
    public boolean needsExplicitChoice(){return active()&&!matches.isEmpty()&&!firstCanAutoCommit();}
    public void space(){if(active()){if(firstCanAutoCommit())choose(0,true);}else sink.put(" ");}
    public void literal(String text){
        if(active()&&(!firstCanAutoCommit()||!choose(0,false)))return;
        sink.put(casing(text));if(capital==1&&Character.isLetter(text.charAt(0)))capital=0;
    }
    public void enter(){if(active()){if(firstCanAutoCommit())choose(0,false);}else sink.enter();}
    public void backspace(){
        if(!active()){sink.backward();return;}
        units.remove(units.size()-1);refresh();
    }
}
