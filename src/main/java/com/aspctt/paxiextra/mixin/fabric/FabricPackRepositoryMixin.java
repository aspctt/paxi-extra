package com.aspctt.paxiextra.mixin.fabric;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static net.fabricmc.fabric.impl.resource.loader.ModResourcePackUtil.refreshAutoEnabledPacks;

/**
 * Keeps the mods' own packs together with the pack they belong to on Fabric.
 *
 * <p>Fabric gives every mod a hidden pack and sorts them all in right after their parent, which is the
 * {@code fabric} pack on 1.21.1 and {@code vanilla} from 26.1. It does so while the selection is being
 * rebuilt, and Paxi moves the packs named in the load order once that is done. The parent is an empty
 * placeholder, so naming {@code fabric} moved that alone and left the mods' assets behind, on top of packs
 * listed after it.
 *
 * <p>Wrapping the whole method runs Fabric's own sort once more after Paxi is finished. It changes nothing
 * when no parent was moved. NeoForge needs none of this, since a pack there carries its children with it.
 */
@Mixin(PackRepository.class)
public abstract class FabricPackRepositoryMixin {
    @Shadow
    private Map<String, Pack> available;

    @WrapMethod(method = "rebuildSelected")
    private List<Pack> paxiExtra$keepModPacksWithTheirParent(Collection<String> selectedIds,
                                                             Operation<List<Pack>> original) {
        // Paxi returns an immutable list, and Fabric sorts in place
        List<Pack> selected = new ArrayList<>(original.call(selectedIds));
        refreshAutoEnabledPacks(selected, this.available);
        return ImmutableList.copyOf(selected);
    }
}
