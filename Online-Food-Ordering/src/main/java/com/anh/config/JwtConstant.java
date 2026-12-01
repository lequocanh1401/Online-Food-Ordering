package com.anh.config;

public class JwtConstant {
    private static final String DEFAULT_DEV_SECRET = "wpembytrwcvnryxksdbqwjebruyqwdqweqweqweqweqweqw";
    public static final String JWT_HEADER = "Authorization";

    public static String getSecretKey() {
        String env = System.getenv("JWT_SECRET");
        if (env != null && env.trim().length() >= 32) {
            return env.trim();
        }
        return DEFAULT_DEV_SECRET;
    }
}
