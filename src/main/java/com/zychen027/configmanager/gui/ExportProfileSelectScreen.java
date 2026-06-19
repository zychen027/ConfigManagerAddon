package com.zychen027.configmanager.gui;

import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.WindowScreen;
import meteordevelopment.meteorclient.gui.widgets.containers.WTable;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import meteordevelopment.meteorclient.systems.profiles.Profile;
import meteordevelopment.meteorclient.systems.profiles.Profiles;
import net.minecraft.client.MinecraftClient;

/**
 * Profile 导出 — 选择要导出的 Profile。
 */
public class ExportProfileSelectScreen extends WindowScreen {

    public ExportProfileSelectScreen(GuiTheme theme) {
        super(theme, "Export Profile");
    }

    @Override
    public void initWidgets() {
        if (Profiles.get().isEmpty()) {
            add(theme.label("No profiles available."));
            return;
        }

        WTable table = add(theme.table()).expandX().minWidth(400).widget();

        for (Profile profile : Profiles.get()) {
            table.add(theme.label(profile.name.get())).expandCellX();

            WButton exportBtn = table.add(theme.button("Export")).widget();
            exportBtn.action = () -> MinecraftClient.getInstance().setScreen(
                    new ExportProfileScreen(theme, profile)
            );

            table.row();
        }
    }
}
