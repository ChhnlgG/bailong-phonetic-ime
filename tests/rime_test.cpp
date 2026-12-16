// Compile with C++17, link librime. Usage: ./rime_test SHARED_DATA CLEAN_TEST_DIRECTORY
#include <rime_api.h>
#include <cassert>
#include <string>
#include <iostream>
#include <vector>
#include <algorithm>
#include <cstring>
using namespace std;
struct T {string keys,ipa,expect; vector<string>homophones;char select;};
int main(int argc,char**argv){
 assert(argc==3); auto api=rime_get_api();
 RIME_STRUCT(RimeTraits, traits);traits.shared_data_dir=argv[1];traits.user_data_dir=argv[2];
 traits.app_name="rime.bailongtest";traits.log_dir="";traits.min_log_level=2;
 api->setup(&traits);api->initialize(&traits);cout<<"librime "<<api->get_version()<<endl;
 if(api->start_maintenance(true))api->join_maintenance_thread();
 auto s=api->create_session();assert(s);assert(api->select_schema(s,"bailong_ipa"));
 vector<T>cases{
 {"kat","kæt","cat",{},' '},{"sxi","siː","sea",{"see","sea"},'2'},
 {"xsip","ʃɪp","ship",{},' '},{"xsxip","ʃiːp","sheep",{},' '},
 {"rxyt","raɪt","write",{"right","write"},'2'},
 {"hqlxo","həloʊ","hello",{},' '},{"txu","tuː","to",{"two","too"},' '},
 {"wxrrld","wɜːrld","world",{},' '},{"kqmpyxutqr","kəmpjuːtər","computer",{},' '},
 {"xin","iːn","",{},' '},{"kat~t","kæt","cat",{},' '},
 {"xy","aɪ","I",{},' '},{"xder","ðer","their",{"there","their","they're"},' '},
 {"ixnglixs","ɪŋɡlɪʃ","English",{},' '},{"sixn","sɪŋ","sing",{},' '},
 {"cxip","tʃiːp","cheap",{},' '},{"jxob","dʒoʊb","",{},' '},
 {"xat","eɪt","",{"ate","eight"},' '}};
 int failures=0;
 for(auto &t:cases){
   api->clear_composition(s);
   for(char c:t.keys)api->process_key(s,c=='~'?0xff08:c,0);
   RIME_STRUCT(RimeContext, ctx);assert(api->get_context(s,&ctx));
   string pre=ctx.composition.preedit?ctx.composition.preedit:"";
   cout<<t.keys<<" | "<<pre<<" | ";
   vector<string>cands;
   for(int i=0;i<ctx.menu.num_candidates;++i){
     auto &it=ctx.menu.candidates[i];cands.emplace_back(it.text);
     cout<<it.text<<" "<<(it.comment?it.comment:"")<<" ";}
   api->free_context(&ctx);
   api->process_key(s,t.select,0);
   RIME_STRUCT(RimeCommit, commit);string got;
   if(api->get_commit(s,&commit)){got=commit.text;api->free_commit(&commit);}
   bool pass=(t.expect.empty()||got==t.expect)&&pre==t.ipa;
   for(auto &x:t.homophones)pass &= find(cands.begin(),cands.end(),x)!=cands.end();
   cout<<" -> "<<got<<"   "<<(pass?"OK":"FAIL")<<endl;
   if(!pass)++failures;
 }
 api->process_key(s,'s',0);api->process_key(s,0xff1b,0);
 RIME_STRUCT(RimeContext, ctx);assert(api->get_context(s,&ctx));assert(ctx.composition.length==0);api->free_context(&ctx);
 api->destroy_session(s);api->finalize();cout<<"failures: "<<failures<<endl;
 return failures?1:0;
}
