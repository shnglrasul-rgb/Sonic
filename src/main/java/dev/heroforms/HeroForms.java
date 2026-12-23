package dev.heroforms;

import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

public class HeroForms implements ModInitializer {
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("heroforms", path);
    }

    public static final AttachmentType<Boolean> ACTIVE = AttachmentRegistry.create(id("active"), b -> b
            .persistent(Codec.BOOL)
            .copyOnDeath()
            .syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()));

    private static final Map<String, Long> READY_AT = new HashMap<>();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(ActionPayload.TYPE, ActionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ActionPayload.TYPE,
                (payload, context) -> handle(context.player(), payload.action()));

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                !(source.is(DamageTypeTags.IS_FALL) && entity.getAttachedOrElse(ACTIVE, false)));

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (!p.getAttachedOrElse(ACTIVE, false)) continue;
                if (p.isSprinting()) particles(p, 3);
                if (server.getTickCount() % 10 != 0) continue;
                p.addEffect(new MobEffectInstance(MobEffects.SPEED, 30, 5, false, false));
                p.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 30, 1, false, false));
                AttributeInstance step = p.getAttribute(Attributes.STEP_HEIGHT);
                if (step != null) step.addOrUpdateTransientModifier(
                        new AttributeModifier(id("step"), 0.5, AttributeModifier.Operation.ADD_VALUE));
            }
        });
    }

    private static void particles(ServerPlayer p, int count) {
        ((ServerLevel) p.level()).sendParticles(ParticleTypes.ELECTRIC_SPARK,
                p.getX(), p.getY() + 0.8, p.getZ(), count, 0.3, 0.5, 0.3, 0.05);
    }

    private static void handle(ServerPlayer p, int action) {
        if (!p.isAlive() || p.isSpectator()) return;
        boolean active = p.getAttachedOrElse(ACTIVE, false);
        if (action == 0) {
            p.setAttached(ACTIVE, !active);
            if (active) {
                p.removeEffect(MobEffects.SPEED);
                p.removeEffect(MobEffects.JUMP_BOOST);
                AttributeInstance step = p.getAttribute(Attributes.STEP_HEIGHT);
                if (step != null) step.removeModifier(id("step"));
            }
            particles(p, 40);
            return;
        }
        if (!active) return;
        long now = System.currentTimeMillis();
        String key = p.getUUID() + ":" + action;
        if (now < READY_AT.getOrDefault(key, 0L)) return;
        READY_AT.put(key, now + (action == 1 ? 2000 : 3000));

        ServerLevel level = (ServerLevel) p.level();
        Vec3 look = p.getLookAngle();
        Vec3 dir = new Vec3(look.x, 0, look.z).normalize();
        if (action == 1) {
            p.setDeltaMovement(dir.x * 2.5, 0.25, dir.z * 2.5);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class,
                    p.getBoundingBox().expandTowards(dir.scale(6)).inflate(0.5),
                    e -> e != p && e.isAlive())) {
                e.hurtServer(level, level.damageSources().playerAttack(p), 6);
            }
        } else {
            p.setDeltaMovement(dir.x * 0.4, 1.3, dir.z * 0.4);
        }
        p.hurtMarked = true;
        particles(p, 25);
    }
}
