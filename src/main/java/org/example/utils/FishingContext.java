package org.example.utils;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.server.core.asset.type.fluid.Fluid;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.heightmap.HeightmapColumn;
import com.hypixel.hytale.server.core.universe.world.chunk.section.FluidSection;
import org.joml.Vector3d;
import com.hypixel.hytale.server.core.modules.time.WorldTimeResource;
import com.hypixel.hytale.server.core.universe.world.WorldMapTracker;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public record FishingContext(
        int hour,
        ZoneInfo zoneInfo,
        double yPos,
        int waterDepth
) {
    public static int getFluidId(World world, Vector3d position) {
        int blockX = MathUtil.floor(position.x);
        int blockY = MathUtil.floor(position.y);
        int blockZ = MathUtil.floor(position.z);
        var chunkStore = world.getChunkStore();
        var sectionRef = chunkStore.getChunkSectionReferenceAtBlock(blockX, blockY, blockZ);
        if (sectionRef == null || !sectionRef.isValid()) {
            return Fluid.EMPTY_ID;
        }
        var fluidSection = chunkStore.getStore().getComponent(sectionRef, FluidSection.getComponentType());
        return fluidSection != null ? fluidSection.getFluidId(blockX, blockY, blockZ) : Fluid.EMPTY_ID;
    }

    public static Boolean inWater(World world, Vector3d position){
        var fluidId = getFluidId(world,position);
        if (fluidId == Fluid.EMPTY_ID || fluidId == Fluid.UNKNOWN_ID) return false;
        String id = Fluid.getAssetMap().getAssetOrDefault(fluidId,Fluid.UNKNOWN).getId();
        return id != null && id.startsWith("Water");
    }

    public static FishingContext getContext(Vector3d position, Store<EntityStore> store, Ref<EntityStore> player){
        var worldMapTracker = store.getComponent(player, PlayerRef.getComponentType()).getWorldMapTracker();
        var world = store.getExternalData().getWorld();
        var chunkStore = world.getChunkStore();
        WorldMapTracker.ZoneDiscoveryInfo currentZone = worldMapTracker.getCurrentZone();
        ZoneInfo zoneInfo = currentZone != null
                ? EnvironmentParser.parse(currentZone.regionName())
                : new ZoneInfo(0, 1);
        long chunkIndex = ChunkUtil.indexChunkFromBlock(position.x, position.z);
        var chunkRef = chunkStore.getChunkReference(chunkIndex);
        WorldTimeResource timeResource = store.getResource(WorldTimeResource.getResourceType());
        int currentHour = timeResource.getCurrentHour();
        int depth;
        if (chunkRef != null && chunkRef.isValid()) {
            var heightMapColumn = chunkStore.getStore().getComponent(chunkRef, HeightmapColumn.getComponentType());
            if (heightMapColumn == null) {
                return FishingContext.defaultContext();
            }
            // 2. Get local coordinates inside the chunk (0-31)
            int localX = (int) position.x & ChunkUtil.SIZE_MASK;
            int localZ = (int) position.z & ChunkUtil.SIZE_MASK;


            // 3. Query the chunk's heightmap to get the sea-floor Y level
            short floorY = (short) heightMapColumn.getHeight(localX, localZ);


            // 4. Calculate depth relative to the bobber
            depth = (int) (position.y - floorY);
        }else{
            return FishingContext.defaultContext();
        }

        //checks
        assert 0 <= zoneInfo.zone() && zoneInfo.zone() <= 4;
        assert 1 <= zoneInfo.tier() && zoneInfo.tier() <= 3;
        assert 0 <= currentHour && currentHour < 25;
        assert 0 < depth;

        return new FishingContext(currentHour,zoneInfo, position.y, depth);
    }

    public static FishingContext defaultContext(){
        return new FishingContext(12,new ZoneInfo(0,1),115,5);
    }

    public String ToString(){
        return String.format(
            """
            [CONTEXT]
              Zone  : %d | Tier  : %d
              Depth : %d  |  Y position : %f | Hour : %d
            """,
            zoneInfo.zone(), zoneInfo.tier(),
            waterDepth, yPos, hour
        );
    }
}
