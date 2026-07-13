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

        addHugeMushroomBlock(blockStates, models, items, "purple_mushroom_block");
        addHugeMushroomBlock(blockStates, models, items, "purple_mushroom_stem");

        addSimpleBlock(blockStates, models, items, "shimmerlight");

        addCrossBlockCustomItemIcon(blockStates, models, items, "shimmering_vines", "shimmering_vines_plant");
        addCrossBlockNoItem(blockStates, models, "shimmering_vines_plant");

        addSimpleBlock(blockStates, models, items, "celestine_block");
        addPointedCrystal(blockStates, models, items, "celestine_spike");

        addSimpleBlock(blockStates, models, items, "amber_block");
        addClusterBlock(blockStates, models, items, "amber_cluster");

        addSimpleItem(models, items, "shimmer_dust");
        addSimpleItem(models, items, "celestine_shard");
        addSimpleItem(models, items, "shimmer");
        addSimpleItem(models, items, "amber_shard");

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

        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "item/" + name), itemSpriteModel(textureRef));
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
