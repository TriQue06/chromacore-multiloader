package net.trique.strangerdepths;

import terrablender.api.TerraBlenderApi;

public class StrangerDepthsTerraBlender implements TerraBlenderApi {

    @Override
    public void onTerraBlenderInitialized() {
        StrangerDepthsCommon.registerTerraBlenderRegions();
    }
}
