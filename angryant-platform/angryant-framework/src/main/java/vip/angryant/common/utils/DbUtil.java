package vip.angryant.common.utils;

import com.alibaba.druid.pool.DruidDataSource;
import org.apache.commons.io.IOUtils;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

public class DbUtil {
    public static DataSource createDataSource(String dburl, String dbusername, String dbpassword) {
        DruidDataSource dataSource = new DruidDataSource();
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        dataSource.setUrl(dburl);
        dataSource.setUsername(dbusername);
        dataSource.setPassword(dbpassword);

        // 配置初始连接数
        dataSource.setInitialSize(5);

        return dataSource;
    }


    public static void createDatabase(Connection conn, String dbName) throws Exception {
        String sql = "CREATE DATABASE IF NOT EXISTS " + dbName ;
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    public static void executeSqlScript(Connection conn, String scriptPath) throws Exception {
        try (Statement stmt = conn.createStatement()) {
            // 假设你有一个方法可以从给定路径加载 SQL 脚本内容
            String sqlScript = readSqlScript(scriptPath);
            stmt.executeUpdate(sqlScript);
        }
    }


    private static String readSqlScript(String scriptPath) throws IOException {
        // 从资源路径读取 SQL 脚本
        InputStream inputStream = DbUtil.class.getResourceAsStream(scriptPath);
        if (inputStream == null) {
            throw new IllegalArgumentException("Cannot find SQL script at path: " + scriptPath);
        }
        return IOUtils.toString(inputStream, StandardCharsets.UTF_8);
    }
}
