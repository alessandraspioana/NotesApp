package client.services;

import com.google.inject.Singleton;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Singleton
public class MarkdownService {

    private final Parser parser;
    private final HtmlRenderer renderer;
    private final String styleString;

    /**
     * Constructs a new MarkdownService and initializes the Markdown parser and renderer.
     * This constructor sets up the {@link org.commonmark.parser.Parser} to parse Markdown syntax and the {@link org.commonmark.renderer.html.HtmlRenderer}
     * to convert the parsed Markdown into HTML.
     */
    public MarkdownService() {
        this.parser = Parser.builder().extensions(List.of(TablesExtension.create())).build(); // Create the Markdown parser
        this.renderer = HtmlRenderer.builder().extensions(List.of(TablesExtension.create())).build(); // Create the HTML renderer
        String loadedStyle = "";
        try {
            loadedStyle = Files.readString(Path.of(this.getClass().getResource("markdownstyle.css").toURI()));
        }
        catch (Exception e) {
            loadedStyle = "";
            System.out.println("Error loading the markdown style sheet, we will use an empty one:");
            e.printStackTrace();
        }
        this.styleString = loadedStyle;
    }

    /**
     * Converts Markdown text (including tables) to HTML.
     *
     * @param markdown the Markdown content to be converted to HTML
     * @return the rendered HTML string
     */
    public String renderMarkdown(String markdown) {
        String renderedHtml = renderer.render(parser.parse(markdown)); // Parse Markdown and render as HTML
        renderedHtml = "<style>" + this.styleString + "</style><article class=\"markdown-body\">"+renderedHtml+"</article>";
        return renderedHtml;
    }

    public String convertToHtml(String markdownText) {
        // Example using Flexmark or another Markdown library
        return HtmlRenderer.builder().build().render(Parser.builder().build().parse(markdownText));
    }

}
