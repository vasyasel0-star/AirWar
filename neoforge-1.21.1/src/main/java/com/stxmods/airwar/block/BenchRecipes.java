package com.stxmods.airwar.block;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.ArrayList;
import java.util.List;

/** Shaped recipes of the 5x5 assembly bench. */
public final class BenchRecipes {
    public static final int SIDE = 5;

    /** cells: row by row, null for an empty cell. */
    public record Recipe(ItemStack result, int width, int height, Item[] cells) {
        public Item at(int x, int y) { return cells[y * width + x]; }
    }

    /** result, count, rows of the pattern, letters */
    private static final String[][] DATA = {
            {"airwar:motor", "2", ".C.|CIC|.R.", "C=minecraft:copper_ingot,I=minecraft:iron_ingot,R=minecraft:redstone"},
            {"airwar:carbon_frame", "2", "I.I|.o.|I.I", "I=minecraft:iron_ingot,o=minecraft:coal"},
            {"airwar:wing", "2", "IIIII|.ppp.", "I=minecraft:iron_ingot,p=minecraft:paper"},
            {"airwar:flight_controller", "1", "CRC|RGR|CRC", "C=minecraft:copper_ingot,R=minecraft:redstone,G=minecraft:gold_ingot"},
            {"airwar:drone_camera", "1", "III|RPR|III", "I=minecraft:iron_ingot,R=minecraft:redstone,P=minecraft:glass_pane"},
            {"airwar:battery", "1", ".N.|CRC|CRC", "N=minecraft:iron_nugget,C=minecraft:copper_ingot,R=minecraft:redstone"},
            {"airwar:piston_engine", "1", "III|CiC|IRI", "I=minecraft:iron_ingot,C=minecraft:copper_ingot,i=minecraft:piston,R=minecraft:redstone"},
            {"airwar:jet_engine", "1", ".III.|CbibC|.III.", "I=minecraft:iron_ingot,C=minecraft:copper_ingot,b=minecraft:blaze_powder,i=minecraft:piston"},
            {"airwar:warhead", "1", ".N.|NgN|NgN|.N.", "N=minecraft:iron_nugget,g=minecraft:gunpowder"},
            {"airwar:remote_control", "1", "..N..|.III.|.RcR.|.IPI.", "N=minecraft:iron_nugget,I=minecraft:iron_ingot,R=minecraft:redstone,c=airwar:flight_controller,P=minecraft:glass_pane"},
            {"airwar:target_designator", "1", "PIP|IRI|.I.", "P=minecraft:glass_pane,I=minecraft:iron_ingot,R=minecraft:redstone"},
            {"airwar:chuika", "1", "N...N|.N.N.|.IRI.|.ICI.", "N=minecraft:iron_nugget,I=minecraft:iron_ingot,R=minecraft:redstone,C=minecraft:copper_ingot"},
            {"airwar:flight_manual", "1", ".R.|pkp", "R=minecraft:redstone,p=minecraft:paper,k=minecraft:book"},
            {"airwar:drone_fuel", "2", ".I.|ooo|.I.", "I=minecraft:iron_ingot,o=minecraft:coal"},
            {"airwar:drone_net", "8", "SSS|SNS|SSS", "S=minecraft:string,N=minecraft:iron_nugget"},
            {"airwar:drone_net_roof", "8", "SSSSS|.N.N.|SSSSS", "S=minecraft:string,N=minecraft:iron_nugget"},
            {"airwar:radar", "1", ".III.|I.R.I|..I..|.CcC.|IIIII", "I=minecraft:iron_ingot,R=minecraft:redstone,C=minecraft:copper_ingot,c=airwar:flight_controller"},
            {"airwar:signal_jammer", "1", "N.N.N|N.N.N|IRcRI|IaaaI|IIIII", "N=minecraft:iron_nugget,I=minecraft:iron_ingot,R=minecraft:redstone,c=airwar:flight_controller,a=airwar:battery"},
            {"airwar:shahed_launcher", "1", "....I|...I.|..I..|.i..I|IIIII", "I=minecraft:iron_ingot,i=minecraft:piston"},
            {"airwar:heavy_launcher", "1", "...II|..II.|.II..|.ii.I|IIIII", "I=minecraft:iron_ingot,i=minecraft:piston"},
            {"airwar:fpv_scout", "1", "m.D.m|.f.f.|.vca.|.f.f.|m.y.m", "m=airwar:motor,D=minecraft:white_dye,f=airwar:carbon_frame,v=airwar:drone_camera,c=airwar:flight_controller,a=airwar:battery,y=minecraft:spyglass"},
            {"airwar:fpv_7", "1", "m.D.m|.f.f.|.vca.|.f.f.|m.W.m", "m=airwar:motor,D=minecraft:white_dye,f=airwar:carbon_frame,v=airwar:drone_camera,c=airwar:flight_controller,a=airwar:battery,W=airwar:warhead"},
            {"airwar:fpv_10", "1", "m.D.m|.f.f.|.vca.|.f.f.|m.W.m", "m=airwar:motor,D=minecraft:orange_dye,f=airwar:carbon_frame,v=airwar:drone_camera,c=airwar:flight_controller,a=airwar:battery,W=airwar:warhead"},
            {"airwar:queen_hornet", "1", "m.D.m|.f.f.|.vca.|.f.f.|m.x.m", "m=airwar:motor,D=minecraft:white_dye,f=airwar:carbon_frame,v=airwar:drone_camera,c=airwar:flight_controller,a=airwar:battery,x=minecraft:crossbow"},
            {"airwar:strizh", "1", "m.D.m|.f.f.|.vca.|.f.f.|m.W.m", "m=airwar:motor,D=minecraft:magenta_dye,f=airwar:carbon_frame,v=airwar:drone_camera,c=airwar:flight_controller,a=airwar:battery,W=airwar:warhead"},
            {"airwar:vampire", "1", "m.D.m|.f.f.|.vca.|.f.f.|m.d.m", "m=airwar:motor,D=minecraft:white_dye,f=airwar:carbon_frame,v=airwar:drone_camera,c=airwar:flight_controller,a=airwar:battery,d=minecraft:dispenser"},
            {"airwar:baba_yaga", "1", "m.D.m|.f.f.|.vca.|.f.f.|m.d.m", "m=airwar:motor,D=minecraft:orange_dye,f=airwar:carbon_frame,v=airwar:drone_camera,c=airwar:flight_controller,a=airwar:battery,d=minecraft:dispenser"},
            {"airwar:cargo_drone", "1", "m.D.m|.f.f.|.vca.|.f.f.|m.h.m", "m=airwar:motor,D=minecraft:white_dye,f=airwar:carbon_frame,v=airwar:drone_camera,c=airwar:flight_controller,a=airwar:battery,h=minecraft:chest"},
            {"airwar:shahed_101", "1", "..D..|.wcw.|..W..|.faf.|..e..", "D=minecraft:white_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:shahed_107", "1", "..D..|.wcw.|..W..|.faf.|..e..", "D=minecraft:orange_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:shahed_131", "1", "..D..|.wcw.|..W..|.faf.|..e..", "D=minecraft:magenta_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:shahed_136", "1", "..D..|wwcww|..Wg.|.faf.|..e..", "D=minecraft:white_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,g=minecraft:gunpowder,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:shahed_238", "1", "..D..|wwcww|..Wg.|.faf.|..j..", "D=minecraft:white_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,g=minecraft:gunpowder,f=airwar:carbon_frame,a=airwar:battery,j=airwar:jet_engine"},
            {"airwar:geran_3", "1", "..D..|wwcww|..Wg.|.faf.|..j..", "D=minecraft:orange_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,g=minecraft:gunpowder,f=airwar:carbon_frame,a=airwar:battery,j=airwar:jet_engine"},
            {"airwar:geran_5", "1", "..D..|wwcww|..Wg.|.faf.|..j..", "D=minecraft:magenta_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,g=minecraft:gunpowder,f=airwar:carbon_frame,a=airwar:battery,j=airwar:jet_engine"},
            {"airwar:gerbera", "1", "..D..|.wcw.|..W..|.faf.|..e..", "D=minecraft:light_blue_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:garpiya_a1", "1", "..D..|.wcw.|..W..|.faf.|..e..", "D=minecraft:yellow_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:palianytsia", "1", "..D..|.wcw.|..W..|.faf.|..j..", "D=minecraft:white_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,f=airwar:carbon_frame,a=airwar:battery,j=airwar:jet_engine"},
            {"airwar:molniya", "1", "..D..|.wcw.|..W..|.faf.|..m..", "D=minecraft:white_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,f=airwar:carbon_frame,a=airwar:battery,m=airwar:motor"},
            {"airwar:kub_bla", "1", "..D..|.wcw.|..W..|.faf.|..m..", "D=minecraft:orange_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,f=airwar:carbon_frame,a=airwar:battery,m=airwar:motor"},
            {"airwar:liutyi", "1", "..D..|wwcww|..dg.|.faf.|N.e.N", "D=minecraft:white_dye,w=airwar:wing,c=airwar:flight_controller,d=minecraft:dispenser,g=minecraft:gunpowder,f=airwar:carbon_frame,a=airwar:battery,N=minecraft:iron_nugget,e=airwar:piston_engine"},
            {"airwar:bober", "1", "..D..|wwcww|..W..|.faf.|N.e.N", "D=minecraft:white_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,f=airwar:carbon_frame,a=airwar:battery,N=minecraft:iron_nugget,e=airwar:piston_engine"},
            {"airwar:fp_5", "1", "..D..|wwcww|..Wg.|.faf.|..j..", "D=minecraft:light_blue_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,g=minecraft:gunpowder,f=airwar:carbon_frame,a=airwar:battery,j=airwar:jet_engine"},
            {"airwar:tb_01", "1", "..D..|wwcww|..W..|.faf.|N.e.N", "D=minecraft:orange_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,f=airwar:carbon_frame,a=airwar:battery,N=minecraft:iron_nugget,e=airwar:piston_engine"},
            {"airwar:furia", "1", "..D..|.wcw.|..v..|.faf.|..e..", "D=minecraft:white_dye,w=airwar:wing,c=airwar:flight_controller,v=airwar:drone_camera,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:eleron_3", "1", "..D..|.wcw.|..v..|.faf.|..e..", "D=minecraft:orange_dye,w=airwar:wing,c=airwar:flight_controller,v=airwar:drone_camera,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:granat_4", "1", "..D..|.wcw.|..v..|.faf.|..e..", "D=minecraft:magenta_dye,w=airwar:wing,c=airwar:flight_controller,v=airwar:drone_camera,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:orlan_10", "1", "..D..|.wcw.|..v..|.faf.|..e..", "D=minecraft:light_blue_dye,w=airwar:wing,c=airwar:flight_controller,v=airwar:drone_camera,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:orlan_30", "1", "..D..|.wcw.|..v..|.faf.|..e..", "D=minecraft:yellow_dye,w=airwar:wing,c=airwar:flight_controller,v=airwar:drone_camera,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:zala_421_08", "1", "..D..|.wcw.|..v..|.faf.|..e..", "D=minecraft:lime_dye,w=airwar:wing,c=airwar:flight_controller,v=airwar:drone_camera,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:zala_421_16e", "1", "..D..|.wcw.|..v..|.faf.|..e..", "D=minecraft:pink_dye,w=airwar:wing,c=airwar:flight_controller,v=airwar:drone_camera,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:supercam_s350", "1", "..D..|.wcw.|..v..|.faf.|..e..", "D=minecraft:gray_dye,w=airwar:wing,c=airwar:flight_controller,v=airwar:drone_camera,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:shark", "1", "..D..|.wcw.|..v..|.faf.|..e..", "D=minecraft:light_gray_dye,w=airwar:wing,c=airwar:flight_controller,v=airwar:drone_camera,f=airwar:carbon_frame,a=airwar:battery,e=airwar:piston_engine"},
            {"airwar:bayraktar_tb2", "1", "..D..|wwcww|..d..|.faf.|N.e.N", "D=minecraft:white_dye,w=airwar:wing,c=airwar:flight_controller,d=minecraft:dispenser,f=airwar:carbon_frame,a=airwar:battery,N=minecraft:iron_nugget,e=airwar:piston_engine"},
            {"airwar:orion", "1", "..D..|wwcww|..d..|.faf.|N.e.N", "D=minecraft:orange_dye,w=airwar:wing,c=airwar:flight_controller,d=minecraft:dispenser,f=airwar:carbon_frame,a=airwar:battery,N=minecraft:iron_nugget,e=airwar:piston_engine"},
            {"airwar:shahed_129", "1", "..D..|wwcww|..W..|.faf.|N.e.N", "D=minecraft:magenta_dye,w=airwar:wing,c=airwar:flight_controller,W=airwar:warhead,f=airwar:carbon_frame,a=airwar:battery,N=minecraft:iron_nugget,e=airwar:piston_engine"},
            {"airwar:s_70", "1", "..D..|wwcww|..dg.|.faf.|N.j.N", "D=minecraft:white_dye,w=airwar:wing,c=airwar:flight_controller,d=minecraft:dispenser,g=minecraft:gunpowder,f=airwar:carbon_frame,a=airwar:battery,N=minecraft:iron_nugget,j=airwar:jet_engine"},
            {"airwar:tu_141", "1", "..D..|.wcw.|..v..|.faf.|..j..", "D=minecraft:white_dye,w=airwar:wing,c=airwar:flight_controller,v=airwar:drone_camera,f=airwar:carbon_frame,a=airwar:battery,j=airwar:jet_engine"},
            {"airwar:geran_2", "1", "..D..|wwcww|..W..|.faf.|..e..", "D=minecraft:black_dye,w=airwar:wing,c=airwar:flight_controller,f=airwar:carbon_frame,a=airwar:battery,W=airwar:warhead,e=airwar:piston_engine"},
            {"airwar:lancet_1", "1", "..D..|.wcw.|..W..|.faf.|..m..", "D=minecraft:light_gray_dye,w=airwar:wing,c=airwar:flight_controller,f=airwar:carbon_frame,a=airwar:battery,W=airwar:warhead,m=airwar:motor"},
            {"airwar:lancet_3", "1", "..D..|wwcww|..W..|.faf.|..m..", "D=minecraft:light_gray_dye,w=airwar:wing,c=airwar:flight_controller,f=airwar:carbon_frame,a=airwar:battery,W=airwar:warhead,m=airwar:motor"},
            {"airwar:leleka_100", "1", "..D..|.wcw.|..v..|.faf.|..m..", "D=minecraft:white_dye,w=airwar:wing,c=airwar:flight_controller,f=airwar:carbon_frame,a=airwar:battery,v=airwar:drone_camera,m=airwar:motor"},
            {"airwar:uj_22", "1", "..D..|wwcww|..W..|.faf.|N.e.N", "D=minecraft:gray_dye,w=airwar:wing,c=airwar:flight_controller,f=airwar:carbon_frame,a=airwar:battery,W=airwar:warhead,N=minecraft:iron_nugget,e=airwar:piston_engine"},
            {"airwar:ram_ii", "1", "..D..|.wcw.|..W..|.faf.|..m..", "D=minecraft:yellow_dye,w=airwar:wing,c=airwar:flight_controller,f=airwar:carbon_frame,a=airwar:battery,W=airwar:warhead,m=airwar:motor"},
    };

    private static List<Recipe> list;

    public static List<Recipe> all() {
        if (list == null) {
            list = new ArrayList<>();
            for (String[] row : DATA) list.add(parse(row));
        }
        return list;
    }

    private static Item item(String id) { return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)); }

    private static Recipe parse(String[] data) {
        java.util.Map<Character, Item> key = new java.util.HashMap<>();
        for (String pair : data[3].split(",")) key.put(pair.charAt(0), item(pair.substring(2)));
        String[] rows = data[2].split("\\|");
        int width = 0;
        for (String r : rows) width = Math.max(width, r.length());
        Item[] cells = new Item[width * rows.length];
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) cells[y * width + x] = key.get(rows[y].charAt(x));
        }
        return new Recipe(new ItemStack(item(data[0]), Integer.parseInt(data[1])), width, rows.length, cells);
    }

    /** What the grid builds; the pattern may sit anywhere in it. */
    public static ItemStack match(Container grid) {
        for (Recipe r : all()) {
            for (int oy = 0; oy + r.height() <= SIDE; oy++) {
                for (int ox = 0; ox + r.width() <= SIDE; ox++) {
                    if (fits(grid, r, ox, oy)) return r.result().copy();
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean fits(Container grid, Recipe r, int ox, int oy) {
        for (int y = 0; y < SIDE; y++) {
            for (int x = 0; x < SIDE; x++) {
                boolean inside = x >= ox && y >= oy && x < ox + r.width() && y < oy + r.height();
                Item want = inside ? r.at(x - ox, y - oy) : null;
                ItemStack have = grid.getItem(y * SIDE + x);
                if (want == null ? !have.isEmpty() : !have.is(want)) return false;
            }
        }
        return true;
    }
}
