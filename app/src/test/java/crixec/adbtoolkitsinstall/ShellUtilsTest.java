package crixec.adbtoolkitsinstall;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class ShellUtilsTest {

    @Test
    public void testExecNormal() {
        final AtomicInteger finishCode = new AtomicInteger(-2);
        List<String> cmds = new ArrayList<>();
        cmds.add("echo hello");
        int ret = ShellUtils.exec("sh", cmds, new ShellUtils.Result() {
            @Override
            public void onStdout(String text) {
                System.out.println("stdout: " + text);
            }

            @Override
            public void onStderr(String text) {
                System.err.println("stderr: " + text);
            }

            @Override
            public void onCommand(String command) {
                System.out.println("cmd: " + command);
            }

            @Override
            public void onFinish(int resultCode) {
                finishCode.set(resultCode);
            }
        });
        assertEquals(0, ret);
        assertEquals(0, finishCode.get());
    }

    @Test
    public void testExecFailure() {
        final AtomicInteger finishCode = new AtomicInteger(-2);
        List<String> cmds = new ArrayList<>();
        cmds.add("exit 1");
        int ret = ShellUtils.exec("sh", cmds, new ShellUtils.Result() {
            @Override
            public void onStdout(String text) {}
            @Override
            public void onStderr(String text) {}
            @Override
            public void onCommand(String command) {}
            @Override
            public void onFinish(int resultCode) {
                finishCode.set(resultCode);
            }
        });
        assertEquals(1, ret);
        assertEquals(1, finishCode.get());
    }

    @Test
    public void testExecException() {
        final AtomicInteger finishCode = new AtomicInteger(-2);
        List<String> cmds = new ArrayList<>();
        cmds.add("echo hello");
        // Using a non-existent shell should trigger an IOException in Runtime.exec()
        int ret = ShellUtils.exec("non_existent_shell_12345", cmds, new ShellUtils.Result() {
            @Override
            public void onStdout(String text) {}
            @Override
            public void onStderr(String text) {}
            @Override
            public void onCommand(String command) {}
            @Override
            public void onFinish(int resultCode) {
                finishCode.set(resultCode);
            }
        });
        // With the current bug, ret will be -1 and onFinish will NOT be called (finishCode stays -2)
        assertEquals(-1, ret);
        // This is expected to fail with the current code (it will stay -2)
        assertEquals(-1, finishCode.get());
    }
}
