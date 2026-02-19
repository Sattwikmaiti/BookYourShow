package com.moviebooking.search.services;

import java.util.List;

public interface MovieSearchService {

    List<String> searchByPrefix(String query);

    void refreshTrieFromCache();
}
