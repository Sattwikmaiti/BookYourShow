package com.moviebooking.search.ServiceImplementation;

import com.moviebooking.search.model.MovieDocument;
import com.moviebooking.search.service.MovieCatalogProvider;
import com.moviebooking.search.services.MovieSearchService;
import com.moviebooking.search.trie.MovieTrie;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieSearchServiceImpl implements MovieSearchService {

    private static final Logger log = LoggerFactory.getLogger(MovieSearchServiceImpl.class);

    private final MovieTrie trie = new MovieTrie();
    private final MovieCatalogProvider movieCatalogProvider;

    public MovieSearchServiceImpl(MovieCatalogProvider movieCatalogProvider) {
        this.movieCatalogProvider = movieCatalogProvider;
    }

    @Override
    @Cacheable(value = "search", key = "#query", unless = "#result.isEmpty()")
    public List<String> searchByPrefix(String query) {
        return trie.searchByPrefix(query);
    }

    @Override
    public void refreshTrieFromCache() {
        List<MovieDocument> movies = movieCatalogProvider.getMovies();
        trie.clear();
        movies.forEach(m -> trie.insert(m.getTitle() != null ? m.getTitle() : ""));
        log.info("Trie refreshed with {} movies (cache-aside)", movies.size());
    }
}
