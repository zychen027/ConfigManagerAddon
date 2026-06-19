package com.zychen027.configmanager.mixin;

import meteordevelopment.meteorclient.systems.profiles.Profile;
import meteordevelopment.meteorclient.systems.profiles.Profiles;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;

/**
 * 为低版本 Meteor Client 补上 Profile 孤儿目录扫描功能。
 * 对应 Meteor commit 7b961058 中 Profiles.fromTag() 的改动。
 */
@Mixin(Profiles.class)
public class ProfilesMixin {

    @Inject(method = "fromTag", at = @At("RETURN"), remap = false)
    private void onFromTagReturn(NbtCompound tag, CallbackInfoReturnable<Profiles> cir) {
        Profiles self = (Profiles) (Object) this;

        File[] files = Profiles.FOLDER.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (!file.isDirectory()) continue;
            if (self.get(file.getName()) != null) continue;

            Profile p = new Profile();
            p.name.set(file.getName());

            boolean shouldAdd = false;
            File[] subFiles = file.listFiles();
            if (subFiles == null) continue;

            for (File f : subFiles) {
                if (f.getName().equals("hud.nbt")) { p.hud.set(shouldAdd = true); }
                else if (f.getName().equals("macros.nbt")) { p.macros.set(shouldAdd = true); }
                else if (f.getName().equals("modules.nbt")) { p.modules.set(shouldAdd = true); }
                else if (f.getName().endsWith(".nbt")) { p.waypoints.set(shouldAdd = true); }
            }

            if (shouldAdd) self.add(p);
        }
    }
}
