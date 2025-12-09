package com.rq.satellite.module.bq.engine.constants;

public interface DeduceConstants {
    /**
     * 推演状态常量类
     */
    class DeduceStatus {
        public static String STATUS_NOT_STARTED = "1";
        public static String STATUS_RUNNING = "2";
        public static String STATUS_PAUSED = "3";
        public static String STATUS_FINISHED = "4";
    }
}
