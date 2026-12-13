package net.dark.spiritum.exaldrenaline;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//this is for a future update, it it not compiled in the jar file.
public class Exaldrenaline implements ModInitializer {
    public static final String MOD_ID = "exaldrenaline";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID.toUpperCase());
    @Override
    public void onInitialize() {
        LOGGER.error(":)");
    }
}
