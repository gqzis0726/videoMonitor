package org.springai.videomonitor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private final Storage storage = new Storage();

    public Storage getStorage() {
        return storage;
    }

    public static class Storage {
        private String root = "storage";

        public String getRoot() {
            return root;
        }

        public void setRoot(String root) {
            this.root = root;
        }
    }
}

