package com.pocketgov.model.search;

import com.pocketgov.repository.FileInfo;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter class that wraps a FileInfo object to make it searchable.
 * Implements the Searchable interface required by Evaluator.
 */
public class FileInfoAdapter implements Evaluator.Searchable {

    private final FileInfo file;
    private List<String> tags;

    public FileInfoAdapter(FileInfo file, List<String> tags) {
        this.file = file;
        this.tags = tags;
    }

    public FileInfo getOriginalFile() {
        return file;
    }

    /**
     * Converts FileInfo attributes into a list of searchable strings.
     * Includes the file name split into tokens, file type, and year/month from the createdTime.
     */
    @Override
    public List<SearchField> getSearchFields() {
        List<SearchField> fields = new ArrayList<>();

        // 文件名关键词 → 作为 keyword
        String name = file.getName();
        if (name != null) {
            String[] parts = name.split("[_\\-\\s.]");
            for (String part : parts) {
                if (!part.isBlank()) {
                    fields.add(new SearchField(SearchField.Type.KEYWORD, part));
                }
            }
        }

        if (file.getType() != null) {
            fields.add(new SearchField(SearchField.Type.KEYWORD, file.getType().name()));
        }

        if (file.getCreatedTime() != null) {
            ZonedDateTime date = file.getCreatedTime().atZone(ZoneId.systemDefault());
            fields.add(new SearchField(SearchField.Type.TIME, date.toString())); // yyyy-MM-dd
        }

        return fields;
    }
}