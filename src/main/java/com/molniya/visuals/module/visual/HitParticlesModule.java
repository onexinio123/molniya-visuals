package com.molniya.visuals.module.visual;

import com.molniya.visuals.module.Module;
import com.molniya.visuals.theme.Theme;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.math.Vec3d;

public class HitParticlesModule extends Module {
    public HitParticlesModule() { super("Hit Particles", Category.VISUAL); }

    @Override public void applyDefaults() {
        cfg.numbers.putIfAbsent("count", 12.0);
        cfg.numbers.putIfAbsent("size", 1.0);
        cfg.numbers.putIfAbsent("life", 20.0);
        cfg.colors.putIfAbsent("normal", "#4FC3F7");
        cfg.colors.putIfAbsent("crit", "#FF5252");
    }

    @Override public void onAttack(Entity target) {
        if (mc.world == null || mc.player == null) return;
        boolean crit = isCrit();
        int color = Theme.parse(cfg.colors.get(crit ? "crit" : "normal"));
        Vec3d c = target.getPos().add(0, target.getHeight() * 0.5, 0);
        int n = (int) num("count", 12) * (crit ? 2 : 1);
        for (int i = 0; i < n; i++) {
            double vx = (mc.world.random.nextDouble() - .5) * .4;
            double vy = (mc.world.random.nextDouble() - .2) * .4;
            double vz = (mc.world.random.nextDouble() - .5) * .4;
            // В 1.21.2+ DustParticleEffect принимает int-цвет; в старых версиях конструктор другой
            Particle p = mc.particleManager.addParticle(
                    new DustParticleEffect(color, (float) num("size", 1.0)), c.x, c.y, c.z, vx, vy, vz);
            if (p != null) p.setMaxAge((int) num("life", 20));   // настраиваемое время жизни
        }
    }

    /** Клиентская аппроксимация ванильного условия крита (окончательно решает сервер). */
    private boolean isCrit() {
        var p = mc.player;
        return p.fallDistance > 0f && !p.isOnGround() && !p.isClimbing() && !p.isTouchingWater()
                && !p.hasStatusEffect(StatusEffects.BLINDNESS)
                && !p.hasVehicle() && !p.isSprinting() && p.getAttackCooldownProgress(0.5f) > 0.9f;
    }
}
