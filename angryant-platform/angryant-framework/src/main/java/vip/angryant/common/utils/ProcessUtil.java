package vip.angryant.common.utils;

import vip.angryant.common.exception.CustomException;

import java.io.IOException;

public class ProcessUtil {

    public static String run(String cmd){
        // 使用 ProcessBuilder 启动命令
//        ProcessBuilder pb = new ProcessBuilder("bash", "-c", cmd); // 使用 bash 解析命令
//        try {
//            // 启动进程
//            Process process = pb.start();
//            // 读取标准输出和错误输出
//            // 这里简化处理，实际应用中应该更细致地处理输出流
//            System.out.println("Standard Output:");
//            String ret = consumeStream(process.getInputStream());
//            System.out.println("Error Output:");
//            consumeStream(process.getErrorStream());
//
//            // 等待进程结束
//            int exitCode = process.waitFor();
//            System.out.println("Process exited with code: " + exitCode);
//            return ret;
//        } catch (IOException | InterruptedException e) {
//            e.printStackTrace();
//            throw new CustomException(e.getMessage());
//        }
        return "";
    }

    private static String consumeStream(java.io.InputStream is) throws IOException {
        byte[] buffer = new byte[1024];
        int read;
        while ((read = is.read(buffer)) != -1) {
            System.out.write(buffer, 0, read);
        }

        return new String(buffer);
    }
}
