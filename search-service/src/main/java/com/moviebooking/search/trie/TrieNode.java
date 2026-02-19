package com.moviebooking.search.trie;

import java.util.HashMap;
import java.util.Map;

/**
 * Node for prefix Trie. Supports lowercase alphabetic search.
 */
public class TrieNode {

    private final Map<Character, TrieNode> children = new HashMap<>();
    private boolean endOfWord;

    public Map<Character, TrieNode> getChildren() {
        return children;
    }

    public boolean isEndOfWord() {
        return endOfWord;
    }

    public void setEndOfWord(boolean endOfWord) {
        this.endOfWord = endOfWord;
    }
}
