package com.bridger.momentum;

import java.io.IOException;

public final class BridgeRenameScreen extends BridgeScreen {
    private final BridgeHistoryScreen parent;
    private final RunHistory.Run run;
    private String value,message="";
    public BridgeRenameScreen(BridgeHistoryScreen parent,RunHistory.Run run){this.parent=parent;this.run=run;value=run.name();focus="name";}
    @Override protected void paint(){
        header("Name this replay",run.displayName());
        panel(230,170,400,150);text("Replay name",250,188,TEXT);
        input("name",value,"Leave empty for the default name",250,210,360,64,typed->value=typed);
        button("Cancel",250,268,172,28,true,false,this::back);button("Save",438,268,172,28,true,true,this::save);
        footer(message.isEmpty()?"64 characters. Naming also saves the recording.":message);
    }
    private void save(){try{BridgeTracker.history().rename(run,value);parent.refreshFor(run.id,"Name saved");open(parent);}catch(IOException|IllegalArgumentException ex){message=ex.getMessage();}}
    @Override protected boolean shortcut(int key,boolean control){if(key!=28&&key!=156)return false;save();return true;}
    @Override protected void back(){open(parent);}
}
