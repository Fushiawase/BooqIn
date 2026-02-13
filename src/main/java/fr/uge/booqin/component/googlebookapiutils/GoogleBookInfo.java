package fr.uge.booqin.component.googlebookapiutils;

import java.util.List;

public record GoogleBookInfo(String title, List<String> authors, String publishedDate, List<Isbn> industryIdentifiers) {
    public boolean hasImportantNullField() {
        return title == null || authors == null || publishedDate == null || industryIdentifiers == null;
    }
}
