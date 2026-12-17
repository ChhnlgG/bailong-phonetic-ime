package org.bailong.phonime;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Compact, immutable pronunciation index plus offline context and one-edit candidates. */
public final class Lexicon {
    private final byte[] rows;
    private final int[] offsets;
    private final ContextModel model;
    private final Map<String,Set<String>> near;

    public static final class Match {
        public enum Kind { EXACT, FUZZY, COMPLETION }
        public final String word;
        public final boolean exact;
        public final Kind kind;
        final int score;
        final int cost;
        Match(String word,Kind kind,int score,int cost){
            this.word=word;this.kind=kind;this.score=score;this.cost=cost;this.exact=kind==Kind.EXACT;
        }
        @Override public String toString(){return word+(kind==Kind.FUZZY?"~":kind==Kind.COMPLETION?"…":"");}
    }
    private static final Comparator<Match> ORDER=Comparator.comparingInt((Match m)->m.cost)
        .thenComparing(Comparator.comparingInt((Match m)->m.score).reversed()).thenComparingInt(m->m.word.length()).thenComparing(m->m.word);
    private static final class Ranked {
        private final Map<String,Match> words=new HashMap<>();
        void add(Match match){
            Match cur=words.get(match.word);
            if(cur==null||ORDER.compare(match,cur)<0)words.put(match.word,match);
        }
        List<Match> best(int limit){
            List<Match> r=new ArrayList<>(words.values());r.sort(ORDER);
            return r.size()>limit?new ArrayList<>(r.subList(0,limit)):r;
        }
    }
    private int u(int at){return rows[at] & 255;}
    private int rank(int at){return (u(at+2)<<8) | u(at+3);}
    private int keyLen(int row){return u(offsets[row]);}
    private String word(int row){
        int at=offsets[row];
        return new String(rows,at+4+u(at),u(at+1),StandardCharsets.US_ASCII);
    }
    public Lexicon(InputStream input)throws IOException{this(input,ContextModel.EMPTY,Fuzzy.NONE);}
    Lexicon(InputStream input,ContextModel model,Map<String,Set<String>> near)throws IOException{
        this.model=model;this.near=near;
        try (DataInputStream in=new DataInputStream(new BufferedInputStream(input,32768))) {
            if(in.readInt()!=0x424c4931)throw new IOException("bad index magic");
            int n=in.readInt(), metadata=in.readInt();
            if(n<1||n>500000||metadata<0||metadata>200000)throw new IOException("bad index header");
            in.readFully(new byte[metadata]);
            ByteArrayOutputStream bytes=new ByteArrayOutputStream(2700000);
            byte[] block=new byte[32768];
            for(int read;(read=in.read(block))>=0;){
                if(bytes.size()+read>32*1024*1024)throw new IOException("oversized index");
                bytes.write(block,0,read);
            }
            this.rows=bytes.toByteArray();
            this.offsets=new int[n];
            int pos=0;
            for(int i=0;i<n;i++){
                if(pos+4>rows.length||u(pos)==0||u(pos+1)==0)throw new IOException("short index");
                offsets[i]=pos;pos+=4+u(pos)+u(pos+1);
            }
            if(pos!=rows.length)throw new IOException("mismatched index size");
        }
    }
    public static Lexicon load(InputStream input,InputStream context,InputStream edits)throws IOException{
        return new Lexicon(input,ContextModel.read(context),Fuzzy.read(edits));
    }
    public int size(){return offsets.length;}
    // Negative if record sorts before prefix, zero if prefix matches, positive otherwise.
    private int compare(int i,String prefix){
        int k=offsets[i],len=u(k);
        for(int x=0;x<prefix.length();x++){
            if(x>=len)return -1;
            int diff=u(k+4+x)-prefix.charAt(x);
            if(diff!=0)return diff;
        }
        return 0;
    }
    private int boundary(String prefix,boolean pastMatches){
        int a=0,b=offsets.length;
        while(a<b){int mid=(a+b)>>>1,cmp=compare(mid,prefix);
            if(cmp<0||(pastMatches&&cmp==0))a=mid+1;else b=mid;}
        return a;
    }
    private List<Match> exact(String code,String[] prev,int cap) {
        Ranked r=new Ranked();
        for(int i=boundary(code,false);i<offsets.length&&keyLen(i)==code.length()&&compare(i,code)==0;i++){
            String w=word(i);
            r.add(new Match(w,Match.Kind.EXACT,rank(offsets[i])+model.boost(prev,w),0));
        }
        return r.best(cap);
    }
    private List<Match> fuzzy(String code, String[] prev,Set<String> known,boolean broad,boolean hasPartial){
        Ranked group=new Ranked();HashMap<String,Integer> edits=new HashMap<>();
        Fuzzy.enumerate(code,broad,near,(k,c)->edits.merge(k,c,Math::min));
        for(Map.Entry<String,Integer> e:edits.entrySet()){
            String k=e.getKey();int cost=e.getValue();
            if(k.equals(code)||hasPartial&&cost>=4)continue;
            int i=boundary(k,false);
            for(int n=0;i<offsets.length&&keyLen(i)==k.length()&&compare(i,k)==0&&n<8;i++,n++){
               String w=word(i);int weight=rank(offsets[i]);
               if(weight<(cost>=4?360:260)||known.contains(w))continue;
               group.add(new Match(w,Match.Kind.FUZZY,weight+model.boost(prev,w)/3,cost));
            }
        }
        return group.best(8);
    }
    private List<Match> single(String code,String[] prev,boolean allowFuzzy,boolean complete){
        if(code.isEmpty()||code.length()>80)return new ArrayList<>();
        List<Match> out=exact(code,prev,200);
        Set<String> seen=new HashSet<>();
        for(Match m:out)seen.add(m.word);
        int start=boundary(code,false), end=boundary(code,true);
        while(start<end&&keyLen(start)==code.length())start++;
        boolean hasPartial=start<end;
        if(allowFuzzy){
            List<Match> edits=fuzzy(code,prev,seen,out.isEmpty(),hasPartial);
            for(Match m:edits)if(seen.add(m.word))out.add(m);
        }
        if(!complete)return out;
        // Score by context before the cutoff, without decoding rows that cannot make it.
        int[] best=new int[32],weight=new int[32];int count=0;
        int maxBonus=prev.length==0?0:model.maxBoost();
        for(int i=start;i<end;i++){
            int at=offsets[i], merit=rank(at)*4-u(at)*5;
            if(count==best.length&&(long)merit+maxBonus<=weight[count-1])continue;
            if(maxBonus!=0)merit+=model.boost(prev,word(i));
            if(count==best.length&&merit<=weight[count-1])continue;
            int idx=Math.min(count,best.length-1);
            while(idx!=0&&merit>weight[idx-1]){best[idx]=best[idx-1];weight[idx]=weight[idx-1];idx--;}
            best[idx]=i;weight[idx]=merit;if(count<best.length)count++;
        }
        int n=0;
        for(int i=0;i<count&&n<10;i++){
            String w=word(best[i]);if(seen.add(w)){out.add(new Match(w,Match.Kind.COMPLETION,weight[i],9));n++;}
        }
        return out;
    }
    public List<Match> search(String code){return search(code,new String[0],false,false);}
    public List<Match> search(String code,String[] context,boolean allowFuzzy,boolean useContext){
        if(code==null||code.isEmpty()||code.length()>80)return new ArrayList<>();
        // The switch controls only text left of the cursor, never words in this composition.
        String[] seed=useContext?context:new String[0];
        if(code.indexOf(';')<0)return single(code,seed,allowFuzzy,true);
        String[] parts=code.split(";",-1);
        if(parts.length>4)return new ArrayList<>();
        // A trailing boundary leaves the current first phrase selectable.
        int count=parts.length;
        if(parts[count-1].isEmpty())count--;
        List<Path> paths=new ArrayList<>();paths.add(new Path("",seed,0,0,Match.Kind.EXACT));
        for(int i=0;i<count;i++){
            if(parts[i].isEmpty())return new ArrayList<>();
            ArrayList<Path> newPath=new ArrayList<>();
            boolean atEnd=i==count-1&&!code.endsWith(";");
            for(Path p:paths){
                List<Match> cases=single(parts[i],p.left,allowFuzzy&&p.cost==0,atEnd);
                for(int t=0;t<Math.min(5,cases.size());t++){
                    Match m=cases.get(t);if(m.kind!=Match.Kind.EXACT&&p.kind!=Match.Kind.EXACT)continue;
                    String phrase=p.word.isEmpty()?m.word:p.word+" "+m.word;
                    Match.Kind kind=m.exact?p.kind:m.kind;
                    newPath.add(new Path(phrase,ContextModel.after(p.left,m.word),p.score+m.score,p.cost+m.cost,kind));
                }
            }
            newPath.sort(Comparator.comparingInt((Path p)->p.cost).thenComparing(Comparator.comparingInt((Path p)->p.score).reversed()).thenComparing(p->p.word));
            paths=newPath.subList(0,Math.min(8,newPath.size()));
        }
        ArrayList<Match> out=new ArrayList<>();Set<String> seen=new HashSet<>();
        for(Path p:paths)if(!p.word.isEmpty()&&seen.add(p.word))out.add(new Match(p.word,p.kind,p.score,p.cost));
        return out;
    }
    private static final class Path {
        final String word;final String[] left;final int score,cost;final Match.Kind kind;
        Path(String w,String[] left,int s,int c,Match.Kind k){word=w;this.left=left;score=s;cost=c;kind=k;}
    }
}
