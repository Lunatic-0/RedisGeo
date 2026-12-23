package com.redis.redisgeosystem.service;

import com.redis.redisgeosystem.entity.Landmark;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class GeoService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 添加地标
     */
    public void addLandmark(Landmark landmark){

        Point point = new Point(
                landmark.getLongitude(),
                landmark.getLatitude()
        );

        redisTemplate.opsForGeo()
                .add(
                        "landmarks",
                        point,
                        landmark.getName()
                );

        redisTemplate.opsForHash()
                .put(
                        "landmark:" + landmark.getName(),
                        "description",
                        landmark.getDescription()
                );
    }

    /**
     * 查询全部地标
     */
    public List<String> searchNearby(
            double longitude,
            double latitude){

        Set<String> landmarks =
                redisTemplate.opsForZSet()
                        .range(
                                "landmarks",
                                0,
                                -1
                        );

        if(landmarks == null){
            return new ArrayList<>();
        }

        return new ArrayList<>(landmarks);
    }

    /**
     * 查看详情
     */
    public Object getDetail(String name){

        return redisTemplate.opsForHash()
                .entries(
                        "landmark:" + name
                );
    }

    /**
     * 删除地标
     */
    public String deleteLandmark(String name){

        redisTemplate.opsForZSet()
                .remove(
                        "landmarks",
                        name
                );

        redisTemplate.delete(
                "landmark:" + name
        );

        return "删除成功";
    }

    /**
     * 获取所有地标（地图使用）
     */
    public List<Map<String,Object>> getAllLandmarks(){

        List<Map<String,Object>> list =
                new ArrayList<>();

        Set<String> names =
                redisTemplate.opsForZSet()
                        .range(
                                "landmarks",
                                0,
                                -1
                        );

        if(names == null){
            return list;
        }

        for(String name : names){

            List<Point> points =
                    redisTemplate.opsForGeo()
                            .position(
                                    "landmarks",
                                    name
                            );

            if(points == null ||
                    points.isEmpty()){
                continue;
            }

            Point point =
                    points.get(0);

            Map<String,Object> map =
                    new HashMap<>();

            map.put("name",name);

            map.put(
                    "longitude",
                    point.getX()
            );

            map.put(
                    "latitude",
                    point.getY()
            );

            map.put(
                    "description",
                    redisTemplate.opsForHash()
                            .get(
                                    "landmark:"+name,
                                    "description"
                            )
            );

            list.add(map);
        }

        return list;
    }

    /**
     * 查询最近地标
     */
    public Map<String,Object> findNearestLandmark(
            double longitude,
            double latitude){

        Map<String,Object> nearest =
                null;

        double minDistance =
                Double.MAX_VALUE;

        Set<String> names =
                redisTemplate.opsForZSet()
                        .range(
                                "landmarks",
                                0,
                                -1
                        );

        if(names == null){
            return null;
        }

        for(String name : names){

            List<Point> points =
                    redisTemplate.opsForGeo()
                            .position(
                                    "landmarks",
                                    name
                            );

            if(points == null ||
                    points.isEmpty()){
                continue;
            }

            Point point =
                    points.get(0);

            double distance =
                    calculateDistance(
                            latitude,
                            longitude,
                            point.getY(),
                            point.getX()
                    );

            if(distance < minDistance){

                minDistance =
                        distance;

                nearest =
                        new HashMap<>();

                nearest.put(
                        "name",
                        name
                );

                nearest.put(
                        "distance",
                        String.format(
                                "%.2f km",
                                distance
                        )
                );

                nearest.put(
                        "longitude",
                        point.getX()
                );

                nearest.put(
                        "latitude",
                        point.getY()
                );
            }
        }

        return nearest;
    }

    /**
     * 经纬度距离计算（公里）
     */
    private double calculateDistance(
            double lat1,
            double lon1,
            double lat2,
            double lon2){

        final double R = 6371;

        double dLat =
                Math.toRadians(
                        lat2 - lat1
                );

        double dLon =
                Math.toRadians(
                        lon2 - lon1
                );

        double a =
                Math.sin(dLat / 2)
                        *
                        Math.sin(dLat / 2)
                        +
                        Math.cos(
                                Math.toRadians(lat1)
                        )
                                *
                                Math.cos(
                                        Math.toRadians(lat2)
                                )
                                *
                                Math.sin(dLon / 2)
                                *
                                Math.sin(dLon / 2);

        double c =
                2 *
                        Math.atan2(
                                Math.sqrt(a),
                                Math.sqrt(1 - a)
                        );

        return R * c;
    }

    public List<Map<String,Object>> findNearbyLandmarks(
            double longitude,
            double latitude,
            double radiusKm){

        List<Map<String,Object>> result =
                new ArrayList<>();

        Set<String> names =
                redisTemplate.opsForZSet()
                        .range(
                                "landmarks",
                                0,
                                -1
                        );

        if(names == null){
            return result;
        }

        for(String name : names){

            List<Point> points =
                    redisTemplate.opsForGeo()
                            .position(
                                    "landmarks",
                                    name
                            );

            if(points == null ||
                    points.isEmpty()){

                continue;
            }

            Point point =
                    points.get(0);

            double distance =
                    calculateDistance(
                            latitude,
                            longitude,
                            point.getY(),
                            point.getX()
                    );

            if(distance <= radiusKm){

                Map<String,Object> map =
                        new HashMap<>();

                map.put(
                        "name",
                        name
                );

                map.put(
                        "distance",
                        String.format(
                                "%.2f km",
                                distance
                        )
                );

                map.put(
                        "longitude",
                        point.getX()
                );

                map.put(
                        "latitude",
                        point.getY()
                );

                result.add(map);
            }
        }

        result.sort((a,b)->{

            double d1 =
                    Double.parseDouble(
                            a.get("distance")
                                    .toString()
                                    .replace(" km","")
                    );

            double d2 =
                    Double.parseDouble(
                            b.get("distance")
                                    .toString()
                                    .replace(" km","")
                    );

            return Double.compare(
                    d1,
                    d2
            );
        });

        return result;
    }
}