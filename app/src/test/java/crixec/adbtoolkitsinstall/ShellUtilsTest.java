package crixec.adbtoolkitsinstall;

import org.junit.Test;
import java.io.File;
import java.io.IOException;
import static org.junit.Assert.*;

public class ShellUtilsTest {

    @Test
    public void testFindBinary_Success() throws IOException {
        File tempDir = File.createTempFile("testDir", "");
        tempDir.delete();
        tempDir.mkdir();
        try {
            File tempFile = new File(tempDir, "testBinary");
            tempFile.createNewFile();

            String pathEnv = tempDir.getAbsolutePath();
            String result = ShellUtils.findBinary("testBinary", pathEnv);

            assertEquals(tempFile.getAbsolutePath(), result);
        } finally {
            deleteDir(tempDir);
        }
    }

    @Test
    public void testFindBinary_NotFound() throws IOException {
        File tempDir = File.createTempFile("testDir", "");
        tempDir.delete();
        tempDir.mkdir();
        try {
            String pathEnv = tempDir.getAbsolutePath();
            String result = ShellUtils.findBinary("nonExistentBinary", pathEnv);

            assertNull(result);
        } finally {
            deleteDir(tempDir);
        }
    }

    @Test
    public void testFindBinary_NullOrEmptyPath() {
        assertNull(ShellUtils.findBinary("adb", null));
        assertNull(ShellUtils.findBinary("adb", ""));
    }

    @Test
    public void testFindBinary_MultiplePaths() throws IOException {
        File tempDir1 = File.createTempFile("testDir1", "");
        tempDir1.delete();
        tempDir1.mkdir();
        File tempDir2 = File.createTempFile("testDir2", "");
        tempDir2.delete();
        tempDir2.mkdir();

        try {
            File tempFile2 = new File(tempDir2, "testBinary");
            tempFile2.createNewFile();

            String pathEnv = tempDir1.getAbsolutePath() + File.pathSeparator + tempDir2.getAbsolutePath();
            String result = ShellUtils.findBinary("testBinary", pathEnv);

            assertEquals(tempFile2.getAbsolutePath(), result);
        } finally {
            deleteDir(tempDir1);
            deleteDir(tempDir2);
        }
    }

    private void deleteDir(File file) {
        File[] contents = file.listFiles();
        if (contents != null) {
            for (File f : contents) {
                deleteDir(f);
            }
        }
        file.delete();
    }
}
