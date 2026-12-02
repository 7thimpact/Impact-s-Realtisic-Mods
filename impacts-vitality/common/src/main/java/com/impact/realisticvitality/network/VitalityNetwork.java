package com.impact.realisticvitality.network;

import com.impact.lib.ResourceIds;
import com.impact.lib.network.NetworkChannel;
import com.impact.lib.platform.LoaderPlatform;
import com.impact.realisticvitality.VitalityMod;
import com.impact.realisticvitality.thirst.HydrationPacks;

/** Vitality's {@code impactsvitality:main} channel: the Hydration Pack's sip key. */
public final class VitalityNetwork {
    private static final String PROTOCOL_VERSION = "2";
    private static volatile NetworkChannel channel;

    private VitalityNetwork() {
    }

    /** Creates the channel and registers every message. Called once, during mod construction. */
    public static void create() {
        channel = LoaderPlatform.current().createChannel(ResourceIds.of(VitalityMod.MOD_ID, "main"), PROTOCOL_VERSION);
        channel.registerServerbound(PackSipMessage.class, PackSipMessage.CODEC, (message, sender) -> HydrationPacks.sipWorn(sender));
    }

    public static void sendPackSip() {
        channel.sendToServer(new PackSipMessage());
    }
}
