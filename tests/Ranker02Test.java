import org.bailong.phonime.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
public class Ranker02Test {
 static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
 static void first(Lexicon l,String k,String prefix,String expected){
   List<Lexicon.Match> list=l.search(k,ContextModel.previous(prefix),true,true);
   check(!list.isEmpty()&&list.get(0).word.equals(expected)&&list.get(0).kind==Lexicon.Match.Kind.EXACT,prefix+" / "+k+" -> "+list);
   System.out.println("exact/context: "+prefix+" ["+k+"] => "+list.get(0));
 }
 static boolean has(List<Lexicon.Match> l,String w,Lexicon.Match.Kind k){
    return l.stream().anyMatch(m->m.word.equals(w)&&m.kind==k);
 }
 public static void main(String[] a)throws Exception{
   Path d=Path.of(a[0]);
   Lexicon l=Lexicon.load(Files.newInputStream(d.resolve("lexicon.bin")),
      Files.newInputStream(d.resolve("contexts.tsv")),Files.newInputStream(d.resolve("fuzzy-pairs.txt")));
   check(l.size()==133893,"index");
   first(l,"sxi","","see");first(l,"sxi","I can ","see");first(l,"sxi","we sailed across the ","sea");
   first(l,"rxyt","please ","write");first(l,"rxyt","turn ","right");
   first(l,"xder","I think ","they're");first(l,"xder","they lost ","their");first(l,"xder","over ","there");
   first(l,"txu","at least ","two");first(l,"txu","way ","too");first(l,"txu","I want ","to");
   first(l,"xsip","near the ","ship");first(l,"xsxip","near the ","sheep");
   first(l,"xat","half past ","eight");first(l,"xat","she just ","ate");
   first(l,"xy;kan;sxi","","I can see");
   first(l,"qkrxcs;xdq;sxi","","across the sea");
   check(has(l.search("ket",new String[0],true,false),"cat",Lexicon.Match.Kind.FUZZY),"substitution");
   check(has(l.search("katt",new String[0],true,false),"cat",Lexicon.Match.Kind.FUZZY),"extra phone");
   check(has(l.search("kta",new String[0],true,false),"cat",Lexicon.Match.Kind.FUZZY),"one swap");
   check(!has(l.search("ket",new String[0],false,false),"cat",Lexicon.Match.Kind.FUZZY),"off setting");
   check(has(l.search("kqmpy",new String[0],true,false),"computer",Lexicon.Match.Kind.COMPLETION),"prefix not fuzzy");
   check(l.search("zzzzzzzz",new String[0],true,true).isEmpty(),"no-match sequence");
   check(l.search("zzzzx",new String[0],true,true).isEmpty(),"incomplete extender");
   check(Arrays.equals(ContextModel.previous("after here. across the "),new String[]{"across","the"}),"sentence break");
   check(ContextModel.previous("across the 中文").length==0,"non-English tail");
   check(!l.search("sxi",ContextModel.previous("across the "),true,false).get(0).word.equals("sea"),"context toggle");
   check(l.search("kat",new String[0],true,false).get(0).word.equals("cat"),"exact wins even with fuzzy");
   StringBuilder b=new StringBuilder();
   Composer c=new Composer(new Composer.Sink(){public void put(String s){b.append(s);} public void enter(){} public void backward(){}});
   c.setLexicon(l);c.add("k");c.add("t");c.add("a");c.space();check(b.length()==0&&c.needsExplicitChoice(),"Do not autocommit fuzzy spelling");
   c.choose(0,true);check(b.toString().equals("cat "),"Explicit near-word selection");
   System.out.println("PASS: ranking, explicit fuzzy selection, context toggle, phrase candidates, prefix/quasi/no match.");
 }
}
