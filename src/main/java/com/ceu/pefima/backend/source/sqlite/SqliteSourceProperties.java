package com.ceu.pefima.backend.source.sqlite;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Location of the {@code notion_cleanup} SQLite database.
 *
 * @param path file path, absolute or relative to the working directory
 * @param warmUp whether to load every snapshot into the in-memory cache in the
 * background at startup
 */
@ConfigurationProperties("pefima.source.sqlite")
public record SqliteSourceProperties(String path, @DefaultValue("true") boolean warmUp) {
}
