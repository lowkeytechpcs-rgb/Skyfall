package com.skyfall.fabric;
import com.skyfall.core.CinematicController;
/** Small bridge used by render mixins; null until the client initializer runs. */
public final class SkyfallAccess {
    private SkyfallAccess() {}
    public static CinematicController controller() { return SkyfallClient.controller(); }
}
