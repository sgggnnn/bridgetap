package com.bridger.momentum;

import net.minecraft.client.Minecraft;

/** Entry point of the TAS editor and of older shortcuts. Its tools are now in the library and the menu bar, so it only leads there. */
public final class ReplayToolsScreen extends BridgeGlassScreen {
    private final ReplayFolderScreen library;
    public ReplayToolsScreen(ReplayFolderScreen library,BridgeHistoryScreen history,RunHistory.Run run){this.library=library;}
    @Override public void m_41805697(){super.m_41805697();Minecraft mc=Minecraft.m_20213497();if(mc!=null){library.reload();mc.m_52715402(library);}}
    @Override protected void paint(){windowHeader("Replays");button("Back",972,25,116,32,true,false,this::back);}
    @Override protected void back(){library.reload();open(library);}
}
