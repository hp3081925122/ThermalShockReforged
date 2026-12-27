package com.hp.thermalshockreforged.client.vfx;

import java.lang.reflect.Method;

final class HpsShaderCompat {
    private static volatile boolean checked;
    private static volatile Object irisApi;
    private static volatile Method isShaderPackInUse;

    private HpsShaderCompat() {
    }

    // 检测当前是否安装了 Iris / Oculus 且正处于光影包开启状态（缓存反射句柄，零每帧反射查找开销）。
    public static boolean isShaderPackActive() {
        if (!checked) {
            synchronized (HpsShaderCompat.class) {
                if (!checked) {
                    try {
                        Class<?> apiClass;
                        try {
                            apiClass = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                        } catch (ClassNotFoundException oldApi) {
                            apiClass = Class.forName("net.coderbot.iris.api.v0.IrisApi");
                        }
                        irisApi = apiClass.getMethod("getInstance").invoke(null);
                        isShaderPackInUse = apiClass.getMethod("isShaderPackInUse");
                    } catch (Throwable ignored) {
                        irisApi = null;
                        isShaderPackInUse = null;
                    } finally {
                        checked = true;
                    }
                }
            }
        }
        if (irisApi == null || isShaderPackInUse == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(isShaderPackInUse.invoke(irisApi));
        } catch (Throwable ignored) {
            return false;
        }
    }

}
