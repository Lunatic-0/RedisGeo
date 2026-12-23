package com.redis.redisgeosystem.entity;

import lombok.Data;

@Data
public class Landmark {

    private String name;

    private Double longitude;

    private Double latitude;

    private String description;

}