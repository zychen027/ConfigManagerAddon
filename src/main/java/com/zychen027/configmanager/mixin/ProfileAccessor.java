package com.zychen027.configmanager.mixin;

import meteordevelopment.meteorclient.systems.profiles.Profile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.io.File;

/**
 * Access Widener for Profile.getFile() — 原 commit 将其从 private 改为 public。
 * 通过 @Invoker 暴露 private 方法。
 */
@Mixin(Profile.class)
public interface ProfileAccessor {

    @Invoker("getFile")
    File configManager$getFile();
}
