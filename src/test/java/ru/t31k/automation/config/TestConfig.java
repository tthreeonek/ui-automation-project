package ru.t31k.automation.config;

/** Общие параметры запуска; значения можно переопределить системными свойствами Maven. */
public final class TestConfig {
    private TestConfig() {
    }

    public static String property(String name, String defaultValue) {
        return System.getProperty(name, defaultValue);
    }

    public static String webBaseUrl() {
        return property("web.base.url", "https://en.wikipedia.org");
    }

    public static boolean webHeadless() {
        return Boolean.parseBoolean(property("web.headless", "true"));
    }

    /** Необязательный прокси для Chrome, например socks5://127.0.0.1:1080. */
    public static String webProxy() {
        return property("web.proxy", "");
    }

    public static String appiumUrl() {
        return property("appium.url", "http://127.0.0.1:4723");
    }

    public static String appPackage() {
        return property("android.app.package", "org.wikipedia");
    }

    public static String appActivity() {
        return property("android.app.activity", "org.wikipedia.main.MainActivity");
    }

    public static String androidDeviceName() {
        return property("android.device.name", "Android Emulator");
    }

    public static String androidUdid() {
        return property("android.udid", "emulator-5554");
    }

    public static int androidSystemPort() {
        return Integer.parseInt(property("android.system.port", "8200"));
    }
}
