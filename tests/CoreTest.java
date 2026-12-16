import org.bailong.phonime.*;
import java.io.*;
import java.util.*;
public class CoreTest {
    static final StringBuilder target=new StringBuilder();
    static Composer c;
    static void check(boolean ok,String m){if(!ok)throw new AssertionError(m);}
    static void add(String s){for(int i=0;i<s.length();){int n=(s.charAt(i)=='x'?2:1);c.add(s.substring(i,i+n));i+=n;}}
    static String[][] cases={
        {"kat","kæt","cat"},{"sxi","siː","see","sea"},{"txu","tuː","to","two","too"},{"rxyt","raɪt","right","write"},
        {"xsip","ʃɪp","ship"},{"xsxip","ʃiːp","sheep"},{"hqlxo","həloʊ","hello"},{"helxo","heloʊ","hello"},
        {"wxrrld","wɜːrld","world"},{"kqmpyxutqr","kəmpjuːtər","computer"},{"ixnglixs","ɪŋɡlɪʃ","English"},
        {"xder","ðer","their","there","they're"},{"sixn","sɪŋ","sing"},{"xat","eɪt","eight","ate"},
        {"cxip","tʃiːp","cheap"},{"xy","aɪ","I","eye"},{"xdi","ðɪ"},{"fxixs","fiːʃ"}
    };
    public static void main(String[] a)throws Exception{
        Lexicon l=new Lexicon(new FileInputStream(a[0]));
        System.out.println("rows = "+l.size());
        c=new Composer(new Composer.Sink(){
            public void put(String s){target.append(s);}
            public void backward(){if(target.length()>0)target.deleteCharAt(target.length()-1);}
            public void enter(){target.append('\n');}});
        c.setLexicon(l);
        for(String[] t:cases){
            c.reset();add(t[0]);check(c.display().equals(t[1]),c.display());List<String> exact=new ArrayList<>();
            for(Lexicon.Match m:c.results())if(m.exact)exact.add(m.word);
            for(int i=2;i<t.length;i++)check(exact.contains(t[i]),Arrays.toString(t));
            if(t.length>2)check(exact.get(0).equals(t[2]),exact.toString());
            check(target.length()==0,"leaked raw input");
        }
        c.reset();add("sxi");check(c.choose(1,false),"select");check(target.toString().equals("sea"),"homophone");
        c.space();c.setCapital(1);add("xsxip");c.space();check(target.toString().equals("sea Sheep "),"space");
        c.backspace();c.enter();check(target.toString().equals("sea Sheep\n"),"newline");
        c.reset();add("xsxi");c.backspace();check(c.display().equals("ʃ"),"unit delete");
        c.backspace();check(!c.active(),"empty");
        add("zzzzzzzz");c.space();check(c.active()&&c.results().isEmpty(),"invalid word must not commit");c.clear();
        add("kqmpy");check(c.results().stream().anyMatch(m->m.word.equals("computer")&&!m.exact),"completion");c.clear();
        add("xsip");check(c.results().stream().noneMatch(m->m.word.equals("sheep")),"ship vs sheep");
        c.reset();c.setCapital(2);add("kat");c.enter();check(target.toString().endsWith("CAT"),"uppercase");
        boolean rejected=false;try{new Lexicon(new ByteArrayInputStream(new byte[]{42}));}catch(IOException e){rejected=true;}
        check(rejected,"corrupt index");
        for(String[] row:Keys.CODES)for(String k:row){c.reset();c.add(k);check(c.display().length()>0,k);}
        System.out.println("PASS: "+cases.length+" sequences, 40 keys, composition/selection/case/deletion/invalid input.");
    }
}
