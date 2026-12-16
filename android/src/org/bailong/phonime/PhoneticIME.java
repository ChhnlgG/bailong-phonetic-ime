package org.bailong.phonime;
import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.*;

/** The only process-to-editor boundary. Never reads surrounding text, clipboard or keystroke history. */
public final class PhoneticIME extends InputMethodService implements Composer.Sink {
    private Board board;
    @Override public View onCreateInputView(){
        board=new Board(this,this,()->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker(),false);
        sync(getCurrentInputEditorInfo());return board;
    }
    private void sync(EditorInfo info){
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
    }
    static boolean isPassword(int type){
        int cls=type&InputType.TYPE_MASK_CLASS,var=type&InputType.TYPE_MASK_VARIATION;
        return (cls==InputType.TYPE_CLASS_TEXT&&(var==InputType.TYPE_TEXT_VARIATION_PASSWORD||
                var==InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD||var==InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))||
                (cls==InputType.TYPE_CLASS_NUMBER&&var==InputType.TYPE_NUMBER_VARIATION_PASSWORD);
    }
    @Override public void onStartInput(EditorInfo info,boolean restarting){super.onStartInput(info,restarting);sync(info);}
    @Override public void onStartInputView(EditorInfo info,boolean restarting){super.onStartInputView(info,restarting);sync(info);}
    @Override public void onFinishInput(){if(board!=null)board.end();super.onFinishInput();}
    @Override public void onFinishInputView(boolean finishing){if(board!=null)board.end();super.onFinishInputView(finishing);}
    @Override public boolean onEvaluateFullscreenMode(){return false;}
    @Override public void put(String text){
        InputConnection ic=getCurrentInputConnection();if(ic!=null)ic.commitText(text,1);
    }
    @Override public void backward(){sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);}
    @Override public void enter(){if(!sendDefaultEditorAction(true))sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);}
}
