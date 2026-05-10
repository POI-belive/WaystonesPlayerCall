package com.nekocoffee.waystonesplayercall.network.payload;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public record PlayerSelectionEntry(UUID uuid, String name, Identifier dimension, BlockPos position) {
    public static PlayerSelectionEntry read(RegistryFriendlyByteBuf buffer) {
        return new PlayerSelectionEntry(
                buffer.readUUID(),
                buffer.readUtf(64),
                buffer.readIdentifier(),
                buffer.readBlockPos()
        );
    }

    public void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeUUID(uuid);
        buffer.writeUtf(name, 64);
        buffer.writeIdentifier(dimension);
        buffer.writeBlockPos(position);
    }
}
