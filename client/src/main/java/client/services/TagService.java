package client.services;

import com.google.inject.Inject;
import commons.BasicNote;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TagService {

    private final Set<String> tags = new HashSet<>(); // Maintain a list of unique tags

    /**
     * Extracts tags from the given content and adds them to the tag list.
     * @param content The content to extract tags from.
     * @return A set of tags found in the content.
     */


    /// /////////////////
    public Set<String> extractTags(String content) {
        if (content == null || content.isEmpty()) {
            return Set.of(); // Return an empty set for invalid content
        }

        try {
            Pattern tagPattern = Pattern.compile("#([a-zA-Z][a-zA-Z0-9_]*)(\\s|$)");
            Matcher matcher = tagPattern.matcher(content);

            Set<String> foundTags = new HashSet<>();
            while (matcher.find()) {
                String tag = matcher.group(1); // Extract the tag
                foundTags.add(tag);            // Add only complete tags
                tags.add(tag);                 // Add to the main tag list
            }

            // Debugging: Log the extracted tags
            //System.out.println("Extracted tags: " + foundTags);

            return foundTags;
        } catch (Exception e) {
            System.err.println("Error extracting tags: " + e.getMessage());
            return Set.of();
        }
    }

/// ///////////////////////

    /**
     * Get all tags in the system.
     * @return A set of all unique tags.
     */
    public Set<String> getAllTags() {
        return new HashSet<>(tags); // Return a copy of the tags set
    }

    /**
     * Clears all tags in the system.
     */
    public void clearTags() {
        tags.clear();
    }

    /**
     * Makes the tag clickable by returning its HTML/JavaFX representation.
     * @param tag The tag to make clickable.
     * @return The clickable representation of the tag.
     */
    public String makeTagClickable(String tag) {
        return String.format("<a href='#' onclick='handleTagClick(\"%s\")'>#%s</a>", tag, tag);
    }

    /**
     * Handles the event of clicking a tag.
     * @param tag The tag that was clicked.
     */
    public void handleTagClick(String tag) {
        // Logic for handling what happens when a tag is clicked
        System.out.println("Tag clicked: " + tag);
        // You could, for example, filter notes by this tag or navigate to a tag-specific view
    }

    // In NoteService

    private TagService tagService;

    @Inject
    public void NoteService(TagService tagService) {
        this.tagService = tagService;
    }

    public void updateTagsForNoteContent(BasicNote note) {
        if (note != null && note.getContent() != null) {
            Set<String> extractedTags = extractTags(note.getContent());
            note.setTags(extractedTags); // Assign the extracted tags to the note
        }
    }


    public void updateMenuWithTags() {
        Set<String> allTags = tagService.getAllTags();
        for (String tag : allTags) {
            String clickableTag = tagService.makeTagClickable(tag);
            // Add `clickableTag` to the UI menu dynamically
            System.out.println("Menu item added: " + clickableTag);
        }
    }

    public void removeUnusedTags(String content) {
        Set<String> currentTags = extractTags(content);
        tags.removeIf(tag -> !currentTags.contains(tag)); // Remove tags not in the current content
    }
/// ////////////////// updated 6:26
    public void updateGlobalTags(List<BasicNote> allNotes) {
        tags.clear(); // Clear existing tags
        for (BasicNote note : allNotes) {
            extractTags(note.getContent()); // Extract tags and add to global tags set
        }
    }


    /// ///////////////

}

