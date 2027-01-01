package com.bridger.momentum;

import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.unmapped.C_85740840;

/** Optional link to the TAS editor, which only the TAS edition of the mod contains. */
public final class ReplayTas {
    public static final class Entry {
        public final String id,key;
        /** Finished length in ticks, or -1 for a draft. */
        public final int ticks;
        public final long modified;
        private final Object file;
        Entry(Object file,String id,int ticks,long modified){this.file=file;this.id=id;this.ticks=ticks;this.modified=modified;key="tas:"+id+":"+ticks;}
        public boolean draft(){return ticks<0;}
    }
    private static final Class<?> FILES=find("TasFiles"),LIBRARY=find("TasLibraryScreen");
    private static Class<?> find(String name){try{return Class.forName("com.bridger.momentum."+name);}catch(ClassNotFoundException|LinkageError absent){return null;}}
    private ReplayTas(){}
    public static boolean available(){return FILES!=null&&LIBRARY!=null;}
    public static Path folder(){return Paths.get("config","bridgetap","tas");}
    private static Object call(Class<?> type,Object target,String name,Class<?>[] types,Object...values)throws Exception{
        Method method=type.getDeclaredMethod(name,types);method.setAccessible(true);
        try{return method.invoke(target,values);}catch(InvocationTargetException ex){if(ex.getCause() instanceof Exception)throw (Exception)ex.getCause();throw ex;}
    }
    private static Object field(Object target,String name)throws Exception{Field field=FILES.getDeclaredField(name);field.setAccessible(true);return field.get(target);}
    public static List<Entry> list()throws Exception{
        List<Entry> result=new ArrayList<>();if(!available())return result;
        for(Object file:(List<?>)call(FILES,null,"list",new Class<?>[]{Path.class},folder()))result.add(new Entry(file,(String)field(file,"id"),(Integer)field(file,"resultTicks"),(Long)call(FILES,file,"modified",new Class<?>[0])));
        result.sort((a,b)->Long.compare(b.modified,a.modified));return result;
    }
    public static ReplayData read(Entry entry)throws Exception{return (ReplayData)call(FILES,entry.file,"read",new Class<?>[0]);}
    public static void make(RunHistory.Run run)throws Exception{call(ReplaySession.class,null,"openTas",new Class<?>[]{RunHistory.Run.class},run);}
    public static void watch(Entry entry)throws Exception{call(ReplaySession.class,null,"watchTas",new Class<?>[]{ReplayData.class},read(entry));}
    public static void edit(Entry entry,ReplayToolsScreen tools)throws Exception{
        Constructor<?> create=LIBRARY.getDeclaredConstructor(ReplayToolsScreen.class);create.setAccessible(true);C_85740840 library=(C_85740840)create.newInstance(tools);
        call(ReplaySession.class,null,"openTasDraft",new Class<?>[]{FILES,LIBRARY},entry.file,library);
    }
}
