package com.bridger.momentum;

import java.io.*;
import java.nio.file.*;

/** BridgeTap bundles no island. Files that an earlier version installed stay in the local library. */
public final class DefaultIslands {
    private static final String CHRISTMAS="88cb7f50fb0052769ec4c8226fa3d9681ff4f9d03f638d03fff91e6874c72128";
    private DefaultIslands(){}
    public static synchronized void install(Path folder)throws IOException{
        Files.createDirectories(folder);
        removeWithdrawnChristmas(folder);
    }
    /** Christmas is no longer bundled: remove only the untouched copy an earlier build installed here. */
    private static void removeWithdrawnChristmas(Path folder)throws IOException{
        Path old=folder.resolve("Christmas.btisland");
        if(!Files.isRegularFile(old,LinkOption.NOFOLLOW_LINKS)||Files.size(old)>32768)return;
        try{
            byte[] hash=java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(old));
            if(String.format("%064x",new java.math.BigInteger(1,hash)).equals(CHRISTMAS))Files.delete(old);
        }catch(java.security.NoSuchAlgorithmException impossible){throw new IOException(impossible);}
    }
}
