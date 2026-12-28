package org.example.components;

import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;
import org.example.utils.FishType;

import java.util.UUID;


public class AnglerComponent implements Component<EntityStore> {
    private static ComponentType<EntityStore, AnglerComponent> TYPE;

    public static void setComponentType(ComponentType<EntityStore, AnglerComponent> type) {TYPE = type;}

    public static ComponentType<EntityStore, AnglerComponent> getComponentType(){ return TYPE;}

    @NullableDecl
    @Override
    public Component<EntityStore> clone(){
        return new AnglerComponent();
    }

    public AnglerComponent(){

        this.uiCommandBuilder = new UICommandBuilder();
        this.nextFish = FishType.NONE;

        reelInAudio = SoundEvent.getAssetMap().getIndex(REEL_IN_SFX);
        reelOutAudio = SoundEvent.getAssetMap().getIndex(REEL_OUT_SFX);
        lineBreakAduio = SoundEvent.getAssetMap().getIndex(LINE_BREAK_SFX);
        maxTensionAudio = SoundEvent.getAssetMap().getIndex(MAX_TENSION_SFX);
    }

    public AnglerComponent(float stamina, float staminaRegen) {
        this.uiCommandBuilder = new UICommandBuilder();
    }

    private boolean fishBiting = false;

    private boolean isFishing = false;

    public boolean isDebugMode() {
        return debugMode;
    }

    public void setDebugMode(boolean debugMode) {
        this.debugMode = debugMode;
    }

    public void toggleDebugMode(){
        this.debugMode = !this.debugMode;
    }


    private boolean debugMode = false;

    private UUID bobberId;

    public double getSide() {
        return side;
    }

    public void setSide(double side) {
        this.side = side;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public float getMaxTension() {
        return maxTension;
    }

    public UICommandBuilder uiCommandBuilder;
    private double side;
    private double height;

    public boolean isReeling() {
        return isReeling;
    }

    public void setReeling(boolean reeling) {
        isReeling = reeling;
    }

    public void switchReelingState(){
        this.setReeling(!this.isReeling());
    }

    private boolean isReeling;
    private float maxTension = 0.7f;

    public final String REEL_IN_SFX = "SFX_Reel_In";
    public final String REEL_OUT_SFX = "SFX_Reel_Out";
    public final String LINE_BREAK_SFX = "SFX_Line_Break";
    public final String MAX_TENSION_SFX = "SFX_Max_Tension";


    public int getReelInAudio() {
        return reelInAudio;
    }

    public int getReelOutAudio() {
        return reelOutAudio;
    }

    public int getMaxTensionAudio() {
        return maxTensionAudio;
    }

    public int getLineBreakAduio() {
        return lineBreakAduio;
    }

    public boolean isFishing() {
        return isFishing;
    }

    public void setFishing(boolean fishing) {
        isFishing = fishing;
    }

    public boolean isFishBiting() {
        return fishBiting;
    }

    public void setFishBiting(boolean fishBiting) {
        this.fishBiting = fishBiting;
    }

    public UUID getBobberId() {
        return bobberId;
    }

    public void setBobberId(UUID bobberRef) {
        this.bobberId = bobberRef;
    }

    public static float getDefaultStrenght(){return 5f;}

    public float getAnglerStrenght() {
        return 8f;
    }

    public void setNextFish(FishType nextFish){
        this.nextFish = nextFish;
    }
    public FishType getNextFish(){return this.nextFish;}

    private int reelInAudio;
    private int reelOutAudio;
    private int maxTensionAudio;
    private int lineBreakAduio;
    private FishType nextFish; //debug

}
