package org.example.systems;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.player.hud.CustomUIHud;
import com.hypixel.hytale.server.core.modules.entity.component.HeadRotation;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.ui.Anchor;
import com.hypixel.hytale.server.core.ui.Value;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.ParticleUtil;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;
import org.example.components.FishComponent;
import org.example.components.AnglerComponent;
import org.example.events.CameraControllerEvent;
import org.example.events.CatchFishEvent;
import org.example.events.StopFishingEvent;
import org.example.utils.CameraState;
import org.example.utils.FishBehavior;
import org.example.utils.FishingContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import org.joml.Vector3d;

import java.util.Random;

public class FishingSystem extends EntityTickingSystem<EntityStore> {

    @NullableDecl
    @Override
    public Query<EntityStore> getQuery() {
        return Query.and(FishComponent.getComponentType());
    }


    private final Random random = new Random();

    PlayerRef playerRef;

    // Minigame Session State
    private boolean reelingIn;
    private boolean isInitialized = false;
    private float fishBaseStrength;
    private float playerBaseStrength;
    private float rodMaxTension;

    private FishComponent fishComponent;
    private Ref<EntityStore> player;
    private World world;
    private TransformComponent bobberTransform;
    private TransformComponent playerTransform;
    private AnglerComponent anglerComponent;

    private int fluidId;

    private float splashScale;

    double distanceXZ;

    //variaveis da interface
    int markerSize = 16;
    int centerX = 150;
    int centerY = 150;
    int radius = 87;

    private boolean inWater;
    private float maxFishHorizontalSpeed;
    private float maxFishVerticalSpeed;
    private final float MAX_REEL_SPEED = 0.2f;
    private final float SWEET_SPOT = 0f;
    private boolean fishRested = true;
    private float totalTime = 0f;
    private float timeTilReelSound = 0f;
    private float timeTilSwimSound = 0f;
    private float timeTilPullParticle = 0f;
    private float timeTilRippleParticle = 0f;
    private float timeAtMaxTension = 0f;
    private float timeSameSide = 0f;
    private float tension = 0f;
    private float currentPlayerStrenght;
    private float timeTilSideChange = 0f;
    private float targetAngle = 0.7f;
    private final float SPEED_MODIFIER = 0.1f;
    private final float ORBIT_SPEED_MODIFIER = 0.05f;
    private final float LERP_MODIFIER = 1.0f;
    float ORBIT_LERP_MODIFIER = 2f;
    private float targetOrbitVelocity;
    private Vector3d initalPlayerPosition;
    private float fishStrengthRatio;
    private float fishHorizontalStrength;
    private float fishVerticalStrength;
    private float fishTotalStrength;
    private float playerTotalStrength;
    private float playerVerticalStrength;
    private float playerHorizontalStrength;
    private float timeTilChangeBehaviour;
    private FishBehavior behavior;
    private FishBehavior nextBehavior;
    private boolean isTelegraphing = false;
    private float telegraphTimer = 0f;
    private final float BEHAVIOR_DURATION = 5.0f;
    private final float TELEGRAPH_DURATION = 0.4f;
    private double baseBobberY;
    private double waterSurfaceParticleY;
    private float apparentDistance;
    private final float PULLING_STRETCH_OFFSET = 1.5f;
    private final float STRETCH_LERP_SPEED = 3.0f;
    private final float maxTension = 0.99f;
    private double distanceToPlayer;
    private double lineLenght = 7f;
    Vector3d playerPos;
    Vector3d bobberPos;
    private float targetAngleLerp;
    private float thrashingCD;
    private float timeTilThrash;
    private Player playerObj;
    private CustomUIHud customHud;
    UICommandBuilder uiCommandBuilder;
    private int lastReelState = 0;

    @Override
    public void tick(float dt, int index, @NonNullDecl ArchetypeChunk<EntityStore> archetypeChunk,
            @NonNullDecl Store<EntityStore> store, @NonNullDecl CommandBuffer<EntityStore> commandBuffer) {

        if (!isInitialized) {
            initialize(archetypeChunk, index, store);
        }
        if(!anglerComponent.isFishing()){
            isInitialized = false;
        }

        CALCULATE_POSITIONS_AND_DISTANCE();

        MANAGE_BEHAVIOR(dt, store, commandBuffer);

        GET_REEL_PLAYER_INPUT(commandBuffer, bobberPos, playerPos, player, anglerComponent);

        CHANGE_FISH_SWIMMING_SIDE(store, commandBuffer);

        SET_CURRENT_FISH_STRENGTH(store, fishComponent, player, bobberPos);

        SET_ORBIT_ANGLE(dt, fishComponent, maxFishHorizontalSpeed);

        CALCULATE_DISTANCE(dt);

        CALCULATE_TENSION(dt);

        MANAGE_HUD();

        SET_BOBBER_POSITION(dt);

        CHECK_IF_STILL_IN_WATER(bobberPos);

        CHECK_IF_CAUGHT(store, commandBuffer);

        MANAGE_TENSION(dt, store, anglerComponent, playerRef, player, playerPos);

        MANAGE_FISH_STAMINA(dt, fishComponent);

        SPAWN_PARTICLE(commandBuffer);

        PLAY_ROD_SFX(store, anglerComponent, fishComponent, player, playerPos);

        INCREASE_TIMERS_RESET_INPUT(dt, anglerComponent);

        FISH_STRUGGLE(store,commandBuffer);

        /*TODO maybe I can convey what the fish is doing by showing text above the bobber like a comic book
        (huf puf - tired, *Struggle* - when thrasing, hooked! - when stabilizing stamina back to 0, and also for the differnt behaviors,
        could give it some more character, maybe a comic book style could be a trope for the mod)*/

    }


    private void MANAGE_HUD() {
        if(anglerComponent.isFishing()) {
            float lineProgress = Math.clamp(1.0f - (float)(distanceToPlayer / lineLenght),0.0f,1.0f);
            uiCommandBuilder = new UICommandBuilder();
            uiCommandBuilder.set("#LineProgress.Value", lineProgress);
            
            Anchor markerAnchor = getMarkerAnchor();

            uiCommandBuilder.setObject("#TensionMarker.Anchor", markerAnchor);

            if(fishComponent.distanceVelocity > 0.003 ){
                if(lastReelState != 1) {
                    uiCommandBuilder.set("#HandleReelIn.Visible", false);
                    uiCommandBuilder.set("#HandleIdle.Visible", false);
                    uiCommandBuilder.set("#HandleReelOut.Visible", true);
                    lastReelState = 1;
                }
            }else if (fishComponent.distanceVelocity < -0.01 ){
                if(lastReelState != -1) {
                    uiCommandBuilder.set("#HandleReelIn.Visible", true);
                    uiCommandBuilder.set("#HandleIdle.Visible", false);
                    uiCommandBuilder.set("#HandleReelOut.Visible", false);
                    lastReelState = -1;
                }
            }else{
                if(lastReelState != 0) {
                    uiCommandBuilder.set("#HandleReelIn.Visible", false);
                    uiCommandBuilder.set("#HandleIdle.Visible", true);
                    uiCommandBuilder.set("#HandleReelOut.Visible", false);
                    lastReelState = 0;
                }
            }

            if (customHud != null) customHud.update(false, uiCommandBuilder);
        }
    }

    @NonNullDecl
    private Anchor getMarkerAnchor() {
        var markerAngle = Math.toRadians(-225.0 + Math.clamp(tension/maxTension, 0.0f,1.0f) * 270.0);
        int left = (int) Math.round(centerX + radius * Math.cos(markerAngle) - markerSize / 2.0);
        int top  = (int) Math.round(centerY + radius * Math.sin(markerAngle) - markerSize / 2.0);

        Anchor markerAnchor = new Anchor();

        markerAnchor.setLeft(Value.of(left));
        markerAnchor.setTop(Value.of(top));
        markerAnchor.setWidth(Value.of(markerSize));
        markerAnchor.setHeight(Value.of(markerSize));
        return markerAnchor;
    }

    private void FISH_STRUGGLE(Store<EntityStore> store, CommandBuffer<EntityStore> commandBuffer){
        if(timeTilThrash >= thrashingCD){
            if(fishComponent.orbitAngle >= fishComponent.initialAngle + targetAngle - 0.05 || fishComponent.orbitAngle <= fishComponent.initialAngle - targetAngle + 0.05){
                THRASH(store,commandBuffer);
            }
            timeTilThrash = 0f;
        }
    }

    private void SPAWN_PARTICLE(CommandBuffer<EntityStore> commandBuffer){
        if (behavior == FishBehavior.PULLING) {
            if (timeTilPullParticle >= 0.06f) {
                double dx = playerPos.x - bobberPos.x;
                double dz = playerPos.z - bobberPos.z;
                float wakeYaw = (float) Math.atan2(-dx, -dz);
                Vector3d wakePos = new Vector3d(bobberPos.x, waterSurfaceParticleY, bobberPos.z);
                ParticleUtil.spawnParticleEffect("Fishing_Pull_Wake", wakePos, wakeYaw, 0f, 0f, splashScale * 1.2f, 1f, commandBuffer);
                timeTilPullParticle = 0f;
            }
        } else {
            if (timeTilRippleParticle >= 0.33f) {
                Vector3d ripplePos = new Vector3d(bobberPos.x, waterSurfaceParticleY, bobberPos.z);
                ParticleUtil.spawnParticleEffect("Fishing_Water_Ripple", ripplePos, 0f, 0f, 0f, splashScale, 1f, commandBuffer);
                timeTilRippleParticle = 0f;
            }
        }
    }

    private void CHECK_IF_CAUGHT(@NonNullDecl Store<EntityStore> store, CommandBuffer<EntityStore> commandBuffer) {
        if (distanceXZ <= 2 || distanceToPlayer <= 2) {
            SoundUtil.playSoundEvent3dToPlayer(player, fishComponent.getWaterMoveOutAudio(), SoundCategory.SFX, playerPos, store);
            CatchFishEvent.dispatch(player, fishComponent.type.getItemId(), commandBuffer);
            STOP_FISHING();
        }
    }

    private void SET_BOBBER_POSITION(float dt) {
        double orbitOffset = 0.0;
        double targetY = baseBobberY;

        if (isTelegraphing && nextBehavior != null) {
            double progress = Math.clamp(1.0 - (telegraphTimer / TELEGRAPH_DURATION), 0.0, 1.0);
            if (nextBehavior == FishBehavior.PULLING) {
                targetY = baseBobberY - Math.sin(progress * Math.PI) * 0.35;
            } else if (nextBehavior == FishBehavior.THRASHING) {
                orbitOffset = Math.sin(progress * Math.PI * 10.0) * 0.04;
                targetY = baseBobberY + Math.sin(progress * Math.PI) * 0.15;
            }
        }

        float targetApparentDistance = fishComponent.currentDistance + (behavior == FishBehavior.PULLING ? PULLING_STRETCH_OFFSET : 0f);
        apparentDistance = lerp(apparentDistance, targetApparentDistance, Math.min(1f, dt * STRETCH_LERP_SPEED));

        double angle = fishComponent.orbitAngle + orbitOffset;
        double targetX = initalPlayerPosition.x + Math.cos(angle) * apparentDistance;//change
        double targetZ = initalPlayerPosition.z + Math.sin(angle) * apparentDistance;//change
        bobberTransform.setPosition(new Vector3d(targetX, targetY, targetZ));
    }

    private void CHANGE_FISH_SWIMMING_SIDE(@NonNullDecl Store<EntityStore> store, @NonNullDecl CommandBuffer<EntityStore> commandBuffer) {
        if (timeSameSide >= timeTilSideChange) {
            ChangeSides(fishComponent);
            //THRASH(store, commandBuffer);
        }
    }

    private void CALCULATE_POSITIONS_AND_DISTANCE() {
        playerPos = new Vector3d(playerTransform.getPosition());
        bobberPos = new Vector3d(bobberTransform.getPosition());
        double realBobberX = initalPlayerPosition.x + Math.cos(fishComponent.orbitAngle) * fishComponent.currentDistance;
        double realBobberZ = initalPlayerPosition.z + Math.sin(fishComponent.orbitAngle) * fishComponent.currentDistance;
        distanceXZ = fishComponent.currentDistance;
        distanceToPlayer = new Vector3d(playerPos.x, 0, playerPos.z).distance(new Vector3d(realBobberX, 0, realBobberZ));

        if(distanceXZ > lineLenght) STOP_FISHING();
    }

    private void CHECK_IF_STILL_IN_WATER(Vector3d bobberPos) {
        inWater = FishingContext.inWater(world, new Vector3d(bobberPos.x, baseBobberY, bobberPos.z));

        if (!inWater) {
            STOP_FISHING();
        }

    }

    private void CALCULATE_DISTANCE(float dt){
        float playerForceVector =  playerVerticalStrength / (Math.abs(playerVerticalStrength) + fishVerticalStrength);
        float fishForceVector = fishVerticalStrength / (Math.abs(playerVerticalStrength) + fishVerticalStrength);
        float targetDistanceChange;
        if(anglerComponent.isReeling()){

            targetDistanceChange =  fishForceVector - playerForceVector;
            /*if(anglerComponent.getHeight() >= 0.2 ) {

                targetDistanceChange = Math.clamp(targetDistanceChange* MAX_REEL_SPEED, MAX_REEL_SPEED, 0 );


            }
            else if(anglerComponent.getHeight() <= -0.2){
                targetDistanceChange = Math.clamp(Math.abs(targetDistanceChange) * maxFishVerticalSpeed,0,maxFishVerticalSpeed);

            }
            else{
                targetDistanceChange = 0f;
            }*/
            if(targetDistanceChange > 0) {targetDistanceChange *= maxFishVerticalSpeed;}
            else targetDistanceChange *= MAX_REEL_SPEED;
        }
        else{
            targetDistanceChange = maxFishVerticalSpeed * fishStrengthRatio;
        }

        targetDistanceChange = Math.clamp(targetDistanceChange, -MAX_REEL_SPEED, maxFishVerticalSpeed)  * SPEED_MODIFIER;



        if (distanceXZ >= lineLenght) {
            if (targetDistanceChange > 0) {
                targetDistanceChange = 0f;
            }
        }


        fishComponent.distanceVelocity = lerp(fishComponent.distanceVelocity, targetDistanceChange, dt * LERP_MODIFIER);
        fishComponent.currentDistance += fishComponent.distanceVelocity;

    }

    private void CALCULATE_TENSION(float dt){
        float targetTension;
        if(fishComponent.orbitAngle >= fishComponent.initialAngle + targetAngle - 0.05 || fishComponent.orbitAngle <= fishComponent.initialAngle - targetAngle + 0.05){
            targetTension = (float) Math.clamp((anglerComponent.getSide() * fishComponent.side) - (1 - fishStrengthRatio), -1,0);
        }
        else{
            targetTension = (float) Math.clamp(anglerComponent.getHeight() + fishStrengthRatio, 0,1);
        }
        tension = lerp(tension, targetTension, dt * LERP_MODIFIER * 2f);
    }

    private void THRASH(@NonNullDecl Store<EntityStore> store, @NonNullDecl CommandBuffer<EntityStore> commandBuffer) {
        Vector3d thrashPos = new Vector3d(bobberPos.x, waterSurfaceParticleY, bobberPos.z);
        ParticleUtil.spawnParticleEffect("Water_Sprint", thrashPos, 0f, 0f, 0f, splashScale * 3, 1f, commandBuffer);
        SoundUtil.playSoundEvent3dToPlayer(player, fishComponent.getWaterMoveOutAudio(), SoundCategory.SFX, playerPos, store);

        if(random.nextFloat() <= CALCULATE_ESCAPE_CHANCE()){
            STOP_FISHING();
        }
    }

    private float CALCULATE_ESCAPE_CHANCE(){
        return (float) Math.clamp(( Math.abs( fishComponent.orbitAngle - fishComponent.initialAngle ) * ( Math.clamp( (tension * -1) , 0 , 1 )) /2f ) + 0.01f , 0f , 1f);
    }

    private void MANAGE_BEHAVIOR(float dt, @NonNullDecl Store<EntityStore> store, @NonNullDecl CommandBuffer<EntityStore> commandBuffer){
        if (!fishComponent.type.hasMultipleBehaviors()) {
            targetAngle = lerp(targetAngle, targetAngleLerp, dt);
            return;
        }

        if (!isTelegraphing && timeTilChangeBehaviour >= BEHAVIOR_DURATION - TELEGRAPH_DURATION) {
            nextBehavior = fishComponent.type.getNextBehavior(behavior, random);
            isTelegraphing = true;
            telegraphTimer = TELEGRAPH_DURATION;
            PLAY_TELEGRAPH_CUE(nextBehavior, store, commandBuffer);
        }

        if (isTelegraphing) {
            telegraphTimer -= dt;
            if (telegraphTimer <= 0f) {
                behavior = nextBehavior;
                fishStrengthRatio = behavior.strengthRatio;
                targetAngleLerp = behavior.targetAngle;
                isTelegraphing = false;
                nextBehavior = null;
                timeTilChangeBehaviour = 0f;
            }
        }

        targetAngle = lerp(targetAngle, targetAngleLerp, dt);
    }

    private void PLAY_TELEGRAPH_CUE(FishBehavior upcoming, @NonNullDecl Store<EntityStore> store, @NonNullDecl CommandBuffer<EntityStore> commandBuffer) {
        Vector3d cuePos = new Vector3d(bobberPos.x, waterSurfaceParticleY, bobberPos.z);
        switch (upcoming) {
            case PULLING -> {
                ParticleUtil.spawnParticleEffect("Fishing_Telegraph_Pull", cuePos, 0f, 0f, 0f, splashScale * 1.4f, 1.0f, commandBuffer);
                if (fishComponent.getTelegraphPullAudio() != 0) {
                    SoundUtil.playSoundEvent3dToPlayer(player, fishComponent.getTelegraphPullAudio(), SoundCategory.SFX, playerPos, store);
                }
            }
            case THRASHING -> {
                ParticleUtil.spawnParticleEffect("Fishing_Telegraph_Thrash", cuePos, 0f, 0f, 0f, splashScale * 1.4f, 1.0f, commandBuffer);
                if (fishComponent.getTelegraphThrashAudio() != 0) {
                    SoundUtil.playSoundEvent3dToPlayer(player, fishComponent.getTelegraphThrashAudio(), SoundCategory.SFX, playerPos, store);
                }
            }
            case BALANCED -> {
                ParticleUtil.spawnParticleEffect("Fishing_Telegraph_Balanced", cuePos, 0f, 0f, 0f, splashScale * 1.2f, 1.0f, commandBuffer);
                if (fishComponent.getTelegraphBalancedAudio() != 0) {
                    SoundUtil.playSoundEvent3dToPlayer(player, fishComponent.getTelegraphBalancedAudio(), SoundCategory.SFX, playerPos, store);
                }
            }
        }
    }

    private void INCREASE_TIMERS_RESET_INPUT(float dt, AnglerComponent anglerComponent) {
        anglerComponent.setSide(0);
        anglerComponent.setHeight(0);
        timeTilChangeBehaviour += dt;
        timeSameSide += dt;
        totalTime += dt;
        timeTilSwimSound += dt;
        timeTilReelSound += dt;
        timeTilPullParticle += dt;
        timeTilRippleParticle += dt;
        timeTilThrash += dt;
    }

    private void PLAY_ROD_SFX(@NonNullDecl Store<EntityStore> store, AnglerComponent anglerComponent, FishComponent fishComponent, Ref<EntityStore> player, Vector3d playerPos) {
        // play reel in / reel out / max tension SFX
        if (timeTilReelSound >= 0.3f) {
            if (tension < maxTension) {
                if (fishComponent.distanceVelocity > 0) {
                    SoundUtil.playSoundEvent3dToPlayer(player, anglerComponent.getReelOutAudio(), SoundCategory.SFX, playerPos, store);
                } else if (fishComponent.distanceVelocity <= 0) {
                    SoundUtil.playSoundEvent3dToPlayer(player, anglerComponent.getReelInAudio(), SoundCategory.SFX, playerPos, store);
                }
            } else {
                SoundUtil.playSoundEvent3dToPlayer(player, anglerComponent.getMaxTensionAudio(), SoundCategory.SFX, playerPos, store);
            }
            timeTilReelSound = 0f;
        }
    }

    private void MANAGE_FISH_STAMINA(float dt, FishComponent fishComponent) {
        // TODO revamp fish stamina or just remove it completely

        if (fishComponent.currentStamina <= 0f) {
            fishRested = false;
        }
        if (fishComponent.currentStamina >= fishComponent.type.maxStamina && !fishRested) {
            fishComponent.currentStamina = fishComponent.type.maxStamina;
            fishRested = true;
        }
        if (fishRested) {
            fishComponent.currentStamina -= dt;
        } else {
            fishComponent.currentStamina += (dt * fishComponent.type.staminaRegen);
        }
    }

    private void MANAGE_TENSION(float dt, @NonNullDecl Store<EntityStore> store, AnglerComponent anglerComponent, PlayerRef playerRef, Ref<EntityStore> player, Vector3d playerPos) {

        if (tension >= maxTension) {
            CameraControllerEvent.dispatch(player, CameraState.STRUGGLE, timeAtMaxTension / 10f); // esse 40f é pra transformar o intervalo de 0-2 em 0-0.05 (intensidade do camera shake é mais sensível)
            timeAtMaxTension += dt;
        } else {
            if(timeAtMaxTension > 0) {timeAtMaxTension -= dt * 1.5f;}
            else timeAtMaxTension = 0;
        }
        if (timeAtMaxTension >= 2) {
            SoundUtil.playSoundEvent3dToPlayer(player, anglerComponent.getLineBreakAduio(), SoundCategory.SFX, playerPos, store);
            STOP_FISHING();
        }
    }

    private void SET_CURRENT_FISH_STRENGTH(@NonNullDecl Store<EntityStore> store, FishComponent fishComponent, Ref<EntityStore> player, Vector3d bobberPos) {
        if (!fishRested) { //TODO revamp how stamina works
            fishTotalStrength = fishBaseStrength * fishComponent.type.tiredFishStrenghtModifier;
            if (timeTilSwimSound >= 1.1f) {
                timeTilSwimSound = 0f;
                if (fishComponent.getSwimSlowAudio() != 0)
                    SoundUtil.playSoundEvent3dToPlayer(player, fishComponent.getSwimSlowAudio(), SoundCategory.SFX,
                            bobberPos, store);
            }

        } else {
            if (timeTilSwimSound >= 1.1f) {
                timeTilSwimSound = 0f;
                if (fishComponent.getSwimFastAudio() != 0)
                    SoundUtil.playSoundEvent3dToPlayer(player, fishComponent.getSwimFastAudio(), SoundCategory.SFX,
                            bobberPos, store);
            }

            fishTotalStrength = fishBaseStrength;
        }
        if (isTelegraphing) {
            fishTotalStrength *= 0.65f;
        }
        fishVerticalStrength = fishTotalStrength * fishStrengthRatio;
        fishHorizontalStrength = fishTotalStrength - fishVerticalStrength;
    }

    private void SET_ORBIT_ANGLE(float dt, @NonNullDecl FishComponent fishComponent, float maxFishHorizontalSpeed) {

        float fishForceVector = (fishHorizontalStrength * fishComponent.side) / (Math.abs(playerHorizontalStrength) + fishHorizontalStrength);

        if(Math.signum(playerHorizontalStrength) != Math.signum(fishComponent.side)){fishComponent.orbitVelocity = Math.max(maxFishHorizontalSpeed,MAX_REEL_SPEED) * fishComponent.side;}
        else fishComponent.orbitVelocity = fishForceVector * maxFishHorizontalSpeed;

        //fishComponent.orbitVelocity = lerp(fishComponent.orbitVelocity, targetOrbitVelocity, dt * ORBIT_LERP_MODIFIER);
        //fishComponent.orbitAngle += fishComponent.orbitVelocity * ORBIT_SPEED_MODIFIER;
        fishComponent.orbitAngle = Math.clamp(lerp((float)fishComponent.orbitAngle,targetAngle * fishComponent.side,dt * fishComponent.orbitVelocity ), fishComponent.initialAngle - targetAngle, fishComponent.initialAngle + targetAngle);
    }

    private void ChangeSides(@NonNullDecl FishComponent fishComponent) {
        fishComponent.side *= -1;
        // targetAngle = newAngle(fishComponent.type.maxAngle);

        timeTilSideChange = newTimeTilSideChange(fishComponent.type.minTimeToChangeSides,fishComponent.type.maxTimeToChangeSides) * 3f;
        timeSameSide = 0f;
    }

    private void GET_REEL_PLAYER_INPUT(@NonNullDecl CommandBuffer<EntityStore> commandBuffer, Vector3d bobberPos, Vector3d playerPos, Ref<EntityStore> player, @NonNullDecl AnglerComponent anglerComponent) {

        double mappedSide = 0;
        double mappedHeight = 0;

        if(anglerComponent.isReeling()) {
            var playerToBobber = new Vector3d(bobberPos).sub(playerPos).normalize();
            var playerHeadRotation = commandBuffer.getComponent(player, HeadRotation.getComponentType());
            var playerHeadDirection = playerHeadRotation.getDirection().normalize();

            double rawSide = ((playerHeadDirection.x * playerToBobber.z) - (playerHeadDirection.z * playerToBobber.x)) * 3f;
            double rawHeight = (playerHeadRotation.getRotation().pitch() / 1.56f) * 8f;

            rawSide = Math.clamp(rawSide, -1f, 1f);
            rawHeight = Math.clamp(rawHeight, -1f, 1f);

            double absSide = Math.abs(rawSide);
            double absHeight = Math.abs(rawHeight);

            double sum = absSide + absHeight;

            if (sum > 0) {
                double scale = Math.max(absSide, absHeight) / sum;
                mappedSide = rawSide * scale;
                mappedHeight = rawHeight * scale;
            }

            anglerComponent.setHeight(mappedHeight);
            anglerComponent.setSide(mappedSide);
        }

        playerVerticalStrength = (float) mappedHeight * anglerComponent.getAnglerStrenght();
        playerHorizontalStrength = (float) mappedSide * anglerComponent.getAnglerStrenght();
    }

    private float newTimeTilSideChange(float MIN_TIME, float MAX_TIME) {
        return MIN_TIME + random.nextFloat() * (MAX_TIME - MIN_TIME);
    }

    private float newAngle(float MAX_ANGLE) {
        var MIN_ANGLE = 0.2f;
        return MIN_ANGLE + random.nextFloat() * (MAX_ANGLE - MIN_ANGLE);
    }

    private float lerp(float start, float end, float t) {
        return start + t * (end - start);
    }

    private void STOP_FISHING(){
        isInitialized = false;
        StopFishingEvent.dispatch(player);
    }

    private void initialize(ArchetypeChunk<EntityStore> archetypeChunk, int index, Store<EntityStore> store) {
        this.fishComponent = archetypeChunk.getComponent(index, FishComponent.getComponentType());
        this.player = store.getExternalData().getRefFromUUID(fishComponent.getPlayerId());
        this.playerRef = store.getComponent(player, PlayerRef.getComponentType());
        this.playerObj = store.getComponent(player, Player.getComponentType());

        this.world = store.getExternalData().getWorld();
        this.bobberTransform = archetypeChunk.getComponent(index, TransformComponent.getComponentType());
        this.playerTransform = store.getComponent(player, TransformComponent.getComponentType());
        this.anglerComponent = store.getComponent(player, AnglerComponent.getComponentType());

        this.fishBaseStrength = fishComponent.type.strength;
        this.fishTotalStrength = fishBaseStrength;
        this.playerBaseStrength = anglerComponent.getAnglerStrenght();
        this.rodMaxTension = anglerComponent.getMaxTension();
        this.customHud = playerObj.getHudManager().getCustomHud("FishingHudKey");
        this.lastReelState = 0;


        this.thrashingCD = 1.5f - (fishComponent.type.speed / 100);
        this.maxFishHorizontalSpeed = (fishComponent.type.speed / 100.0f) * 0.5f;
        this.maxFishVerticalSpeed = (fishComponent.type.speed/100f) * 0.3f;
        this.splashScale = fishComponent.type.getSizeClass().particleScale;
        this.initalPlayerPosition = new Vector3d(playerTransform.getPosition());
        this.baseBobberY = bobberTransform.getPosition().y;
        this.waterSurfaceParticleY = Math.round(baseBobberY) + 0.1;
        this.apparentDistance = fishComponent.currentDistance;
        this.behavior = fishComponent.type.getInitialBehavior(random);
        this.fishStrengthRatio = this.behavior.strengthRatio;
        this.targetAngleLerp = this.behavior.targetAngle;
        this.nextBehavior = null;
        this.isTelegraphing = false;
        this.telegraphTimer = 0f;

        // Reset session state for new minigame
        this.tension = 0f;
        this.totalTime = 0f;
        this.timeTilThrash = 0f;
        this.timeAtMaxTension = 0f;
        this.fishRested = true;
        this.timeTilReelSound = 0f;
        this.timeTilSwimSound = 0f;
        this.timeTilPullParticle = 0f;
        this.timeTilRippleParticle = 0f;
        this.timeSameSide = 0f;
        this.reelingIn = false;
        this.timeTilChangeBehaviour = 0f;

        this.isInitialized = true;
    }

    @Override
    public String toString() {
        return "FishingSystem{" +
                "Tension= " + tension +
                '}';
    }
}
