package io.github.joruughen.xaerocomplement;

import io.github.joruughen.xaerocomplement.client.ClientModule;
import io.github.joruughen.xaerocomplement.network.ModNetwork;
import io.github.joruughen.xaerocomplement.server.ServerModule;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(XaeroComplement.MOD_ID)
public final class XaeroComplement {
    public static final String MOD_ID = "xaerocomplement";

    public XaeroComplement(FMLJavaModLoadingContext context) {
        ModNetwork.init();
        // The server module also runs on clients, for singleplayer and LAN worlds.
        ServerModule.init(context);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientModule.init();
        }
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
