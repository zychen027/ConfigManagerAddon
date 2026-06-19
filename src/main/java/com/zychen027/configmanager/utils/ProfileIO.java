package com.zychen027.configmanager.utils;

import com.zychen027.configmanager.mixin.ProfileAccessor;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.systems.profiles.Profile;
import meteordevelopment.meteorclient.systems.profiles.Profiles;
import meteordevelopment.meteorclient.utils.render.prompts.OkPrompt;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;

import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Profile 导入/导出工具类。
 * 完全移植自 Meteor commit 7b961058。
 */
public class ProfileIO {

    /**
     * 导入 Profile。
     */
    public static boolean importProfile(File profileFile) {
        try {
            NbtCompound nbt = NbtIo.read(profileFile.toPath());
            if (nbt == null) {
                showError("Failure importing profile", "Failed to read NBT file.");
                return false;
            }

            //? if >=1.21.5 {
            String name = nbt.contains("name") ? nbt.getString("name").orElse(profileFile.getName().replace(".nbt", "")) : profileFile.getName().replace(".nbt", "");
            //?} else {
            /*String name = nbt.contains("name") ? nbt.getString("name") : profileFile.getName().replace(".nbt", "");
            *///?}

            Profile p = new Profile();
            p.name.set(name);

            File folder = getFile(p);
            if (!folder.exists() && !folder.mkdirs()) {
                showError("Failure importing profile", "Failed to create profile directory.");
                return false;
            }

            nbt.remove("name");

            boolean add = false;
            for (String key : nbt.getKeys()) {
                NbtElement element = nbt.get(key);
                if (element == null) continue;

                if (key.equals("hud.nbt")) { p.hud.set(add = true); }
                else if (key.equals("macros.nbt")) { p.macros.set(add = true); }
                else if (key.equals("modules.nbt")) { p.modules.set(add = true); }
                else if (key.endsWith(".nbt")) { p.waypoints.set(add = true); }

                // 使用 NbtIo.write(NbtElement, DataOutput) 写出，和原 commit 完全一致
                NbtIo.write(element, new DataOutputStream(new FileOutputStream(new File(folder, key))));
            }

            if (add) Profiles.get().add(p);

            return true;

        } catch (IOException e) {
            MeteorClient.LOG.error("Error deserialising profile from file {}", profileFile.getName(), e);
            showError("Failure importing profile", "There was an error deserialising or importing the profile.", "Error: " + e.getMessage());
            return false;
        }
    }

    /**
     * 导出 Profile。
     * 通过 TinyFileDialogs 选择保存路径，然后序列化。
     */
    public static void exportProfile(Profile profile, boolean hud, boolean macros, boolean modules, boolean waypoints, File outputFile) {
        try {
            NbtCompound nbt = new NbtCompound();

            //? if >=1.21.5 {
            nbt.putString("name", profile.name.get());
            //?} else {
            /*nbt.putString("name", profile.name.get());
            *///?}

            File folder = getFile(profile);
            File[] files = folder.listFiles();
            if (files != null) {
                for (File f : files) {
                    String fname = f.getName();
                    if (!fname.endsWith(".nbt")) continue;

                    if (fname.equals("hud.nbt") && hud
                            || fname.equals("macros.nbt") && macros
                            || fname.equals("modules.nbt") && modules
                            || (fname.endsWith(".nbt") && !fname.equals("hud.nbt") && !fname.equals("macros.nbt") && !fname.equals("modules.nbt") && waypoints)
                    ) {
                        NbtCompound fileNbt = NbtIo.read(f.toPath());
                        if (fileNbt != null) {
                            nbt.put(fname, fileNbt);
                        }
                    }
                }
            }

            NbtIo.write(nbt, outputFile.toPath());

        } catch (IOException e) {
            MeteorClient.LOG.error("Error serialising profile {} to a file", profile.name.get(), e);
            OkPrompt.create()
                    .title("Failure exporting profile")
                    .message("There was an error serialising or exporting the profile %s.", profile.name.get())
                    .message("Error: %s", e.getMessage())
                    .dontShowAgainCheckboxVisible(false)
                    .show();
        }
    }

    private static File getFile(Profile profile) {
        return ((ProfileAccessor) (Object) profile).configManager$getFile();
    }

    private static void showError(String title, String message) {
        OkPrompt.create()
                .title(title)
                .message(message)
                .dontShowAgainCheckboxVisible(false)
                .show();
    }

    private static void showError(String title, String message, String detail) {
        OkPrompt.create()
                .title(title)
                .message(message)
                .message(detail)
                .dontShowAgainCheckboxVisible(false)
                .show();
    }
}
