package io.github.joruughen.xaerocomplement;

import io.github.joruughen.xaerocomplement.client.ClientModule;
import io.github.joruughen.xaerocomplement.network.ModNetwork;
import io.github.joruughen.xaerocomplement.server.ServerModule;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(XaeroComplement.MOD_ID)
public final class XaeroComplement {
    public static final String MOD_ID = "xaerocomplement";

    public XaeroComplement() {
        ModNetwork.init();
        // The server module also runs on clients, for singleplayer and LAN worlds.
        ServerModule.init();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientModule.init();
        }
    }

    @SuppressWarnings("removal") // fromNamespaceAndPath is missing from older 47.x releases
    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
