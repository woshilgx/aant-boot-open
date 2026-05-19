package vip.angryant.common.utils;

import java.math.BigDecimal;
import java.math.MathContext;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2021年06月13日 15:34:00
 */
public class BigDecimalUtil {
    private BigDecimal bigDecimal;

    public BigDecimalUtil(Integer defaultVal) {
        bigDecimal = BigDecimal.valueOf(defaultVal == null ? 0 : defaultVal);
    }

    public BigDecimalUtil(Float defaultVal) {
        bigDecimal = BigDecimal.valueOf(defaultVal == null ? 0 : defaultVal);
    }

    public BigDecimalUtil(Double defaultVal) {
        bigDecimal = BigDecimal.valueOf(defaultVal == null ? 0 : defaultVal);
    }

    public BigDecimalUtil(String defaultVal) {
        bigDecimal = new BigDecimal(Double.valueOf(StringUtils.isBlank(defaultVal) ? "0" : defaultVal));
    }

    public BigDecimalUtil(BigDecimal defaultVal) {
        bigDecimal = defaultVal == null?new BigDecimal("0"):defaultVal;
    }

    public static BigDecimalUtil valueOf(BigDecimal defaultVal) {
        return new BigDecimalUtil(defaultVal);
    }

    public static BigDecimalUtil valueOf(int defaultVal) {
        return new BigDecimalUtil(defaultVal);
    }

    public static BigDecimalUtil valueOf(float defaultVal) {
        return new BigDecimalUtil(defaultVal);
    }

    public static BigDecimalUtil valueOf(double defaultVal) {
        return new BigDecimalUtil(defaultVal);
    }

    public static BigDecimalUtil valueOf(String defaultVal) {
        return new BigDecimalUtil(defaultVal);
    }

    public BigDecimalUtil add(BigDecimal p1) {
        if (p1 == null) {
            return this;
        }
        if (bigDecimal == null) {
            bigDecimal = BigDecimal.ZERO;
        }

        bigDecimal = bigDecimal.add(p1);
        return this;
    }

    public BigDecimalUtil add(Double p1) {
        if (p1 == null) {
            return this;
        }
        if (bigDecimal == null) {
            bigDecimal = BigDecimal.ZERO;
        }
        bigDecimal = bigDecimal.add(BigDecimal.valueOf(p1));
        return this;
    }

    public BigDecimalUtil add(Float p1) {
        if (p1 == null) {
            return this;
        }
        if (bigDecimal == null) {
            bigDecimal = BigDecimal.ZERO;
        }
        bigDecimal = bigDecimal.add(BigDecimal.valueOf(p1));
        return this;
    }

    public BigDecimalUtil add(Integer p1) {
        if (p1 == null) {
            return this;
        }
        if (bigDecimal == null) {
            bigDecimal = BigDecimal.ZERO;
        }
        bigDecimal = bigDecimal.add(BigDecimal.valueOf(p1));
        return this;
    }

    public BigDecimalUtil mul(BigDecimal p1) {

        if (p1 == null) {
            return this;
        }
        if (bigDecimal == null) {
            bigDecimal = BigDecimal.ZERO;
        }
        bigDecimal = bigDecimal.multiply(p1);
        return this;
    }

    public BigDecimalUtil mul(Double p1) {

        if (p1 == null) {
            return this;
        }
        if (bigDecimal == null) {
            bigDecimal = BigDecimal.ZERO;
        }
        bigDecimal = bigDecimal.multiply(BigDecimal.valueOf(p1));
        return this;
    }

    public BigDecimalUtil mul(Float p1) {

        if (p1 == null) {
            return this;
        }
        if (bigDecimal == null) {
            bigDecimal = BigDecimal.ZERO;
        }
        bigDecimal = bigDecimal.multiply(BigDecimal.valueOf(p1));
        return this;
    }

    public BigDecimalUtil mul(Integer p1) {
        if (p1 == null) {
            return this;
        }
        if (bigDecimal == null) {
            bigDecimal = BigDecimal.ZERO;
        }
        bigDecimal = bigDecimal.multiply(BigDecimal.valueOf(p1));
        return this;
    }

    public Double toFixed(Integer fixed) {
        return this.bigDecimal.setScale(fixed, BigDecimal.ROUND_HALF_UP).doubleValue();
    }

    public int intValue() {
        return this.bigDecimal.setScale(0).intValue();
    }

    public BigDecimal val() {
        return this.bigDecimal == null ? BigDecimal.ZERO : this.bigDecimal;
    }


    /**
     * 计算BigDecimal的幂运算
     *
     * @param base 底数
     * @param exponent 指数
     * @param scale 精度（小数点后的位数）
     * @param mc MathContext，用于控制精度和舍入模式
     * @return base的exponent次幂的BigDecimal结果
     */
    public static BigDecimal pow(BigDecimal base, int exponent, int scale, MathContext mc) {
        if (exponent == 0) {
            return BigDecimal.ONE.setScale(scale, mc.getRoundingMode());
        }

        BigDecimal result = BigDecimal.ONE;
        BigDecimal temp = base;

        while (exponent > 0) {
            if ((exponent & 1) == 1) {
                result = result.multiply(temp, mc);
            }
            temp = temp.multiply(temp, mc);
            exponent >>= 1;
        }

        return result.setScale(scale, mc.getRoundingMode());
    }
}
