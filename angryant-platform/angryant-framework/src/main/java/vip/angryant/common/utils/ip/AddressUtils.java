package vip.angryant.common.utils.ip;

import org.lionsoul.ip2region.xdb.Searcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * 获取地址类（基于 ip2region 离线库）
 *
 * @author lgx
 * @date 2026-04-30
 */
public class AddressUtils {
    private static final Logger log = LoggerFactory.getLogger(AddressUtils.class);

    private static final String DB_PATH = "ip2region/ip2region_v4.xdb";

    private static volatile byte[] vIndexCache = null;

    /**
     * 获取 IP 对应的地理位置
     *
     * @param ip IP地址
     * @return 地理位置（省份 城市）
     */
    public static String getRealAddressByIP(String ip) {
        // 内网不查询
        if (IpUtils.internalIp(ip)) {
            return "内网IP";
        }

        try {
            byte[] vIndex = getVectorIndexCache();
            Searcher searcher = Searcher.newWithBuffer(vIndex);
            String region = searcher.search(ip);
            searcher.close();

            // ip2region 返回格式：中国|0|省份|城市|运营商
            // 例如：中国|0|广东省|深圳市|电信
            if (region != null) {
                String[] parts = region.split("\\|");
                String province = parts.length > 2 ? parts[2] : "";
                String city = parts.length > 3 ? parts[3] : "";

                // 过滤掉 "0" 占位符
                province = "0".equals(province) ? "" : province;
                city = "0".equals(city) ? "" : city;

                if (!province.isEmpty() && !city.isEmpty()) {
                    return province + " " + city;
                } else if (!province.isEmpty()) {
                    return province;
                } else if (!city.isEmpty()) {
                    return city;
                }
            }
        } catch (Exception e) {
            log.error("获取地理位置异常 IP:{} => {}", ip, e.getMessage());
        }
        return "未知";
    }

    /**
     * 加载 ip2region.xdb 到内存（只加载一次）
     */
    private static byte[] getVectorIndexCache() throws Exception {
        if (vIndexCache == null) {
            synchronized (AddressUtils.class) {
                if (vIndexCache == null) {
                    try (InputStream is = AddressUtils.class.getClassLoader().getResourceAsStream(DB_PATH)) {
                        if (is == null) {
                            throw new RuntimeException("未找到 ip2region 数据库文件: " + DB_PATH);
                        }
                        ByteArrayOutputStream bos = new ByteArrayOutputStream();
                        byte[] buffer = new byte[4096];
                        int n;
                        while ((n = is.read(buffer)) != -1) {
                            bos.write(buffer, 0, n);
                        }
                        vIndexCache = bos.toByteArray();
                        log.info("ip2region 数据库加载成功，大小: {} bytes", vIndexCache.length);
                    }
                }
            }
        }
        return vIndexCache;
    }
}
