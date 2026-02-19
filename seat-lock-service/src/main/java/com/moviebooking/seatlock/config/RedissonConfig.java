package com.moviebooking.seatlock.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class RedissonConfig {

    /** Comma-separated Redis addresses for Redlock (e.g. redis://localhost:6379,redis://localhost:6380,redis://localhost:6381). */
    @Value("${redisson.addresses:redis://localhost:6379,redis://localhost:6380,redis://localhost:6381}")
    private String redisAddresses;

    @Bean
    public List<RedissonClient> redissonClients() {
        String[] addresses = redisAddresses.split(",");
        List<RedissonClient> clients = new ArrayList<>(addresses.length);
        for (String addr : addresses) {
            String trimmed = addr.trim();
            Config config = new Config();
            config.useSingleServer().setAddress(trimmed);
            clients.add(Redisson.create(config));
        }
        return clients;
    }

    @Bean
    public RedLockProvider redLockProvider(List<RedissonClient> redissonClients) {
        return new RedLockProvider(redissonClients);
    }

    @Bean(destroyMethod = "shutdown")
    public RedissonClientsShutdown redissonClientsShutdown(List<RedissonClient> redissonClients) {
        return new RedissonClientsShutdown(redissonClients);
    }

    /** Calls shutdown on all Redisson clients when the context closes. */
    public static class RedissonClientsShutdown {
        private final List<RedissonClient> clients;

        public RedissonClientsShutdown(List<RedissonClient> clients) {
            this.clients = clients;
        }

        public void shutdown() {
            for (RedissonClient c : clients) {
                c.shutdown();
            }
        }
    }
}
