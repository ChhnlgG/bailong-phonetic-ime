import org.bailong.phonime.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
public class FullIndexTest {
 public static void main(String[] args)throws Exception{
   Lexicon lex=new Lexicon(new FileInputStream(args[0]));
   int rows=0,unique=0;boolean active=false;
   Set<String> allowed=new HashSet<>();for(String[] row:Keys.CODES)Collections.addAll(allowed,row);
   Map<String,Set<String>> expected=new HashMap<>();
   try(BufferedReader br=Files.newBufferedReader(Paths.get(args[1]),StandardCharsets.UTF_8)){
    for(String line;(line=br.readLine())!=null;){
     if(line.equals("...")){active=true;continue;}if(!active)continue;
     String[] cols=line.split("\t");
     String code=cols[1];
     for(int i=0;i<code.length();){int n=code.charAt(i)=='x'?2:1;
       if(!allowed.contains(code.substring(i,i+n)))throw new AssertionError(code);i+=n;}
     if(!expected.computeIfAbsent(code,k->new HashSet<>()).add(cols[0]))throw new AssertionError("duplicate");
     rows++;
    }
   }
   if(rows!=lex.size())throw new AssertionError("size");
   for(Map.Entry<String,Set<String>> entry:expected.entrySet()){
     Set<String> actual=new HashSet<>();boolean incompleteSeen=false;
     for(Lexicon.Match m:lex.search(entry.getKey())){
      if(!m.exact){incompleteSeen=true;continue;}
      if(incompleteSeen||!actual.add(m.word))throw new AssertionError("order or duplicate");
     }
     if(!actual.equals(entry.getValue()))throw new AssertionError(entry.getKey());
     unique++;
   }
   System.out.println("PASS: all "+rows+" pronunciation/spelling rows and "+unique+" complete codes match the desktop source.");
 }
}
