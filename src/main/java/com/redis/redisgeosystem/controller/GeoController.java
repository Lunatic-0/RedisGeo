package com.redis.redisgeosystem.controller;

import com.redis.redisgeosystem.entity.Landmark;
import com.redis.redisgeosystem.service.GeoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/geo")
public class GeoController {

    @Autowired
    private GeoService geoService;

    /**
     * 添加测试地标
     */
    @GetMapping("/addTest")
    public String addTest(){

        Landmark landmark =
                new Landmark();

        landmark.setName(
                "西南财经大学（柳林校区）"
        );

        landmark.setLongitude(
                103.8108
        );

        landmark.setLatitude(
                30.6946
        );

        landmark.setDescription(
                "西南财经大学主校区"
        );

        geoService.addLandmark(
                landmark
        );

        return "添加成功";
    }

    /**
     * 初始化数据
     */

    @GetMapping("/init")
    public String init() {

        // A-Z首字母排序

        add("成都大熊猫繁育研究基地",
                104.1525, 30.7338,
                "成都著名旅游景点");

        add("成都东站",
                104.1428, 30.6282,
                "成都重要铁路客运枢纽");

        add("成都理工大学（成都校区）",
                104.1365, 30.6717,
                "成都理工大学主校区");

        add("成都双流国际机场",
                103.9470, 30.5785,
                "成都双流国际机场");
        add("成都市第五人民医院",
                103.8365, 30.6940,
                "三级甲等综合医院");

        add("成都天府国际机场",
                104.4419, 30.3124,
                "成都天府国际机场");

        add("成都西站",
                103.9600, 30.6845,
                "成都重要铁路客运枢纽");

        add("春熙路",
                104.0817, 30.6570,
                "成都最繁华商业步行街");

        add("澄园书画博物馆",
                104.0300, 30.6900,
                "成都特色文化艺术馆");

        add("东郊记忆",
                104.1215, 30.6748,
                "成都文化创意产业园");

        add("都江堰",
                103.6118, 30.9983,
                "世界文化遗产");

        add("杜甫草堂",
                104.0286, 30.6663,
                "杜甫故居纪念馆");

        add("电子科技大学（清水河校区）",
                103.9368, 30.7528,
                "电子科技大学主校区");

        add("国色天香",
                103.8468, 30.6994,
                "大型主题乐园");
        add("四川大学华西口腔医院",
                104.0752, 30.6408,
                "全国第一口腔医院");

        add("锦里古街",
                104.0507, 30.6458,
                "成都民俗文化街");
        add("环球中心",
                104.0766, 30.5687,
                "成都世纪城新国际会展中心综合体");

        add("九眼桥",
                104.0923, 30.6452,
                "成都著名夜生活区域");
        add("金沙遗址博物馆",
                104.0008, 30.6865,
                "国家一级博物馆");

        add("宽窄巷子",
                104.0555, 30.6677,
                "成都历史文化街区");

        add("鲁家滩湿地公园",
                103.8440, 30.7350,
                "成都生态湿地公园");

        add("青城山",
                103.5670, 30.9050,
                "中国道教名山");

        add("青羊宫",
                104.0385, 30.6692,
                "成都著名道教宫观");

        add("人民公园",
                104.0564, 30.6658,
                "成都著名城市公园");
        add("三星堆博物馆",
                104.2810, 31.0135,
                "古蜀文明遗址博物馆");

        add("时代奥特莱斯",
                103.8794, 30.5558,
                "成都大型奥特莱斯购物中心");

        add("四川大学（望江校区）",
                104.0847, 30.6365,
                "四川大学主校区");

        add("天府红购物中心",
                104.0728, 30.6645,
                "春熙路核心商圈");

        add("天府双子塔",
                104.0747, 30.5716,
                "成都金融城地标建筑");
        add("新光天地",
                104.0755, 30.6045,
                "成都温江区高端商业综合体");

        add("文殊院",
                104.0735, 30.6794,
                "成都著名佛教寺院");

        add("武侯祠",
                104.0499, 30.6462,
                "纪念诸葛亮");

        add("西南财经大学（光华校区）",
                104.0466, 30.6675,
                "西南财经大学光华校区");

        add("西南财经大学（柳林校区）",
                103.8108, 30.6946,
                "系统中心");

        add("西南交通大学（犀浦校区）",
                103.9952, 30.7647,
                "西南交通大学主校区");

        return "成都地标初始化成功，共35个地标";
    }

    private void add(
            String name,
            double longitude,
            double latitude,
            String description){

        Landmark landmark =
                new Landmark();

        landmark.setName(name);

        landmark.setLongitude(
                longitude
        );

        landmark.setLatitude(
                latitude
        );

        landmark.setDescription(
                description
        );

        geoService.addLandmark(
                landmark
        );
    }

    @GetMapping("/nearby")
    public Object nearby(
            @RequestParam double longitude,
            @RequestParam double latitude){

        return geoService.searchNearby(
                longitude,
                latitude
        );
    }

    @GetMapping("/detail")
    public Object detail(
            @RequestParam String name){

        return geoService.getDetail(
                name
        );
    }

    @GetMapping("/delete")
    public String delete(
            @RequestParam String name){

        return geoService.deleteLandmark(
                name
        );
    }

    @GetMapping("/all")
    public Object all(){

        return geoService
                .getAllLandmarks();
    }

    /**
     * 查询最近地标
     */
    @GetMapping("/nearest")
    public Object nearest(
            @RequestParam double longitude,
            @RequestParam double latitude){

        return geoService.findNearestLandmark(
                longitude,
                latitude
        );
    }

    @GetMapping("/near10km")
    public Object near10km(

            @RequestParam double longitude,

            @RequestParam double latitude){

        return geoService.findNearbyLandmarks(

                longitude,

                latitude,

                10
        );
    }

    @GetMapping("/near")
    public Object near(

            @RequestParam double longitude,

            @RequestParam double latitude,

            @RequestParam double radius){

        return geoService.findNearbyLandmarks(

                longitude,

                latitude,

                radius
        );
    }

    @PostMapping("/add")
    public String addLandmark(

            @RequestParam String name,

            @RequestParam Double longitude,

            @RequestParam Double latitude,

            @RequestParam String description){

        System.out.println("==========收到请求==========");

        System.out.println(name);
        System.out.println(longitude);
        System.out.println(latitude);
        System.out.println(description);

        Landmark landmark = new Landmark();

        landmark.setName(name);
        landmark.setLongitude(longitude);
        landmark.setLatitude(latitude);
        landmark.setDescription(description);

        geoService.addLandmark(landmark);

        return "添加成功：" + name;
    }
}