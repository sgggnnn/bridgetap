package com.bridger.momentum;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.*;

/** Private per-server snapshots, independent of library renames and deletions. */
public final class IslandReapplyMemory {
 private final Path folder;
 public IslandReapplyMemory(Path folder){this.folder=folder;}
 private Path file(String server){
  String canonical=PresetServers.canonical(server);
  if(canonical.isEmpty())throw new IllegalArgumentException("Join a server before remembering an island");
  try{byte[] hash=MessageDigest.getInstance("SHA-256").digest(canonical.getBytes(StandardCharsets.UTF_8));StringBuilder name=new StringBuilder();for(byte b:hash)name.append(String.format(java.util.Locale.ROOT,"%02x",b&255));return folder.resolve(name+".btisland");}
  catch(NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}
 }
 public void remember(String server,IslandTemplate template)throws IOException{
  Path target=file(server);Files.createDirectories(folder);Path temp=folder.resolve(java.util.UUID.randomUUID()+".part");
  try{template.write(temp);try{Files.move(temp,target,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}catch(AtomicMoveNotSupportedException unsupported){Files.move(temp,target,StandardCopyOption.REPLACE_EXISTING);}}
  finally{Files.deleteIfExists(temp);}
 }
 public IslandTemplate load(String server)throws IOException{Path target=file(server);return Files.isRegularFile(target)?IslandTemplate.read(target):null;}
}
