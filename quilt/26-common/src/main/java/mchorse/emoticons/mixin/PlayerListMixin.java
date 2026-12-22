package mchorse.emoticons.mixin;

import mchorse.emoticons.network.EmoteNetwork;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
    @Inject(method = "placeNewPlayer", at = @At("TAIL"))
    private void emoticons$join(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo ci) {
        EmoteNetwork.join(player);
    }

    @Inject(method = "remove", at = @At("HEAD"))
    private void emoticons$leave(ServerPlayer player, CallbackInfo ci) {
        EmoteNetwork.leave(player.level().getServer(), player);
    }
}
