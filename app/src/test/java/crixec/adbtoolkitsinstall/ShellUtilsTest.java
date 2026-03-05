package crixec.adbtoolkitsinstall;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class ShellUtilsTest {

    @Test
    public void testExecSynchronizedCommand() {
        String result = ShellUtils.execSynchronizedCommand("echo hello");
        assertEquals("hello\n", result);
    }

    @Test
    public void testExecWithResult() throws InterruptedException {
        final List<String> stdoutLines = new ArrayList<>();
        final AtomicReference<Integer> exitCode = new AtomicReference<>();
        final CountDownLatch latch = new CountDownLatch(1);

        ShellUtils.Result result = new ShellUtils.Result() {
            @Override
            public void onStdout(String text) {
                stdoutLines.add(text);
            }

            @Override
            public void onStderr(String text) {
            }

            @Override
            public void onCommand(String command) {
            }

            @Override
            public void onFinish(int resultCode) {
                exitCode.set(resultCode);
                latch.countDown();
            }
        };

        List<String> cmds = new ArrayList<>();
        cmds.add("echo test_output");

        ShellUtils.exec("sh", cmds, result);

        assertTrue("Timed out waiting for command to finish", latch.await(5, TimeUnit.SECONDS));
        assertEquals(Integer.valueOf(0), exitCode.get());
        assertTrue("Output should contain 'test_output'", stdoutLines.contains("test_output"));
    }

    @Test
    public void testExecInvalidCommand() throws InterruptedException {
        final AtomicReference<Integer> exitCode = new AtomicReference<>();
        final CountDownLatch latch = new CountDownLatch(1);

        ShellUtils.Result result = new ShellUtils.Result() {
            @Override
            public void onStdout(String text) {}

            @Override
            public void onStderr(String text) {}

            @Override
            public void onCommand(String command) {}

            @Override
            public void onFinish(int resultCode) {
                exitCode.set(resultCode);
                latch.countDown();
            }
        };

        List<String> cmds = new ArrayList<>();
        cmds.add("non_existent_command_12345");

        ShellUtils.exec("sh", cmds, result);

        assertTrue("Timed out waiting for command to finish", latch.await(5, TimeUnit.SECONDS));
        assertNotEquals("Exit code should be non-zero for invalid command", Integer.valueOf(0), exitCode.get());
    }
}
