package net.awyvrix.genetics.util;

public final class LocaleUtil {
    public static String localization(String text) {
        return text.replace("\r\n", "\n").replace("\r", "\n").replace("\n", "\\n");
    }
}
