package crixec.adbtoolkitsinstall;

/**
 * Created by crixec on 17-3-18.
 */

import android.util.Log;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class ShellUtils {

    private static final String TAG = "ShellUtils";

    public interface Result {
        void onStdout(String text);

        void onStderr(String text);

        void onCommand(String command);

        void onFinish(int resultCode);
    }

    private static interface Output {
        public void output(String text);
    }

    public static class OutputReader extends Thread {
        private Output output = null;
        private BufferedReader reader = null;
        private boolean isRunning = false;

        public OutputReader(BufferedReader reader, Output output) {
            this.output = output;
            this.reader = reader;
            this.isRunning = true;
        }

        public void close() {
            try {
                if (reader != null)
                    reader.close();
            } catch (IOException e) {
                Log.e(TAG, "Error closing OutputReader", e);
            }
        }

        @Override
        public void run() {
            super.run();
            String line = null;
            while (isRunning) {
                try {
                    line = reader.readLine();
                    if (line != null) {
                        output.output(line);
                    } else {
                        isRunning = false;
                    }
                } catch (IOException e) {
                    Log.e(TAG, "Error reading output", e);
                    isRunning = false;
                }
            }
        }

        public void cancel() {
            synchronized (this) {
                isRunning = false;
                this.notifyAll();
            }
        }
    }

    private static int exec(final String sh, final List<String> cmds, final Result result) {
        Process process = null;
        DataOutputStream stdin = null;
        OutputReader stdout = null;
        OutputReader stderr = null;
        int resultCode = -1;

        try {
            process = Runtime.getRuntime().exec(sh);
            stdin = new DataOutputStream(process.getOutputStream());
            if (result != null) {
                stdout = new OutputReader(new BufferedReader(new InputStreamReader(process.getInputStream())),
                        new Output() {
                            @Override
                            public void output(String text) {
                                // TODO Auto-generated method stub
                                if (result != null)
                                    result.onStdout(text);
                            }
                        });
                stderr = new OutputReader(new BufferedReader(new InputStreamReader(process.getErrorStream())),
                        new Output() {
                            @Override
                            public void output(String text) {
                                // TODO Auto-generated method stub
                                if (result != null)
                                    result.onStderr(text);
                            }
                        });
                stdout.start();
                stderr.start();
            }
            for (String cmd : cmds) {
                if (result != null)
                    result.onCommand(cmd);
                stdin.writeBytes(cmd);
                stdin.writeBytes("\n");
                stdin.flush();
            }
            stdin.writeBytes("exit $?\n");
            stdin.flush();
            resultCode = process.waitFor();
            if (result != null)
                result.onFinish(resultCode);
        } catch (Exception e) {
            Log.e(TAG, "Exception in exec", e);
        } finally {
            if (stdout != null) {
                try {
                    stdout.cancel();
                } catch (Exception e) {
                    Log.e(TAG, "Error cancelling stdout", e);
                }
            }
            if (stderr != null) {
                try {
                    stderr.cancel();
                } catch (Exception e) {
                    Log.e(TAG, "Error cancelling stderr", e);
                }
            }
            if (stdin != null) {
                try {
                    stdin.close();
                } catch (IOException e) {
                    Log.e(TAG, "Error closing stdin", e);
                }
            }
            if (stdout != null) {
                try {
                    stdout.close();
                } catch (Exception e) {
                    Log.e(TAG, "Error closing stdout", e);
                }
            }
            if (stderr != null) {
                try {
                    stderr.close();
                } catch (Exception e) {
                    Log.e(TAG, "Error closing stderr", e);
                }
            }
        }
        return resultCode;
    }

    public static int exec(final List<String> cmds, final Result result, final boolean isRoot) {
        String sh = isRoot ? "su" : "sh";
        return exec(sh, cmds, result);
    }

    public static int exec(final String cmd, final Result result, boolean isRoot) {
        List<String> cmds = new ArrayList<String>();
        cmds.add(cmd);
        return exec(cmds, result, isRoot);
    }

    public static int exec(final String cmd) {
        return exec(cmd, null, false);
    }

    public static int execRoot(final String cmd) {
        return exec(cmd, null, true);
    }

    public static int execRoot(final String cmd, final Result result) {
        return exec(cmd, result, true);
    }

    public static String execSynchronizedCommand(String command) {
        StringBuilder output = new StringBuilder();
        Process p;
        BufferedReader reader = null;
        try {
            p = Runtime.getRuntime().exec(command);
            reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = "";
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
            p.waitFor();
        } catch (Exception e) {
            Log.e(TAG, "Exception in execSynchronizedCommand", e);
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    Log.e(TAG, "Error closing reader in execSynchronizedCommand", e);
                }
            }
        }
        return output.toString();
    }
}