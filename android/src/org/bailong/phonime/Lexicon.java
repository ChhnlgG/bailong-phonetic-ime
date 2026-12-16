package org.bailong.phonime;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Compact sorted pronunciations; the whole immutable index is ~3 MiB.
 * No network, usage history, clipboard or surrounding text is involved. */
public final class Lexicon {
    private final byte[] rows;
    private final int[] offsets;

    public static final class Match {
        public final String word;
        public final boolean exact;
        public Match(String word, boolean exact){ this.word=word; this.exact=exact; }
        @Override public String toString(){ return word+(exact?"":"…"); }
    }

    private int u(int at){return rows[at] & 255;}
    private int rank(int at){return (u(at+2)<<8) | u(at+3);}
    private int keyLen(int row){return u(offsets[row]);}
    private String word(int row){
        int at=offsets[row];
        return new String(rows,at+4+u(at),u(at+1),StandardCharsets.US_ASCII);
    }
    public Lexicon(InputStream input) throws IOException {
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
    public int size(){return offsets.length;}
    // Negative if the record sorts before prefix, zero if prefix matches, positive otherwise.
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
    // All exact matches in frequency order, then up to 12 distinct completions.
    public List<Match> search(String prefix){
        List<Match> out=new ArrayList<>();
        if(prefix==null||prefix.isEmpty()||prefix.length()>80)return out;
        int first=boundary(prefix,false),end=boundary(prefix,true);
        Set<String> seen=new HashSet<>();
        while(first<end&&keyLen(first)==prefix.length()){
            String w=word(first++);if(seen.add(w))out.add(new Match(w,true));
        }
        int[] best=new int[32],weight=new int[32];int count=0;
        for(int i=first;i<end;i++){
            int at=offsets[i], merit=rank(at)*4-u(at)*5;
            if(count==best.length&&merit<=weight[count-1])continue;
            int idx=Math.min(count,best.length-1);
            while(idx!=0&&merit>weight[idx-1]){best[idx]=best[idx-1];weight[idx]=weight[idx-1];idx--;}
            best[idx]=i;weight[idx]=merit;if(count<best.length)count++;
        }
        int n=0;
        for(int i=0;i<count&&n<12;i++){
            String w=word(best[i]);if(seen.add(w)){out.add(new Match(w,false));n++;}
        }
        return out;
    }
}
