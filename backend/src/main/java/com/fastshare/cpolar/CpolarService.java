package com.fastshare.cpolar;

import com.fastshare.exception.BusinessException;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Cpolar服务类
 * 实现cpolar自动安装、启动、公网地址获取
 */
@Slf4j
@Service
public class CpolarService {

    @Value("${fastshare.cpolar.enabled:false}")
    private boolean enabled;

    @Value("${fastshare.cpolar.auth-token:}")
    private String authToken;

    @Value("${fastshare.cpolar.port:8080}")
    private Integer port;

    @Value("${fastshare.cpolar.region:cn}")
    private String region;

    private Process cpolarProcess;
    private String publicUrl;

    /**
     * 初始化cpolar
     */
    @PostConstruct
    public void init() {
        if (!enabled) {
            log.info("cpolar已禁用，跳过初始化");
            return;
        }

        try {
            // 检查是否已安装cpolar
            if (!isCpolarInstalled()) {
                log.info("检测到未安装cpolar，开始自动安装...");
                installCpolar();
            }

            // 配置auth token
            if (authToken != null && !authToken.isEmpty()) {
                configureAuthToken();
            }

            // 启动cpolar
            startCpolar();

            // 获取公网地址
            publicUrl = getPublicUrl();
            log.info("cpolar启动成功，公网访问地址: {}", publicUrl);
        } catch (Exception e) {
            log.error("cpolar初始化失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 检查cpolar是否已安装
     */
    public boolean isCpolarInstalled() {
        try {
            Process process = Runtime.getRuntime().exec("cpolar version");
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 自动安装cpolar
     */
    public void installCpolar() throws IOException, InterruptedException {
        String os = System.getProperty("os.name").toLowerCase();
        Process process;

        if (os.contains("win")) {
            // Windows系统，使用PowerShell安装
            process = Runtime.getRuntime().exec("powershell -Command \"Invoke-WebRequest -Uri https://static.cpolar.com/downloads/releases/cpolar-stable-windows-amd64.zip -OutFile cpolar.zip; Expand-Archive cpolar.zip -DestinationPath .; Move-Item cpolar/cpolar.exe C:\\Windows\\System32\\; Remove-Item cpolar.zip, cpolar -Recurse -Force\"");
        } else if (os.contains("linux") || os.contains("mac")) {
            // Linux/Mac系统，使用curl安装
            process = Runtime.getRuntime().exec("curl -L https://static.cpolar.com/downloads/releases/cpolar-stable-linux-amd64.tar.gz | tar xz -C /usr/local/bin/");
        } else {
            throw new BusinessException("不支持的操作系统，请手动安装cpolar");
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new BusinessException("cpolar安装失败，请手动安装");
        }

        log.info("cpolar安装成功");
    }

    /**
     * 配置cpolar auth token
     */
    public void configureAuthToken() throws IOException, InterruptedException {
        Process process = Runtime.getRuntime().exec("cpolar authtoken " + authToken);
        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new BusinessException("cpolar auth token配置失败");
        }
        log.info("cpolar auth token配置成功");
    }

    /**
     * 启动cpolar
     */
    public void startCpolar() throws IOException {
        // 停止已运行的cpolar进程
        stopCpolar();

        // 启动新的cpolar进程
        String command = String.format("cpolar http %d --region %s", port, region);
        cpolarProcess = Runtime.getRuntime().exec(command);

        // 启动线程读取输出
        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(cpolarProcess.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    log.debug("cpolar输出: {}", line);
                }
            } catch (IOException e) {
                log.error("读取cpolar输出失败: {}", e.getMessage());
            }
        }).start();

        // 启动线程读取错误输出
        new Thread(() -> {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(cpolarProcess.getErrorStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    log.error("cpolar错误输出: {}", line);
                }
            } catch (IOException e) {
                log.error("读取cpolar错误输出失败: {}", e.getMessage());
            }
        }).start();

        // 等待cpolar启动完成
        Thread.sleep(3000);
        log.info("cpolar进程启动成功");
    }

    /**
     * 停止cpolar
     */
    public void stopCpolar() {
        if (cpolarProcess != null && cpolarProcess.isAlive()) {
            cpolarProcess.destroy();
            log.info("cpolar进程已停止");
        }
    }

    /**
     * 获取公网访问地址
     */
    public String getPublicUrl() throws IOException, InterruptedException {
        // 调用cpolar API获取隧道信息
        Process process = Runtime.getRuntime().exec("curl -s http://localhost:4040/api/tunnels");
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        StringBuilder output = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            output.append(line);
        }
        process.waitFor();

        // 正则表达式匹配公网地址
        Pattern pattern = Pattern.compile("\"public_url\":\"(https?://[^\"]+)\"");
        Matcher matcher = pattern.matcher(output.toString());
        if (matcher.find()) {
            return matcher.group(1);
        } else {
            throw new BusinessException("获取cpolar公网地址失败，请检查cpolar是否正常运行");
        }
    }

    /**
     * 获取当前公网地址
     */
    public String getCurrentPublicUrl() {
        return publicUrl;
    }

    /**
     * 检查cpolar是否正在运行
     */
    public boolean isRunning() {
        return cpolarProcess != null && cpolarProcess.isAlive();
    }

    /**
     * 重启cpolar
     */
    public void restart() throws IOException, InterruptedException {
        stopCpolar();
        Thread.sleep(1000);
        startCpolar();
        publicUrl = getPublicUrl();
        log.info("cpolar重启成功，新的公网地址: {}", publicUrl);
    }
}
