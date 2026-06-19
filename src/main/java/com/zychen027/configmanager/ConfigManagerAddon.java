package com.zychen027.configmanager;

import meteordevelopment.meteorclient.addons.MeteorAddon;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConfigManagerAddon extends MeteorAddon {
    public static final Logger LOG = LoggerFactory.getLogger("Config Manager");
    public static final String MOD_ID = "config-manager";

    @Override
    public void onInitialize() {
        LOG.info("Initializing Config Manager");
    }

    @Override
    public String getPackage() {
        return "com.zychen027.configmanager";
    }
}
