package net.trique.strangerdepths.platform;

import java.util.ServiceLoader;
import net.trique.strangerdepths.Constants;
import net.trique.strangerdepths.platform.services.IRegistryHelper;

/** Finds the code that each loader has to do in its own way. */
public class Services {

    public static final IRegistryHelper REGISTRY = load(IRegistryHelper.class);

    public static <T> T load(Class<T> clazz) {

        final T loadedService = ServiceLoader.load(clazz, Services.class.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
        Constants.LOG.debug("Loaded {} for service {}", loadedService, clazz);
        return loadedService;
    }
}