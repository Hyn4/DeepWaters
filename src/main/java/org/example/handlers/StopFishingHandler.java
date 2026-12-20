package org.example.handlers;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.protocol.ClientCameraView;
import com.hypixel.hytale.protocol.MovementSettings;
import com.hypixel.hytale.protocol.ServerCameraSettings;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.protocol.packets.camera.SetServerCamera;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.CameraManager;
import com.hypixel.hytale.server.core.entity.entities.player.movement.MovementManager;
import com.hypixel.hytale.server.core.entity.entities.player.pages.RespawnPage;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.example.components.AnglerComponent;
import org.example.events.CameraControllerEvent;
import org.example.events.StartFishingEvent;
import org.example.events.StopFishingEvent;
import org.example.ui.FishingUI;
import org.example.utils.CameraState;
import org.joml.Vector2f;

import java.util.UUID;
import java.util.function.Consumer;

public class StopFishingHandler implements Consumer<StopFishingEvent> {
    @Override
    public void accept(StopFishingEvent event) {
        if (!event.playerRef().isValid())return;

        var store = event.playerRef().getStore();
        var player = store.getComponent(event.playerRef(), PlayerRef.getComponentType());
        var world = store.getExternalData().getWorld();


        if(player == null) return;
        var angler = store.getComponent(event.playerRef(), AnglerComponent.getComponentType());
        if(angler == null) return;

        if(!angler.isFishing()) {
            return;
        }

        if (angler.getBobberId() != null) {
            var bobberRef = world.getEntityRef(angler.getBobberId());

            try {
                world.execute(() -> {
                    if (!bobberRef.isValid()) {
                        return;
                    }
                    try {
                        store.removeEntity(bobberRef, RemoveReason.REMOVE);
                    } catch (Exception ignored) {
                    }
                });
            } catch (Exception ignored) {
            }
        }

        var playerObj = store.getComponent(event.playerRef(), Player.getComponentType());
        if (playerObj != null) {
            playerObj.getHudManager().removeCustomHud(player, "FishingHudKey");
        }

        angler.setBobberId(null);
        angler.setFishBiting(false);

        MovementManager movementManager = store.getComponent(event.playerRef(), MovementManager.getComponentType());
        movementManager.applyDefaultSettings();

        movementManager.update(player.getPacketHandler());
        angler.setFishing(false);
    }
}
