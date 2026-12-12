package com.tilematch.model;

/**
 * Kontrak untuk objek papan yang dapat dicocokkan satu sama lain.
 */
public interface Matchable {
    /**
     * Mengembalikan kunci pencocokan unik untuk tipe simbol/item.
     */
    String getMatchKey();

    /**
     * Memeriksa apakah objek ini cocok dengan objek Matchable lain.
     */
    boolean matches(Matchable other);
}
