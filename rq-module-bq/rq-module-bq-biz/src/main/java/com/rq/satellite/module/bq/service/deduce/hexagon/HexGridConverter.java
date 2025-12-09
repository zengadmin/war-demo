package com.rq.satellite.module.bq.service.deduce.hexagon;

public class HexGridConverter {

    // 偏移坐标类型
    public enum OffsetType {
        ODD_R,    // 奇数行偏移
        EVEN_R,   // 偶数行偏移
        ODD_Q,    // 奇数列偏移
        EVEN_Q    // 偶数列偏移
    }

    /**
     * 将偏移坐标转换为立方坐标
     * @param col 列坐标
     * @param row 行坐标
     * @param type 偏移类型
     * @return 立方坐标
     */
    public static HexGrid.Cube offsetToCube(int col, int row, OffsetType type) {
        int x, y, z;

        switch (type) {
            case ODD_R:
                // 奇数行偏移
                x = col - (row - (row & 1)) / 2;
                z = row;
                y = -x - z;
                break;

            case EVEN_R:
                // 偶数行偏移
                x = col - (row + (row & 1)) / 2;
                z = row;
                y = -x - z;
                break;

            case ODD_Q:
                // 奇数列偏移
                y = row - (col - (col & 1)) / 2;
                x = col;
                z = -x - y;
                break;

            case EVEN_Q:
                // 偶数列偏移
                y = row - (col + (col & 1)) / 2;
                x = col;
                z = -x - y;
                break;

            default:
                throw new IllegalArgumentException("不支持的偏移类型: " + type);
        }

        return new HexGrid.Cube(x, y, z);
    }

    public static HexGrid.Cube oddOffsetToCube(int col, int row) {
        return offsetToCube(col, row, OffsetType.ODD_Q);
    }

    public static HexGrid.Cube oddOffsetToCube(int col, int row,OffsetType offsetType) {
        return offsetToCube(col, row, offsetType);
    }


    /**
     * 将立方坐标转换为偏移坐标
     * @param cube 立方坐标
     * @param type 偏移类型
     * @return 偏移坐标数组 [col, row]
     */
    public static HexGrid.Hex cubeToOffset(HexGrid.Cube cube, OffsetType type) {
        int col, row;

        switch (type) {
            case ODD_R:
                col = cube.x + (cube.z - (cube.z & 1)) / 2;
                row = cube.z;
                break;

            case EVEN_R:
                col = cube.x + (cube.z + (cube.z & 1)) / 2;
                row = cube.z;
                break;

            case ODD_Q:
                col = cube.x;
                row = cube.y + (cube.x - (cube.x & 1)) / 2;
                break;

            case EVEN_Q:
                col = cube.x;
                row = cube.y + (cube.x + (cube.x & 1)) / 2;
                break;

            default:
                throw new IllegalArgumentException("不支持的偏移类型: " + type);
        }
        return new HexGrid.Hex(col, row);
    }

    /**
     * 将立方坐标转换为奇数行偏移坐标
     * @param cube 立方坐标
     * @return 偏移坐标数组 [col, row]
     */
    public static HexGrid.Hex cubeToOddOffset(HexGrid.Cube cube) {
        return cubeToOffset(cube, OffsetType.ODD_Q);
    }

}
