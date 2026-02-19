package com.moviebooking.search.trie;

import java.util.ArrayList;
import java.util.List;

/**
 * Trie for prefix-based movie title search. O(prefix length) lookup.
 */
public class MovieTrie {

    private final TrieNode root = new TrieNode();

    public void insert(String word) {
        if (word == null || word.isBlank()) return;
        TrieNode current = root;
        String lower = word.toLowerCase().trim();
        for (char c : lower.toCharArray()) {
            if (!Character.isLetter(c) && c != ' ') continue;
            current = current.getChildren().computeIfAbsent(c, k -> new TrieNode());
        }
        current.setEndOfWord(true);
    }

    public List<String> searchByPrefix(String prefix) {
        List<String> result = new ArrayList<>();
        if (prefix == null || prefix.isBlank()) return result;
        TrieNode node = findNode(prefix.toLowerCase().trim());
        if (node == null) return result;
        collectWords(node, prefix.trim(), result);
        return result;
    }

    private TrieNode findNode(String prefix) {
        TrieNode current = root;
        for (char c : prefix.toCharArray()) {
            if (!current.getChildren().containsKey(c)) return null;
            current = current.getChildren().get(c);
        }
        return current;
    }

    private void collectWords(TrieNode node, String prefix, List<String> result) {
        if (node.isEndOfWord()) result.add(prefix);
        node.getChildren().forEach((c, child) ->
                collectWords(child, prefix + c, result));
    }

    public void clear() {
        root.getChildren().clear();
    }
}
