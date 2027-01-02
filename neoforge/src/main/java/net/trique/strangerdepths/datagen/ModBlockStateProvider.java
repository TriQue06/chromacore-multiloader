package net.trique.strangerdepths.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.concurrent.CompletableFuture;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.trique.strangerdepths.Constants;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Writes the block states, block and item models and item definitions of everything in the mod. */
public class ModBlockStateProvider implements DataProvider {

    private static final String STAIRS_TEMPLATE = """
            {
              "variants": {
                "facing=east,half=bottom,shape=inner_left": { "model": "%1$s_inner", "uvlock": true, "y": 270 },
                "facing=east,half=bottom,shape=inner_right": { "model": "%1$s_inner" },
                "facing=east,half=bottom,shape=outer_left": { "model": "%1$s_outer", "uvlock": true, "y": 270 },
                "facing=east,half=bottom,shape=outer_right": { "model": "%1$s_outer" },
                "facing=east,half=bottom,shape=straight": { "model": "%1$s" },
                "facing=east,half=top,shape=inner_left": { "model": "%1$s_inner", "uvlock": true, "x": 180 },
                "facing=east,half=top,shape=inner_right": { "model": "%1$s_inner", "uvlock": true, "x": 180, "y": 90 },
                "facing=east,half=top,shape=outer_left": { "model": "%1$s_outer", "uvlock": true, "x": 180 },
                "facing=east,half=top,shape=outer_right": { "model": "%1$s_outer", "uvlock": true, "x": 180, "y": 90 },
                "facing=east,half=top,shape=straight": { "model": "%1$s", "uvlock": true, "x": 180 },
                "facing=north,half=bottom,shape=inner_left": { "model": "%1$s_inner", "uvlock": true, "y": 180 },
                "facing=north,half=bottom,shape=inner_right": { "model": "%1$s_inner", "uvlock": true, "y": 270 },
                "facing=north,half=bottom,shape=outer_left": { "model": "%1$s_outer", "uvlock": true, "y": 180 },
                "facing=north,half=bottom,shape=outer_right": { "model": "%1$s_outer", "uvlock": true, "y": 270 },
                "facing=north,half=bottom,shape=straight": { "model": "%1$s", "uvlock": true, "y": 270 },
                "facing=north,half=top,shape=inner_left": { "model": "%1$s_inner", "uvlock": true, "x": 180, "y": 270 },
                "facing=north,half=top,shape=inner_right": { "model": "%1$s_inner", "uvlock": true, "x": 180 },
                "facing=north,half=top,shape=outer_left": { "model": "%1$s_outer", "uvlock": true, "x": 180, "y": 270 },
                "facing=north,half=top,shape=outer_right": { "model": "%1$s_outer", "uvlock": true, "x": 180 },
                "facing=north,half=top,shape=straight": { "model": "%1$s", "uvlock": true, "x": 180, "y": 270 },
                "facing=south,half=bottom,shape=inner_left": { "model": "%1$s_inner" },
                "facing=south,half=bottom,shape=inner_right": { "model": "%1$s_inner", "uvlock": true, "y": 90 },
                "facing=south,half=bottom,shape=outer_left": { "model": "%1$s_outer" },
                "facing=south,half=bottom,shape=outer_right": { "model": "%1$s_outer", "uvlock": true, "y": 90 },
                "facing=south,half=bottom,shape=straight": { "model": "%1$s", "uvlock": true, "y": 90 },
                "facing=south,half=top,shape=inner_left": { "model": "%1$s_inner", "uvlock": true, "x": 180, "y": 90 },
                "facing=south,half=top,shape=inner_right": { "model": "%1$s_inner", "uvlock": true, "x": 180, "y": 180 },
                "facing=south,half=top,shape=outer_left": { "model": "%1$s_outer", "uvlock": true, "x": 180, "y": 90 },
                "facing=south,half=top,shape=outer_right": { "model": "%1$s_outer", "uvlock": true, "x": 180, "y": 180 },
                "facing=south,half=top,shape=straight": { "model": "%1$s", "uvlock": true, "x": 180, "y": 90 },
                "facing=west,half=bottom,shape=inner_left": { "model": "%1$s_inner", "uvlock": true, "y": 90 },
                "facing=west,half=bottom,shape=inner_right": { "model": "%1$s_inner", "uvlock": true, "y": 180 },
                "facing=west,half=bottom,shape=outer_left": { "model": "%1$s_outer", "uvlock": true, "y": 90 },
                "facing=west,half=bottom,shape=outer_right": { "model": "%1$s_outer", "uvlock": true, "y": 180 },
                "facing=west,half=bottom,shape=straight": { "model": "%1$s", "uvlock": true, "y": 180 },
                "facing=west,half=top,shape=inner_left": { "model": "%1$s_inner", "uvlock": true, "x": 180, "y": 180 },
                "facing=west,half=top,shape=inner_right": { "model": "%1$s_inner", "uvlock": true, "x": 180, "y": 270 },
                "facing=west,half=top,shape=outer_left": { "model": "%1$s_outer", "uvlock": true, "x": 180, "y": 180 },
                "facing=west,half=top,shape=outer_right": { "model": "%1$s_outer", "uvlock": true, "x": 180, "y": 270 },
                "facing=west,half=top,shape=straight": { "model": "%1$s", "uvlock": true, "x": 180, "y": 180 }
              }
            }
            """;

    private static final String SLAB_TEMPLATE = """
            {
              "variants": {
                "type=bottom": { "model": "%1$s" },
                "type=double": { "model": "%2$s" },
                "type=top": { "model": "%1$s_top" }
              }
            }
            """;

    private static final String WALL_TEMPLATE = """
            {
              "multipart": [
                { "apply": { "model": "%1$s_post" }, "when": { "up": "true" } },
                { "apply": { "model": "%1$s_side", "uvlock": true }, "when": { "north": "low" } },
                { "apply": { "model": "%1$s_side", "uvlock": true, "y": 90 }, "when": { "east": "low" } },
                { "apply": { "model": "%1$s_side", "uvlock": true, "y": 180 }, "when": { "south": "low" } },
                { "apply": { "model": "%1$s_side", "uvlock": true, "y": 270 }, "when": { "west": "low" } },
                { "apply": { "model": "%1$s_side_tall", "uvlock": true }, "when": { "north": "tall" } },
                { "apply": { "model": "%1$s_side_tall", "uvlock": true, "y": 90 }, "when": { "east": "tall" } },
                { "apply": { "model": "%1$s_side_tall", "uvlock": true, "y": 180 }, "when": { "south": "tall" } },
                { "apply": { "model": "%1$s_side_tall", "uvlock": true, "y": 270 }, "when": { "west": "tall" } }
              ]
            }
            """;

    private static final String HUGE_MUSHROOM_TEMPLATE = """
            {
              "multipart": [
                { "when": { "north": "true" }, "apply": { "model": "%1$s" } },
                { "when": { "east": "true" }, "apply": { "model": "%1$s", "uvlock": true, "y": 90 } },
                { "when": { "south": "true" }, "apply": { "model": "%1$s", "uvlock": true, "y": 180 } },
                { "when": { "west": "true" }, "apply": { "model": "%1$s", "uvlock": true, "y": 270 } },
                { "when": { "up": "true" }, "apply": { "model": "%1$s", "uvlock": true, "x": 270 } },
                { "when": { "down": "true" }, "apply": { "model": "%1$s", "uvlock": true, "x": 90 } },
                { "when": { "north": "false" }, "apply": { "model": "minecraft:block/mushroom_block_inside" } },
                { "when": { "east": "false" }, "apply": { "model": "minecraft:block/mushroom_block_inside", "y": 90 } },
                { "when": { "south": "false" }, "apply": { "model": "minecraft:block/mushroom_block_inside", "y": 180 } },
                { "when": { "west": "false" }, "apply": { "model": "minecraft:block/mushroom_block_inside", "y": 270 } },
                { "when": { "up": "false" }, "apply": { "model": "minecraft:block/mushroom_block_inside", "x": 270 } },
                { "when": { "down": "false" }, "apply": { "model": "minecraft:block/mushroom_block_inside", "x": 90 } }
              ]
            }
            """;

    private static final String POINTED_CRYSTAL_TEMPLATE = """
            {
              "ambientocclusion": true,
              "textures": { "particle": "#cross" },
              "elements": [
                {   "from": [ 0.8, 0, 8 ],
                    "to": [ 15.2, 16, 8 ],
                    "rotation": { "origin": [ 8, 8, 8 ], "axis": "y", "angle": 45, "rescale": true },
                    "shade": false,
                    "faces": {
                        "north": { "uv": [ 0, 0, 16, 16 ], "texture": "#cross" },
                        "south": { "uv": [ 0, 0, 16, 16 ], "texture": "#cross" }
                    }
                },
                {   "from": [ 8, 0, 0.8 ],
                    "to": [ 8, 16, 15.2 ],
                    "rotation": { "origin": [ 8, 8, 8 ], "axis": "y", "angle": 45, "rescale": true },
                    "shade": false,
                    "faces": {
                        "west": { "uv": [ 0, 0, 16, 16 ], "texture": "#cross" },
                        "east": { "uv": [ 0, 0, 16, 16 ], "texture": "#cross" }
                    }
                }
              ]
            }
            """;

    private static final String[] SPELEOTHEM_THICKNESSES = { "tip", "tip_merge", "middle", "frustum", "base" };
    /** In the order of their y rotation: 0, 90, 180 and 270 degrees. */
    private static final String[] HORIZONTAL_FACINGS = { "north", "east", "south", "west" };

    /** How much bigger wands and the hammer look in other players' hands and in your own. */
    private static final float THIRD_PERSON_SCALE = 1.5F;
    private static final float FIRST_PERSON_SCALE = 1.25F;
    /** The pixel the hand closes on, from the texture centre (x right, y up): low on the shaft of the sprites. */
    private static final Vector3f WAND_GRIP = new Vector3f(-5.0F, -5.0F, 0.0F);
    private static final Vector3f HAMMER_GRIP = new Vector3f(-3.5F, -3.5F, 0.0F);
    /** The same for the wielder's own view of the charging hammer. */
    private static final Vector3f HAMMER_CHARGE_GRIP = new Vector3f(-3.0F, -3.0F, 0.0F);

    private static final String CLUSTER_TEMPLATE = """
            {
              "variants": {
                "facing=down": { "model": "%1$s", "x": 180 },
                "facing=east": { "model": "%1$s", "x": 90, "y": 90 },
                "facing=north": { "model": "%1$s", "x": 90 },
                "facing=south": { "model": "%1$s", "x": 90, "y": 180 },
                "facing=up": { "model": "%1$s" },
                "facing=west": { "model": "%1$s", "x": 90, "y": 270 }
              }
            }
            """;

    private static final String BOW_ITEM_TEMPLATE = """
            {
              "model": {
                "type": "minecraft:condition",
                "property": "minecraft:using_item",
                "on_false": { "type": "minecraft:model", "model": "%1$s" },
                "on_true": {
                  "type": "minecraft:range_dispatch",
                  "property": "minecraft:use_duration",
                  "scale": 0.05,
                  "entries": [
                    { "threshold": 0.65, "model": { "type": "minecraft:model", "model": "%1$s_pulling_1" } },
                    { "threshold": 0.9, "model": { "type": "minecraft:model", "model": "%1$s_pulling_2" } }
                  ],
                  "fallback": { "type": "minecraft:model", "model": "%1$s_pulling_0" }
                }
              }
            }
            """;

    private final PackOutput output;
    private final Map<Identifier, JsonElement> blockStates = new HashMap<>();
    private final Map<Identifier, JsonElement> models = new HashMap<>();
    private final Map<Identifier, JsonElement> items = new HashMap<>();

    public ModBlockStateProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        this.addStones();
        this.addPlants();
        this.addCrystalsAndOres();
        this.addItems();

        return CompletableFuture.allOf(
                this.saveAll(cache, "blockstates", this.blockStates),
                this.saveAll(cache, "models", this.models),
                this.saveAll(cache, "items", this.items)
        );
    }

    private CompletableFuture<?> saveAll(CachedOutput cache, String folder, Map<Identifier, JsonElement> files) {
        return DataProvider.saveAll(cache, element -> element,
                this.output.createPathProvider(PackOutput.Target.RESOURCE_PACK, folder)::json, files);
    }

    private void addStones() {
        this.addSimpleBlock("lepidolite");
        this.addSimpleBlock("polished_lepidolite");
        this.addSimpleBlock("chiseled_lepidolite");
        this.addSimpleBlock("lepidolite_bricks");
        this.addStairsSlabWall("lepidolite", "lepidolite");
        this.addStairsSlabWall("polished_lepidolite", "polished_lepidolite");
        this.addStairsSlabWall("lepidolite_bricks", "lepidolite_brick");

        this.addSimpleBlock("yasharite");
        this.addSimpleBlock("polished_yasharite");
        this.addSimpleBlock("yasharite_bricks");
        this.addStairsSlabWall("yasharite", "yasharite");
        this.addStairsSlabWall("polished_yasharite", "polished_yasharite");
        this.addStairsSlabWall("yasharite_bricks", "yasharite_brick");

        this.addSimpleBlock("scorchstone");
        this.addStairsSlabWall("scorchstone", "scorchstone");
    }

    private void addPlants() {
        this.addShimmerblooms();
        this.addCrossBlock("purple_mushroom");
        this.addHugeMushroomBlock("purple_mushroom_block");
        this.addHugeMushroomBlock("purple_mushroom_stem");
        this.addSimpleBlock("shimmerlight");

        this.addVines("gleaming_vines");
        this.addVines("scorching_vines");
        this.addCrossBlock("scorching_shrub");
        this.addEmissiveCrossBlock("scorching_poppy");

        // the lichen's block state and block model are written by hand
        this.addSpriteItem("yasharium_lichen", block("yasharium_lichen"));
    }

    private void addCrystalsAndOres() {
        this.addSimpleBlock("celestine_block");
        this.addPointedCrystal("celestine_spike");
        this.addWallPointedCrystal("wall_celestine_spike", "celestine_spike");

        this.addPillarBlock("gravitium_block");
        this.addClusterBlock("gravitium_cluster");
        this.addSimpleBlock("phoenixtone_block");
        this.addSimpleBlock("phoenixtone_ore");
        this.addSimpleBlock("yasharium_block");
        this.addSimpleBlock("yasharium_ore");
    }

    private void addItems() {
        for (String name : List.of("celestine_shard", "ghost_arrow", "gravitium", "phoenixtone",
                "shimmer_capsule", "shimmer_dust", "yashar_eye", "yashar_eye_spawn_egg", "yashar_visor", "yasharium")) {
            this.addSpriteItem(name, item(name));
        }
        this.addShimmer();
        this.addCelestineHammer();
        this.addCelestineShield();
        this.addGhostBow();
        this.addBigWand("celestine_wand");
        this.addBigWand("phoenix_wand");

        this.models.put(id("item/shadowstep_dagger"), model("minecraft:item/handheld", "layer0", item("shadowstep_dagger")));
        this.items.put(id("shadowstep_dagger"), itemDefinition(item("shadowstep_dagger")));
    }

    // ---------------------------------------------------------------- blocks

    /** The same texture on all six sides. */
    private void addSimpleBlock(String name) {
        this.blockStates.put(id(name), singleState(block(name)));
        this.models.put(id("block/" + name), model("minecraft:block/cube_all", "all", block(name)));
        this.items.put(id(name), itemDefinition(block(name)));
    }

    /** Stairs, slab and wall named after {@code prefix}, with the texture of {@code baseName}. */
    private void addStairsSlabWall(String baseName, String prefix) {
        String texture = block(baseName);

        String stairs = prefix + "_stairs";
        this.blockStates.put(id(stairs), JsonParser.parseString(STAIRS_TEMPLATE.formatted(block(stairs))));
        this.models.put(id("block/" + stairs), sidedModel("minecraft:block/stairs", texture));
        this.models.put(id("block/" + stairs + "_inner"), sidedModel("minecraft:block/inner_stairs", texture));
        this.models.put(id("block/" + stairs + "_outer"), sidedModel("minecraft:block/outer_stairs", texture));
        this.items.put(id(stairs), itemDefinition(block(stairs)));

        String slab = prefix + "_slab";
        this.blockStates.put(id(slab), JsonParser.parseString(SLAB_TEMPLATE.formatted(block(slab), texture)));
        this.models.put(id("block/" + slab), sidedModel("minecraft:block/slab", texture));
        this.models.put(id("block/" + slab + "_top"), sidedModel("minecraft:block/slab_top", texture));
        this.items.put(id(slab), itemDefinition(block(slab)));

        String wall = prefix + "_wall";
        this.blockStates.put(id(wall), JsonParser.parseString(WALL_TEMPLATE.formatted(block(wall))));
        this.models.put(id("block/" + wall + "_post"), model("minecraft:block/template_wall_post", "wall", texture));
        this.models.put(id("block/" + wall + "_side"), model("minecraft:block/template_wall_side", "wall", texture));
        this.models.put(id("block/" + wall + "_side_tall"), model("minecraft:block/template_wall_side_tall", "wall", texture));
        this.models.put(id("block/" + wall + "_inventory"), model("minecraft:block/wall_inventory", "wall", texture));
        this.items.put(id(wall), itemDefinition(block(wall + "_inventory")));
    }

    /** A plant drawn as two crossed planes; its item shows the block texture. */
    private void addCrossBlock(String name) {
        this.addCrossBlockWithoutItem(name);
        this.addSpriteItem(name, block(name));
    }

    private void addCrossBlockWithoutItem(String name) {
        this.blockStates.put(id(name), singleState(block(name)));
        this.models.put(id("block/" + name), model("minecraft:block/cross", "cross", block(name)));
    }

    /** Cross plant with a glowing overlay: block/NAME plus block/NAME_emissive at full brightness. */
    private void addEmissiveCrossBlock(String name) {
        this.addCrossBlock(name);
        this.models.put(id("block/" + name), model("minecraft:block/cross_emissive",
                "cross", block(name), "cross_emissive", block(name + "_emissive")));
    }

    /** Hanging vines: the growing tip NAME and the body above it NAME_plant, whose texture the item shows. */
    private void addVines(String name) {
        this.addCrossBlockWithoutItem(name);
        this.addCrossBlockWithoutItem(name + "_plant");
        this.addSpriteItem(name, block(name + "_plant"));
    }

    /**
     * Bloom, fan and wall fan. They flash while sneezing: sneezing=true points at the hand-written emissive
     * models (assets/strangerdepths/models/block/*_sneeze.json).
     */
    private void addShimmerblooms() {
        this.addCrossBlock("shimmerbloom");
        this.models.put(id("block/shimmerbloom_fan"), model("minecraft:block/coral_fan", "fan", block("shimmerbloom_fan")));
        this.models.put(id("block/shimmerbloom_wall_fan"), model("minecraft:block/coral_wall_fan", "fan", block("shimmerbloom_fan")));
        this.addSpriteItem("shimmerbloom_fan", block("shimmerbloom_fan"));

        for (String name : List.of("shimmerbloom", "shimmerbloom_fan")) {
            JsonObject variants = new JsonObject();
            variants.add("sneezing=false", variant(block(name), 0, 0));
            variants.add("sneezing=true", variant(block(name + "_sneeze"), 0, 0));
            this.blockStates.put(id(name), blockState(variants));
        }

        JsonObject wallVariants = new JsonObject();
        for (int i = 0; i < HORIZONTAL_FACINGS.length; i++) {
            String facing = "facing=" + HORIZONTAL_FACINGS[i];
            wallVariants.add(facing + ",sneezing=false", variant(block("shimmerbloom_wall_fan"), 0, i * 90));
            wallVariants.add(facing + ",sneezing=true", variant(block("shimmerbloom_wall_fan_sneeze"), 0, i * 90));
        }
        this.blockStates.put(id("shimmerbloom_wall_fan"), blockState(wallVariants));
    }

    private void addHugeMushroomBlock(String name) {
        this.blockStates.put(id(name), JsonParser.parseString(HUGE_MUSHROOM_TEMPLATE.formatted(block(name))));
        this.models.put(id("block/" + name), model("minecraft:block/template_single_face", "texture", block(name)));
        this.models.put(id("block/" + name + "_inventory"), model("minecraft:block/cube_all", "all", block(name)));
        this.items.put(id(name), itemDefinition(block(name + "_inventory")));
    }

    /** Axis-rotated column: block/NAME on the sides, block/NAME_top on both ends. */
    private void addPillarBlock(String name) {
        JsonObject variants = new JsonObject();
        variants.add("axis=y", variant(block(name), 0, 0));
        variants.add("axis=z", variant(block(name + "_horizontal"), 90, 0));
        variants.add("axis=x", variant(block(name + "_horizontal"), 90, 90));
        this.blockStates.put(id(name), blockState(variants));

        this.models.put(id("block/" + name), model("minecraft:block/cube_column",
                "end", block(name + "_top"), "side", block(name)));
        this.models.put(id("block/" + name + "_horizontal"), model("minecraft:block/cube_column_horizontal",
                "end", block(name + "_top"), "side", block(name)));
        this.items.put(id(name), itemDefinition(block(name)));
    }

    private void addClusterBlock(String name) {
        this.blockStates.put(id(name), JsonParser.parseString(CLUSTER_TEMPLATE.formatted(block(name))));
        this.models.put(id("block/" + name), model("minecraft:block/cross", "cross", block(name)));

        // same item model as vanilla's amethyst_cluster, including its head offset
        JsonObject itemModel = spriteModel(block(name));
        itemModel.add("display", JsonParser.parseString("{\"head\": {\"translation\": [0, 14, -5]}}"));
        this.models.put(id("item/" + name), itemModel);
        this.items.put(id(name), itemDefinition(item(name)));
    }

    private void addPointedCrystal(String name) {
        this.models.put(id("block/" + name + "_template"), JsonParser.parseString(POINTED_CRYSTAL_TEMPLATE));

        JsonObject variants = new JsonObject();
        for (String direction : List.of("up", "down")) {
            for (String thickness : SPELEOTHEM_THICKNESSES) {
                String part = name + "_" + direction + "_" + thickness;
                this.models.put(id("block/" + part), model(block(name + "_template"), "cross", block(part)));
                variants.add("thickness=" + thickness + ",vertical_direction=" + direction, variant(block(part), 0, 0));
            }
        }
        this.blockStates.put(id(name), blockState(variants));
        this.addSpriteItem(name, block(name + "_down_tip"));
    }

    /**
     * Sideways pointed crystal: the vertical crystal's "up" models turned on their side, tip pointing along
     * {@code facing} (x 90 turns up into north, y then swings it round).
     */
    private void addWallPointedCrystal(String name, String verticalName) {
        JsonObject variants = new JsonObject();
        for (int i = 0; i < HORIZONTAL_FACINGS.length; i++) {
            for (String thickness : SPELEOTHEM_THICKNESSES) {
                variants.add("facing=" + HORIZONTAL_FACINGS[i] + ",thickness=" + thickness,
                        variant(block(verticalName + "_up_" + thickness), 90, i * 90));
            }
        }
        this.blockStates.put(id(name), blockState(variants));
    }

    // ---------------------------------------------------------------- items

    /** An item drawn as one flat texture. */
    private void addSpriteItem(String name, String texture) {
        this.models.put(id("item/" + name), spriteModel(texture));
        this.items.put(id(name), itemDefinition(item(name)));
    }

    /** One bottle per number of doses drunk from it, picked by custom_model_data (see ShimmerItem). */
    private void addShimmer() {
        for (String name : List.of("shimmer_0", "shimmer_1", "shimmer_2")) {
            this.models.put(id("item/" + name), spriteModel(item(name)));
        }
        this.items.put(id("shimmer"), JsonParser.parseString("""
                {
                  "model": {
                    "type": "minecraft:range_dispatch",
                    "property": "minecraft:custom_model_data",
                    "index": 0,
                    "fallback": { "type": "minecraft:model", "model": "strangerdepths:item/shimmer_0" },
                    "entries": [
                      { "threshold": 1, "model": { "type": "minecraft:model", "model": "strangerdepths:item/shimmer_1" } },
                      { "threshold": 2, "model": { "type": "minecraft:model", "model": "strangerdepths:item/shimmer_2" } }
                    ]
                  }
                }
                """));
    }

    private void addGhostBow() {
        for (String suffix : List.of("", "_pulling_0", "_pulling_1", "_pulling_2")) {
            String name = "ghost_bow" + suffix;
            this.models.put(id("item/" + name), model("minecraft:item/bow", "layer0", item(name)));
        }
        this.items.put(id("ghost_bow"), JsonParser.parseString(BOW_ITEM_TEMPLATE.formatted(item("ghost_bow"))));
    }

    /** Drawn by the strangerdepths:celestine_shield special renderer, in the vanilla shield's poses. */
    private void addCelestineShield() {
        this.items.put(id("celestine_shield"), JsonParser.parseString("""
                {
                  "model": {
                    "type": "minecraft:condition",
                    "property": "minecraft:using_item",
                    "on_false": {"type": "minecraft:special", "base": "minecraft:item/shield", "model": {"type": "strangerdepths:celestine_shield"}},
                    "on_true": {"type": "minecraft:special", "base": "minecraft:item/shield_blocking", "model": {"type": "strangerdepths:celestine_shield"}},
                    "transformation": {"left_rotation": [0, 0, 0, 1], "right_rotation": [0, 0, 0, 1], "scale": [1, -1, -1], "translation": [0, 0, 0]}
                  }
                }"""));
    }

    // ---------------------------------------------------------------- wands and the hammer, drawn bigger in the hands

    private void addBigWand(String name) {
        this.models.put(id("item/" + name), bigHandheldModel(item(name)));
        this.items.put(id(name), itemDefinition(item(name)));
    }

    /** Held like a sword. Others see the fist closed on the blue pixel of its shaft; HammerCharge moves it while it charges. */
    private void addCelestineHammer() {
        this.models.put(id("item/celestine_hammer"), hammerModel(WAND_GRIP));
        this.models.put(id("item/celestine_hammer_charging"), hammerModel(HAMMER_CHARGE_GRIP));
        this.items.put(id("celestine_hammer"), JsonParser.parseString("""
                {
                  "model": {
                    "type": "minecraft:condition",
                    "property": "minecraft:using_item",
                    "on_false": {"type": "minecraft:model", "model": "strangerdepths:item/celestine_hammer"},
                    "on_true": {"type": "minecraft:model", "model": "strangerdepths:item/celestine_hammer_charging"}
                  }
                }"""));
    }

    private static JsonObject hammerModel(Vector3f firstPersonGrip) {
        JsonObject display = new JsonObject();
        addGripPose(display, "thirdperson", 55, new Vector3f(0.0F, -2.0F, 1.0F), 1.275F, HAMMER_GRIP);
        addBigFirstPersonPose(display, firstPersonGrip);
        JsonObject model = model("minecraft:item/handheld", "layer0", item("celestine_hammer"));
        model.add("display", display);
        return model;
    }

    private static void addBigFirstPersonPose(JsonObject display, Vector3f grip) {
        addScaledPose(display, "firstperson", new float[]{0, -90, 25}, new float[]{0, 90, -25}, new float[]{1.13F, 3.2F, 1.13F}, 0.68F, FIRST_PERSON_SCALE, grip);
    }

    /** minecraft:item/handheld with its hand poses scaled up. */
    private static JsonObject bigHandheldModel(String texture) {
        JsonObject display = new JsonObject();
        addScaledPose(display, "thirdperson", new float[]{0, -90, 55}, new float[]{0, 90, -55}, new float[]{0, 4, 0.5F}, 0.85F, THIRD_PERSON_SCALE, WAND_GRIP);
        addBigFirstPersonPose(display, WAND_GRIP);
        JsonObject model = model("minecraft:item/handheld", "layer0", texture);
        model.add("display", display);
        return model;
    }

    /** Right and left hand poses, turned like minecraft:item/handheld, that put the pixel {@code grip} exactly at {@code hand}. */
    private static void addGripPose(JsonObject display, String perspective, float tilt, Vector3f hand, float scale, Vector3f grip) {
        Vector3f fromCentre = new Quaternionf().rotationXYZ(0.0F, (float) Math.toRadians(-90.0F), (float) Math.toRadians(tilt))
                .transform(new Vector3f(grip).mul(scale));
        // the game mirrors the left hand's Y and Z rotation and X translation
        display.add(perspective + "_righthand", pose(new float[]{0, -90, tilt},
                new float[]{hand.x - fromCentre.x, hand.y - fromCentre.y, hand.z - fromCentre.z}, scale));
        display.add(perspective + "_lefthand", pose(new float[]{0, 90, -tilt},
                new float[]{hand.x + fromCentre.x, hand.y - fromCentre.y, hand.z - fromCentre.z}, scale));
    }

    /**
     * Right and left hand poses for one perspective: the parent's pose, {@code factor} times as big. Scaling alone
     * would grow the sprite around its centre and pull it out of the fist, so it is also moved to keep the pixel
     * {@code grip} where it was. For the left hand the game mirrors the Y and Z rotation and the X translation, so
     * the shift is worked out with the mirrored rotation and its X goes back in negated.
     */
    private static void addScaledPose(JsonObject display, String perspective, float[] rightRotation, float[] leftRotation,
                                      float[] translation, float scale, float factor, Vector3f grip) {
        Vector3f right = gripShift(rightRotation[0], rightRotation[1], rightRotation[2], scale, factor, grip);
        Vector3f left = gripShift(leftRotation[0], -leftRotation[1], -leftRotation[2], scale, factor, grip);
        display.add(perspective + "_righthand", pose(rightRotation,
                new float[]{translation[0] + right.x, translation[1] + right.y, translation[2] + right.z}, scale * factor));
        display.add(perspective + "_lefthand", pose(leftRotation,
                new float[]{translation[0] - left.x, translation[1] + left.y, translation[2] + left.z}, scale * factor));
    }

    /** How far the grip moves away from the hand when the sprite grows, in pixels. */
    private static Vector3f gripShift(float x, float y, float z, float scale, float factor, Vector3f grip) {
        Quaternionf rotation = new Quaternionf().rotationXYZ((float) Math.toRadians(x), (float) Math.toRadians(y), (float) Math.toRadians(z));
        Vector3f before = rotation.transform(new Vector3f(grip).mul(scale));
        Vector3f after = rotation.transform(new Vector3f(grip).mul(scale * factor));
        return before.sub(after);
    }

    private static JsonObject pose(float[] rotation, float[] translation, float scale) {
        JsonObject pose = new JsonObject();
        pose.add("rotation", array(rotation));
        pose.add("translation", array(translation));
        pose.add("scale", array(new float[]{scale, scale, scale}));
        return pose;
    }

    private static JsonArray array(float[] values) {
        JsonArray array = new JsonArray();
        for (float value : values) {
            array.add(Math.round(value * 1000.0F) / 1000.0F);
        }
        return array;
    }

    // ---------------------------------------------------------------- JSON building blocks

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID, path);
    }

    /** The name of a block model or block texture, e.g. strangerdepths:block/lepidolite. */
    private static String block(String name) {
        return Constants.MOD_ID + ":block/" + name;
    }

    /** The name of an item model or item texture, e.g. strangerdepths:item/gravitium. */
    private static String item(String name) {
        return Constants.MOD_ID + ":item/" + name;
    }

    /** A model with a parent and textures, given as pairs: slot, texture, slot, texture... */
    private static JsonObject model(String parent, String... textures) {
        JsonObject textureMap = new JsonObject();
        for (int i = 0; i < textures.length; i += 2) {
            textureMap.addProperty(textures[i], textures[i + 1]);
        }
        JsonObject model = new JsonObject();
        model.addProperty("parent", parent);
        model.add("textures", textureMap);
        return model;
    }

    /** Stairs and slabs name their bottom, side and top textures separately. */
    private static JsonObject sidedModel(String parent, String texture) {
        return model(parent, "bottom", texture, "side", texture, "top", texture);
    }

    private static JsonObject spriteModel(String texture) {
        return model("minecraft:item/generated", "layer0", texture);
    }

    /** One entry of a block state: a model turned by x and y degrees. */
    private static JsonObject variant(String model, int x, int y) {
        JsonObject variant = new JsonObject();
        variant.addProperty("model", model);
        if (x != 0) {
            variant.addProperty("x", x);
        }
        if (y != 0) {
            variant.addProperty("y", y);
        }
        return variant;
    }

    private static JsonObject blockState(JsonObject variants) {
        JsonObject blockState = new JsonObject();
        blockState.add("variants", variants);
        return blockState;
    }

    /** A block state that always shows the same model. */
    private static JsonObject singleState(String model) {
        JsonObject variants = new JsonObject();
        variants.add("", variant(model, 0, 0));
        return blockState(variants);
    }

    private static JsonObject itemDefinition(String modelName) {
        JsonObject model = new JsonObject();
        model.addProperty("type", "minecraft:model");
        model.addProperty("model", modelName);
        JsonObject item = new JsonObject();
        item.add("model", model);
        return item;
    }

    @Override
    public String getName() {
        return "Stranger Depths Block States, Models and Item Models";
    }
}
