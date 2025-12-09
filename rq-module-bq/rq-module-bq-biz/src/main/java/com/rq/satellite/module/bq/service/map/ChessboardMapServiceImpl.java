package com.rq.satellite.module.bq.service.map;

import cn.hutool.core.io.FileUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.rq.satellite.framework.common.pojo.PageResult;
import com.rq.satellite.framework.common.util.object.BeanUtils;
import com.rq.satellite.framework.mybatis.core.util.MyBatisUtils;
import com.rq.satellite.module.bq.config.GeoServerConfig;
import com.rq.satellite.module.bq.controller.admin.map.dto.ChessboardMapDTO;
import com.rq.satellite.module.bq.controller.admin.map.vo.ChessboardMapVO;
import com.rq.satellite.module.bq.convert.map.ChessboardMapConvert;
import com.rq.satellite.module.bq.dal.dataobject.map.ChessboardMapDO;
import com.rq.satellite.module.bq.dal.mysql.map.ChessboardMapMapper;
import com.rq.satellite.module.bq.enums.ChessMapConstants;
import com.rq.satellite.module.bq.enums.ErrorCodeConstants;
import com.rq.satellite.module.bq.service.deduce.hexagon.HexagonUtil;
import com.rq.satellite.module.infra.api.file.FileApi;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpPut;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageTypeSpecifier;
import javax.imageio.stream.ImageInputStream;
import java.awt.*;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

import static com.rq.satellite.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.CHESS_MAP_NOT_EXIST;
import static com.rq.satellite.module.bq.enums.ErrorCodeConstants.PARAM_ERROR;

/**
 * 棋盘地图Service业务层处理
 *
 * @author admin
 * @date 2025-09-16
 */
@Service
@Slf4j
public class ChessboardMapServiceImpl implements IChessboardMapService {

    @Resource
    private GeoServerConfig geoServerConfig;

    @Resource
    private ChessboardMapMapper chessboardMapMapper;
    @Resource
    private FileApi fileApi;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;


    /**
     * 查询棋盘地图
     *
     * @param id 棋盘地图主键
     * @return 棋盘地图
     */
    @Override
    public ChessboardMapVO selectChessboardMapById(Long id) {
        return chessboardMapMapper.selectChessboardMapVoById(id);
    }

    /**
     * 分页查询棋盘地图
     *
     * @param dto 棋盘地图 dto
     * @return 棋盘地图集合
     */
    private IPage<ChessboardMapVO> mapPage(ChessboardMapDTO dto) {
        IPage<ChessboardMapVO> mpPage = MyBatisUtils.buildPage(dto, null);
        return chessboardMapMapper.page(mpPage, dto);
    }

    /**
     * 查询棋盘地图分页
     *
     * @param chessboardMap 棋盘地图
     * @return 棋盘地图
     */
    @Override
    public PageResult<ChessboardMapVO> selectChessboardMapPage(ChessboardMapDTO chessboardMap) {
        IPage<ChessboardMapVO> page = mapPage(chessboardMap);
        return new PageResult<>(page.getRecords(), page.getTotal());
    }


    /**
     * 新增棋盘地图
     *
     * @param chessboardMap 棋盘地图
     * @return 结果
     */
    @Override
    public int insertChessboardMap(ChessboardMapDTO chessboardMap) {
        try {
            String layer = uploadAndPublish(chessboardMap.getImage()
                    , chessboardMap.getLeftLng()
                    , chessboardMap.getLeftLat()
                    , chessboardMap.getRightLng()
                    , chessboardMap.getRightLat()
                    , null, chessboardMap);
            chessboardMap.setLayer(layer);
            chessboardMap.setWorkspace(geoServerConfig.getWorkspace());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        if (chessboardMap.getMap() == null) {
            chessboardMap.setMap(new ArrayList<>());
        }

        return chessboardMapMapper.insert(ChessboardMapConvert.INSTANCE.convert2DO(chessboardMap));
    }

    /**
     * 修改棋盘地图
     *
     * @param chessboardMap 棋盘地图
     * @return 结果
     */
    @Override
    public int updateChessboardMap(ChessboardMapDTO chessboardMap) {
        // 注意根据实际情况修改，set方法里的是null也会更新
        LambdaUpdateWrapper<ChessboardMapDO> wrapper = new LambdaUpdateWrapper<ChessboardMapDO>()
                .eq(ChessboardMapDO::getId, chessboardMap.getId());
        ChessboardMapVO chessboardMapOld = chessboardMapMapper.selectChessboardMapVoById(chessboardMap.getId());
        try {
            if (!chessboardMapOld.getLayer().isEmpty()) {
                if (chessboardMap.getImage() != null && !chessboardMap.getImage().equals(chessboardMapOld.getImage())) {
                    //前后路径不一致的图片才会替换底图
                    uploadAndPublish(chessboardMap.getImage()
                            , chessboardMap.getLeftLng()
                            , chessboardMap.getLeftLat()
                            , chessboardMap.getRightLng()
                            , chessboardMap.getRightLat()
                            , chessboardMapOld.getLayer(), chessboardMap);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        int update = chessboardMapMapper.update(ChessboardMapConvert.INSTANCE.convert2DO(chessboardMap), wrapper);
        if (update > 0) {
//            redisTemplate.delete(ChessMapConstants.CHESS_MAP_CACHE + chessboardMap.getId());
            HexagonUtil.clearCache(chessboardMap.getId());
        }
        return update;
    }

    /**
     * 删除棋盘地图信息
     *
     * @param id 棋盘地图主键
     * @return 结果
     */
    @Override
    public int deleteChessboardMapById(Long id) {
        int i = chessboardMapMapper.deleteById(id);
        if (i > 0) {
//            redisTemplate.delete(ChessMapConstants.CHESS_MAP_CACHE + id);
            HexagonUtil.clearCache(id);
        }
        return i;
    }

    @Override
    public List<ChessboardMapVO> listAll() {
        List<ChessboardMapDO> chessboardMapList = chessboardMapMapper.listAll();
        return BeanUtils.toBean(chessboardMapList, ChessboardMapVO.class);
    }


    @Override
    public Map<String, Map<String, Object>> getMapDetail(Long mapId) {
        ChessboardMapVO vo = chessboardMapMapper.selectChessboardMapVoById(mapId);
        if (vo == null) {
            throw exception(CHESS_MAP_NOT_EXIST);
        }
        Map<String, Map<String, Object>> mapMap = new HashMap<>();
        vo.getMap().forEach(m -> {
            Object o = m.get(ChessMapConstants.HEX_ID);
            mapMap.put(o.toString(), m);
        });
//        redisTemplate.opsForHash().putAll(ChessMapConstants.CHESS_MAP_CACHE + mapId, mapMap);
//        redisTemplate.expire(ChessMapConstants.CHESS_MAP_CACHE + mapId, Duration.ofHours(2L));
        return mapMap;
    }

    @Override
    public Map<String, Object> getMapItem(Long mapId, String hexId) {
        if (hexId == null) {
            throw exception(ErrorCodeConstants.COMMON_ERROR, "六角格编号不能为空");
        }
//        Map<String, Object> item = (Map<String, Object>) redisTemplate.opsForHash().get(ChessMapConstants.CHESS_MAP_CACHE + mapId, hexId);
//        if (item == null) {
//            Map<String, Map<String, Object>> map = getMapDetail(mapId);
//            if (map != null) {
//                return map.get(hexId);
//            }
//        } else {
//            redisTemplate.expire(ChessMapConstants.CHESS_MAP_CACHE + mapId, Duration.ofHours(2L));
//        }
//        return item;
        Map<String, Map<String, Object>> map = getMapDetail(mapId);
        if (map != null) {
            return map.get(hexId);
        }
        return null;
    }

    /**
     * 处理图片上传并发布到GeoServer
     */
    public String uploadAndPublish(String imgPath, double ulx, double uly,
                                   double lrx, double lry, String layer, ChessboardMapDTO chessboardMap) throws Exception {
        // 1. 验证输入
        if (imgPath.isEmpty()) {
            throw exception(PARAM_ERROR, "未收到图片文件");
        }

        if (ulx >= lrx || uly <= lry) {
            throw exception(PARAM_ERROR, "地理边界输入错误: 左上角经度应小于右下角经度，左上角纬度应大于右下角纬度");
        }

        // 2. 准备文件存储
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        String filename = "map_" + uniqueId;
        Path uploadDir = Paths.get(geoServerConfig.getUploadDir());
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String dateDirName = LocalDate.now().format(dateFormatter);
        Path dateUploadDir = uploadDir.resolve(dateDirName);
        if (!Files.exists(dateUploadDir)) {
            try {
                Files.createDirectories(dateUploadDir);
            } catch (IOException e) {
                throw new RuntimeException("创建日期上传目录失败：" + dateUploadDir, e);
            }
        }
        Path imagePath = dateUploadDir.resolve(filename + ".jpg");
        //http://192.168.1.178:48080/admin-api/infra/file/29/get/20250925/6c1a210ed018da556387bc521db39312acbe6df27757abc1ae35607ec8b33a63.jpg
        // 获取get后面的路径
        imgPath = imgPath.substring(imgPath.indexOf("/get/") + 4);
        byte[] fileContent = fileApi.getMasterFileFileContent(imgPath);
        try {
            FileUtil.writeBytes(fileContent, imagePath.toFile());
        } catch (Exception e) {
            throw new IllegalArgumentException("文件复制失败：" + e.getMessage());
        }
        convertNonRgbToRgb(fileContent, imagePath);
        // 4. 获取图片尺寸
        BufferedImage img = ImageIO.read(new ByteArrayInputStream(fileContent));
        // 重新保存标准化的图像
//        saveAsStandardJpeg(img, imagePath);

//        int width = chessboardMap.getMapWidth().intValue();
//        int height = chessboardMap.getMapHeight().intValue();
        int width = img.getWidth();
        int height = img.getHeight();
        // 5. 生成JGW世界文件
        double dx = (lrx - ulx) / width;
        double dy = (lry - uly) / height;

        String jgwContent = String.join("\n",
                String.valueOf(dx),
                "0",
                "0",
                String.valueOf(dy),
                String.valueOf(ulx + dx / 2),
                String.valueOf(uly + dy / 2)
        );

        Path jgwPath = dateUploadDir.resolve(filename + ".jgw");
        FileUtil.writeString(jgwContent, jgwPath.toFile(), StandardCharsets.UTF_8);

        // 6. 生成PRJ文件(WGS84)
        String prjContent = "GEOGCS[\"WGS 84\",DATUM[\"WGS_1984\",SPHEROID[\"WGS 84\",6378137,298.257223563,AUTHORITY[\"EPSG\",\"7030\"]],AUTHORITY[\"EPSG\",\"6326\"]],PRIMEM[\"Greenwich\",0,AUTHORITY[\"EPSG\",\"8901\"]],UNIT[\"degree\",0.0174532925199433,AUTHORITY[\"EPSG\",\"9122\"]],AUTHORITY[\"EPSG\",\"4326\"]]";
        Path prjPath = dateUploadDir.resolve(filename + ".prj");
        FileUtil.writeString(prjContent, prjPath.toFile(), StandardCharsets.UTF_8);
        if (layer == null) {

            // 7. 通过GeoServer REST API创建数据存储
            createDataStore(filename, imagePath.toString());
            // 8. 发布图层
            publishLayer(filename, ulx, uly, lrx, lry);
        } else {
            String storeName = layer.split(":")[1];
            updateWorldImageDataSource(geoServerConfig.getWorkspace(), storeName, imagePath.toString());
        }

        return geoServerConfig.getWorkspace() + ":" + filename;
    }

    /**
     * 检测文件色彩空间不是RGB的转换为RGB
     * 如果是RGB就不处理，如果不是RGB就转换成RGB
     *
     * @param fileContent 原始文件内容
     * @param imagePath   文件路径
     * @throws IOException IO异常
     */
    private void convertNonRgbToRgb(byte[] fileContent, Path imagePath) throws IOException {
        boolean isRgb = false;

        try (ByteArrayInputStream bis = new ByteArrayInputStream(fileContent);
             ImageInputStream iis = ImageIO.createImageInputStream(bis)) {

            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
            if (readers.hasNext()) {
                ImageReader reader = readers.next();
                reader.setInput(iis);

                try {
                    // 获取原始图像类型（不读取像素数据）
                    ImageTypeSpecifier imageType = reader.getRawImageType(0);
                    if (imageType != null) {
                        // 检查色彩空间
                        ColorSpace colorSpace = imageType.getColorModel().getColorSpace();
                        isRgb = colorSpace.getType() == ColorSpace.TYPE_RGB;
                    }
                } finally {
                    reader.dispose();
                }
            }
        } catch (Exception e) {
            log.warn("色彩空间检测失败，进行转换: {}", e.getMessage());
        }
        // 非RGB色彩空间都需要转换
        if (!isRgb) {
            BufferedImage image = ImageIO.read(imagePath.toFile());
            BufferedImage rgbImage = new BufferedImage(
                    image.getWidth(),
                    image.getHeight(),
                    BufferedImage.TYPE_INT_RGB
            );

            Graphics2D g = rgbImage.createGraphics();
            try {
                g.setColor(Color.WHITE);
                g.fillRect(0, 0, rgbImage.getWidth(), rgbImage.getHeight());
                g.drawImage(image, 0, 0, null);
            } finally {
                g.dispose();
            }

            ImageIO.write(rgbImage, "jpeg", imagePath.toFile());
            log.info("图像色彩空间已转换为RGB");
        } else if (isRgb) {
            log.info("图像已是RGB色彩空间，无需转换");
        }
    }

    /**
     * 创建GeoServer数据存储
     */
    private void createDataStore(String filename, String imagePath) throws Exception {
        String datastoreUrl = geoServerConfig.getUrl() + "/rest/workspaces/" +
                geoServerConfig.getWorkspace() + "/coveragestores";
        // 构建请求JSON
        ObjectMapper objectMapper = new ObjectMapper();
        ObjectNode dataStore = objectMapper.createObjectNode();
        ObjectNode dataStoreContent = objectMapper.createObjectNode();
        dataStoreContent.put("name", filename);
        dataStoreContent.put("enabled", true);
        dataStoreContent.put("workspace", geoServerConfig.getWorkspace());
        dataStoreContent.put("type", "WorldImage");
        // 统一使用正斜杠作为路径分隔符，适用于所有操作系统
        String normalizedPath = Paths.get(imagePath).toUri().toString();
        dataStoreContent.put("url", normalizedPath);
        dataStore.set("coverageStore", dataStoreContent);
        // 发送POST请求
        sendPostRequest(datastoreUrl, dataStore.toString());
    }

    /**
     * 发布图层到GeoServer
     */
    private void publishLayer(String filename, double ulx, double uly,
                              double lrx, double lry) throws Exception {
        String layerUrl = geoServerConfig.getUrl() + "/rest/workspaces/" +
                geoServerConfig.getWorkspace() + "/coveragestores/" +
                filename + "/coverages";

        // 构建请求JSON
        ObjectMapper objectMapper = new ObjectMapper();
        ObjectNode layer = objectMapper.createObjectNode();
        ObjectNode layerContent = objectMapper.createObjectNode();
        layerContent.put("name", filename);
        layerContent.put("title", filename);
        layerContent.put("enabled", true);
        layerContent.put("nativeCRS", "EPSG:4326");
        layerContent.put("srs", "EPSG:4326");
        ObjectNode connectionParams = objectMapper.createObjectNode();
        connectionParams.put("minx", ulx);
        connectionParams.put("maxx", lrx);
        connectionParams.put("miny", lry);
        connectionParams.put("maxy", uly);
        connectionParams.put("crs", "EPSG:4326");
        layerContent.set("latLonBoundingBox", connectionParams);
        layer.set("coverage", layerContent);

        // 发送POST请求
        sendPostRequest(layerUrl, layer.toString());
    }

    /**
     * 发送POST请求到GeoServer REST API
     */
    private void sendPostRequest(String url, String jsonBody) throws Exception {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(url);

            // 设置认证
            String auth = geoServerConfig.getUsername() + ":" + geoServerConfig.getPassword();
            String encodedAuth = java.util.Base64.getEncoder().encodeToString(auth.getBytes());
            post.setHeader("Authorization", "Basic " + encodedAuth);

            // 设置请求头和内容
//            post.setHeader("Content-Type", "application/json;charset=UTF-8");
            post.setEntity(new StringEntity(jsonBody, ContentType.APPLICATION_JSON));

            // 执行请求
            client.execute(post, response -> {
                int statusCode = response.getCode();
                System.out.println("GeoServer请求成功: " + statusCode);
                if (statusCode < 200 || statusCode >= 300) {
                    throw new IOException("GeoServer请求失败: " + statusCode);
                }
                return response;
            });
        }
    }

    /**
     * 更新GeoServer中的WorldImage栅格数据源
     *
     * @param workspace    工作区名称
     * @param storeName    数据源存储名称
     * @param newImagePath 新的WorldImage图像文件路径（包含扩展名）
     * @return 响应结果字符串
     * @throws IOException 可能的IO异常
     */
    public String updateWorldImageDataSource(String workspace, String storeName, String newImagePath)
            throws IOException {
        // 创建认证提供者
        BasicCredentialsProvider credsProvider = new BasicCredentialsProvider();
        credsProvider.setCredentials(
                new AuthScope(null, -1),
                new UsernamePasswordCredentials(geoServerConfig.getUsername(), geoServerConfig.getPassword().toCharArray())
        );

        // 创建HTTP客户端
        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setDefaultCredentialsProvider(credsProvider)
                .build()) {

            // 构建WorldImage数据源更新的REST API URL
            // 注意WorldImage使用"external.worldimage"作为端点标识
            String url = geoServerConfig.getUrl() + "/rest/workspaces/" + workspace
                    + "/coveragestores/" + storeName + "/external.worldimage";

            // 创建PUT请求
            HttpPut httpPut = new HttpPut(url);

            // 设置请求体：WorldImage只需要提供主图像文件的路径
            // 系统会自动查找同目录下的.world文件
            StringEntity requestEntity = new StringEntity(newImagePath, ContentType.TEXT_PLAIN);
            httpPut.setEntity(requestEntity);

            // 执行请求并处理响应
            try (CloseableHttpResponse response = httpClient.execute(httpPut)) {
                HttpEntity responseEntity = response.getEntity();
                String result = EntityUtils.toString(responseEntity);

                // 检查响应状态码
                int statusCode = response.getCode();
                if (statusCode >= 200 && statusCode < 300) {
                    return "WorldImage数据源更新成功。状态码: " + statusCode + "\n" + result;
                } else {
                    return "WorldImage数据源更新失败。状态码: " + statusCode + "\n" + result;
                }
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
