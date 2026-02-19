package com.moviebooking.search.config;

import com.moviebooking.search.services.MovieSearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
public class TrieBootstrap {

    private static final Logger log = LoggerFactory.getLogger(TrieBootstrap.class);

    private final MovieSearchService movieSearchService;

    public TrieBootstrap(MovieSearchService movieSearchService) {
        this.movieSearchService = movieSearchService;
    }

    @Bean
    public ApplicationRunner initTrieAndCache() {
        return args -> {
            movieSearchService.refreshTrieFromCache();
            log.info("Trie initialized (cache-aside: Redis -> DB -> empty)");
        };
    }

    @Scheduled(cron = "${movie.search.trie-reload-cron:0 */5 * * * ?}")
    public void reloadTrie() {
        movieSearchService.refreshTrieFromCache();
    }
}
