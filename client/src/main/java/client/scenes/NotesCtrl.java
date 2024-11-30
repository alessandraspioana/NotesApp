package client.scenes;


import client.services.MarkdownService;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextArea;
import javafx.scene.web.WebView;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.apache.commons.lang3.StringUtils;


/**
 * this sets up the text area and WebView for now
 * (in general it will set up all the objects in the scene)
 * and it contains the click method that takes the text from the text area
 * and puts it into the label
 */
public class NotesCtrl {

    @FXML
    private TextArea textArea;

    @FXML
    private CheckBox checkBox;

    @FXML
    private TextArea errorBox;

    /**
     * The {@link WebView} used for displaying the rendered HTML version of the Markdown.
     */
    @FXML
    private WebView webView; // Rendered Markdown view

    /**
     * The {@link MarkdownService} used to convert Markdown text to HTML.
     */
    private final MarkdownService markdownService;

    /**
     * Constructs a new {@code NotesCtrl} with the given {@link MarkdownService}.
     *
     * @param markdownService the service responsible for converting Markdown text to HTML (found in client/services folder).
     */
    @Inject
    public NotesCtrl(MarkdownService markdownService) {
        this.markdownService = markdownService;
    }

    /**
     * Initializes the controller by setting up a listener for the {@link TextArea} and rendering
     * an initial empty state in the {@link WebView}.
     */
    public void initialize() {
        // Add a listener to the text area for live updates
        textArea.textProperty().addListener((observable, oldValue, newValue) -> {
            updatePreview(newValue);
        });

        // Render initial empty state
        updatePreview("");
    }


    /**
     * Updates the {@link WebView} with the HTML-rendered version of the provided Markdown text.
     *
     * @param markdownText the Markdown text to be rendered as HTML.
     */
    private void updatePreview(String markdownText) {
        try {
            String renderedHtml = markdownService.renderMarkdown(markdownText);

            webView.getEngine().loadContent(renderedHtml);

        } catch (Exception e) {
            webView.getEngine().loadContent("<p>Error rendering Markdown: " + e.getMessage() + "</p>");
        }
    }

    /**
     * this method shows the list of errors in the error box
     * as well as tweaking the editability of the text area
     */
    public void showErrors() {
        if(checkBox.isSelected()) {
            errorBox.setVisible(true);
            textArea.setEditable(false);

            String listOfErrors = "";
            for(String error: getErrors()) {
                listOfErrors += error + "\n";
            }
            errorBox.setText(listOfErrors);
        }
        else {
            textArea.setEditable(true);
            errorBox.setVisible(false);
        }
    }

    /**
     * this method checks every row that is written in the text area
     * and returns the error(s) for said row
     * and adds these to an
     * @return arrayList that will be returned to be used in showErrors
     */
    public List<String> getErrors() {
        List<String> errors = new ArrayList<>();

        String text = textArea.getText();
        Scanner textAreaScanner = new Scanner(text);

        int index = 0;
        String lastLine = "";
        while(textAreaScanner.hasNextLine()) {
            String line = textAreaScanner.nextLine();
            if(!line.isBlank()) {
                if (!spaceAfterHashtag(line) && onlyHashtags(line)) {
                    errors.add("Line " + (index + 1) + ": Consider adding a space after the #");
                }
                if (!spaceAfterHyphen(line)) {
                    errors.add("Line " + (index + 1) + ": Consider adding a space after the -");
                }
                if (!spaceAfterStar(line)) {
                    errors.add("Line " + (index + 1) + ": Consider adding a space after the *");
                }
                if (!spaceAfterNumberList(line)) {
                    errors.add("Line " + (index + 1) + ": Consider adding a space after the number");
                }
                if (!onlyHashtags(line)) {
                    errors.add("Line " + (index + 1) + ": Unfinished header");
                }
            }
            // Check for missing space between paragraphs
            if (!spaceBetweenParagraphs(line, lastLine) && index != 0) {
                errors.add("Line " + index + ": Consider leaving an empty line to initiate a new paragraph.");
            }
            index++;
            lastLine = line;
        }
        return errors;
    }

    /**
     * checks if there is a space after the hashtag so it starts a new header
     * @param line line of code that is being checked
     * @return whether the error shows up or not
     */
    private boolean spaceAfterHashtag(String line) {
        if(line.charAt(0) == '#') {
            if(line.length() == 1)
                return true;
            else if(line.charAt(1) != ' ')
                return false;
        }
        return true;
    }

    /**
     *
     * @param line line of code that is being checked
     * @return whether the error shows up or not
     */
    private boolean spaceAfterHyphen(String line) {
        if(line.charAt(0) == '-') {
            if(line.length() == 1)
                return true;
            else if(line.charAt(1) != ' ')
                return false;
        }
        return true;
    }

    /**
     *
     * @param line line of code that is being checked
     * @return whether the error shows up or not
     */
    private boolean spaceAfterStar(String line) {
        if(line.charAt(0) == '*') {
            if(line.length() == 1)
                return true;
            else if(line.charAt(1) != ' ')
                return false;
        }
        return true;
    }

    /**
     *
     * @param line line of code that is being checked
     * @return whether the error shows up or not
     */
    private boolean spaceAfterNumberList(String line) {
        if(line.charAt(0) >= '1' && line.charAt(0) <= '9' && line.charAt(1) == '.') {
            if(line.length() == 2)
                return true;
            else if(line.charAt(2) != ' ')
                return false;
        }
        return true;
    }

    /**
     *
     * @param line line of code that is being checked
     * @return whether the error shows up or not
     */
    private boolean onlyHashtags(String line) {
        if(line.charAt(0) == '#') {
            if(line.length() == 1)
                return true;
            else {
                boolean notOnlyHashtags = false;
                for(int i = 1; i < line.length(); i++) {
                    if(line.charAt(i) != '#')
                        notOnlyHashtags = true;
                }
                return notOnlyHashtags;
            }
        }
        return true;
    }


    private boolean isBulletList(String line) {
        // Check if the line starts with '-' or '*' followed by a space
        return line.trim().startsWith("- ") || line.trim().startsWith("* ");
    }

    private boolean isNumberedList(String line) {
        // Check if the line starts with a number followed by '.' and a space
        return line.matches("^\\d+\\.\\s+.*");
    }

    /**
     * checks whether there is
     * @param currentLine
     * @param lastLine
     * @return
     */
    private boolean spaceBetweenParagraphs(String currentLine, String lastLine) {
        // If either line is blank, it's valid for separating paragraphs
        if (lastLine.isBlank() || currentLine.isBlank()) {
            return true;
        }

        // If either line is part of a list, no blank line is needed
        if (isBulletList(lastLine) || isBulletList(currentLine)
                || isNumberedList(lastLine) || isNumberedList(currentLine)) {
            return true;
        }

        // Otherwise, a blank line is required
        return false;
    }

}


