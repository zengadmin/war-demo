package com.rq.satellite.module.bq.service.deduce.hexagon;


import lombok.Data;

import java.io.Serializable;

@Data
public class Hexagon implements Serializable {


	/** 主键 */
    private String id;
    /** 地形代码 */
    private String terrainCode;
	
}