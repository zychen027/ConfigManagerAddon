package com.zychen027.configmanager.mixin;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.systems.profiles.Profile;
import org.apache.commons.io.FileUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.io.IOException;

/**
 * 移植自 Meteor commit 7b961058 对 Profile.delete() 的改动：
 * e.printStackTrace() → MeteorClient.LOG.error(...)
 *
 * getFile() 是 private，通过 cast 到 ProfileAccessor (@Invoker) 调用。
 */
@Mixin(Profile.class)
public abstract class ProfileMixin {

    @Inject(method = "delete", at = @At("HEAD"), remap = false, cancellable = true)
    private void configManager$deleteWithProperLogging(CallbackInfo ci) {
        Profile self = (Profile) (Object) this;
        try {
            FileUtils.deleteDirectory(((ProfileAccessor) (Object) self).configManager$getFile());
        } catch (IOException e) {
            MeteorClient.LOG.error("Error deleting profile {}", self.name.get(), e);
        }
        ci.cancel();
    }
}
