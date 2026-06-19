package com.zychen027.configmanager.mixin;

import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.WindowScreen;
import meteordevelopment.meteorclient.systems.profiles.Profile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;


/**
 * Access Widener for ProfilesTab.EditProfileScreen (private inner class).
 * 返回类型用公共父类 WindowScreen，避免编译期引用 private 内部类。
 */
@Mixin(targets = "meteordevelopment.meteorclient.gui.tabs.builtin.ProfilesTab$EditProfileScreen", remap = false)
public interface ProfilesTabAccessor {

    @Invoker("<init>")
    static WindowScreen createEditProfileScreen(GuiTheme theme, Profile profile, Runnable action) {
        throw new AssertionError();
    }
}
