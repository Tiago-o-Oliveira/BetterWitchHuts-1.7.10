package com.yungnickyoung.minecraft.betterwitchhuts.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBrewingStand;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;

import com.yungnickyoung.minecraft.betterwitchhuts.BWHConfig;
import com.yungnickyoung.minecraft.betterwitchhuts.nbt.NbtReader;
import com.yungnickyoung.minecraft.betterwitchhuts.template.BlockMapper;
import com.yungnickyoung.minecraft.betterwitchhuts.template.Mapped;
import com.yungnickyoung.minecraft.betterwitchhuts.template.Reg;
import com.yungnickyoung.minecraft.betterwitchhuts.template.Rot;
import com.yungnickyoung.minecraft.betterwitchhuts.template.State;
import com.yungnickyoung.minecraft.betterwitchhuts.template.Template;

/**
 * A witch hut or witch circle. Like 1.18, processors see each block in the template's own frame and the result is
 * rotated when placed. The piece is lowered onto the surface the first time a chunk it covers is populated (1.18
 * projects the start piece to the WORLD_SURFACE_WG heightmap, which counts water as surface).
 */
public class WitchHutPiece extends StructureComponent {

    private String location;
    private int px, py, pz;
    private Rot rot = Rot.NONE;
    /** Offset of the piece's floor from the first free block above the surface (hut 0, circle -2). */
    private int groundOffset;
    private boolean grounded;

    public static final int HUT = 0, BREWING = 1, RITUAL = 2;
    /** Abandoned: broken roof and windows, cobwebs, no witch, poorer loot; worn chalk and cold kettle on circles. */
    private boolean ruined;
    /** HUT, or the kind of circle (BREWING: kettle over fire; RITUAL: chalk circle around a heart glyph). */
    private int variant;
    /** Blocks around the template that plants and flowers may be placed on. */
    private int margin;

    public WitchHutPiece() {}

    public WitchHutPiece(String location, int px, int py, int pz, Rot rot, int groundOffset, boolean ruined, int variant) {
        super(0);
        this.location = location;
        this.px = px;
        this.py = py;
        this.pz = pz;
        this.rot = rot;
        this.groundOffset = groundOffset;
        this.ruined = ruined;
        this.variant = variant;
        this.margin = variant == HUT ? 3 : 4;
        this.boundingBox = Template.get(location).boundingBox(px, py, pz, rot).toMc();
        this.boundingBox.minX -= margin;
        this.boundingBox.minZ -= margin;
        this.boundingBox.maxX += margin;
        this.boundingBox.maxZ += margin;
        this.coordBaseMode = 0;
    }

    private boolean isCircle() {
        return variant != HUT;
    }

    @Override
    protected void func_143012_a(NBTTagCompound tag) {
        tag.setString("Tpl", location);
        tag.setIntArray("Pos", new int[] { px, py, pz });
        tag.setByte("Rot", (byte) rot.ordinal());
        tag.setInteger("Ground", groundOffset);
        tag.setBoolean("Grounded", grounded);
        tag.setBoolean("Ruined", ruined);
        tag.setByte("Variant", (byte) variant);
        tag.setByte("Margin", (byte) margin);
    }

    @Override
    protected void func_143011_b(NBTTagCompound tag) {
        location = tag.getString("Tpl");
        int[] p = tag.getIntArray("Pos");
        px = p.length > 0 ? p[0] : 0;
        py = p.length > 1 ? p[1] : 0;
        pz = p.length > 2 ? p[2] : 0;
        rot = Rot.values()[tag.getByte("Rot") & 3];
        groundOffset = tag.getInteger("Ground");
        grounded = tag.getBoolean("Grounded");
        ruined = tag.getBoolean("Ruined");
        variant = tag.getByte("Variant");
        margin = tag.getByte("Margin");
        // pieces saved before 0.2.0 have no variant; the circle template is the only circle
        if (variant == HUT && location.endsWith("witch_circle")) variant = BREWING;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Surface projection
    // ------------------------------------------------------------------------------------------------------------

    /** First free y above solid ground or liquid (leaves and logs are ignored, unlike 1.18's heightmap). */
    static int surface(World world, int x, int z) {
        for (int y = Math.min(255, world.getActualHeight() - 1); y > 0; y--) {
            Block b = world.getBlock(x, y, z);
            Material m = b.getMaterial();
            if (m == Material.air || m == Material.leaves || m == Material.wood || m == Material.plants
                || m == Material.vine || m == Material.snow || b.isFoliage(world, x, y, z)) {
                continue;
            }
            if (m.blocksMovement() || m.isLiquid()) return y + 1;
        }
        return 64;
    }

    private void ground(World world, StructureBoundingBox box) {
        if (grounded) return;
        int cx = (boundingBox.minX + boundingBox.maxX) / 2, cz = (boundingBox.minZ + boundingBox.maxZ) / 2;
        int m = margin;
        int free;
        if (cx >= box.minX && cx <= box.maxX && cz >= box.minZ && cz <= box.maxZ) {
            free = surface(world, cx, cz);
        } else {
            int sum = 0, n = 0;
            for (int x = Math.max(boundingBox.minX + m, box.minX); x <= Math.min(boundingBox.maxX - m, box.maxX); x++) {
                for (int z = Math.max(boundingBox.minZ + m, box.minZ); z <= Math.min(boundingBox.maxZ - m, box.maxZ); z++) {
                    sum += surface(world, x, z);
                    n++;
                }
            }
            if (n == 0) return;
            free = sum / n;
        }
        int dy = free + groundOffset - boundingBox.minY;
        boundingBox.offset(0, dy, 0);
        py += dy;
        grounded = true;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Placement
    // ------------------------------------------------------------------------------------------------------------

    private static final class Pending {

        final int x, y, z;
        final Template.BlockInfo info; // template position and original state
        final State state; // template frame, after processors
        final Map<String, Object> nbt;

        Pending(int x, int y, int z, Template.BlockInfo info, State state, Map<String, Object> nbt) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.info = info;
            this.state = state;
            this.nbt = nbt;
        }
    }

    @Override
    public boolean addComponentParts(World world, Random rand, StructureBoundingBox box) {
        ground(world, box);
        // a chunk that only holds the margin can come first; the piece needs its height before anything is placed
        if (!grounded) return true;
        Template t = Template.get(location);
        if (t.isEmpty()) return true;

        List<Pending> out = new ArrayList<>();
        List<int[]> mobs = new ArrayList<>(); // x, y, z, 0 = witch / 1 = cat
        for (Template.BlockInfo b : t.blocks) {
            int[] p = rot.apply(b.x, b.y, b.z);
            int x = p[0] + px, y = p[1] + py, z = p[2] + pz;
            if (!box.isVecInside(x, y, z)) continue;

            State state = b.state;
            Map<String, Object> nbt = b.nbt == null ? null : new HashMap<>(b.nbt);

            if (state.is("minecraft:jigsaw")) {
                String pool = nbt == null ? "" : NbtReader.s(nbt.get("pool"));
                String target = nbt == null ? "" : NbtReader.s(nbt.get("target"));
                if (pool.equals("betterwitchhuts:mobs")) {
                    // the mobs pool attaches a 1-block piece holding a witch or a black cat on top of this jigsaw
                    mobs.add(new int[] { x, y + 1, z, target.endsWith("cat") ? 1 : 0 });
                }
                String fs = nbt == null ? "" : NbtReader.s(nbt.get("final_state"));
                state = State.parse(fs.isEmpty() ? "minecraft:air" : fs);
                nbt = null;
            }
            if (state.is("minecraft:structure_void")) continue;

            state = process(world, box, state, x, y, z);
            if (state == null || state.is("minecraft:structure_void")) continue;
            out.add(new Pending(x, y, z, b, state, nbt));
        }

        Layout layout = Layout.of(t);
        List<int[]> logs = new ArrayList<>();
        List<Object[]> late = new ArrayList<>();
        for (Pending pd : out) {
            Template.BlockInfo b = pd.info;
            Random random = posRandom(pd.x, pd.y + 512, pd.z);
            State state = pd.state;
            if (ruined && Ruins.remove(isCircle(), b, layout, random)) state = States.AIR;
            if (ruined && !isCircle() && state.is("minecraft:air") && b.y > layout.floorY && random.nextFloat() < 0.05F) {
                state = States.simple("minecraft:cobweb");
            }
            if (ruined && state.name.startsWith("minecraft:potted_")) state = States.simple("minecraft:potted_dead_bush");

            Mapped m = witchery(b, layout, state, random);
            if (m != null) {
                // fire, chalk and candelabras check the block below: place them once everything else is down
                late.add(new Object[] { pd, m });
                continue;
            }
            m = BlockMapper.map(state.rotate(rot));
            if (m == null) continue;
            world.setBlock(pd.x, pd.y, pd.z, m.block, m.meta, 2);
            if (m.block.hasTileEntity(m.meta)) placeTileEntity(world, rand, pd.x, pd.y, pd.z, state, pd.nbt);
            if (!isCircle() && (state.is("minecraft:oak_log") || state.is("minecraft:oak_planks"))) {
                logs.add(new int[] { pd.x, pd.y, pd.z });
            }
        }

        for (Object[] l : late) {
            Pending pd = (Pending) l[0];
            Mapped m = (Mapped) l[1];
            world.setBlock(pd.x, pd.y, pd.z, m.block, m.meta, 2);
        }

        if (!isCircle() && BWHConfig.spanishMoss && !ruined) Decorations.spanishMoss(world, box, logs);
        Decorations.surroundings(world, box, boundingBox, margin, isCircle(), ruined);

        for (int[] mob : mobs) {
            if (ruined) continue;
            boolean cat = mob[3] == 1;
            if (cat && BWHConfig.witcheryFamiliars && posRandom(mob[0], mob[1], mob[2]).nextInt(3) == 0) {
                Witchery.spawn(world, "owl", mob[0] + 0.5, mob[1], mob[2] + 0.5);
            } else {
                spawnMob(world, mob[0], mob[1], mob[2], cat);
            }
        }
        if (isCircle() && BWHConfig.witcheryFamiliars) {
            int[] c = rot.apply(layout.centerX, layout.floorY + 1, layout.centerZ);
            int x = c[0] + px, y = c[1] + py, z = c[2] + pz;
            if (box.isVecInside(x, y, z)) {
                Random r = posRandom(x, y, z);
                for (int i = 0, n = 1 + r.nextInt(2); i < n; i++) {
                    Witchery.spawn(world, "toad", x + 0.5 + r.nextInt(5) - 2, y, z + 0.5 + r.nextInt(5) - 2);
                }
            }
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Witchery
    // ------------------------------------------------------------------------------------------------------------

    /** The Witchery block for a template block, or null to use the normal mapping. */
    private Mapped witchery(Template.BlockInfo b, Layout layout, State state, Random random) {
        String n = state.name;
        boolean center = b.x == layout.centerX && b.z == layout.centerZ;
        if (isCircle()) {
            if (center && b.y == layout.floorY - 1 && variant == BREWING && BWHConfig.witcheryKettles) {
                return new Mapped(Blocks.netherrack, 0); // under the fire: it never goes out
            }
            if (center && b.y == layout.floorY) { // the campfire
                if (variant == RITUAL) return BlockMapper.map(States.simple("minecraft:mossy_cobblestone"));
                if (BWHConfig.witcheryKettles && !ruined) return new Mapped(Blocks.fire, 0);
                return null;
            }
            if (center && b.y == layout.floorY + 1) { // the cauldron
                if (variant == RITUAL) return orAir(Witchery.heartGlyph());
                if (BWHConfig.witcheryKettles) return Witchery.kettle(random);
                return null;
            }
            if (variant == RITUAL && b.y == layout.floorY + 1 && n.equals("minecraft:air")
                && Layout.isSmallCircle(b.x - layout.centerX, b.z - layout.centerZ)) {
                if (ruined && random.nextInt(2) == 0) return null; // worn away
                return orAir(Witchery.ritualGlyph(random));
            }
            if (BWHConfig.witcheryCandelabras && !ruined && n.equals("minecraft:air") && layout.onPillar(b)) {
                if (variant == RITUAL || random.nextInt(2) == 0) return Witchery.candelabra();
            }
            return null;
        }
        if (BWHConfig.witcheryKettles && (n.equals("minecraft:cauldron") || n.equals("minecraft:water_cauldron"))) {
            return Witchery.kettle(random);
        }
        if (BWHConfig.witcheryCandelabras && n.equals("minecraft:redstone_wire")) {
            return Witchery.candelabra();
        }
        return null;
    }

    private static Mapped orAir(Mapped m) {
        return m != null ? m : new Mapped(Blocks.air, 0);
    }

    // ------------------------------------------------------------------------------------------------------------
    // Processors (betterwitchhuts:main)
    // ------------------------------------------------------------------------------------------------------------

    private static final State OAK_LOG_Y = State.parse("minecraft:oak_log[axis=y]");
    private static final State OAK_FENCE = State.parse("minecraft:oak_fence");

    /** Weighted states, picked like YUNG's API BlockStateRandomizer. */
    private static final class Randomizer {

        final State def;
        final State[] states;
        final float[] chances;

        Randomizer(String def, Object... entries) {
            this.def = State.parse(def);
            int n = entries.length / 2;
            states = new State[n];
            chances = new float[n];
            for (int i = 0; i < n; i++) {
                states[i] = State.parse((String) entries[2 * i]);
                chances[i] = (Float) entries[2 * i + 1];
            }
        }

        State get(Random random) {
            float target = random.nextFloat();
            float bottom = 0;
            for (int i = 0; i < states.length; i++) {
                if (bottom <= target && target < bottom + chances[i]) return states[i];
                bottom += chances[i];
            }
            return def;
        }

        /** Same block choice, keeping the properties (stairs facing etc.) of the original state. */
        State get(Random random, State original) {
            State s = get(random);
            for (Map.Entry<String, String> e : original.props.entrySet()) s = s.with(e.getKey(), e.getValue());
            return s;
        }
    }

    private static final Randomizer BRICKS = new Randomizer("minecraft:stone_bricks",
        "minecraft:mossy_stone_bricks", 0.6F, "minecraft:cracked_stone_bricks", 0.1F);
    private static final Randomizer STONE = new Randomizer("minecraft:cobblestone",
        "minecraft:mossy_cobblestone", 0.6F, "minecraft:coarse_dirt", 0.1F);
    private static final Randomizer STAIRS = new Randomizer("minecraft:stone_brick_stairs",
        "minecraft:mossy_stone_brick_stairs", 0.6F);
    private static final Randomizer POTS = new Randomizer("minecraft:potted_red_mushroom",
        "minecraft:potted_brown_mushroom", 0.2F, "minecraft:potted_cornflower", 0.1F, "minecraft:potted_cactus", 0.1F,
        "minecraft:potted_dead_bush", 0.1F, "minecraft:potted_fern", 0.1F, "minecraft:potted_azalea_bush", 0.1F);

    private State process(World world, StructureBoundingBox box, State state, int x, int y, int z) {
        String n = state.name;
        // leg_processor
        if (n.equals("minecraft:brown_stained_glass")) {
            state = OAK_LOG_Y;
            column(world, box, x, y - 1, z, OAK_LOG_Y, null);
            n = state.name;
        }
        // fence_leg_processor
        if (n.equals("minecraft:crimson_fence")) {
            state = OAK_FENCE;
            column(world, box, x, y - 1, z, OAK_FENCE, null);
            n = state.name;
        }
        // witch_circle_processor
        Random random = posRandom(x, y, z);
        if (n.equals("minecraft:stone_bricks")) {
            state = BRICKS.get(random);
        } else if (n.equals("minecraft:mossy_cobblestone")) {
            state = STONE.get(random);
        } else if (n.equals("minecraft:stone_brick_stairs")) {
            state = STAIRS.get(random, state);
        } else if (n.equals("minecraft:gray_stained_glass")) {
            state = BRICKS.get(random);
            column(world, box, x, y - 1, z, null, random);
        }
        // potted_mushroom_processor (brewing_stand_processor works on the tile entity, see below)
        if (state.name.equals("minecraft:potted_red_mushroom")) state = POTS.get(posRandom(x, y, z));
        return state;
    }

    /** Fills air and liquid below a leg, down to the ground. state == null: random circle bricks. */
    private static void column(World world, StructureBoundingBox box, int x, int y, int z, State state, Random random) {
        while (y > 0 && y < 256 && box.isVecInside(x, y, z) && airOrLiquid(world, x, y, z)) {
            Mapped m = BlockMapper.map(state != null ? state : BRICKS.get(random));
            if (m != null) world.setBlock(x, y, z, m.block, m.meta, 2);
            y--;
        }
    }

    private static boolean airOrLiquid(World world, int x, int y, int z) {
        Material m = world.getBlock(x, y, z).getMaterial();
        return m == Material.air || m.isLiquid();
    }

    static long positionSeed(int x, int y, int z) {
        long i = (long) (x * 3129871) ^ (long) z * 116129781L ^ (long) y;
        i = i * i * 42317861L + i * 11L;
        return i >> 16;
    }

    static Random posRandom(int x, int y, int z) {
        return new Random(positionSeed(x, y, z));
    }

    // ------------------------------------------------------------------------------------------------------------
    // Tile entities
    // ------------------------------------------------------------------------------------------------------------

    private void placeTileEntity(World world, Random rand, int x, int y, int z, State state, Map<String, Object> nbt) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te == null) return;
        if (te instanceof TileEntityBrewingStand) {
            if (!ruined) fillBrewingStand((TileEntityBrewingStand) te, posRandom(x, y, z));
        } else if (te instanceof TileEntityFlowerPot) {
            ItemStack plant = Decorations.botaniaPot(posRandom(x, y + 3, z));
            if (plant == null || ruined) plant = potPlant(state.name);
            if (plant != null) {
                NBTTagCompound tag = new NBTTagCompound();
                te.writeToNBT(tag);
                tag.setInteger("Item", Item.getIdFromItem(plant.getItem()));
                tag.setInteger("Data", plant.getItemDamage());
                te.readFromNBT(tag);
                te.markDirty();
            }
        } else if (nbt != null && nbt.containsKey("LootTable") && te instanceof IInventory) {
            Loot.fill((IInventory) te, ruined, rand);
        }
    }

    /** BrewingStandProcessor: an ingredient and the potion it brews, hinting at the recipe. */
    private static void fillBrewingStand(TileEntityBrewingStand stand, Random random) {
        Item input;
        int inputMeta = 0, potion;
        switch (random.nextInt(5)) {
            case 0:
                input = Items.speckled_melon;
                potion = 8197; // healing
                break;
            case 1:
                input = Items.sugar;
                potion = 8194; // swiftness
                break;
            case 2:
                input = Items.fish;
                inputMeta = 3; // pufferfish
                potion = 8205; // water breathing
                break;
            case 3:
                input = Items.golden_carrot;
                potion = 8198; // night vision
                break;
            default:
                // slow falling (phantom membrane) doesn't exist in 1.7.10: fire resistance instead
                input = Items.magma_cream;
                potion = 8195;
                break;
        }
        stand.setInventorySlotContents(3, new ItemStack(input, random.nextInt(4) + 2, inputMeta));
        stand.setInventorySlotContents(1, new ItemStack(Items.potionitem, 1, potion));
        if (random.nextFloat() < .5f) stand.setInventorySlotContents(0, new ItemStack(Items.potionitem, 1, potion));
        if (random.nextFloat() < .5f) stand.setInventorySlotContents(2, new ItemStack(Items.potionitem, 1, potion));
    }

    private static ItemStack potPlant(String n) {
        switch (n) {
            case "minecraft:potted_cornflower": {
                Block b = Reg.block("etfuturum:cornflower");
                return b != null ? new ItemStack(b) : new ItemStack(Blocks.red_flower, 1, 1);
            }
            case "minecraft:potted_azalea_bush": {
                Block b = Reg.block("etfuturum:azalea");
                return b != null ? new ItemStack(b) : new ItemStack(Blocks.tallgrass, 1, 2);
            }
            case "minecraft:potted_dead_bush":
                return new ItemStack(Blocks.deadbush);
            case "minecraft:potted_brown_mushroom":
                return new ItemStack(Blocks.brown_mushroom);
            case "minecraft:potted_red_mushroom":
                return new ItemStack(Blocks.red_mushroom);
            case "minecraft:potted_cactus":
                return new ItemStack(Blocks.cactus);
            case "minecraft:potted_fern":
                return new ItemStack(Blocks.tallgrass, 1, 2);
            default:
                return null;
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Mobs (betterwitchhuts:witch / betterwitchhuts:cat templates)
    // ------------------------------------------------------------------------------------------------------------

    private static void spawnMob(World world, int x, int y, int z, boolean cat) {
        if (cat) {
            EntityOcelot ocelot = new EntityOcelot(world);
            ocelot.setLocationAndAngles(x + 0.5, y, z + 0.5, world.rand.nextFloat() * 360F, 0);
            ocelot.setTameSkin(1); // black cat (CatType 10 in 1.18)
            ocelot.func_110163_bv();
            world.spawnEntityInWorld(ocelot);
        } else {
            EntityWitch witch = new EntityWitch(world);
            witch.setLocationAndAngles(x + 0.5, y, z + 0.5, world.rand.nextFloat() * 360F, 0);
            witch.onSpawnWithEgg(null);
            witch.func_110163_bv();
            world.spawnEntityInWorld(witch);
        }
    }
}
