package org.example.events;

import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.event.IEvent;
import com.hypixel.hytale.event.IEventDispatcher;
import com.hypixel.hytale.server.core.HytaleServer;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.example.utils.FishType;

import javax.annotation.Nonnull;

public record CatchFishEvent (
        @Nonnull Ref<EntityStore> player,
        @Nonnull String fishType,
        @Nonnull CommandBuffer<EntityStore> commandBuffer
        ) implements IEvent<Void> {
    public static void dispatch(Ref<EntityStore> player, String fishType, CommandBuffer<EntityStore> commandBuffer){
        IEventDispatcher<CatchFishEvent, CatchFishEvent> dispatcher =
                HytaleServer.get().getEventBus().dispatchFor(CatchFishEvent.class);

        if(dispatcher.hasListener()){
            dispatcher.dispatch(new CatchFishEvent(player, fishType, commandBuffer));
        }
    }

}
