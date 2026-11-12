package net.trique.chromacore.datagen;

import net.trique.chromacore.Constants;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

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

    private static final String WALL_FAN_TEMPLATE = """
            {
              "variants": {
                "facing=east": { "model": "%1$s", "y": 90 },
                "facing=north": { "model": "%1$s" },
                "facing=south": { "model": "%1$s", "y": 180 },
                "facing=west": { "model": "%1$s", "y": 270 }
              }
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
    private static final String[] SPELEOTHEM_DIRECTIONS = { "up", "down" };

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

    public ModBlockStateProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {

        Map<Identifier, JsonElement> blockStates = new HashMap<>();
        Map<Identifier, JsonElement> models = new HashMap<>();
        Map<Identifier, JsonElement> items = new HashMap<>();

        addSimpleBlock(blockStates, models, items, "lepidolite");
        addSimpleBlock(blockStates, models, items, "polished_lepidolite");
        addSimpleBlock(blockStates, models, items, "chiseled_lepidolite");
        addSimpleBlock(blockStates, models, items, "lepidolite_bricks");

        addStairsSlabWall(blockStates, models, items, "lepidolite", "lepidolite_stairs", "lepidolite_slab", "lepidolite_wall");
        addStairsSlabWall(blockStates, models, items, "polished_lepidolite", "polished_lepidolite_stairs", "polished_lepidolite_slab", "polished_lepidolite_wall");
        addStairsSlabWall(blockStates, models, items, "lepidolite_bricks", "lepidolite_brick_stairs", "lepidolite_brick_slab", "lepidolite_brick_wall");

        addCrossBlock(blockStates, models, items, "shimmerbloom");
        addCrossBlock(blockStates, models, items, "purple_mushroom");
        addCoralFan(blockStates, models, items, "shimmerbloom_fan");
        addCoralWallFan(blockStates, models, "shimmerbloom_wall_fan", "shimmerbloom_fan");
        addShimmerbloomSneezeStates(blockStates);

        addHugeMushroomBlock(blockStates, models, items, "purple_mushroom_block");
        addHugeMushroomBlock(blockStates, models, items, "purple_mushroom_stem");

        addSimpleBlock(blockStates, models, items, "shimmerlight");

        addCrossBlockCustomItemIcon(blockStates, models, items, "shimmering_vines", "shimmering_vines_plant");
        addCrossBlockNoItem(blockStates, models, "shimmering_vines_plant");

        addSimpleBlock(blockStates, models, items, "scorchstone");
        addCrossBlockCustomItemIcon(blockStates, models, items, "scorching_vines", "scorching_vines_plant");
        addCrossBlockNoItem(blockStates, models, "scorching_vines_plant");
        addCrossBlock(blockStates, models, items, "scorching_shrub");
        addEmissiveCrossBlock(blockStates, models, items, "scorching_poppy");

        addSimpleBlock(blockStates, models, items, "celestine_block");
        addPointedCrystal(blockStates, models, items, "celestine_spike");

        addPillarBlock(blockStates, models, items, "gravitium_block");
        addClusterBlock(blockStates, models, items, "gravitium_cluster");
        addClusterBlock(blockStates, models, items, "nyxite_cluster");


        addSimpleItem(models, items, "shimmer_dust");
        addSimpleItem(models, items, "celestine_shard");
        addSimpleItem(models, items, "shimmer");

        addPillarBlock(blockStates, models, items, "nyxite_block");
        addSimpleBlock(blockStates, models, items, "venomyte_block");
        addSimpleBlock(blockStates, models, items, "phoenixtone_block");
        addSimpleBlock(blockStates, models, items, "prismyte_block");
        addSimpleBlock(blockStates, models, items, "yasharium_block");
        addSimpleBlock(blockStates, models, items, "yasharium_ore");
        addSimpleBlock(blockStates, models, items, "deepslate_yasharium_ore");
        addSimpleBlock(blockStates, models, items, "random_gem_vein");
        addSimpleBlock(blockStates, models, items, "deepslate_random_gem_vein");

        addHandheldItem(models, items, "celestine_wand");
        addBowHeldItem(models, items, "celestine_hammer");
        addHandheldItem(models, items, "echo_wand");
        addHandheldItem(models, items, "yasharium_wand");
        addHandheldItem(models, items, "shadowstep_dagger");
        addHandheldItem(models, items, "venomfang_blade");
        addHandheldItem(models, items, "phoenix_wand");
        addHandheldItem(models, items, "thunder_prism");
        addHandheldItem(models, items, "gravity_horn");
        addHandheldItem(models, items, "phoenixfire_staff");
        addSimpleItem(models, items, "nyxite");
        addSimpleItem(models, items, "venomyte");
        addSimpleItem(models, items, "phoenixtone");
        addSimpleItem(models, items, "prismyte");
        addSimpleItem(models, items, "gravitium");
        addSimpleItem(models, items, "yasharium");
        addBowItem(models, items, "ghost_bow");

        PackOutput.PathProvider blockStatePath = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "blockstates");
        PackOutput.PathProvider modelPath = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "models");
        PackOutput.PathProvider itemPath = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "items");

        return CompletableFuture.allOf(
                DataProvider.saveAll(cache, element -> element, blockStatePath::json, blockStates),
                DataProvider.saveAll(cache, element -> element, modelPath::json, models),
                DataProvider.saveAll(cache, element -> element, itemPath::json, items)
        );
    }

    private void addSimpleBlock(Map<Identifier, JsonElement> blockStates, Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name) {

        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        String textureRef = Constants.MOD_ID + ":block/" + name;

        JsonObject blockState = new JsonObject();
        JsonObject variant = new JsonObject();
        JsonObject variantEntry = new JsonObject();
        variantEntry.addProperty("model", textureRef);
        variant.add("", variantEntry);
        blockState.add("variants", variant);
        blockStates.put(id, blockState);

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cube_all");
        JsonObject textures = new JsonObject();
        textures.addProperty("all", textureRef);
        model.add("textures", textures);
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + name), model);

        items.put(id, itemDefinition(textureRef));
    }

    private void addStairsSlabWall(Map<Identifier, JsonElement> blockStates, Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String baseName, String stairsName, String slabName, String wallName) {

        String textureRef = Constants.MOD_ID + ":block/" + baseName;

        String stairsModelId = Constants.MOD_ID + ":block/" + stairsName;
        blockStates.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, stairsName), JsonParser.parseString(STAIRS_TEMPLATE.formatted(stairsModelId)));
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + stairsName), stairsModel("minecraft:block/stairs", textureRef));
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + stairsName + "_inner"), stairsModel("minecraft:block/inner_stairs", textureRef));
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + stairsName + "_outer"), stairsModel("minecraft:block/outer_stairs", textureRef));
        items.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, stairsName), itemDefinition(stairsModelId));

        String slabModelId = Constants.MOD_ID + ":block/" + slabName;
        blockStates.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, slabName), JsonParser.parseString(SLAB_TEMPLATE.formatted(slabModelId, textureRef)));
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + slabName), stairsModel("minecraft:block/slab", textureRef));
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + slabName + "_top"), stairsModel("minecraft:block/slab_top", textureRef));
        items.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, slabName), itemDefinition(slabModelId));

        String wallModelId = Constants.MOD_ID + ":block/" + wallName;
        blockStates.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, wallName), JsonParser.parseString(WALL_TEMPLATE.formatted(wallModelId)));
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + wallName + "_post"), wallModel("minecraft:block/template_wall_post", textureRef));
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + wallName + "_side"), wallModel("minecraft:block/template_wall_side", textureRef));
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + wallName + "_side_tall"), wallModel("minecraft:block/template_wall_side_tall", textureRef));
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + wallName + "_inventory"), wallModel("minecraft:block/wall_inventory", textureRef));
        items.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, wallName), itemDefinition(wallModelId + "_inventory"));
    }

    private void addCrossBlock(Map<Identifier, JsonElement> blockStates, Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name) {

        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        String textureRef = Constants.MOD_ID + ":block/" + name;
        String blockModelId = Constants.MOD_ID + ":block/" + name;
        String itemModelId = Constants.MOD_ID + ":item/" + name;

        JsonObject blockState = new JsonObject();
        JsonObject variant = new JsonObject();
        JsonObject variantEntry = new JsonObject();
        variantEntry.addProperty("model", blockModelId);
        variant.add("", variantEntry);
        blockState.add("variants", variant);
        blockStates.put(id, blockState);

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cross");
        JsonObject textures = new JsonObject();
        textures.addProperty("cross", textureRef);
        model.add("textures", textures);
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + name), model);

        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "item/" + name), itemSpriteModel(textureRef));
        items.put(id, itemDefinition(itemModelId));
    }

    private void addCrossBlockCustomItemIcon(Map<Identifier, JsonElement> blockStates, Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name, String itemIconTextureName) {

        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        String textureRef = Constants.MOD_ID + ":block/" + name;
        String blockModelId = Constants.MOD_ID + ":block/" + name;
        String itemModelId = Constants.MOD_ID + ":item/" + name;
        String itemIconTextureRef = Constants.MOD_ID + ":block/" + itemIconTextureName;

        JsonObject blockState = new JsonObject();
        JsonObject variant = new JsonObject();
        JsonObject variantEntry = new JsonObject();
        variantEntry.addProperty("model", blockModelId);
        variant.add("", variantEntry);
        blockState.add("variants", variant);
        blockStates.put(id, blockState);

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cross");
        JsonObject textures = new JsonObject();
        textures.addProperty("cross", textureRef);
        model.add("textures", textures);
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + name), model);

        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "item/" + name), itemSpriteModel(itemIconTextureRef));
        items.put(id, itemDefinition(itemModelId));
    }

    /** Cross plant with a glowing overlay: block/NAME plus block/NAME_emissive at full brightness. */
    private void addEmissiveCrossBlock(Map<Identifier, JsonElement> blockStates, Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name) {

        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        String textureRef = Constants.MOD_ID + ":block/" + name;
        String blockModelId = Constants.MOD_ID + ":block/" + name;
        String itemModelId = Constants.MOD_ID + ":item/" + name;

        JsonObject blockState = new JsonObject();
        JsonObject variant = new JsonObject();
        JsonObject variantEntry = new JsonObject();
        variantEntry.addProperty("model", blockModelId);
        variant.add("", variantEntry);
        blockState.add("variants", variant);
        blockStates.put(id, blockState);

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cross_emissive");
        JsonObject textures = new JsonObject();
        textures.addProperty("cross", textureRef);
        textures.addProperty("cross_emissive", textureRef + "_emissive");
        model.add("textures", textures);
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + name), model);

        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "item/" + name), itemSpriteModel(textureRef));
        items.put(id, itemDefinition(itemModelId));
    }

    private void addCrossBlockNoItem(Map<Identifier, JsonElement> blockStates, Map<Identifier, JsonElement> models, String name) {

        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        String textureRef = Constants.MOD_ID + ":block/" + name;
        String blockModelId = Constants.MOD_ID + ":block/" + name;

        JsonObject blockState = new JsonObject();
        JsonObject variant = new JsonObject();
        JsonObject variantEntry = new JsonObject();
        variantEntry.addProperty("model", blockModelId);
        variant.add("", variantEntry);
        blockState.add("variants", variant);
        blockStates.put(id, blockState);

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cross");
        JsonObject textures = new JsonObject();
        textures.addProperty("cross", textureRef);
        model.add("textures", textures);
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + name), model);
    }

    /** Axis-rotated column: block/NAME on the sides, block/NAME_top on both ends. */
    private void addPillarBlock(Map<Identifier, JsonElement> blockStates, Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name) {

        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        String blockModelId = Constants.MOD_ID + ":block/" + name;
        String horizontalModelId = blockModelId + "_horizontal";

        JsonObject variants = new JsonObject();
        JsonObject y = new JsonObject();
        y.addProperty("model", blockModelId);
        variants.add("axis=y", y);
        JsonObject z = new JsonObject();
        z.addProperty("model", horizontalModelId);
        z.addProperty("x", 90);
        variants.add("axis=z", z);
        JsonObject x = new JsonObject();
        x.addProperty("model", horizontalModelId);
        x.addProperty("x", 90);
        x.addProperty("y", 90);
        variants.add("axis=x", x);
        JsonObject blockState = new JsonObject();
        blockState.add("variants", variants);
        blockStates.put(id, blockState);

        for (String[] parent : new String[][]{{"", "minecraft:block/cube_column"}, {"_horizontal", "minecraft:block/cube_column_horizontal"}}) {
            JsonObject model = new JsonObject();
            model.addProperty("parent", parent[1]);
            JsonObject textures = new JsonObject();
            textures.addProperty("end", blockModelId + "_top");
            textures.addProperty("side", blockModelId);
            model.add("textures", textures);
            models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + name + parent[0]), model);
        }

        items.put(id, itemDefinition(blockModelId));
    }

    private void addClusterBlock(Map<Identifier, JsonElement> blockStates, Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name) {

        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        String textureRef = Constants.MOD_ID + ":block/" + name;
        String blockModelId = Constants.MOD_ID + ":block/" + name;
        String itemModelId = Constants.MOD_ID + ":item/" + name;

        blockStates.put(id, JsonParser.parseString(CLUSTER_TEMPLATE.formatted(blockModelId)));

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/cross");
        JsonObject textures = new JsonObject();
        textures.addProperty("cross", textureRef);
        model.add("textures", textures);
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + name), model);

        // same item model as vanilla's amethyst_cluster, including its head offset
        JsonObject itemModel = itemSpriteModel(textureRef);
        JsonObject headTranslation = new JsonObject();
        headTranslation.add("translation", JsonParser.parseString("[0, 14, -5]"));
        JsonObject display = new JsonObject();
        display.add("head", headTranslation);
        itemModel.add("display", display);
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "item/" + name), itemModel);
        items.put(id, itemDefinition(itemModelId));
    }

    private void addCoralFan(Map<Identifier, JsonElement> blockStates, Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name) {

        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        String textureRef = Constants.MOD_ID + ":block/" + name;
        String blockModelId = Constants.MOD_ID + ":block/" + name;
        String itemModelId = Constants.MOD_ID + ":item/" + name;

        JsonObject blockState = new JsonObject();
        JsonObject variant = new JsonObject();
        JsonObject variantEntry = new JsonObject();
        variantEntry.addProperty("model", blockModelId);
        variant.add("", variantEntry);
        blockState.add("variants", variant);
        blockStates.put(id, blockState);

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/coral_fan");
        JsonObject textures = new JsonObject();
        textures.addProperty("fan", textureRef);
        model.add("textures", textures);
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + name), model);

        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "item/" + name), itemSpriteModel(textureRef));
        items.put(id, itemDefinition(itemModelId));
    }

    private void addCoralWallFan(Map<Identifier, JsonElement> blockStates, Map<Identifier, JsonElement> models, String name, String fanTextureName) {

        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        String textureRef = Constants.MOD_ID + ":block/" + fanTextureName;
        String blockModelId = Constants.MOD_ID + ":block/" + name;

        blockStates.put(id, JsonParser.parseString(WALL_FAN_TEMPLATE.formatted(blockModelId)));

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/coral_wall_fan");
        JsonObject textures = new JsonObject();
        textures.addProperty("fan", textureRef);
        model.add("textures", textures);
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + name), model);
    }

    /**
     * Shimmerblooms flash while sneezing: sneezing=true points at the hand-written emissive models
     * (assets/chromacore/models/block/*_sneeze.json). Replaces the plain states written above.
     */
    private void addShimmerbloomSneezeStates(Map<Identifier, JsonElement> blockStates) {
        for (String name : new String[]{"shimmerbloom", "shimmerbloom_fan"}) {
            JsonObject variants = new JsonObject();
            JsonObject idle = new JsonObject();
            idle.addProperty("model", Constants.MOD_ID + ":block/" + name);
            JsonObject sneezing = new JsonObject();
            sneezing.addProperty("model", Constants.MOD_ID + ":block/" + name + "_sneeze");
            variants.add("sneezing=false", idle);
            variants.add("sneezing=true", sneezing);
            JsonObject blockState = new JsonObject();
            blockState.add("variants", variants);
            blockStates.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, name), blockState);
        }

        JsonObject variants = new JsonObject();
        String[] facings = {"east", "north", "south", "west"};
        int[] rotations = {90, 0, 180, 270};
        for (int i = 0; i < facings.length; i++) {
            for (boolean sneezing : new boolean[]{false, true}) {
                JsonObject entry = new JsonObject();
                entry.addProperty("model", Constants.MOD_ID + ":block/shimmerbloom_wall_fan" + (sneezing ? "_sneeze" : ""));
                if (rotations[i] != 0) {
                    entry.addProperty("y", rotations[i]);
                }
                variants.add("facing=" + facings[i] + ",sneezing=" + sneezing, entry);
            }
        }
        JsonObject blockState = new JsonObject();
        blockState.add("variants", variants);
        blockStates.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "shimmerbloom_wall_fan"), blockState);
    }

    private void addHugeMushroomBlock(Map<Identifier, JsonElement> blockStates, Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name) {

        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        String textureRef = Constants.MOD_ID + ":block/" + name;
        String blockModelId = Constants.MOD_ID + ":block/" + name;
        String inventoryModelId = Constants.MOD_ID + ":block/" + name + "_inventory";

        blockStates.put(id, JsonParser.parseString(HUGE_MUSHROOM_TEMPLATE.formatted(blockModelId)));

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:block/template_single_face");
        JsonObject textures = new JsonObject();
        textures.addProperty("texture", textureRef);
        model.add("textures", textures);
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + name), model);

        JsonObject inventoryModel = new JsonObject();
        inventoryModel.addProperty("parent", "minecraft:block/cube_all");
        JsonObject inventoryTextures = new JsonObject();
        inventoryTextures.addProperty("all", textureRef);
        inventoryModel.add("textures", inventoryTextures);
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + name + "_inventory"), inventoryModel);

        items.put(id, itemDefinition(inventoryModelId));
    }

    private void addPointedCrystal(Map<Identifier, JsonElement> blockStates, Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name) {

        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        String templateModelId = Constants.MOD_ID + ":block/" + name + "_template";
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + name + "_template"), JsonParser.parseString(POINTED_CRYSTAL_TEMPLATE));

        JsonObject variants = new JsonObject();

        for (String direction : SPELEOTHEM_DIRECTIONS) {
            for (String thickness : SPELEOTHEM_THICKNESSES) {

                String suffix = direction + "_" + thickness;
                String textureRef = Constants.MOD_ID + ":block/" + name + "_" + suffix;
                String modelId = Constants.MOD_ID + ":block/" + name + "_" + suffix;

                JsonObject model = new JsonObject();
                model.addProperty("parent", templateModelId);
                JsonObject textures = new JsonObject();
                textures.addProperty("cross", textureRef);
                model.add("textures", textures);
                models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "block/" + name + "_" + suffix), model);

                JsonObject variantEntry = new JsonObject();
                variantEntry.addProperty("model", modelId);
                variants.add("thickness=" + thickness + ",vertical_direction=" + direction, variantEntry);
            }
        }

        JsonObject blockState = new JsonObject();
        blockState.add("variants", variants);
        blockStates.put(id, blockState);

        String itemModelId = Constants.MOD_ID + ":item/" + name;
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "item/" + name), itemSpriteModel(Constants.MOD_ID + ":block/" + name + "_down_tip"));
        items.put(id, itemDefinition(itemModelId));
    }

    private void addSimpleItem(Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name) {

        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        String textureRef = Constants.MOD_ID + ":item/" + name;
        String itemModelId = Constants.MOD_ID + ":item/" + name;

        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "item/" + name), itemSpriteModel(textureRef));
        items.put(id, itemDefinition(itemModelId));
    }

    private void addHandheldItem(Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name) {
        addItemWithParent(models, items, name, "minecraft:item/handheld");
    }

    /** Single-texture item held exactly like a vanilla bow (inherits the bow model's display transforms). */
    private void addBowHeldItem(Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name) {
        addItemWithParent(models, items, name, "minecraft:item/bow");
    }

    private void addItemWithParent(Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name, String parent) {

        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        String itemModelId = Constants.MOD_ID + ":item/" + name;

        JsonObject model = new JsonObject();
        model.addProperty("parent", parent);
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", Constants.MOD_ID + ":item/" + name);
        model.add("textures", textures);
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "item/" + name), model);
        items.put(id, itemDefinition(itemModelId));
    }

    private void addBowItem(Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name) {

        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        String itemModelId = Constants.MOD_ID + ":item/" + name;

        for (String suffix : new String[] { "", "_pulling_0", "_pulling_1", "_pulling_2" }) {
            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:item/bow");
            JsonObject textures = new JsonObject();
            textures.addProperty("layer0", Constants.MOD_ID + ":item/" + name + suffix);
            model.add("textures", textures);
            models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "item/" + name + suffix), model);
        }

        items.put(id, JsonParser.parseString(BOW_ITEM_TEMPLATE.formatted(itemModelId)));
    }

    private JsonObject itemSpriteModel(String textureRef) {

        JsonObject model = new JsonObject();
        model.addProperty("parent", "minecraft:item/generated");
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", textureRef);
        model.add("textures", textures);
        return model;
    }

    private JsonObject stairsModel(String parent, String textureRef) {

        JsonObject model = new JsonObject();
        model.addProperty("parent", parent);
        JsonObject textures = new JsonObject();
        textures.addProperty("bottom", textureRef);
        textures.addProperty("side", textureRef);
        textures.addProperty("top", textureRef);
        model.add("textures", textures);
        return model;
    }

    private JsonObject wallModel(String parent, String textureRef) {

        JsonObject model = new JsonObject();
        model.addProperty("parent", parent);
        JsonObject textures = new JsonObject();
        textures.addProperty("wall", textureRef);
        model.add("textures", textures);
        return model;
    }

    private JsonObject itemDefinition(String modelRef) {

        JsonObject item = new JsonObject();
        JsonObject model = new JsonObject();
        model.addProperty("type", "minecraft:model");
        model.addProperty("model", modelRef);
        item.add("model", model);
        return item;
    }

    @Override
    public String getName() {
        return "Chromacore Block States, Models and Item Models";
    }
}
