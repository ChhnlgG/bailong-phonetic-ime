package org.bailong.phonime;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;

/** Offline table of left-context weights. Only two temporary English tokens survive. */
public final class ContextModel {
    private static final Pattern BOUNDARY=Pattern.compile("[.!?;:\\n\\r。！？…]");
    private static final Pattern WORD=Pattern.compile("[a-z]+(?:'[a-z]+)?");
    static final ContextModel EMPTY=new ContextModel(Collections.<String,Integer>emptyMap());
    private final Map<String,Integer> entries;
    private final int maxBoost;
    public ContextModel(Map<String,Integer> data){
        entries=data;
        int peak=0;
        for(int score:data.values())peak=Math.max(peak,score);
        maxBoost=peak;
    }
    int maxBoost(){return maxBoost;}
    static ContextModel read(InputStream input)throws IOException{
        Map<String,Integer> tab=new HashMap<>();
        try(BufferedReader rd=new BufferedReader(new InputStreamReader(input,StandardCharsets.UTF_8),32768)){
            for(String s;(s=rd.readLine())!=null;){
                if(s.isEmpty()||s.charAt(0)=='#')continue;
                String[] x=s.split("\t");
                if(x.length!=3||x[0].length()>65||x[1].length()>32)continue;
                tab.put(x[0]+"\t"+x[1],Integer.parseInt(x[2]));
            }
        }
        return new ContextModel(tab);
    }
    public static String[] previous(CharSequence incoming){
        if(incoming==null||incoming.length()==0)return new String[0];
        int n=incoming.length();
        String s=incoming.subSequence(Math.max(0,n-64),n).toString().toLowerCase(Locale.ROOT).replace('\u2019','\'');
        Matcher stop=BOUNDARY.matcher(s);int a=0;while(stop.find())a=stop.end();
        Matcher m=WORD.matcher(s);m.region(a,s.length());String p=null,q=null;
        int end=a;
        while(m.find()){p=q;q=m.group();end=m.end();}
        if(q==null||!s.substring(end).trim().isEmpty())return new String[0];
        return p==null?new String[]{q}:new String[]{p,q};
    }
    public static String[] after(String[] seed,String word){
        if(word.indexOf(' ')>=0)return previous(word);
        String w=word.toLowerCase(Locale.ROOT);
        if(!WORD.matcher(w).matches())return new String[0];
        return seed.length==0?new String[]{w}:new String[]{seed[seed.length-1],w};
    }
    int boost(String[] p,String w){
        if(p.length==0)return 0;
        String word=w.toLowerCase(Locale.ROOT);
        int exact=entries.getOrDefault(p[p.length-1]+"\t"+word,0);
        if(p.length>=2)exact=Math.max(exact,entries.getOrDefault(p[p.length-2]+" "+p[p.length-1]+"\t"+word,0));
        return exact;
    }
}
