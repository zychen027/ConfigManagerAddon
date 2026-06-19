package com.zychen027.configmanager.mixin;

import com.zychen027.configmanager.gui.ExportProfileSelectScreen;
import com.zychen027.configmanager.utils.ProfileIO;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.WidgetScreen;
import meteordevelopment.meteorclient.gui.widgets.containers.WHorizontalList;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.lang.reflect.Field;

/**
 * 在 Profiles Tab 底部追加 Import / Export 按钮。
 * theme 是 WidgetScreen 的 protected 字段，通过反射获取。
 */
@Mixin(targets = "meteordevelopment.meteorclient.gui.tabs.builtin.ProfilesTab$ProfilesScreen", remap = false)
public abstract class ProfilesTabMixin {

    @Inject(method = "initWidgets", at = @At("RETURN"), remap = false)
    private void configManager$onInitWidgetsReturn(CallbackInfo ci) {
        WidgetScreen self = (WidgetScreen) (Object) this;
        GuiTheme theme = getTheme(self);

        self.add(theme.horizontalSeparator()).expandX();

        WHorizontalList l = self.add(theme.horizontalList()).expandX().widget();

        // Import
        WButton importBtn = l.add(theme.button("Import")).expandX().widget();
        importBtn.action = () -> {
            String path;
            try (MemoryStack stack = MemoryStack.stackPush()) {
                PointerBuffer filters = stack.mallocPointer(1);
                filters.put(stack.UTF8("*.nbt"));
                filters.flip();

                path = TinyFileDialogs.tinyfd_openFileDialog(
                        "Import profile",
                        null,
                        filters,
                        "NBT files (*.nbt)",
                        false
                );
            }
            if (path == null) return;
            ProfileIO.importProfile(new File(path));
            self.reload();
        };

        // Export
        WButton exportBtn = l.add(theme.button("Export")).expandX().widget();
        exportBtn.action = () -> MinecraftClient.getInstance().setScreen(
                new ExportProfileSelectScreen(theme)
        );
    }

    private static GuiTheme getTheme(WidgetScreen screen) {
        try {
            Field field = WidgetScreen.class.getDeclaredField("theme");
            field.setAccessible(true);
            return (GuiTheme) field.get(screen);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Failed to access theme field", e);
        }
    }
}
