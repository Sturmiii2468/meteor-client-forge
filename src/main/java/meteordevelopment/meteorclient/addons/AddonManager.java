/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.addons;

import meteordevelopment.meteorclient.MeteorClient;

import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;
import java.util.ServiceConfigurationError;

public class AddonManager {
    public static final List<MeteorAddon> ADDONS = new ArrayList<>();

    public static void init() {
        // Meteor pseudo addon
        {
            MeteorClient.ADDON = new MeteorAddon() {
                @Override
                public void onInitialize() {}

                @Override
                public String getPackage() {
                    return "meteordevelopment.meteorclient";
                }

                @Override
                public String getWebsite() {
                    return "https://meteorclient.com";
                }

                @Override
                public GithubRepo getRepo() {
                    return new GithubRepo("MeteorDevelopment", "meteor-client");
                }

                @Override
                public String getCommit() {
                    String commit = System.getProperty("meteor.commit", "");
                    return commit.isEmpty() ? null : commit;
                }
            };

            MeteorClient.ADDON.name = MeteorClient.NAME;
            MeteorClient.ADDON.authors = new String[] {"MineGame159", "squidoodly", "seasnail"};
            MeteorClient.ADDON.color.parse("145,61,226");
        }

        // Initial Forge addon support via Java service providers, not Fabric metadata.
        ADDONS.clear();
        try {
            for (MeteorAddon addon : ServiceLoader.load(MeteorAddon.class)) {
                if (addon.name == null) addon.name = addon.getClass().getSimpleName();
                if (addon.authors == null) addon.authors = new String[0];
                ADDONS.add(addon);
            }
        } catch (ServiceConfigurationError error) {
            MeteorClient.LOG.error("Failed to discover a Meteor addon", error);
        }
    }
}
