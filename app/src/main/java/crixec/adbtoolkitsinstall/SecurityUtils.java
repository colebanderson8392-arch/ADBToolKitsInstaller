package crixec.adbtoolkitsinstall;

/**
 * Security utility class for path validation and shell argument escaping.
 */
public class SecurityUtils {

    /**
     * Validates if the path is absolute and contains only safe characters.
     * Safe characters: alphanumeric, dots, underscores, hyphens, and slashes.
     *
     * @param path The path to validate.
     * @return true if safe, false otherwise.
     */
    public static boolean isSafePath(String path) {
        if (path == null || path.length() == 0) {
            return false;
        }
        // Must be an absolute path and only contain safe characters
        return path.startsWith("/") && path.matches("^[a-zA-Z0-9._/\\-]+$");
    }

    /**
     * Safely escapes a string for use as a single shell argument.
     * Wraps the argument in single quotes and escapes any existing single quotes.
     *
     * @param arg The argument to escape.
     * @return The escaped shell argument.
     */
    public static String escapeShellArg(String arg) {
        if (arg == null) {
            return "''";
        }
        // Replace ' with '\'' and wrap in single quotes
        // This is a standard way to escape arguments for POSIX-compliant shells.
        return "'" + arg.replace("'", "'\\''") + "'";
    }
}
