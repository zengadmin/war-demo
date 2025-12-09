package com.rq.satellite.module.bq.service.deduce.hexagon;

import cn.hutool.core.util.NumberUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class HexGrid {

    // 方向常量
    public static final int EAST = 0;
    public static final int NORTHEAST = 1;
    public static final int NORTHWEST = 2;
    public static final int WEST = 3;
    public static final int SOUTHWEST = 4;
    public static final int SOUTHEAST = 5;

    /**
     * 六边形偏移坐标的偏移量
     */
    private static final DoubleCube OFFSET = DoubleCube.scale(new DoubleCube(1, -1, 0), 0.00001);


    @Data
    public static class Hex {
        public final int q; // 列 (column)
        public final int r; // 行 (row)

        public Hex(int q, int r) {
            this.q = q;
            this.r = r;
        }

        public Hex(String hexId) {
            this.q = Integer.parseInt(hexId.substring(3));
            this.r = Integer.parseInt(hexId.substring(0, 3));
        }

        public String toHexId() {
            return String.format("%03d%03d", r, q);
        }

        public String toString() {
            return String.format("%03d%03d", r, q);
        }
    }

    @Data
    public static class Cube {
        public final int x;
        public final int y;
        public final int z;

        public Cube(int x, int z) {
            this.x = x;
            this.z = z;
            this.y = -x - z;
        }

        /**
         * 从六角格ID转换为立方体坐标
         * @param hexId 六角格ID 偏移坐标
         */
        public static Cube fromOddOffsetHexId(String hexId) {
            int row = Integer.parseInt(hexId.substring(0, 3));
            int col = Integer.parseInt(hexId.substring(3));
            return HexGridConverter.oddOffsetToCube(col, row);
        }

        public Cube(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

    }

    @Data
    public static class DoubleCube {
        public final double x; // 列 (column)
        public final double y; // 行 (row)
        public final double z; //

        public DoubleCube(int q, int r) {
            this.x = q;
            this.z = r;
            this.y = -x - z;
        }

        public DoubleCube(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public static DoubleCube scale(DoubleCube cube, double scale) {
            return new DoubleCube(cube.x * scale, cube.y * scale, cube.z * scale);
        }

        public static DoubleCube add(DoubleCube a, DoubleCube b) {
            return new DoubleCube(a.x + b.x, a.y + b.y, a.z + b.z);
        }

        public String toHexId() {
            return String.format("%03d%03d", (int) x, (int) z);
        }
    }

    // 六边形方向定义 - 针对奇偶列偏移网格
    private static final List<List<Hex>> directions = new ArrayList<>();

    static {
        // 初始化方向数组
        List<Hex> evenParity = new LinkedList<>(); // 偶数列
        evenParity.add(new Hex(+1, 0));
        evenParity.add(new Hex(+1, -1));
        evenParity.add(new Hex(0, -1));
        evenParity.add(new Hex(-1, -1));
        evenParity.add(new Hex(-1, 0));
        evenParity.add(new Hex(0, +1));

        List<Hex> oddParity = new LinkedList<>(); // 奇数列
        oddParity.add(new Hex(+1, +1));
        oddParity.add(new Hex(+1, 0));
        oddParity.add(new Hex(0, -1));
        oddParity.add(new Hex(-1, 0));
        oddParity.add(new Hex(-1, +1));
        oddParity.add(new Hex(0, +1));

        directions.add(evenParity); // index 0: 偶数列
        directions.add(oddParity);  // index 1: 奇数列
    }

    /**
     * 获取指定方向的邻居六边形，注意是奇数行偏移坐标
     * @param hex 当前六边形
     * @param direction 方向 (0-5)
     * @return 邻居六边形
     */
    public static Hex offsetNeighbor(Hex hex, int direction) {
        int parity = hex.q & 1; // 奇偶性: 0=偶数列, 1=奇数列
        Hex dir = directions.get(parity).get(direction);
        return new Hex(hex.q + dir.q, hex.r + dir.r);
    }


    /**
     * 使用命名方向的便捷方法
     */
    public static Hex getNeighbor(Hex hex, int namedDirection) {
        return offsetNeighbor(hex, namedDirection);
    }

    /**
     * 获取指定方向的邻居六边形，但排除负数坐标，注意是奇数行偏移坐标
     * @param center 中心六边形
     */
    public static List<Hex> getNeighborWithoutNegativeCoords(Hex center) {
        List<Hex> neighbors = new ArrayList<>();
        for (int dir = 0; dir < 6; dir++) {
            Hex neighbor = offsetNeighbor(center, dir);
            if (neighbor.q >= 0 && neighbor.r >= 0) {
                neighbors.add(neighbor);
            }
        }
        return neighbors;
    }

    /**
     * 获取指定方向的邻居六边形，但排除负数坐标,注意是奇数行偏移坐标
     * @param hexId 六角格ID 偏移坐标
     */
    public static List<Hex> getNeighborWithoutNegativeCoords(String hexId) {
        Hex center = new Hex(hexId);
        return getNeighborWithoutNegativeCoords(center);
    }

    // function hex_to_cube(h): # 轴坐标
    //    var x = h.q
    //    var z = h.r
    //    var y = -x-z
    //    return Cube(x, y, z)

    // function cube_distance(a, b):
    //    return (abs(a.x - b.x) + abs(a.y - b.y) + abs(a.z - b.z)) / 2

    // function cube_distance(a, b):
    //    return max(abs(a.x - b.x), abs(a.y - b.y), abs(a.z - b.z))

    public static int cubeDistance(Cube a, Cube b) {
        return (Math.abs(a.x - b.x) + Math.abs(a.y - b.y) + Math.abs(a.z - b.z)) / 2;

//        return Math.max(Math.max(Math.abs(a.x - b.x), Math.abs(a.y - b.y)),Math.abs(a.z - b.z));
    }

    /**
     *  获取两个六角格之间的距离
     * @param hexIdA 六角格ID 偏移坐标
     * @param hexIdB 六角格ID 偏移坐标
     */
    public static int cubeDistance(String hexIdA, String hexIdB) {
        if (hexIdA.equals(hexIdB)) {
            return 0;
        }
        Cube a = Cube.fromOddOffsetHexId(hexIdA);
        Cube b = Cube.fromOddOffsetHexId(hexIdB);
        return cubeDistance(a, b);
    }

    // function hex_distance(a, b):
    //    var ac = hex_to_cube(a)
    //    var bc = hex_to_cube(b)
    //    return cube_distance(ac, bc)
//    public static int hexDistance(Hex a, Hex b) {
//        Cube ac = new Cube(a.q, a.r);
//        Cube bc = new Cube(b.q, b.r);
//        return cubeDistance(ac, bc);
//    }

    // function cube_round(h):
    //    var rx = round(h.x)
    //    var ry = round(h.y)
    //    var rz = round(h.z)
    //
    //    var x_diff = abs(rx - h.x)
    //    var y_diff = abs(ry - h.y)
    //    var z_diff = abs(rz - h.z)
    //
    //    if x_diff > y_diff and x_diff > z_diff:
    //        rx = -ry-rz
    //    else if y_diff > z_diff:
    //        ry = -rx-rz
    //    else:
    //        rz = -rx-ry
    //
    //    return Cube(rx, ry, rz)
    private static Cube cubeRound(DoubleCube h) {
        double rx = Math.round(h.x);
        double ry = Math.round(h.y);
        double rz = Math.round(h.z);
        double xDiff = Math.abs(rx - h.x);
        double yDiff = Math.abs(ry - h.y);
        double zDiff = Math.abs(rz - h.z);
        if (exactCompare(xDiff, yDiff) > 1 && exactCompare(xDiff, zDiff) > 1) {
            rx = -ry - rz;
        } else if (exactCompare(yDiff, zDiff) > 1) {
            ry = -rx - rz;
        } else {
            rz = -rx - ry;
        }
        return new Cube(getIntValue(rx), getIntValue(ry), getIntValue(rz));
    }

    private static int exactCompare(double a, double b) {
        return new BigDecimal(a + "").compareTo(new BigDecimal(b + ""));
    }

    private static int getIntValue(double rx) {
        return NumberUtil.round(rx, 1).intValue();
    }


    // function cube_lerp(a, b, t):
    //    return Cube(a.x + (b.x - a.x) * t,
    //                a.y + (b.y - a.y) * t,
    //                a.z + (b.z - a.z) * t)
    //
    public static DoubleCube cubeLerp(Cube a, Cube b, double t) {
        return new DoubleCube(a.x + (b.x - a.x) * t,
                a.y + (b.y - a.y) * t,
                a.z + (b.z - a.z) * t);
    }


    //function cube_linedraw(a, b):
    //    var N = cube_distance(a, b)
    //    var results = []
    //    for each 0 ≤ i ≤ N:
    //        results.append(cube_round(cube_lerp(a, b, 1.0/N * i)))
    //    return results
    private static List<Cube> cubeLinedraw(Cube a, Cube b) {
        int N = cubeDistance(a, b);
        List<Cube> results = new ArrayList<>();
        for (int i = 0; i <= N; i++) {
            DoubleCube doubleCube = cubeLerp(a, b, 1.0 / N * i);
            results.add(cubeRound(DoubleCube.add(doubleCube, OFFSET)));
        }
        return results;
    }

    /**
     * 获取两个六角格之间的所有六角格
     * @param startHexId 起始六角格ID
     * @param endHexId 结束六角格ID
     */
    public static List<Cube> cubeLinedraw(String startHexId, String endHexId) {
        if (startHexId.equals(endHexId)) {
            ArrayList<Cube> list = new ArrayList<>();
            list.add(Cube.fromOddOffsetHexId(startHexId));
            return list;
        }
        return cubeLinedraw(Cube.fromOddOffsetHexId(startHexId), Cube.fromOddOffsetHexId(endHexId));
    }

    /**
     * 坐标范围
     * @param centerHexId 中心六角格ID
     * @return
     */
    private static List<Cube> cubeRange(String centerHexId, int n) {
        int row = Integer.parseInt(centerHexId.substring(0, 3));
        int col = Integer.parseInt(centerHexId.substring(3));
        Cube center = HexGridConverter.oddOffsetToCube(row, col, HexGridConverter.OffsetType.ODD_R);
        int x = center.x, y = center.y, z = center.z;
        return getRegionCube(x - n, x + n, y - n, y + n, z - n, z + n);
    }

    private static List<Cube> getRegionCube(int xMin, int xMax, int yMin, int yMax, int zMin, int zMax) {
        List<Cube> results = new LinkedList<>();
        for (int x = xMin; x <= xMax; x++) {
            for (int y = Math.max(yMin, -x - zMax); y <= Math.min(yMax, -x - zMin); y++) {
                int z = -x - y;
                results.add(new Cube(x, y, z));
            }
        }
        return results;
    }

    /**
     * 根据当前六角格和指定距离，返回所有环绕的六角格
     * @param centerHexId 中心六角格ID
     * @param n  距离
     * @return
     */
    public static List<String> getRegionCube(String centerHexId, int n) {
        List<Cube> cubes = cubeRange(centerHexId, n);
        List<String> list = new ArrayList<>();
        for (Cube cube : cubes) {
            Hex hex = HexGridConverter.cubeToOddOffset(cube);
            list.add(String.format("%03d%03d", hex.getQ(), hex.getR()));
        }
        return list;
    }

    /**
     * 根据当前六角格和指定距离，返回所有环绕的六角格,不含负数编号的格子
     * @param centerHexId 中心六角格ID
     * @param n  距离
     */
    public static List<String> getRegionCubeWithoutNegative(String centerHexId, int n) {
        List<Cube> cubes = cubeRange(centerHexId, n);
        List<String> list = new ArrayList<>();
        for (Cube cube : cubes) {
            Hex hex = HexGridConverter.cubeToOffset(cube, HexGridConverter.OffsetType.ODD_R);
            if (hex.getQ() < 0 || hex.getR() < 0) {
                continue;
            }
            list.add(String.format("%03d%03d", hex.getQ(), hex.getR()));
        }
        return list;
    }

}
