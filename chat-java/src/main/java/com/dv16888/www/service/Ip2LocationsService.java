package com.dv16888.www.service;

import com.dv16888.www.controller.ChatController;
import com.dv16888.www.entity.Ip2locations;
import com.dv16888.www.repository.Ip2LocationsRepository;
import com.dv16888.www.vo.Ip2location;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class Ip2LocationsService {
	static Logger logger = LogManager.getLogger(Ip2LocationsService.class);
    @Value("${geo.host}")
	private String host;
    @Value("${geo.port}")
    private int port;
    @Autowired
    private Ip2LocationsRepository ip2LocationsRepository;

    private static final HttpClient client = HttpClient.newHttpClient();
    private static final ObjectMapper mapper = new ObjectMapper();

    /*public List<Ip2locations> listAll(){
        return ip2LocationsRepository.findAll();
    }
    public void save(Ip2locations chatIp2Locations){
        ip2LocationsRepository.save(chatIp2Locations);
    }
    public Ip2locations get(Integer id) {
        return ip2LocationsRepository.findById(id).get();
    }
    public void delete(Integer id) {
        ip2LocationsRepository.deleteById(id);
    }*/


    public GeoData getGeoData(String ip) throws Exception {
        String url = String.format("http://%s:%d/geo?ip=%s", host, port, ip);

        logger.info("Fetching geo data from URL: " + url);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to fetch geo data: HTTP " + response.statusCode());
        }

        return mapper.readValue(response.body(), GeoData.class);
    }
    
    

    //查询地址
    public Ip2location getLocation(Long decimal_ip){
    	
        Ip2locations ip2 = ip2LocationsRepository.findFirstByIpStartNumLessThanAndIpEndNumGreaterThan(decimal_ip, decimal_ip);
        Ip2location location = new Ip2location();
        logger.info(ip2.getCountry() + " " + ip2.getCity() + " " + ip2.getProvince());
//          location.setId( ip2.getId() );
//          location.setStart_ip( ip2.getStart_ip() );
//          location.setEnd_ip( ip2.getEnd_ip() );
//          location.setStartIpLong( ip2.getStartIpLong() );
//          location.setEndIpLong( ip2.getEndIpLong() );
//          location.setCountry( ip2.getCountry() );
//          location.setProvince( ip2.getProvince() );
//          location.setCity( ip2.getCity() );
//          location.setIsp( ip2.getIsp() );
        
       location.setId(ip2.getId());
       location.setIp_start(ip2.getIpStart());
       location.setIp_end(ip2.getIpEnd());
       location.setIp_start_num(ip2.getIpStartNum());
       location.setIp_end_num(ip2.getIpEndNum());
       location.setContinent(ip2.getContinent());
       location.setCountry(ip2.getCountry());
       location.setProvince(ip2.getProvince());
       location.setCity(ip2.getCity());
       location.setDistrict(ip2.getDistrict());
       location.setIsp(ip2.getIsp());
       location.setArea_code(ip2.getArea_code());
       location.setCountry_english(ip2.getCountry_english());
       location.setCountry_code(ip2.getCountry_code());
       location.setLongitude(ip2.getLongtitude());
       location.setLatitude(ip2.getLatitude());

        return location;
    }
    public static class GeoData {
        public String ip;
        public String country_iso_code;
        public String country_name_en;
        public String country_name_zh;
        public String city_name_en;
        public String city_name_zh;
        public String province_name_en;
        public String province_name_zh;
        public boolean is_in_eu;

        @Override
        public String toString() {
            return city_name_en + ", " + province_name_en + ", " + country_name_en;
        }
    }
}

