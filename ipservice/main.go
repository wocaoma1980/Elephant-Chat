package main

import (
	"log"
	"net"
	"os"

	"github.com/gin-gonic/gin"
	"github.com/oschwald/geoip2-golang"
)

type GeoResponse struct {
	IP             string `json:"ip"`
	CountryISOCode string `json:"country_iso_code"`
	CountryNameEN  string `json:"country_name_en"`
	CountryNameZH  string `json:"country_name_zh"`
	CityNameEN     string `json:"city_name_en"`
	CityNameZH     string `json:"city_name_zh"`
	ProvinceNameEN string `json:"province_name_en"`
	ProvinceNameZH string `json:"province_name_zh"`
	IsInEU         bool   `json:"is_in_eu"`
}

type ErrorResponse struct {
	Error string `json:"error"`
}

func main() {
	// Allow overriding DB path via env; default to City DB.
	dbPath := os.Getenv("GEOIP_DB_PATH")
	if dbPath == "" {
		dbPath = "GeoLite2-City.mmdb"
	}
	db, err := geoip2.Open(dbPath)
	if err != nil {
		log.Fatalf("failed opening: %s ", err)
	}
	defer db.Close()

	r := gin.Default()

	// GET /geo?ip=1.2.3.4
	r.GET("/geo", func(c *gin.Context) {
		ipStr := c.Query("ip")
		if ipStr == "" {
			c.JSON(400, ErrorResponse{Error: "missing 'ip' query parameter"})
			return
		}

		ip := net.ParseIP(ipStr)
		if ip == nil {
			c.JSON(400, ErrorResponse{Error: "invalid IP address"})
			return
		}

		// Look up using City DB (contains country fields too).
		record, err := db.City(ip)
		if err != nil {
			c.JSON(500, ErrorResponse{Error: "geo lookup failed"})
			return
		}

		// province (first subdivision)
		provinceEN, provinceZH := "", ""
		if len(record.Subdivisions) > 0 {
			provinceEN = record.Subdivisions[0].Names["en"]
			provinceZH = record.Subdivisions[0].Names["zh-CN"]
		}

		c.JSON(200, GeoResponse{
			IP:             ipStr,
			CountryISOCode: record.Country.IsoCode,        // e.g. "US"
			CountryNameEN:  record.Country.Names["en"],    // "United States"
			CountryNameZH:  record.Country.Names["zh-CN"], // "美国"
			CityNameEN:     record.City.Names["en"],       // "Mountain View"
			CityNameZH:     record.City.Names["zh-CN"],    // "山景城"
			ProvinceNameEN: provinceEN,                    // "California"
			ProvinceNameZH: provinceZH,                    // "加利福尼亚州"
			IsInEU:         record.Country.IsInEuropeanUnion,
		})
	})

	// health probe
	r.GET("/healthz", func(c *gin.Context) { c.String(200, "ok") })

	if err := r.Run(":4545"); err != nil {
		log.Fatalf("server error: %v", err)
	}
}

func getenv(k, def string) string {
	if v := os.Getenv(k); v != "" {
		return v
	}
	return def
}
