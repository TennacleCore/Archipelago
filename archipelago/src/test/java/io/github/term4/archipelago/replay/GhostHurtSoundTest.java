package io.github.term4.archipelago.replay;

import io.github.term4.archipelago.testsupport.FakePlayer;
import io.github.term4.archipelago.testsupport.HeadlessServerTest;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.network.packet.server.play.DamageEventPacket;
import net.minestom.server.network.packet.server.play.EntitySoundEffectPacket;
import net.minestom.server.network.packet.server.play.SoundEffectPacket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A replayed hit flashes the ghost but adds no sound: the recorded one already plays. */
class GhostHurtSoundTest extends HeadlessServerTest {

    @Test
    void aGhostHitIsSilent() {
        Ghost ghost = new Ghost("Recorded", null, null);
        ghost.setInstance(instance, new Pos(620.5, 64, 620.5)).join();
        FakePlayer viewer = FakePlayer.connect(instance, new Pos(622.5, 64, 620.5), "HurtWatcher");
        try {
            viewer.sent.clear();
            ghost.damage(DamageType.GENERIC, 0f);
            assertFalse(viewer.sent(DamageEventPacket.class).isEmpty(), "the flash still plays");
            assertTrue(viewer.sent(SoundEffectPacket.class).isEmpty() && viewer.sent(EntitySoundEffectPacket.class).isEmpty(),
                    "no sound of its own");
        } finally {
            viewer.player.remove();
            ghost.remove();
        }
    }
}
