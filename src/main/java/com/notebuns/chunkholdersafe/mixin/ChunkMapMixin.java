package com.notebuns.chunkholdersafe.mixin;

import com.notebuns.chunkholdersafe.ChunkHolderSafe;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla acquireGeneration assumes a ChunkHolder exists for the requested chunk and
 * throws a NullPointerException that kills the server when it does not. That happens
 * with far-away chunks requested by physics mods (Sable sub-level plots) on hybrid cores.
 *
 * When the holder is missing, one is scheduled at the lowest ticket level instead, the
 * way vanilla does for a new chunk. If even that fails, generation of this chunk is
 * skipped and the caller gets null.
 */
@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin {

    @Shadow
    protected abstract ChunkHolder getUpdatingChunkIfPresent(long chunkPos);

    @Shadow
    abstract ChunkHolder updateChunkScheduling(long chunkPos, int newLevel, ChunkHolder holder, int oldLevel);

    @Inject(method = "acquireGeneration", at = @At("HEAD"), cancellable = true)
    private void chunkholdersafe$acquireGeneration(long chunkPos, CallbackInfoReturnable<GenerationChunkHolder> cir) {
        ChunkHolder holder = getUpdatingChunkIfPresent(chunkPos);
        if (holder != null) {
            return;
        }
        int x = ChunkPos.getX(chunkPos);
        int z = ChunkPos.getZ(chunkPos);
        ChunkHolderSafe.LOGGER.error(
                "acquireGeneration: missing ChunkHolder for chunk [{}, {}] (packed={}). Synthesizing holder to avoid fatal NPE (Sable/Youer far-chunk / plot bug).",
                new Object[]{x, z, chunkPos});
        byte generationLevel = 33;
        int unloadedLevel = ChunkLevel.MAX_LEVEL + 1;
        ChunkHolder created = updateChunkScheduling(chunkPos, generationLevel, null, unloadedLevel);
        if (created == null) {
            created = getUpdatingChunkIfPresent(chunkPos);
        }
        if (created == null) {
            ChunkHolderSafe.LOGGER.error("acquireGeneration: failed to synthesize ChunkHolder for [{}, {}], generation skipped", x, z);
            cir.setReturnValue(null);
            return;
        }
        created.increaseGenerationRefCount();
        cir.setReturnValue(created);
    }
}
