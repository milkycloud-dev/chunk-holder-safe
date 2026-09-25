package com.notebuns.chunkholdersafe;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Keeps a dedicated server alive when ChunkMap.acquireGeneration meets a chunk that has
 * no ChunkHolder. All the work is done by {@link com.notebuns.chunkholdersafe.mixin.ChunkMapMixin}.
 *
 * Source reconstructed from the 1.0.0 release jar; behaviour is unchanged.
 */
@Mod(ChunkHolderSafe.MOD_ID)
public final class ChunkHolderSafe {
    public static final String MOD_ID = "chunkholdersafe";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public ChunkHolderSafe(IEventBus modBus) {
        LOGGER.info("ChunkHolderSafe 1.0.0: soft-guard on ChunkMap.acquireGeneration (null ChunkHolder)");
    }
}
