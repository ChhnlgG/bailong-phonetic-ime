package org.bailong.phonime;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

/** Load once off the UI thread. Pending keys are re-run when loading finishes. */
final class Dictionary {
    interface Callback { void ready(Lexicon lexicon); }
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final ExecutorService WORKER=Executors.newSingleThreadExecutor();
    private static volatile Lexicon cached;
    static void open(Context context, final Callback callback){
        if(cached!=null){callback.ready(cached);return;}
        final Context app=context.getApplicationContext();
        WORKER.execute(()->{
            try{if(cached==null)cached=Lexicon.load(app.getAssets().open("lexicon.bin"),app.getAssets().open("contexts.tsv"),app.getAssets().open("fuzzy-pairs.txt"));}
            catch(IOException | RuntimeException ignored){/* report by returning null */}
            MAIN.post(()->callback.ready(cached));
        });
    }
}
