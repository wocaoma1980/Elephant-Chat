package db

import (
	"context"
	"fmt"
	"log"
	"os"

	"github.com/go-redis/redis/v8"
)

type RedisDB struct {
	Client *redis.Client
}

func InitRedis() *RedisDB {
	fmt.Println("Redis db in go:", os.Getenv("REDIS_URL"))
	rdb := redis.NewClient(&redis.Options{
		Addr:     os.Getenv("REDIS_URL"),
		Password: "", // no password set
		DB:       0,  // use default DB
		PoolSize: 10,
	})
	result := rdb.Ping(context.Background())
	if result.Val() != "PONG" {
		// 连接有问题
		log.Print("ERROR: redis  is not connected.", result)
	} else {
		log.Println("INFO: redis well initialized.", result)
	}
	redis := &RedisDB{
		Client: rdb,
	}
	return redis
}
