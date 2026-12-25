package net.trique.chromacore;

import terrablender.api.TerraBlenderApi;

public class ChromacoreTerraBlender implements TerraBlenderApi {

    @Override
    public void onTerraBlenderInitialized() {
        ChromacoreCommon.registerTerraBlenderRegions();
    }
}
