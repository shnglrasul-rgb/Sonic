package dev.heroforms;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ActionPayload(int action) implements CustomPacketPayload {
    public static final Type<ActionPayload> TYPE = new Type<>(HeroForms.id("action"));
    public static final StreamCodec<ByteBuf, ActionPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, ActionPayload::action, ActionPayload::new);

    @Override
    public Type<ActionPayload> type() {
        return TYPE;
    }
}
