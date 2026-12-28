package org.example;

import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import org.example.commands.AnglerCommand;
import org.example.components.BobberPhysicsComponent;
import org.example.components.FishComponent;
import org.example.components.AnglerComponent;
import org.example.events.*;
import org.example.handlers.*;
import org.example.interactions.StartReelingToggleInteraction;
import org.example.interactions.MyCustomInteraction;
import org.example.interactions.StopReelingToggleInteraction;
import org.example.systems.BobberPhysicsSystem;
import org.example.systems.FishingSystem;
import org.example.systems.PlayerJoinSystem;

public class ExtremeAngling extends JavaPlugin {

    public ExtremeAngling(JavaPluginInit init){
        super(init);
    }

    @Override
    protected void setup(){
        var registry = getEntityStoreRegistry();

        var bobberPhysicsType = registry.registerComponent(
                BobberPhysicsComponent.class,
                "BobberPhysics_data",
                BobberPhysicsComponent.CODEC);
        BobberPhysicsComponent.setComponentType(bobberPhysicsType);

        var fishType = registry.registerComponent(FishComponent.class, FishComponent::new);
        FishComponent.setComponentType(fishType);

        var fishermanType = registry.registerComponent(AnglerComponent.class, AnglerComponent::new);
        AnglerComponent.setComponentType(fishermanType);

        registry.registerSystem(new PlayerJoinSystem());
        registry.registerSystem(new BobberPhysicsSystem());
        registry.registerSystem(new FishingSystem());

        getCommandRegistry().registerCommand(new AnglerCommand());

        getEventRegistry().register(StartFishingEvent.class, new StartFishingHandler());
        getEventRegistry().register(StopFishingEvent.class, new StopFishingHandler());
        getEventRegistry().register(CatchFishEvent.class, new CatchFishHandler());
        getEventRegistry().register(StartMinigameEvent.class, new StartMinigameHandler());
        getEventRegistry().register(CameraControllerEvent.class, new CameraControllerHandler());

        getCodecRegistry(Interaction.CODEC).register("my_custom_interaction_id", MyCustomInteraction.class, MyCustomInteraction.CODEC);
        getCodecRegistry(Interaction.CODEC).register("start_reeling_toggle", StartReelingToggleInteraction.class, StartReelingToggleInteraction.CODEC);
        getCodecRegistry(Interaction.CODEC).register("stop_reeling_toggle", StopReelingToggleInteraction.class, StopReelingToggleInteraction.CODEC);



    }
}
