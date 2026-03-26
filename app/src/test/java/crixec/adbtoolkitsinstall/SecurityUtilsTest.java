package crixec.adbtoolkitsinstall;

import org.junit.Test;
import static org.junit.Assert.*;

public class SecurityUtilsTest {

    @Test
    public void testIsSafePath() {
        assertTrue(SecurityUtils.isSafePath("/system/bin"));
        assertTrue(SecurityUtils.isSafePath("/sdcard/Download/test.sh"));
        assertTrue(SecurityUtils.isSafePath("/path/with_underscores-and.dots"));

        assertFalse(SecurityUtils.isSafePath("relative/path"));
        assertFalse(SecurityUtils.isSafePath("/path/with spaces"));
        assertFalse(SecurityUtils.isSafePath("/path/with;semicolon"));
        assertFalse(SecurityUtils.isSafePath("/path/with\"quote"));
        assertFalse(SecurityUtils.isSafePath("/path/with'quote"));
        assertFalse(SecurityUtils.isSafePath("/path/with$(command)"));
        assertFalse(SecurityUtils.isSafePath(null));
        assertFalse(SecurityUtils.isSafePath(""));
    }

    @Test
    public void testEscapeShellArg() {
        assertEquals("'simple'", SecurityUtils.escapeShellArg("simple"));
        assertEquals("'with space'", SecurityUtils.escapeShellArg("with space"));
        assertEquals("'it'\\''s'", SecurityUtils.escapeShellArg("it's"));
        assertEquals("'$(ls)'", SecurityUtils.escapeShellArg("$(ls)"));
        assertEquals("''", SecurityUtils.escapeShellArg(null));
    }
}
