package com.cheetmc.module.impl.render;

import com.cheetmc.module.Category;
import com.cheetmc.module.Module;
import org.lwjgl.input.Keyboard;

/**
 * Placeholder : les nametags agrandis nécessitent un hook de rendu plus profond.
 * Le module est prêt pour extension (mixins / ASM).
 */
public class NametagsModule extends Module {

    public NametagsModule() {
        super("Nametags", "Nametags améliorés (à étendre)", Category.RENDER, Keyboard.KEY_NONE);
    }
}
