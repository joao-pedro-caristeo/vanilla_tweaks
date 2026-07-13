package com.vanillatweaks.toolmode;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public enum ToolMode {
    SILK_TOUCH, FORTUNE;
    public static final Codec<ToolMode> CODEC = Codec.STRING.xmap(ToolMode::valueOf, ToolMode::name);
    public static final StreamCodec<RegistryFriendlyByteBuf, ToolMode> STREAM_CODEC = StreamCodec.of(
            (buf, mode) -> buf.writeEnum(mode), buf -> buf.readEnum(ToolMode.class));
    public ToolMode toggle() { return this == SILK_TOUCH ? FORTUNE : SILK_TOUCH; }
}
