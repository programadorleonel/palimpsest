package com.palimpsest.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * Composite Multi-Part Hitbox synchronized every tick to animated bone transforms of SafeguardExarchBoss!
 * Enables precision targeting of Head (1.5x crit), Exposed Core Weakpoint (2.5x massive crit),
 * and Armored Carapace (0.7x glancing sparks).
 */
public class BossHitboxPart extends PartEntity<SafeguardExarchBoss> {

    public final String partName;
    private final EntityDimensions size;

    public BossHitboxPart(SafeguardExarchBoss parent, String partName, float width, float height) {
        super(parent);
        this.partName = partName;
        this.size = EntityDimensions.scalable(width, height);
        this.refreshDimensions();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public boolean isPickable() { return true; }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !this.isInvulnerableTo(source) && this.getParent().hurtPart(this, source, amount);
    }

    @Override
    public boolean is(Entity entity) {
        return this == entity || this.getParent() == entity;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.size != null ? this.size : EntityDimensions.scalable(1.0F, 1.0F);
    }

    @Override
    public boolean shouldBeSaved() { return false; }
}
