package com.pyrodon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PyrodonEntity extends Monster {
    // ===== Настройки силы =====
    /** Во сколько раз уменьшается урон по боссу: 1024 * 100 = 102 400 эффективных HP. */
    private static final float TOUGHNESS = 100.0F;
    private static final float KILL_DAMAGE = 1000.0F;
    private static final double SIGHT = 128.0;
    private static final double BEAM_RANGE = 90.0;
    private static final double NOVA_RADIUS = 32.0;

    private final ServerBossEvent bossBar = new ServerBossEvent(
            Component.translatable("entity.pyrodon.pyrodon"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_20);

    private int beamTicks = 0;
    private int beamCooldown = 60;
    private int novaCooldown = 200;
    private int meteorCooldown = 120;

    public PyrodonEntity(EntityType<? extends PyrodonEntity> type, Level level) {
        super(type, level);
        this.xpReward = 5000;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1024.0)
                .add(Attributes.ARMOR, 20.0)
                .add(Attributes.ARMOR_TOUGHNESS, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 200.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
                .add(Attributes.STEP_HEIGHT, 3.0)
                .add(Attributes.FOLLOW_RANGE, SIGHT);
    }

    /** Кого убивать: всё живое, кроме креатива, наблюдателей и других пиродонов. */
    private boolean isPrey(LivingEntity e) {
        if (e == this || !e.isAlive() || e instanceof PyrodonEntity || e instanceof ArmorStand) return false;
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator();
        return true;
    }

    private void slay(LivingEntity e) {
        if (e instanceof EnderDragon) {
            e.kill(); // дракон не получает обычный урон от мобов
            return;
        }
        e.hurt(damageSources().indirectMagic(this, this), KILL_DAMAGE);
        e.igniteForSeconds(10);
    }

    private void slayAround(double radius) {
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(radius), this::isPrey)) {
            slay(e);
        }
    }

    private LivingEntity findPrey() {
        LivingEntity best = null;
        double bestDist = SIGHT * SIGHT;
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(SIGHT), this::isPrey)) {
            double d = distanceToSqr(e);
            if (d < bestDist) {
                bestDist = d;
                best = e;
            }
        }
        return best;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel world = (ServerLevel) level();
        bossBar.setProgress(getHealth() / getMaxHealth());

        LivingEntity target = getTarget();
        if (target != null && !isPrey(target)) {
            setTarget(null);
            target = null;
        }
        if (tickCount % 10 == 0) {
            LivingEntity nearest = findPrey();
            if (nearest != null) {
                setTarget(nearest);
                target = nearest;
            }
        }

        // регенерация: около 2000 эффективных HP в секунду
        if (tickCount % 10 == 0) heal(10.0F);
        // смертельная аура вблизи
        if (tickCount % 10 == 0) slayAround(3.0);
        if (tickCount % 10 == 0) breakBlocks(world);

        world.sendParticles(ParticleTypes.FLAME, getX(), getY() + 6, getZ(), 6, 3, 2, 3, 0.02);

        if (beamCooldown > 0) beamCooldown--;
        if (novaCooldown > 0) novaCooldown--;
        if (meteorCooldown > 0) meteorCooldown--;
        if (target == null) {
            beamTicks = 0;
            return;
        }

        getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (distanceToSqr(target) > 36) {
            if (!getNavigation().moveTo(target, 1.2)) {
                getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.2);
            }
        }

        // огненный луч: 1 секунда зарядки, 2 секунды огня
        if (beamTicks == 0 && beamCooldown == 0 && distanceTo(target) < BEAM_RANGE && hasLineOfSight(target)) {
            beamTicks = 60;
            playSound(SoundEvents.ENDER_DRAGON_GROWL, 8.0F, 0.6F);
        }
        if (beamTicks > 0) {
            beamTicks--;
            if (beamTicks < 40) fireBeam(world, target);
            else world.sendParticles(ParticleTypes.LAVA, getX(), getY() + 7, getZ(), 10, 1, 1, 1, 0);
            if (beamTicks == 0) beamCooldown = 80;
        }

        // огненная сверхновая
        if (novaCooldown == 0 && distanceTo(target) < NOVA_RADIUS) {
            novaCooldown = 300;
            playSound(SoundEvents.WARDEN_SONIC_BOOM, 8.0F, 0.5F);
            world.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 3, getZ(), 12, 10, 2, 10, 0);
            world.sendParticles(ParticleTypes.FLAME, getX(), getY() + 2, getZ(), 1500, 4, 1, 4, 1.2);
            slayAround(NOVA_RADIUS);
        }

        // метеоритный удар по цели, достаёт и за укрытием
        if (meteorCooldown == 0) {
            meteorCooldown = 100;
            world.explode(this, target.getX(), target.getY() + 1, target.getZ(),
                    6.0F, true, Level.ExplosionInteraction.MOB);
            slay(target);
        }
    }

    private void fireBeam(ServerLevel world, LivingEntity target) {
        Vec3 start = position().add(0, 6.5, 0);
        Vec3 dir = target.getBoundingBox().getCenter().subtract(start).normalize();
        Vec3 end = start.add(dir.scale(BEAM_RANGE));
        for (double d = 4; d < BEAM_RANGE; d += 1.0) {
            Vec3 p = start.add(dir.scale(d));
            world.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 4, 0.4, 0.4, 0.4, 0.01);
        }
        if (beamTicks % 5 != 0) return;
        for (LivingEntity e : world.getEntitiesOfClass(LivingEntity.class,
                new AABB(start, end).inflate(3), this::isPrey)) {
            if (e.getBoundingBox().inflate(2).clip(start, end).isPresent()) slay(e);
        }
    }

    private void breakBlocks(ServerLevel world) {
        if (!world.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        AABB box = getBoundingBox().inflate(1.0, 0, 1.0);
        for (BlockPos pos : BlockPos.betweenClosed(
                (int) Math.floor(box.minX), (int) Math.floor(box.minY) + 1, (int) Math.floor(box.minZ),
                (int) Math.floor(box.maxX), (int) Math.floor(box.maxY), (int) Math.floor(box.maxZ))) {
            BlockState state = world.getBlockState(pos);
            float hardness = state.getDestroySpeed(world, pos);
            // бедрок и обсидиан остаются целыми
            if (!state.isAir() && hardness >= 0 && hardness < 50) {
                world.destroyBlock(pos, false, this);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() == this) return false;
        return super.hurt(source, amount);
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        super.actuallyHurt(source, amount / TOUGHNESS);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossBar.removePlayer(player);
    }
}
