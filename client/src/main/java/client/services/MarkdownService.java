package client.services;

import com.google.inject.Singleton;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;

    @Singleton
    public class MarkdownService {

        private final Parser parser;
        private final HtmlRenderer renderer;

        /**
         * Constructs a new MarkdownService and initializes the Markdown parser and renderer.
         * This constructor sets up the {@link org.commonmark.parser.Parser} to parse Markdown syntax and the {@link org.commonmark.renderer.html.HtmlRenderer}
         * to convert the parsed Markdown into HTML.
         */
        public MarkdownService() {
            this.parser = Parser.builder().build(); // Create the Markdown parser
            this.renderer = HtmlRenderer.builder().build(); // Create the HTML renderer
        }

        /**
         * Converts Markdown text (including tables) to HTML.
         *
         * @param markdown the Markdown content to be converted to HTML
         * @return the rendered HTML string
         */
        public String renderMarkdown(String markdown) {
            return renderer.render(parser.parse(markdown)); // Parse Markdown and render as HTML
        }
    }
