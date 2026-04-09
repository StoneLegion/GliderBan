package com.gtnh.gliderban;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public final class GliderBanConfig {

    private static final String LEGACY_DIR = "GTplusplus";
    private static final String LEGACY_FILE = "GliderBlacklist.cfg";
    private static final String MOD_DIR = "GliderBan";
    private static final String MOD_FILE = "GliderBlacklist.cfg";
    private static final String HEADER = "# Add one dimension ID per line. Lines with a # are comments and are ignored.";

    private static final Set<Integer> BLACKLIST = new HashSet<Integer>();
    private static File activeBlacklistFile;

    private GliderBanConfig() {}

    public static void load(File suggestedConfigFile) {
        BLACKLIST.clear();
        File configDir = suggestedConfigFile.getParentFile();
        File legacy = new File(new File(configDir, LEGACY_DIR), LEGACY_FILE);
        File modern = new File(new File(configDir, MOD_DIR), MOD_FILE);
        File target = legacy.exists() ? legacy : modern;
        activeBlacklistFile = target;

        if (!target.exists()) {
            File parent = target.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            writeHeader(target);
        }

        readBlacklistFile(target);
        GliderBanMod.LOG
            .info("Loaded " + BLACKLIST.size() + " blacklisted dimension(s) from " + target.getAbsolutePath());
    }

    public static boolean isDimensionBlocked(int dimensionId) {
        return BLACKLIST.contains(Integer.valueOf(dimensionId));
    }

    public static File getActiveBlacklistFile() {
        return activeBlacklistFile;
    }

    private static void writeHeader(File target) {
        FileWriter writer = null;
        try {
            writer = new FileWriter(target, false);
            writer.write(HEADER);
            writer.write(System.lineSeparator());
        } catch (IOException e) {
            GliderBanMod.LOG.error("Failed to write blacklist header to " + target.getAbsolutePath(), e);
        } finally {
            if (writer != null) {
                try {
                    writer.close();
                } catch (IOException ignored) {}
            }
        }
    }

    private static void readBlacklistFile(File target) {
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(target), StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                try {
                    int id = Integer.decode(trimmed)
                        .intValue();
                    BLACKLIST.add(Integer.valueOf(id));
                } catch (NumberFormatException e) {
                    GliderBanMod.LOG.warn("Ignoring invalid dimension id in blacklist: " + trimmed);
                }
            }
        } catch (IOException e) {
            GliderBanMod.LOG.error("Failed to read blacklist file: " + target.getAbsolutePath(), e);
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {}
            }
        }
    }
}
