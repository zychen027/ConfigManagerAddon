package com.zychen027.configmanager.gui;

import com.zychen027.configmanager.utils.ProfileIO;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.WindowScreen;
import meteordevelopment.meteorclient.gui.widgets.containers.WHorizontalList;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.gui.widgets.pressable.WCheckbox;
import meteordevelopment.meteorclient.systems.profiles.Profile;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.io.File;

/**
 * Profile 导出 — 选择导出内容并保存。
 * 使用 PointerBuffer 文件过滤器（和原 commit 一致）。
 */
public class ExportProfileScreen extends WindowScreen {

    private final Profile profile;

    private WCheckbox hudCheckbox;
    private WCheckbox modulesCheckbox;

    public ExportProfileScreen(GuiTheme theme, Profile profile) {
        super(theme, "Export: " + profile.name.get());
        this.profile = profile;
    }

    @Override
    public void initWidgets() {
        add(theme.label("Select what to export:")).expandX();
        add(theme.horizontalSeparator()).expandX();

        hudCheckbox = addBool("HUD", profile.hud.get());
        modulesCheckbox = addBool("Modules", profile.modules.get());

        add(theme.horizontalSeparator()).expandX();

        WButton exportBtn = add(theme.button("Export profile")).expandX().widget();
        exportBtn.action = () -> {
            String defaultName = profile.name.get().replaceAll("[^a-zA-Z0-9._-]", "_") + ".nbt";
            String path;
            try (MemoryStack stack = MemoryStack.stackPush()) {
                PointerBuffer filters = stack.mallocPointer(1);
                filters.put(stack.UTF8("*.nbt"));
                filters.flip();

                path = TinyFileDialogs.tinyfd_saveFileDialog(
                        "Export profile",
                        defaultName,
                        filters,
                        "NBT files (*.nbt)"
                );
            }
            if (path == null) return;

            ProfileIO.exportProfile(
                    profile,
                    hudCheckbox.checked,
                    false,
                    modulesCheckbox.checked,
                    false,
                    new File(path)
            );
            MinecraftClient.getInstance().setScreen(null);
        };
    }

    private WCheckbox addBool(String label, boolean defaultValue) {
        WHorizontalList list = add(theme.horizontalList()).widget();
        WCheckbox checkbox = list.add(theme.checkbox(defaultValue)).widget();
        list.add(theme.label(label));
        return checkbox;
    }
}
