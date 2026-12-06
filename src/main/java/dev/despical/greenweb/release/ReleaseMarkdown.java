/*
 * Green Launcher Website - Public downloads and release management.
 * Copyright (C) 2026  Berke Akçen
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package dev.despical.greenweb.release;

import org.commonmark.node.ListBlock;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.commonmark.renderer.text.TextContentRenderer;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Renders release Markdown while keeping embedded HTML and unsafe URLs inert. */
@Component
public class ReleaseMarkdown {

    private final Parser parser = Parser.builder().build();
    private final HtmlRenderer html =
            HtmlRenderer.builder().escapeHtml(true).sanitizeUrls(true).build();
    private final TextContentRenderer text = TextContentRenderer.builder().build();

    public String html(String source) {
        return html.render(parser.parse(source == null ? "" : source));
    }

    public String plain(String source) {
        return text.render(parser.parse(source == null ? "" : source)).strip();
    }

    /** Returns the plain text of every top-level bullet in the notes, in order. */
    public List<String> bullets(String source) {
        var items = new ArrayList<String>();
        for (Node block = parser.parse(source == null ? "" : source).getFirstChild();
                block != null;
                block = block.getNext()) {
            if (!(block instanceof ListBlock)) {
                continue;
            }
            for (Node item = block.getFirstChild(); item != null; item = item.getNext()) {
                Node first = item.getFirstChild();
                if (first == null) {
                    continue;
                }
                String line = text.render(first).strip().replaceAll("\\s+", " ");
                if (!line.isEmpty()) {
                    items.add(line);
                }
            }
        }
        return items;
    }
}
