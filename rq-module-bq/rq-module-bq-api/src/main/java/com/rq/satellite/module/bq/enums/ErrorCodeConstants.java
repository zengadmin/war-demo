package com.rq.satellite.module.bq.enums;

import com.rq.satellite.framework.common.exception.ErrorCode;

public interface ErrorCodeConstants {

    ErrorCode COMMON_ERROR = new ErrorCode(1_005_000_400, "{}");
    ErrorCode OPERATION_ERROR = new ErrorCode(1_005_000_500, "操作失败");
    ErrorCode PARAM_ERROR = new ErrorCode(1_005_000_501, "参数异常 {}");
    ErrorCode DATA_NOT_EXISTS = new ErrorCode(1_005_000_502, "{}数据不存在");
    ErrorCode CHESS_TEMPLATE_NOT_EXISTS = new ErrorCode(1_005_100_000, "棋子模板不存在");
    ErrorCode MODEL_NOT_EXISTS = new ErrorCode(1_005_101_001, "模型信息不存在");
    ErrorCode MODEL_ATTRIBUTE_NOT_EXISTS = new ErrorCode(1_005_101_002, "模型属性不存在");
    ErrorCode CHESS_TEMPLATE_MODEL_CODE_CANT_CHANGE = new ErrorCode(1_005_101_003, "modelCode不能变更");
    ErrorCode CHESS_TEMPLATE_FILED_NOT_EXISTS = new ErrorCode(1_005_101_004, "{}不能为空");
    ErrorCode TERRAIN_NOT_EXISTS = new ErrorCode(1_005_102_000, "地形设置不存在");

    ErrorCode SCENARIO_NOT_EXISTS = new ErrorCode(1_005_103_000, "想定不存在");
    ErrorCode SCENARIO_ID_NOT_EXISTS = new ErrorCode(1_005_103_001, "想定id不能为空");
    ErrorCode CHESS_MAP_NOT_EXIST = new ErrorCode(1_005_104_000, "地图不存在");


    ErrorCode ENGINE_HANDLER_ERROR = new ErrorCode(1_000_001_000, "引擎任务处理异常");
    ErrorCode ENGINE_COMMAND_SEND_ERROR = new ErrorCode(1_000_001_001, "引擎命令处理异常");
    ErrorCode ENGINE_HANDLER_NOt_FOUND = new ErrorCode(1_000_001_002, "引擎处理器未找到");
    ErrorCode ENGINE_MOVE_COMMAND_POWER_ERROR= new ErrorCode(1_000_001_003, "无机动能力");
    ErrorCode UNKNOWN_CHESS_TYPE= new ErrorCode(1_000_001_004, "未知的棋子类型");
    ErrorCode PATH_LENGTH_ERROR= new ErrorCode(1_000_001_005, "路径至少包含起点和终点");
    // 1_005_300_xxx 棋子编成相关错误码
    ErrorCode CHESS_ORGANIZE_NOT_EXISTS = new ErrorCode(1_005_300_000, "棋子编程不存在");

    // 1_005_400_xxx 棋子包相关错误码
    ErrorCode CHESS_PACKAGE_NOT_EXISTS = new ErrorCode(1_005_400_000, "棋子包不存在");
    ErrorCode CHESS_PACKAGE_CHESS_REAPEAT = new ErrorCode(1_005_400_001, "棋子包中棋子有重复");
    // 1_005_500_xxx 推演相关错误码
    ErrorCode PROCESS_NOT_EXISTS = new ErrorCode(1_005_500_000, "推演进程不存在");
    ErrorCode PROCESS_SEAT_NOT_EXISTS = new ErrorCode(1_005_500_001, "推演进程席位不存在");
    ErrorCode PROCESS_SEAT_USER_EXISTS = new ErrorCode(1_005_500_002, "该用户已加入该进程席位");
    ErrorCode PROCESS_CHESS_NOT_EXISTS = new ErrorCode(1_005_500_003, "推演进程棋子不存在");
    ErrorCode PROCESS_ALREADY_STARTED= new ErrorCode(1_005_500_004, "推演已经开始，无法重复开始");
    ErrorCode PROCESS_ID_NOT_EXISTS= new ErrorCode(1_005_500_005, "缺少进程id");
    ErrorCode PROCESS_REPORT_NOT_EXISTS = new ErrorCode(1_005_500_006, "推演进程战报记录不存在");
    ErrorCode PROCESS_TASK_NOT_EXISTS = new ErrorCode(1_005_500_007, "推演进程命令任务不存在");
    ErrorCode PROCESS_REPORT_STATISTICS_NOT_EXISTS = new ErrorCode(1_005_500_008, "推演进程统计不存在");
    ErrorCode PROCESS_CHESS_HIS_NOT_EXISTS = new ErrorCode(1_005_500_009, "推演进程棋子表历史记录不存在");
    ErrorCode PROCESS_ALREADY_END = new ErrorCode(1_005_500_009, "推演进程已结束");
    ErrorCode PROCESS_FS_FILE_NOT_EXISTS = new ErrorCode(1_005_500_010, "进程fs文件不存在");

    // 1_006_000_xxx 元数据相关错误码
    ErrorCode COUNTRY_NOT_EXISTS = new ErrorCode(1_006_000_000, "元数据国家不存在");


    // ========== 棋子  ==========
    ErrorCode CHESS_NOT_EXISTS = new ErrorCode(1_007_000_001, "棋子不存在");


}
