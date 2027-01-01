package com.bridger.momentum;

import java.util.*;

/** Every block the pickers show, sorted like the tabs of the creative inventory. Names never depend on the game registry. */
final class BlockList {
    static final class Block{
        final String id,key,model,name,words;final int meta,category;final boolean modern;
        private Block(String key,int meta,String model,String name,boolean modern){this.key=key;this.meta=meta;this.model=model;this.name=name;this.modern=modern;id=key+":"+meta;words=(name+" "+key+" "+(key.contains("stained_hardened_clay")?"stained clay":"")).toLowerCase(Locale.ROOT).replace('_',' ');category=category(model.substring(model.indexOf('/')+1));}
        String version(){return modern?"Minecraft 26.2":"Minecraft 1.8.9";}
    }
    static final String[] CATEGORIES={"All","Colors","Stone","Wood","Nature","Metals","Other"};
    private static final String[] ICONS={"minecraft:grass:0","minecraft:wool:14","minecraft:stonebrick:0","minecraft:planks:0","minecraft:leaves:0","minecraft:diamond_block:0","minecraft:tnt:0"};
    static Block categoryIcon(int index){load();return BY_ID.get(ICONS[index]);}
    /** Order of the columns in Colors. */
    private static final String[] COLORS="white light_gray gray black brown red orange yellow lime green cyan light_blue blue purple magenta pink".split(" ");
    private static final String[] FAMILIES="wool concrete stained_hardened_clay terracotta concrete_powder stained_glass glazed_terracotta carpet stained_glass_pane candle shulker_box bed banner".split(" ");
    private static final String[] WOODS="oak spruce birch jungle acacia dark_oak mangrove cherry pale_oak bamboo crimson warped".split(" ");
    private static final Map<String,Block> BY_ID=new HashMap<>();
    private static final List<Block> OLD=new ArrayList<>(),MODERN=new ArrayList<>();private static final Set<String> NAMES=new HashSet<>();
    private static List<String> loaded;private static final Map<String,List<Block>> LISTS=new HashMap<>();

    private static synchronized void load(){
        if(OLD.isEmpty())for(String line:OLD_BLOCKS.split("\n")){String[] part=line.split(" ",4);if(part.length<4)continue;Block block=new Block("minecraft:"+part[0],Integer.parseInt(part[1]),part[2],part[3],false);OLD.add(block);BY_ID.put(block.id,block);NAMES.add(block.name.toLowerCase(Locale.ROOT));}
        List<String> now=ModernAppearance.blocks();if(now==loaded||loaded!=null&&now.size()==loaded.size())return;loaded=now;LISTS.clear();MODERN.clear();
        if(!now.isEmpty()){Set<String> items=BlockIcons.items();for(String key:now){String name=key.substring(7);if(hidden(name)||!items.isEmpty()&&!items.contains(name))continue;Block block=new Block(key,0,name,title(name),true);MODERN.add(block);BY_ID.put(block.id,block);}}
    }
    private static final String[][] RENAMED={{"tnt","TNT"},{"jack_o_lantern","Jack o'lantern"},{"hay_block","Hay bale"},{"spawner","Monster spawner"},{"repeater","Redstone repeater"},{"comparator","Redstone comparator"},{"lapis_ore","Lapis lazuli ore"},{"lapis_block","Block of lapis lazuli"},{"chiseled_quartz_block","Chiseled quartz block"},{"quartz_block","Block of quartz"}};
    static String title(String name){
        for(String[] known:RENAMED)if(known[0].equals(name))return known[1];if(name.matches("(raw_)?(coal|iron|gold|diamond|emerald|redstone|copper|netherite|amethyst)_block"))return "Block of "+name.substring(0,name.length()-6).replace('_',' ');
        String value=name.replace('_',' ');return value.isEmpty()?"":Character.toUpperCase(value.charAt(0))+value.substring(1);
    }
    /** Invisible blocks, and waxed copper, which looks like the plain one. */
    private static boolean hidden(String name){return name.startsWith("waxed_")||name.equals("air")||name.equals("barrier")||name.equals("light")||name.equals("structure_void");}
    /** Number of imported blocks, to notice an import while a page is open. */
    static int imported(){load();return MODERN.size();}
    /** The picture and name of a block, without the bits that only turn it. */
    static Block find(String key,int meta){
        load();if(key.startsWith("modern:")){Block block=BY_ID.get(key+":0");return block!=null?block:new Block(key,0,key.substring(7),title(key.substring(7)),true);}
        Block exact=BY_ID.get(key+":"+look(key,meta));if(exact!=null)return exact;
        switch(key){
            case "minecraft:monster_egg":return meta==1?find("minecraft:cobblestone",0):meta<1?find("minecraft:stone",0):find("minecraft:stonebrick",Math.min(3,meta-2));
            case "minecraft:lit_redstone_ore":return find("minecraft:redstone_ore",0);case "minecraft:double_stone_slab2":return find("minecraft:red_sandstone",0);case "minecraft:double_wooden_slab":return find("minecraft:planks",meta&7);
            case "minecraft:double_stone_slab":return (meta&7)==0?new Block(key,meta,"stone_slab","Double stone slab",false):find(new String[]{"stone_slab","sandstone","planks","cobblestone","brick_block","stonebrick","nether_brick","quartz_block"}[meta&7],0,"minecraft:");
            default:for(Block block:OLD)if(block.key.equals(key))return block;return new Block(key,0,key.substring(key.indexOf(':')+1),title(key.substring(key.indexOf(':')+1)),false);
        }
    }
    private static Block find(String name,int meta,String space){return find(space+name,meta);}
    /** Metadata without orientation, half and growth, so turned blocks count as the same block. */
    static int look(String key,int meta){
        String k=key.substring(key.indexOf(':')+1);
        switch(k){
            case "log":case "log2":case "leaves":case "leaves2":return meta&3;case "wooden_slab":case "stone_slab":case "stone_slab2":case "sapling":case "double_plant":return meta&7;case "quartz_block":return Math.min(meta,2);
            case "wool":case "carpet":case "stained_glass":case "stained_glass_pane":case "stained_hardened_clay":case "planks":case "stone":case "stonebrick":case "sandstone":case "red_sandstone":case "prismarine":case "dirt":case "sand":case "sponge":case "red_flower":case "tallgrass":case "cobblestone_wall":case "monster_egg":case "double_stone_slab":case "double_wooden_slab":return meta;
            default:for(Block block:OLD)if(block.key.equals("minecraft:"+k))return block.meta;return 0;
        }
    }
    /** Blocks that share a shape keep their orientation when one replaces the other. */
    static int turned(String from,int meta,Block to){
        if(to.modern)return 0;String a=from.substring(from.indexOf(':')+1),b=to.key.substring(10);
        if(a.endsWith("stairs")&&b.endsWith("stairs"))return meta&7;if(a.startsWith("log")&&b.startsWith("log"))return to.meta|meta&12;if(a.contains("slab")&&b.contains("slab")&&!a.startsWith("double")&&!b.startsWith("double"))return to.meta|meta&8;if(a.startsWith("leaves")&&b.startsWith("leaves"))return to.meta|meta&12;
        if(a.endsWith("fence_gate")&&b.endsWith("fence_gate")||a.endsWith("trapdoor")&&b.endsWith("trapdoor")||a.endsWith("button")&&b.endsWith("button")||a.endsWith("torch")&&b.endsWith("torch"))return meta;
        // Leaves placed by an island must never decay.
        return b.startsWith("leaves")?to.meta|4:to.meta;
    }
    /** Blocks of a tab. Version: 0 both, 1 only 1.8.9, 2 only 26.2. Lists can hold null to keep the color columns aligned. */
    static synchronized List<Block> list(int category,int version,String search){
        load();String wanted=search.trim().toLowerCase(Locale.ROOT);String id=(wanted.isEmpty()?category:0)+"/"+version+"/"+wanted;List<Block> known=LISTS.get(id);if(known!=null)return known;
        List<Block> result=new ArrayList<>();
        if(!wanted.isEmpty()){String[] words=wanted.split("\\s+");for(Block block:list(0,version,"")){boolean all=block!=null;for(String word:words)all=all&&block.words.contains(word);if(all)result.add(block);}}
        else if(category==0){for(int i:new int[]{2,3,1,4,5,6})for(Block block:list(i,version,""))if(block!=null)result.add(block);}
        else{
            for(Block block:version==2?Collections.<Block>emptyList():OLD)if(block.category==category)result.add(block);if(version!=1)for(Block block:MODERN)if(block.category==category&&(version==2||!NAMES.contains(block.name.toLowerCase(Locale.ROOT))))result.add(block);
            if(category==1)result=colors(result);else if(category==3)result.sort(Comparator.comparing((Block b)->shape(b.model)).thenComparing(b->b.model.contains("planks")?0:b.model.matches(".*(log|stem).*")?1:2).thenComparing(b->wood(b.model)).thenComparing(b->b.model));else result.sort(Comparator.comparing((Block b)->shape(b.model)).thenComparing(b->b.model.replaceAll("chiseled_|cracked_|polished_|smooth_|mossy_|cut_|carved_|_smooth","")).thenComparing(b->b.model));
        }
        if(LISTS.size()>60)LISTS.clear();LISTS.put(id,result);return result;
    }
    private static int shape(String model){return model.matches(".*(slab|stairs|wall$|fence|door|button|pressure|sign|shelf).*")&&!model.equals("bookshelf")?1:0;}
    private static int wood(String model){for(int i=WOODS.length-1;i>=0;i--)if(model.contains(WOODS[i])&&!(i==0&&(model.contains("dark_oak")||model.contains("pale_oak"))))return i;return 99;}
    private static int color(String model){int best=-1;for(int i=0;i<COLORS.length;i++)if(model.replace("silver_","light_gray_").startsWith(COLORS[i]+"_")&&(best<0||COLORS[i].length()>COLORS[best].length()))best=i;return best;}
    private static String family(String model){int color=color(model);return color<0?"":model.replace("silver_","light_gray_").substring(COLORS[color].length()+1);}
    private static List<Block> colors(List<Block> all){
        List<Block> result=new ArrayList<>();for(String family:FAMILIES){Block[] row=new Block[16];int found=0;for(Block block:all)if(family(block.model).equals(family)){row[color(block.model)]=block;found++;}if(found>0)result.addAll(Arrays.asList(row));}return result;
    }
    private static int category(String b){
        if(Arrays.asList(FAMILIES).contains(family(b)))return 1;
        if(b.matches(".*(_ore|iron|gold|diamond|emerald|lapis|redstone_block|copper|netherite|coal_block|raw_|amethyst|rail).*")&&!b.contains("golden_dandelion"))return 5;
        boolean wood=b.contains("planks")||b.equals("bookshelf")||b.equals("crafting_table")||b.equals("ladder")||b.equals("fence")||b.equals("trapdoor")||b.startsWith("wooden_");for(String w:WOODS)wood|=(b.startsWith(w)||b.startsWith("stripped_"+w))&&!b.matches(".*(leaves|sapling|propagule|roots|wart|nylium|fungus).*");if(wood)return 3;
        if(b.matches(".*(leaves|sapling|dirt|grass|sand$|gravel|ice|snow|moss_|moss$|mushroom|coral|flower|tulip|orchid|allium|bluet|houstonia|daisy|poppy|dandelion|rose|lilac|syringa|peony|paeonia|fern|bush|vine|cactus|cane|reeds|pumpkin|melon|hay|clay$|podzol|mycelium|mud$|nylium|wart|fungus|roots|azalea|dripleaf|kelp|sponge|lily|web|honey|soul|log|propagule|petals|leaf).*")&&!b.equals("hardened_clay")&&!b.startsWith("mossy"))return 4;
        if(b.matches(".*(stone|cobble|brick|granite|diorite|andesite|deepslate|tuff|basalt|prismarine|quartz|purpur|obsidian|bedrock|calcite|netherrack|cinnabar|sulfur|wall|slab|stairs|hardened_clay|terracotta).*")&&!b.matches(".*(redstone|glowstone|button|pressure|grindstone|lodestone|stonecutter).*"))return 2;
        return 6;
    }
    /** Registry name, metadata, item model and name of the 1.8.9 blocks. */
    private static final String OLD_BLOCKS="acacia_fence 0 acacia_fence Acacia fence\nacacia_fence_gate 0 acacia_fence_gate Acacia fence gate\nleaves2 0 acacia_leaves Acacia leaves\nlog2 0 acacia_log Acacia log\nplanks 4 acacia_planks Acacia planks\n"
        +"sapling 4 acacia_sapling Acacia sapling\nwooden_slab 4 acacia_slab Acacia slab\nacacia_stairs 0 acacia_stairs Acacia stairs\nactivator_rail 0 activator_rail Activator rail\nred_flower 2 allium Allium\nstone 5 andesite Andesite\n"
        +"stone 6 andesite_smooth Polished andesite\nanvil 0 anvil_intact Anvil\nbeacon 0 beacon Beacon\nbedrock 0 bedrock Bedrock\nbirch_fence 0 birch_fence Birch fence\nbirch_fence_gate 0 birch_fence_gate Birch fence gate\n"
        +"leaves 2 birch_leaves Birch leaves\nlog 2 birch_log Birch log\nplanks 2 birch_planks Birch planks\nsapling 2 birch_sapling Birch sapling\nwooden_slab 2 birch_slab Birch slab\nbirch_stairs 0 birch_stairs Birch stairs\n"
        +"carpet 15 black_carpet Black carpet\nstained_glass 15 black_stained_glass Black stained glass\nstained_glass_pane 15 black_stained_glass_pane Black stained glass pane\n"
        +"stained_hardened_clay 15 black_stained_hardened_clay Black terracotta\nwool 15 black_wool Black wool\nbrewing_stand 0 block/brewing_stand_empty Brewing stand\ncake 0 block/cake_uneaten Cake\n"
        +"cauldron 0 block/cauldron_empty Cauldron\nunpowered_comparator 0 block/comparator_unlit Redstone comparator\nflower_pot 0 block/flower_pot Flower pot\nhopper 0 block/hopper_down Hopper\n"
        +"lit_redstone_lamp 0 block/lit_redstone_lamp Lit redstone lamp\nreeds 0 block/reeds Sugar cane\nunpowered_repeater 0 block/repeater_1tick Redstone repeater\ncarpet 11 blue_carpet Blue carpet\nred_flower 1 blue_orchid Blue orchid\n"
        +"stained_glass 11 blue_stained_glass Blue stained glass\nstained_glass_pane 11 blue_stained_glass_pane Blue stained glass pane\nstained_hardened_clay 11 blue_stained_hardened_clay Blue terracotta\nwool 11 blue_wool Blue wool\n"
        +"bookshelf 0 bookshelf Bookshelf\nbrick_block 0 brick_block Bricks\nstone_slab 4 brick_slab Brick slab\nbrick_stairs 0 brick_stairs Brick stairs\ncarpet 12 brown_carpet Brown carpet\nbrown_mushroom 0 brown_mushroom Brown mushroom\n"
        +"brown_mushroom_block 14 brown_mushroom_block Brown mushroom block\nstained_glass 12 brown_stained_glass Brown stained glass\nstained_glass_pane 12 brown_stained_glass_pane Brown stained glass pane\n"
        +"stained_hardened_clay 12 brown_stained_hardened_clay Brown terracotta\nwool 12 brown_wool Brown wool\ncactus 0 cactus Cactus\nquartz_block 1 chiseled_quartz_block Chiseled quartz block\n"
        +"red_sandstone 1 chiseled_red_sandstone Chiseled red sandstone\nsandstone 1 chiseled_sandstone Chiseled sandstone\nstonebrick 3 chiseled_stonebrick Chiseled stone bricks\nclay 0 clay Clay\ncoal_block 0 coal_block Block of coal\n"
        +"coal_ore 0 coal_ore Coal ore\ndirt 1 coarse_dirt Coarse dirt\ncobblestone 0 cobblestone Cobblestone\nstone_slab 3 cobblestone_slab Cobblestone slab\ncobblestone_wall 0 cobblestone_wall Cobblestone wall\n"
        +"command_block 0 command_block Command block\nstonebrick 2 cracked_stonebrick Cracked stone bricks\ncrafting_table 0 crafting_table Crafting table\ncarpet 9 cyan_carpet Cyan carpet\n"
        +"stained_glass 9 cyan_stained_glass Cyan stained glass\nstained_glass_pane 9 cyan_stained_glass_pane Cyan stained glass pane\nstained_hardened_clay 9 cyan_stained_hardened_clay Cyan terracotta\nwool 9 cyan_wool Cyan wool\n"
        +"yellow_flower 0 dandelion Dandelion\ndark_oak_fence 0 dark_oak_fence Dark oak fence\ndark_oak_fence_gate 0 dark_oak_fence_gate Dark oak fence gate\nleaves2 1 dark_oak_leaves Dark oak leaves\nlog2 1 dark_oak_log Dark oak log\n"
        +"planks 5 dark_oak_planks Dark oak planks\nsapling 5 dark_oak_sapling Dark oak sapling\nwooden_slab 5 dark_oak_slab Dark oak slab\ndark_oak_stairs 0 dark_oak_stairs Dark oak stairs\nprismarine 2 dark_prismarine Dark prismarine\n"
        +"daylight_detector 0 daylight_detector Daylight detector\ndeadbush 0 dead_bush Dead bush\ndetector_rail 0 detector_rail Detector rail\ndiamond_block 0 diamond_block Block of diamond\ndiamond_ore 0 diamond_ore Diamond ore\n"
        +"stone 3 diorite Diorite\nstone 4 diorite_smooth Polished diorite\ndirt 0 dirt Dirt\ndispenser 3 dispenser Dispenser\ndouble_plant 3 double_fern Large fern\ndouble_plant 2 double_grass Tall grass\n"
        +"double_plant 4 double_rose Rose bush\ndragon_egg 0 dragon_egg Dragon egg\ndropper 3 dropper Dropper\nemerald_block 0 emerald_block Block of emerald\nemerald_ore 0 emerald_ore Emerald ore\n"
        +"enchanting_table 0 enchanting_table Enchanting table\nend_portal_frame 0 end_portal_frame End portal frame\nend_stone 0 end_stone End stone\nfarmland 0 farmland Farmland\ntallgrass 2 fern Fern\nfurnace 3 furnace Furnace\n"
        +"glass 0 glass Glass\nglass_pane 0 glass_pane Glass pane\nglowstone 0 glowstone Glowstone\ngold_block 0 gold_block Block of gold\ngold_ore 0 gold_ore Gold ore\ngolden_rail 0 golden_rail Powered rail\nstone 1 granite Granite\n"
        +"stone 2 granite_smooth Polished granite\ngrass 0 grass Grass block\ngravel 0 gravel Gravel\ncarpet 7 gray_carpet Gray carpet\nstained_glass 7 gray_stained_glass Gray stained glass\n"
        +"stained_glass_pane 7 gray_stained_glass_pane Gray stained glass pane\nstained_hardened_clay 7 gray_stained_hardened_clay Gray terracotta\nwool 7 gray_wool Gray wool\ncarpet 13 green_carpet Green carpet\n"
        +"stained_glass 13 green_stained_glass Green stained glass\nstained_glass_pane 13 green_stained_glass_pane Green stained glass pane\nstained_hardened_clay 13 green_stained_hardened_clay Green terracotta\n"
        +"wool 13 green_wool Green wool\nhardened_clay 0 hardened_clay Terracotta\nhay_block 0 hay_block Hay bale\nheavy_weighted_pressure_plate 0 heavy_weighted_pressure_plate Heavy weighted pressure plate\n"
        +"red_flower 3 houstonia Azure bluet\nice 0 ice Ice\niron_bars 0 iron_bars Iron bars\niron_block 0 iron_block Block of iron\niron_ore 0 iron_ore Iron ore\niron_trapdoor 0 iron_trapdoor Iron trapdoor\njukebox 0 jukebox Jukebox\n"
        +"jungle_fence 0 jungle_fence Jungle fence\njungle_fence_gate 0 jungle_fence_gate Jungle fence gate\nleaves 3 jungle_leaves Jungle leaves\nlog 3 jungle_log Jungle log\nplanks 3 jungle_planks Jungle planks\n"
        +"sapling 3 jungle_sapling Jungle sapling\nwooden_slab 3 jungle_slab Jungle slab\njungle_stairs 0 jungle_stairs Jungle stairs\nladder 0 ladder Ladder\nlapis_block 0 lapis_block Block of lapis lazuli\n"
        +"lapis_ore 0 lapis_ore Lapis lazuli ore\nlever 5 lever Lever\ncarpet 3 light_blue_carpet Light blue carpet\nstained_glass 3 light_blue_stained_glass Light blue stained glass\n"
        +"stained_glass_pane 3 light_blue_stained_glass_pane Light blue stained glass pane\nstained_hardened_clay 3 light_blue_stained_hardened_clay Light blue terracotta\nwool 3 light_blue_wool Light blue wool\n"
        +"light_weighted_pressure_plate 0 light_weighted_pressure_plate Light weighted pressure plate\ncarpet 5 lime_carpet Lime carpet\nstained_glass 5 lime_stained_glass Lime stained glass\n"
        +"stained_glass_pane 5 lime_stained_glass_pane Lime stained glass pane\nstained_hardened_clay 5 lime_stained_hardened_clay Lime terracotta\nwool 5 lime_wool Lime wool\nlit_furnace 3 lit_furnace Lit furnace\n"
        +"lit_pumpkin 0 lit_pumpkin Jack o'lantern\ncarpet 2 magenta_carpet Magenta carpet\nstained_glass 2 magenta_stained_glass Magenta stained glass\nstained_glass_pane 2 magenta_stained_glass_pane Magenta stained glass pane\n"
        +"stained_hardened_clay 2 magenta_stained_hardened_clay Magenta terracotta\nwool 2 magenta_wool Magenta wool\nmelon_block 0 melon_block Melon\nmob_spawner 0 mob_spawner Monster spawner\n"
        +"mossy_cobblestone 0 mossy_cobblestone Mossy cobblestone\ncobblestone_wall 1 mossy_cobblestone_wall Mossy cobblestone wall\nstonebrick 1 mossy_stonebrick Mossy stone bricks\nmycelium 0 mycelium Mycelium\n"
        +"nether_brick 0 nether_brick Nether bricks\nnether_brick_fence 0 nether_brick_fence Nether brick fence\nstone_slab 6 nether_brick_slab Nether brick slab\nnether_brick_stairs 0 nether_brick_stairs Nether brick stairs\n"
        +"netherrack 0 netherrack Netherrack\nnoteblock 0 noteblock Note block\nfence 0 oak_fence Oak fence\nfence_gate 0 oak_fence_gate Oak fence gate\nleaves 0 oak_leaves Oak leaves\nlog 0 oak_log Oak log\nplanks 0 oak_planks Oak planks\n"
        +"sapling 0 oak_sapling Oak sapling\nwooden_slab 0 oak_slab Oak slab\noak_stairs 0 oak_stairs Oak stairs\nobsidian 0 obsidian Obsidian\ncarpet 1 orange_carpet Orange carpet\n"
        +"stained_glass 1 orange_stained_glass Orange stained glass\nstained_glass_pane 1 orange_stained_glass_pane Orange stained glass pane\nstained_hardened_clay 1 orange_stained_hardened_clay Orange terracotta\n"
        +"red_flower 5 orange_tulip Orange tulip\nwool 1 orange_wool Orange wool\nred_flower 8 oxeye_daisy Oxeye daisy\npacked_ice 0 packed_ice Packed ice\ndouble_plant 5 paeonia Peony\ncarpet 6 pink_carpet Pink carpet\n"
        +"stained_glass 6 pink_stained_glass Pink stained glass\nstained_glass_pane 6 pink_stained_glass_pane Pink stained glass pane\nstained_hardened_clay 6 pink_stained_hardened_clay Pink terracotta\nred_flower 7 pink_tulip Pink tulip\n"
        +"wool 6 pink_wool Pink wool\npiston 1 piston Piston\ndirt 2 podzol Podzol\nred_flower 0 poppy Poppy\nprismarine 0 prismarine Prismarine\nprismarine 1 prismarine_bricks Prismarine bricks\npumpkin 0 pumpkin Pumpkin\n"
        +"carpet 10 purple_carpet Purple carpet\nstained_glass 10 purple_stained_glass Purple stained glass\nstained_glass_pane 10 purple_stained_glass_pane Purple stained glass pane\n"
        +"stained_hardened_clay 10 purple_stained_hardened_clay Purple terracotta\nwool 10 purple_wool Purple wool\nquartz_block 0 quartz_block Block of quartz\nquartz_block 2 quartz_column Quartz pillar\n"
        +"quartz_ore 0 quartz_ore Nether quartz ore\nstone_slab 7 quartz_slab Quartz slab\nquartz_stairs 0 quartz_stairs Quartz stairs\nrail 0 rail Rail\ncarpet 14 red_carpet Red carpet\nred_mushroom 0 red_mushroom Red mushroom\n"
        +"red_mushroom_block 14 red_mushroom_block Red mushroom block\nsand 1 red_sand Red sand\nred_sandstone 0 red_sandstone Red sandstone\nstone_slab2 0 red_sandstone_slab Red sandstone slab\n"
        +"red_sandstone_stairs 0 red_sandstone_stairs Red sandstone stairs\nstained_glass 14 red_stained_glass Red stained glass\nstained_glass_pane 14 red_stained_glass_pane Red stained glass pane\n"
        +"stained_hardened_clay 14 red_stained_hardened_clay Red terracotta\nred_flower 4 red_tulip Red tulip\nwool 14 red_wool Red wool\nredstone_block 0 redstone_block Block of redstone\nredstone_lamp 0 redstone_lamp Redstone lamp\n"
        +"redstone_ore 0 redstone_ore Redstone ore\nredstone_torch 5 redstone_torch Redstone torch\nsand 0 sand Sand\nsandstone 0 sandstone Sandstone\nstone_slab 1 sandstone_slab Sandstone slab\n"
        +"sandstone_stairs 0 sandstone_stairs Sandstone stairs\nsea_lantern 0 sea_lantern Sea lantern\ncarpet 8 silver_carpet Light gray carpet\nstained_glass 8 silver_stained_glass Light gray stained glass\n"
        +"stained_glass_pane 8 silver_stained_glass_pane Light gray stained glass pane\nstained_hardened_clay 8 silver_stained_hardened_clay Light gray terracotta\nwool 8 silver_wool Light gray wool\nslime 0 slime Slime block\n"
        +"red_sandstone 2 smooth_red_sandstone Cut red sandstone\nsandstone 2 smooth_sandstone Cut sandstone\nsnow 0 snow Snow block\nsnow_layer 0 snow_layer Snow\nsoul_sand 0 soul_sand Soul sand\nsponge 0 sponge Sponge\n"
        +"sponge 1 sponge_wet Wet sponge\nspruce_fence 0 spruce_fence Spruce fence\nspruce_fence_gate 0 spruce_fence_gate Spruce fence gate\nleaves 1 spruce_leaves Spruce leaves\nlog 1 spruce_log Spruce log\n"
        +"planks 1 spruce_planks Spruce planks\nsapling 1 spruce_sapling Spruce sapling\nwooden_slab 1 spruce_slab Spruce slab\nspruce_stairs 0 spruce_stairs Spruce stairs\nsticky_piston 1 sticky_piston Sticky piston\nstone 0 stone Stone\n"
        +"stone_slab 5 stone_brick_slab Stone brick slab\nstone_brick_stairs 0 stone_brick_stairs Stone brick stairs\nstone_button 5 stone_button Stone button\nstone_pressure_plate 0 stone_pressure_plate Stone pressure plate\n"
        +"stone_slab 0 stone_slab Smooth stone slab\nstone_stairs 0 stone_stairs Cobblestone stairs\nstonebrick 0 stonebrick Stone bricks\ndouble_plant 0 sunflower Sunflower\ndouble_plant 1 syringa Lilac\n"
        +"tallgrass 1 tall_grass Short grass\ntnt 0 tnt TNT\ntorch 5 torch Torch\ntrapdoor 0 trapdoor Oak trapdoor\ntripwire_hook 0 tripwire_hook Tripwire hook\nvine 0 vine Vine\nwaterlily 0 waterlily Lily pad\nweb 0 web Cobweb\n"
        +"carpet 0 white_carpet White carpet\nstained_glass 0 white_stained_glass White stained glass\nstained_glass_pane 0 white_stained_glass_pane White stained glass pane\n"
        +"stained_hardened_clay 0 white_stained_hardened_clay White terracotta\nred_flower 6 white_tulip White tulip\nwool 0 white_wool White wool\nwooden_button 5 wooden_button Oak button\n"
        +"wooden_pressure_plate 0 wooden_pressure_plate Oak pressure plate\ncarpet 4 yellow_carpet Yellow carpet\nstained_glass 4 yellow_stained_glass Yellow stained glass\n"
        +"stained_glass_pane 4 yellow_stained_glass_pane Yellow stained glass pane\nstained_hardened_clay 4 yellow_stained_hardened_clay Yellow terracotta\nwool 4 yellow_wool Yellow wool\n";
    private BlockList(){}
}
