package org.example.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;
import org.example.components.AnglerComponent;
import org.example.events.StartMinigameEvent;
import org.example.utils.FishType;
import org.example.utils.FishingContext;

import java.util.ArrayList;

public class ForceCatchCommand extends AbstractPlayerCommand {

    private final OptionalArg<String> typeArg;

    public ForceCatchCommand(){
        super("force","forces a random or specific fish to bite, or sets the next fish.");
        this.typeArg = withOptionalArg("type","Fish Type", ArgTypes.STRING);
    }

    @Override
    protected void execute(@NonNullDecl CommandContext commandContext,
                           @NonNullDecl Store<EntityStore> store,
                           @NonNullDecl Ref<EntityStore> ref,
                           @NonNullDecl PlayerRef playerRef,
                           @NonNullDecl World world) {

        var anglerComponent = store.getComponent(ref, AnglerComponent.getComponentType());
        assert anglerComponent != null;

        if(typeArg.provided(commandContext)) {
            var fish = FishType.getFishByName(typeArg.get(commandContext));
            if(fish != null) anglerComponent.setNextFish(fish);
        }

        if(!anglerComponent.isFishing()) return;
        StartMinigameEvent.dispatch(ref,store);
    }
}
