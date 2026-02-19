package com.moviebooking.seatlock.config;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.redisson.RedissonRedLock;

import java.util.List;

/**
 * Provides a Redlock (RLock) for a given key across multiple Redis instances.
 * Lock is acquired only when a majority (N/2 + 1) of instances grant it.
 * RedissonRedLock.forceUnlock() throws UnsupportedOperationException, so we
 * forceUnlock each underlying lock individually.
 */
public class RedLockProvider {

    private final List<RedissonClient> clients;

    public RedLockProvider(List<RedissonClient> clients) {
        this.clients = clients;
    }

    public RLock getLock(String key) {
        RLock[] locks = clients.stream()
                .map(c -> c.getLock(key))
                .toArray(RLock[]::new);
        return new RedissonRedLock(locks);
    }

    /** Force-unlock by key. RedissonRedLock doesn't support forceUnlock, so we unlock each underlying lock. */
    public void forceUnlockByKey(String key) {
        for (RedissonClient client : clients) {
            try {
                RLock lock = client.getLock(key);
                lock.forceUnlock();
            } catch (Exception ignored) {
            }
        }
    }
}
