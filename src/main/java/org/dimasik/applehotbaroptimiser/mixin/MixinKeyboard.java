package org.dimasik.applehotbaroptimiser.mixin;

import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public class MixinKeyboard {
    @Inject(method = "onKey", at = @At("TAIL"))
    private void onKeyPressed(long window, int action, KeyInput input, CallbackInfo ci) {
        if (action != GLFW.GLFW_PRESS) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen != null) return;

        ClientPlayerEntity player = client.player;
        if (player == null || player.isSpectator()) return;

        for (int i = 0; i < 9; i++) {
            if (client.options.hotbarKeys[i].matchesKey(input)) {
                player.getInventory().setSelectedSlot(i);
                // player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
                client.options.hotbarKeys[i].wasPressed();
                break;
            }
        }
    }
}
