package net.awyvrix.genetics.client.particles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

public class ChamberBubble extends TextureSheetParticle {
    protected ChamberBubble(ClientLevel level, double x, double y, double z,
                            double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
        this.setColor(0.2f, 0.5f, 0.7f);
        
        this.friction = 0.99F;
        this.gravity = 0.0F;
        this.quadSize = 0.12F;
        this.lifetime = 25 + this.random.nextInt(40);
        
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        float lifeProgress = (float) this.age / (float) this.lifetime;
        if (lifeProgress > 0.7F) {
            this.quadSize *= 0.85F;
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed) {
            return new ChamberBubble(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
        }
    }
}
