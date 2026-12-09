package net.trique.chromacore.datagen;

import net.trique.chromacore.Constants;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;
import org.joml.Vector3f;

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

        addCrossBlockCustomItemIcon(blockStates, models, items, "gleaming_vines", "gleaming_vines_plant");
        addCrossBlockNoItem(blockStates, models, "gleaming_vines_plant");

        addSimpleBlock(blockStates, models, items, "scorchstone");
        addCrossBlockCustomItemIcon(blockStates, models, items, "scorching_vines", "scorching_vines_plant");
        addCrossBlockNoItem(blockStates, models, "scorching_vines_plant");
        addCrossBlock(blockStates, models, items, "scorching_shrub");
        addEmissiveCrossBlock(blockStates, models, items, "scorching_poppy");

        addSimpleBlock(blockStates, models, items, "celestine_block");
        addPointedCrystal(blockStates, models, items, "celestine_spike");
        addWallPointedCrystal(blockStates, "wall_celestine_spike", "celestine_spike");

        addClusterBlock(blockStates, models, items, "gravitium_cluster");


        addSimpleItem(models, items, "shimmer_dust");
        addSimpleItem(models, items, "shimmer_capsule");
        addSimpleItem(models, items, "celestine_shard");
        addSimpleItem(models, items, "shimmer_0");
        addSimpleItem(models, items, "shimmer_1");
        addSimpleItem(models, items, "shimmer_2");
        items.remove(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "shimmer_0"));
        items.remove(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "shimmer_1"));
        items.remove(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "shimmer_2"));
        items.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "shimmer"), JsonParser.parseString("""
                {"model":{"type":"minecraft:range_dispatch","property":"minecraft:custom_model_data","index":0,
                "fallback":{"type":"minecraft:model","model":"chromacore:item/shimmer_0"},
                "entries":[{"threshold":1,"model":{"type":"minecraft:model","model":"chromacore:item/shimmer_1"}},
                {"threshold":2,"model":{"type":"minecraft:model","model":"chromacore:item/shimmer_2"}}]}}
                """));

        addPillarBlock(blockStates, models, items, "gravitium_block");
        addSimpleBlock(blockStates, models, items, "phoenixtone_block");
        addSimpleBlock(blockStates, models, items, "phoenixtone_ore");
        addSimpleBlock(blockStates, models, items, "yasharium_block");
        addSimpleBlock(blockStates, models, items, "yasharium_ore");
        addSimpleBlock(blockStates, models, items, "yasharite");

        addBigHeldItem(models, items, "celestine_wand", false);
        addCelestineHammer(models, items);
        // held by the blue gem in the middle of the sprite, not by a handle
        addBigHeldModel(models, "concept_weapon", "concept_weapon", false, CONCEPT_WEAPON_GRIP);
        items.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "concept_weapon"), itemDefinition(Constants.MOD_ID + ":item/concept_weapon"));
        addCelestineShield(items);
        addBigHeldItem(models, items, "yasharium_wand", false);
        addHandheldItem(models, items, "shadowstep_dagger");
        addBigHeldItem(models, items, "phoenix_wand", false);
        addSimpleItem(models, items, "gravitium");
        addSimpleItem(models, items, "yashar_visor");
        addSimpleItem(models, items, "phoenixtone");
        addSimpleItem(models, items, "yasharium");
        addSimpleItem(models, items, "yasharium_lichen");
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "item/yasharium_lichen"),
                JsonParser.parseString("{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"chromacore:block/yasharium_lichen\"}}"));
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

    /**
     * Sideways pointed crystal: the vertical crystal's "up" models turned on their side, tip pointing along
     * {@code facing} (x 90 turns up into north, y then swings it round).
     */
    private void addWallPointedCrystal(Map<Identifier, JsonElement> blockStates, String name, String verticalName) {
        JsonObject variants = new JsonObject();
        String[] facings = {"north", "east", "south", "west"};
        for (int i = 0; i < facings.length; i++) {
            for (String thickness : SPELEOTHEM_THICKNESSES) {
                JsonObject variant = new JsonObject();
                variant.addProperty("model", Constants.MOD_ID + ":block/" + verticalName + "_up_" + thickness);
                variant.addProperty("x", 90);
                if (i > 0) {
                    variant.addProperty("y", i * 90);
                }
                variants.add("facing=" + facings[i] + ",thickness=" + thickness, variant);
            }
        }
        JsonObject blockState = new JsonObject();
        blockState.add("variants", variants);
        blockStates.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, name), blockState);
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

    // ---------------------------------------------------------------- big held items (wands, staff, hammer)

    /** How much bigger wands and the hammer look in other players' hands (third person) and in your own (first person). */
    private static final float THIRD_PERSON_SCALE = 1.5F;
    private static final float FIRST_PERSON_SCALE = 1.25F;
    /** The pixel the hand closes on, from the texture centre (x right, y up): low on the shaft of the diagonal sprites. */
    private static final Vector3f WAND_GRIP = new Vector3f(-5.0F, -5.0F, 0.0F);
    private static final Vector3f HAMMER_GRIP = new Vector3f(-3.0F, -3.0F, 0.0F);
    /** The Concept Weapon's blue pixel, (7, 8) on the texture. */
    private static final Vector3f CONCEPT_WEAPON_GRIP = new Vector3f(-0.5F, -0.5F, 0.0F);

    /**
     * A handheld (or bow-held) item drawn bigger in the hands. The parent's hand poses are scaled up and moved so
     * the grip stays in the fist instead of the whole sprite growing around its centre; ground, GUI and frame
     * poses stay the parent's.
     */
    private void addBigHeldItem(Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items, String name, boolean bowHeld) {
        addBigHeldModel(models, name, name, bowHeld);
        items.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, name), itemDefinition(Constants.MOD_ID + ":item/" + name));
    }

    /**
     * Celestine Hammer: held like a sword or any other handheld tool (it is also a melee weapon), and like a
     * drawn bow only while right click is held to charge an orb.
     */
    private void addCelestineHammer(Map<Identifier, JsonElement> models, Map<Identifier, JsonElement> items) {
        addBigHeldModel(models, "celestine_hammer", "celestine_hammer", false);
        addBigHeldModel(models, "celestine_hammer_pulling", "celestine_hammer", true);
        items.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "celestine_hammer"), JsonParser.parseString("""
                {
                  "model": {
                    "type": "minecraft:condition",
                    "property": "minecraft:using_item",
                    "on_false": {"type": "minecraft:model", "model": "chromacore:item/celestine_hammer"},
                    "on_true": {"type": "minecraft:model", "model": "chromacore:item/celestine_hammer_pulling"}
                  }
                }"""));
    }

    /**
     * Model {@code item/<model>} of a handheld (or bow-held) item drawn bigger in the hands. The parent's hand poses
     * are scaled up and moved so the grip stays in the fist instead of the whole sprite growing around its centre;
     * ground, GUI and frame poses stay the parent's.
     */
    private void addBigHeldModel(Map<Identifier, JsonElement> models, String model, String texture, boolean bowHeld) {
        addBigHeldModel(models, model, texture, bowHeld, bowHeld ? HAMMER_GRIP : WAND_GRIP);
    }

    /**
     * As above, with the hand closing on {@code grip} (a pixel from the texture centre) instead: the sprite is moved
     * so that pixel lands where the parent model puts the hand (on its handle, {@link #WAND_GRIP} / {@link #HAMMER_GRIP}).
     */
    private void addBigHeldModel(Map<Identifier, JsonElement> models, String model, String texture, boolean bowHeld, Vector3f grip) {
        JsonObject json = new JsonObject();
        json.addProperty("parent", bowHeld ? "minecraft:item/bow" : "minecraft:item/handheld");
        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", Constants.MOD_ID + ":item/" + texture);
        json.add("textures", textures);
        Vector3f hand = bowHeld ? HAMMER_GRIP : WAND_GRIP;
        JsonObject display = new JsonObject();
        if (bowHeld) {
            // minecraft:item/bow
            addScaledPose(display, "thirdperson", new float[]{-80, 260, -40}, new float[]{-80, -280, 40}, new float[]{-1, -2, 2.5F}, 0.9F, THIRD_PERSON_SCALE, hand, grip);
        } else {
            // minecraft:item/handheld
            addScaledPose(display, "thirdperson", new float[]{0, -90, 55}, new float[]{0, 90, -55}, new float[]{0, 4, 0.5F}, 0.85F, THIRD_PERSON_SCALE, hand, grip);
        }
        addScaledPose(display, "firstperson", new float[]{0, -90, 25}, new float[]{0, 90, -25}, new float[]{1.13F, 3.2F, 1.13F}, 0.68F, FIRST_PERSON_SCALE, hand, grip);
        json.add("display", display);
        models.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "item/" + model), json);
    }

    /**
     * Right and left hand poses for one perspective. The parent pose puts the hand on sprite pixel {@code hand}; scaled
     * by {@code factor}, pixel {@code grip} should sit there instead. A sprite point p ends up at T + R(scale * p), so
     * the translation becomes T + R(scale * hand) - R(scale * factor * grip) (with grip = hand this only undoes the
     * drift of scaling around the centre). For the left hand the game negates the entry's Y/Z rotation and X
     * translation before applying it, so the shift is worked out with that final rotation and its X goes back in negated.
     */
    private static void addScaledPose(JsonObject display, String perspective, float[] rightRot, float[] leftRot,
                                      float[] translation, float scale, float factor, Vector3f hand, Vector3f grip) {
        Vector3f right = gripShift(rightRot[0], rightRot[1], rightRot[2], scale, factor, hand, grip);
        Vector3f left = gripShift(leftRot[0], -leftRot[1], -leftRot[2], scale, factor, hand, grip);
        display.add(perspective + "_righthand", pose(rightRot,
                new float[]{translation[0] + right.x, translation[1] + right.y, translation[2] + right.z}, scale * factor));
        display.add(perspective + "_lefthand", pose(leftRot,
                new float[]{translation[0] - left.x, translation[1] + left.y, translation[2] + left.z}, scale * factor));
    }

    /** R(scale * hand) - R(scale * factor * grip), in pixels, for the rotation (rx, ry, rz). */
    private static Vector3f gripShift(float rx, float ry, float rz, float scale, float factor, Vector3f hand, Vector3f grip) {
        Quaternionf rotation = new Quaternionf().rotationXYZ((float) Math.toRadians(rx), (float) Math.toRadians(ry),
                (float) Math.toRadians(rz));
        Vector3f from = rotation.transform(new Vector3f(hand).mul(scale));
        Vector3f to = rotation.transform(new Vector3f(grip).mul(scale * factor));
        return from.sub(to);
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
        for (float v : values) {
            array.add(Math.round(v * 1000.0F) / 1000.0F);
        }
        return array;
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

    /** Drawn by the chromacore:celestine_shield special renderer, in the vanilla shield's poses. */
    private void addCelestineShield(Map<Identifier, JsonElement> items) {
        items.put(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "celestine_shield"), JsonParser.parseString("""
                {
                  "model": {
                    "type": "minecraft:condition",
                    "property": "minecraft:using_item",
                    "on_false": {"type": "minecraft:special", "base": "minecraft:item/shield", "model": {"type": "chromacore:celestine_shield"}},
                    "on_true": {"type": "minecraft:special", "base": "minecraft:item/shield_blocking", "model": {"type": "chromacore:celestine_shield"}},
                    "transformation": {"left_rotation": [0, 0, 0, 1], "right_rotation": [0, 0, 0, 1], "scale": [1, -1, -1], "translation": [0, 0, 0]}
                  }
                }"""));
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
