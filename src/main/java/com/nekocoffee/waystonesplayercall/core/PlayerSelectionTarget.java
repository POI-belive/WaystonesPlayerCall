package com.nekocoffee.waystonesplayercall.core;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public interface PlayerSelectionTarget {
    Identifier dimension();

    BlockPos position();
}
