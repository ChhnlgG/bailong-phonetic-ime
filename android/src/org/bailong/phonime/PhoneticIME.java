package org.bailong.phonime;
import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.os.Handler;
import android.os.Looper;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.function.Consumer;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.*;

/** Keeps only the last two words from at most 64 characters, for one composition.
 * No clipboard, extracted text, field history, disk or network access. */
public final class PhoneticIME extends InputMethodService implements Composer.Sink {
    private Board board;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService textReader=Executors.newSingleThreadExecutor();
    private EditorInfo editor;
    private int revision;
    private Future<?> pendingRead;
    private void cancelRead(){revision++;if(pendingRead!=null)pendingRead.cancel(true);pendingRead=null;}
    private void previous(Consumer<String[]> callback){
        cancelRead();final int request=revision;
        final InputConnection ic=getCurrentInputConnection();
        if(ic==null||!allowContext(editor)){callback.accept(new String[0]);return;}
        // Prepare only after a phoneme starts. Never perform editor IPC on the UI thread.
        pendingRead=textReader.submit(()->{
            String[] left;
            try{left=ContextModel.previous(ic.getTextBeforeCursor(64,0));}catch(RuntimeException e){left=new String[0];}
            final String[] safe=left;
            main.post(()->{if(request==revision&&allowContext(editor))callback.accept(safe);});
        });
    }
    static boolean allowContext(EditorInfo i){
        if(i==null||(i.inputType&InputType.TYPE_MASK_CLASS)!=InputType.TYPE_CLASS_TEXT||isPassword(i.inputType))return false;
        int var=i.inputType&InputType.TYPE_MASK_VARIATION;
        if(var!=InputType.TYPE_TEXT_VARIATION_NORMAL&&var!=InputType.TYPE_TEXT_VARIATION_SHORT_MESSAGE&&
            var!=InputType.TYPE_TEXT_VARIATION_LONG_MESSAGE&&var!=InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT)return false;
        if((i.imeOptions&EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)!=0||(i.inputType&InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS)!=0)return false;
        String o=i.privateImeOptions==null?"":i.privateImeOptions.toLowerCase(Locale.ROOT);
        return !o.contains("incognito")&&!o.contains("nopersonalized")&&!o.contains("private");
    }
    @Override public View onCreateInputView(){
        board=new Board(this,this,()->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker(),false,this::previous);
        sync(getCurrentInputEditorInfo());return board;
    }
    private void sync(EditorInfo info){
        cancelRead();editor=info;
        if(board==null)return;
        int type=info==null?InputType.TYPE_CLASS_TEXT:info.inputType;
        int cls=type&InputType.TYPE_MASK_CLASS,var=type&InputType.TYPE_MASK_VARIATION;
        boolean password=isPassword(type);
        boolean numeric=cls==InputType.TYPE_CLASS_NUMBER||cls==InputType.TYPE_CLASS_PHONE||cls==InputType.TYPE_CLASS_DATETIME;
        int action=info==null?0:info.imeOptions&EditorInfo.IME_MASK_ACTION;
        String label=action==EditorInfo.IME_ACTION_DONE?"完成":action==EditorInfo.IME_ACTION_GO?"前往":
                action==EditorInfo.IME_ACTION_SEARCH?"搜索":action==EditorInfo.IME_ACTION_SEND?"发送":
                action==EditorInfo.IME_ACTION_NEXT?"下项":action==EditorInfo.IME_ACTION_PREVIOUS?"上项":"换行";
        if(info!=null&&(info.imeOptions&EditorInfo.IME_FLAG_NO_ENTER_ACTION)!=0)label="换行";
        board.reset(password,numeric,label);
        board.setContextAllowed(allowContext(info));
    }
    static boolean isPassword(int type){
        int cls=type&InputType.TYPE_MASK_CLASS,var=type&InputType.TYPE_MASK_VARIATION;
        return (cls==InputType.TYPE_CLASS_TEXT&&(var==InputType.TYPE_TEXT_VARIATION_PASSWORD||
                var==InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD||var==InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))||
                (cls==InputType.TYPE_CLASS_NUMBER&&var==InputType.TYPE_NUMBER_VARIATION_PASSWORD);
    }
    @Override public void onStartInput(EditorInfo info,boolean restarting){super.onStartInput(info,restarting);sync(info);}
    @Override public void onStartInputView(EditorInfo info,boolean restarting){super.onStartInputView(info,restarting);sync(info);}
    @Override public void onFinishInput(){cancelRead();editor=null;if(board!=null)board.end();super.onFinishInput();}
    @Override public void onFinishInputView(boolean finishing){cancelRead();if(board!=null)board.end();super.onFinishInputView(finishing);}
    @Override public void onDestroy(){cancelRead();textReader.shutdownNow();super.onDestroy();}
    @Override public void onUpdateSelection(int oldStart,int oldEnd,int newStart,int newEnd,int compStart,int compEnd){
        super.onUpdateSelection(oldStart,oldEnd,newStart,newEnd,compStart,compEnd);
        if(oldStart>=0&&(oldStart!=newStart||oldEnd!=newEnd)){
            cancelRead();
            if(board!=null)board.end();
        }
    }
    @Override public boolean onEvaluateFullscreenMode(){return false;}
    @Override public void put(String text){
        cancelRead();InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText(text,1);
    }
    @Override public void backward(){sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);}
    @Override public void enter(){if(!sendDefaultEditorAction(true))sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);}
}
