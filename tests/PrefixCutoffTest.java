import org.bailong.phonime.Lexicon;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class PrefixCutoffTest {
    private static void row(DataOutputStream out,String key,String word,int rank)throws IOException{
        out.writeByte(key.length());out.writeByte(word.length());out.writeShort(rank);
        out.writeBytes(key);out.writeBytes(word);
    }

    public static void main(String[] args)throws Exception{
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        try(DataOutputStream out=new DataOutputStream(bytes)){
            out.writeInt(0x424c4931);out.writeInt(42);out.writeInt(0);
            row(out,"s","ess",10);
            for(int i=0;i<40;i++){
                String suffix=""+(char)('a'+i/20)+(char)('a'+i%20);
                row(out,"sa"+suffix,"filler"+suffix,650);
            }
            row(out,"szzz","target",520);
        }
        byte[] weights="keep the\ttarget\t840\n".getBytes(StandardCharsets.US_ASCII);
        Lexicon l=Lexicon.load(new ByteArrayInputStream(bytes.toByteArray()),
            new ByteArrayInputStream(weights),new ByteArrayInputStream(new byte[0]));
        String[] previous={"keep","the"};
        List<Lexicon.Match> off=l.search("s",previous,false,false);
        List<Lexicon.Match> on=l.search("s",previous,false,true);
        if(off.size()!=11||off.stream().anyMatch(m->m.word.equals("target")))
            throw new AssertionError("the lower frequency word should miss the list: "+off);
        if(on.size()!=11||!on.get(0).word.equals("ess")||on.get(0).kind!=Lexicon.Match.Kind.EXACT||
            !on.get(1).word.equals("target")||on.get(1).kind!=Lexicon.Match.Kind.COMPLETION)
            throw new AssertionError("score before cutoff while keeping exact first: "+on);
        System.out.println("PASS: a candidate originally below #32 enters the top completions via context.");
    }
}
