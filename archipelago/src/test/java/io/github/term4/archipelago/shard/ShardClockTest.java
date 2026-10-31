package io.github.term4.archipelago.shard;

import io.github.term4.archipelago.testsupport.HeadlessServerTest;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShardClockTest extends HeadlessServerTest {

    @Test
    void throwingHookKeepsTicking() {
        Shard shard = new Shard(instance);
        AtomicInteger thrown = new AtomicInteger();
        AtomicInteger after = new AtomicInteger();
        Runnable bad = shard.onTick(t -> {
            thrown.incrementAndGet();
            throw new IllegalStateException("boom");
        });
        Runnable good = shard.onTick(t -> after.incrementAndGet());
        try {
            for (int i = 0; i < 4; i++) tick();
            assertTrue(thrown.get() >= 3, "the throwing hook keeps being called");
            assertEquals(thrown.get(), after.get(), "and the hook after it runs every tick too");
        } finally {
            bad.run();
            good.run();
        }
    }

    @Test
    void destroyStopsTheClock() {
        ShardManager manager = new ShardManager();
        Shard shard = manager.create(instance, "clock1");
        AtomicInteger ticks = new AtomicInteger();
        shard.onTick(t -> ticks.incrementAndGet()); // never removed
        tick();
        tick();
        manager.destroy(shard);
        int atDestroy = ticks.get();
        tick();
        tick();
        assertEquals(atDestroy, ticks.get(), "a left-over hook no longer ticks");

        shard.onTick(t -> ticks.incrementAndGet());
        tick();
        assertEquals(atDestroy, ticks.get(), "nor does one added after");
    }

    @Test
    void destroyedShardRefusesEntities() {
        ShardManager manager = new ShardManager();
        Shard shard = manager.create(instance, "clock2");
        manager.destroy(shard);
        LivingEntity zombie = new LivingEntity(EntityType.ZOMBIE);
        try {
            assertThrows(IllegalStateException.class, () -> shard.spawn(zombie, new Pos(8, 65, 8)));
            assertThrows(IllegalStateException.class, () -> shard.transfer(zombie));
        } finally {
            zombie.remove();
        }
    }
}
