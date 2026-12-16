package org.bailong.phonime;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** A bounded one-phoneme edit, not raw IPA character edits nor English spellcheck. */
final class Fuzzy {
    static final int MAX_PHONES=14;
    static final Map<String,Set<String>> NONE=Collections.emptyMap();
    static Map<String,Set<String>> read(InputStream input)throws IOException{
        Map<String,Set<String>> m=new HashMap<>();
        try(BufferedReader r=new BufferedReader(new InputStreamReader(input,StandardCharsets.UTF_8))){
            for(String s;(s=r.readLine())!=null;){
                if(s.isEmpty()||s.startsWith("#"))continue;
                String[] p=s.trim().split("\\s+");
                if(p.length!=2)continue;
                Keys.symbol(p[0]);Keys.symbol(p[1]);
                m.computeIfAbsent(p[0],a->new HashSet<>()).add(p[1]);
                m.computeIfAbsent(p[1],a->new HashSet<>()).add(p[0]);
            }
        }
        return m;
    }
    static String[] split(String code){
        ArrayList<String> r=new ArrayList<>();
        for(int i=0;i<code.length();){
            int n=code.charAt(i)=='x'?2:1;
            if(i+n>code.length())return new String[0];
            String key=code.substring(i,i+n);
            try{Keys.symbol(key);}catch(IllegalArgumentException ex){return new String[0];}
            r.add(key);i+=n;
        }
        return r.toArray(new String[0]);
    }
    interface Offer { void add(String k,int cost); }
    static void enumerate(String code,boolean broad,Map<String,Set<String>> near,Offer offer){
        String[] a=split(code);
        if(a.length<3||a.length>MAX_PHONES)return;
        int[] s=new int[a.length+1];
        for(int i=0;i<a.length;i++)s[i+1]=s[i]+a[i].length();
        for(int i=0;i<a.length;i++){
            String l=code.substring(0,s[i]), r=code.substring(s[i+1]);
            Set<String> similars=near.getOrDefault(a[i],Collections.<String>emptySet());
            for(String n:similars) if(!n.equals(a[i]))offer.add(l+n+r,1);
            if(i+1<a.length&&!a[i].equals(a[i+1]))offer.add(l+a[i+1]+a[i]+code.substring(s[i+2]),2);
            offer.add(l+r,2);
            for(String[] row:Keys.CODES)for(String k:row){
                if(broad&&!k.equals(a[i])&&!similars.contains(k))offer.add(l+k+r,4);
                if(!k.equals(a[i]))offer.add(l+k+code.substring(s[i]),3);
            }
        }
        for(String[] row:Keys.CODES)for(String k:row)offer.add(code+k,3);
    }
}
