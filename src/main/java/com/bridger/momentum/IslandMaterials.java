package com.bridger.momentum;

import java.util.*;

/** Palette edits preserve geometry, attachment points and the two island roles. */
public final class IslandMaterials {
    private IslandMaterials(){}
    public static List<String> palette(IslandTemplate island){
        Set<String> keys=new TreeSet<>();for(IslandTemplate.Block block:island.blocks)keys.add(block.key);
        return new ArrayList<>(keys);
    }
    /** Every kind of block with its count, most used first. Turned blocks count as one kind. */
    static Map<BlockList.Block,Integer> kinds(IslandTemplate island){
        Map<String,BlockList.Block> blocks=new HashMap<>();Map<String,Integer> counts=new HashMap<>();
        for(IslandTemplate.Block b:island.blocks){BlockList.Block kind=BlockList.find(b.key,b.meta);blocks.put(kind.id,kind);counts.merge(kind.id,1,Integer::sum);}
        List<String> order=new ArrayList<>(counts.keySet());order.sort(Comparator.comparing((String id)->-counts.get(id)).thenComparing(id->blocks.get(id).name));Map<BlockList.Block,Integer> result=new LinkedHashMap<>();for(String id:order)result.put(blocks.get(id),counts.get(id));return result;
    }
    /** Replaces one kind of block. Stairs, logs and slabs keep the way they are turned. */
    static IslandTemplate replace(IslandTemplate source,BlockList.Block from,BlockList.Block to){
        List<IslandTemplate.Block> blocks=new ArrayList<>();
        for(IslandTemplate.Block b:source.blocks)blocks.add(BlockList.find(b.key,b.meta).id.equals(from.id)?new IslandTemplate.Block(b.x,b.y,b.z,to.key,BlockList.turned(b.key,b.meta,to),b.part):b);
        return new IslandTemplate(source.name,source.width,source.height,source.depth,source.originX,source.originY,source.originZ,blocks,source.anchorX,source.anchorY,source.anchorZ,source.bothIslands);
    }
    public static boolean modern(String key){return key.startsWith("modern:");}
    public static IslandTemplate replace(IslandTemplate source,String name,String from,String to,int metadata){
        if(!palette(source).contains(from))throw new IllegalArgumentException("Choose an island material first");
        List<IslandTemplate.Block> blocks=new ArrayList<>();
        for(IslandTemplate.Block b:source.blocks){boolean replace=b.key.equals(from);blocks.add(new IslandTemplate.Block(b.x,b.y,b.z,replace?to:b.key,replace?metadata:b.meta,b.part));}
        return new IslandTemplate(name,source.width,source.height,source.depth,source.originX,source.originY,source.originZ,blocks,source.anchorX,source.anchorY,source.anchorZ,source.bothIslands);
    }
}
