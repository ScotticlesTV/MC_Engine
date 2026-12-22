package net.scotticles.mcengine.interactions.interactiondatasaving;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.Uuids;

import java.util.*;

public class InteractionData {

    // Interaction Data Variables
    public UUID interactionUuid;
    public String interactionName;
    public boolean interactionEnabled;
    public float interactionX;
    public float interactionY;
    public float interactionZ;
    public String interactionPrompt;
    public List<String> interactionCommands;

    // Codecs For Region Enter, Exit, And UUID Sets
    private static final PacketCodec<RegistryByteBuf, List<String>> STRING_LIST_CODEC =
            PacketCodecs.collection(ArrayList::new, PacketCodecs.STRING);

    private static final PacketCodec<RegistryByteBuf, Set<UUID>> UUID_SET_CODEC =
            PacketCodecs.collection(HashSet::new, Uuids.PACKET_CODEC);

    // Packet Code
    public static final PacketCodec<RegistryByteBuf, InteractionData> PACKET_CODEC = PacketCodec.of(
            // Packet Encoder: Value comes first, then the buffer (value, buf)
            (InteractionData value, RegistryByteBuf buf) -> {
                buf.writeUuid(value.interactionUuid);
                buf.writeString(value.interactionName);
                buf.writeBoolean(value.interactionEnabled);
                buf.writeFloat(value.interactionX);
                buf.writeFloat(value.interactionY);
                buf.writeFloat(value.interactionZ);
                buf.writeString(value.interactionPrompt);
                STRING_LIST_CODEC.encode(buf, value.interactionCommands);
            },
            // Packet Decoder
            (RegistryByteBuf buf) -> {
                UUID uuid = buf.readUuid();
                String name = buf.readString();
                boolean enabled = buf.readBoolean();
                float x = buf.readFloat();
                float y = buf.readFloat();
                float z = buf.readFloat();
                String prompt = buf.readString();
                List<String> commands = STRING_LIST_CODEC.decode(buf);

                return new InteractionData(uuid, name, enabled, x, y, z, prompt, commands);
            }
    );

    public InteractionData(UUID interactionUuid, String interactionName, boolean interactionEnabled, float interactionX, float interactionY, float interactionZ, String interactionPrompt, List<String> interactionCommands) {
        this.interactionUuid = interactionUuid;
        this.interactionName = interactionName;
        this.interactionEnabled = interactionEnabled;
        this.interactionX = interactionX;
        this.interactionY = interactionY;
        this.interactionZ = interactionZ;
        this.interactionPrompt = interactionPrompt;
        this.interactionCommands = new ArrayList<>(interactionCommands);
    }

    public InteractionData toInteractionsData() {
        return new InteractionData(interactionUuid, interactionName, interactionEnabled, interactionX, interactionY, interactionZ, interactionPrompt, new ArrayList<>(interactionCommands));
    }
}