package client.scenes;


import client.services.MarkdownService;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.web.WebView;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

/**
 * this sets up the text area and label for now
 * (in general it will set up all the objects in the scene)
 * and it contains the click method that takes the text from the text area
 * and puts it into the label
 */
public class NotesCtrl {

    @FXML
    private TextArea textArea;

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
}


