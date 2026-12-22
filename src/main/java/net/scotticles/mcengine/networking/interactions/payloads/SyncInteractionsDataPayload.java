package net.scotticles.mcengine.networking.interactions.payloads;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.scotticles.mcengine.interactions.interactiondatasaving.InteractionData;
import net.scotticles.mcengine.regions.regiondatasaving.LinearRegionData;

import java.util.ArrayList;
import java.util.List;

public record SyncInteractionsDataPayload(List<InteractionData> interactions) implements CustomPayload {

    // Define a unique ID for your packet channel
    public static final Id<SyncInteractionsDataPayload> ID =
            new Id<>(Identifier.of("mc_engine", "sync_interactions_data_packet"));

    // Define a codex to serialize and deserialize the data
    public static final PacketCodec<RegistryByteBuf, SyncInteractionsDataPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.collection(ArrayList::new, InteractionData.PACKET_CODEC), SyncInteractionsDataPayload::interactions,
            SyncInteractionsDataPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}