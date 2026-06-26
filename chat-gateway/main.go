package main

import (
	"crypto/aes"
	"encoding/hex"
	"log"
	"net/http"
	"os"

	"github.com/go-proxy/logger"
	"github.com/go-proxy/routers"
)

// init implements to start all db and env

func init() {
	//load env variables
	// LoadEnvVariables()
	//create application log file
	// utility.ApplicationLog()
}

// load env variables
// func LoadEnvVariables() {
// 	err := godotenv.Load(".env")
// 	if err != nil {
// 		log.Print("ERROR: Error loading .env file")
// 	}
// }

// main function
// func main() {
// 	var port = flag.Int("port", 8865, "Port to bind app to")

// type clientMessage struct {
// 	Timestamp int64  `json:"timestamp"`
// 	Input     string `json:"input"`
// }

func DecryptAES(key []byte, ct string) string {
	ciphertext, _ := hex.DecodeString(ct)
	c, err := aes.NewCipher(key)
	if err != nil {
		panic(err)
	}
	pt := make([]byte, len(ciphertext))
	c.Decrypt(pt, ciphertext)
	return string(pt)
}

// main function
func main() {
	
	// Initialize structured file logger
	logger.Init("chat-gateway")
	defer logger.Sync()

	router := routers.NewCreate()
	print(router)
	r := router.AllRoutes()

	log.Println("hi")
	err := http.ListenAndServe(os.Getenv("LOCAL_HOST"), r)
	if err != nil {
		log.Print("ERROR: error starting gateway http server :: ", err.Error())
		return
	}
}

// client.OnPublish(func(e centrifuge.PublishEvent, cb centrifuge.PublishCallback) {
// 	log.Printf("[user %s] publishes into channel %s: %s", client.UserID(), e.Channel, "")
// 	log.Printf("user channel test info %s %s %s", e.ClientInfo.ConnInfo, e.ClientInfo, " test")

// 	if !client.IsSubscribed(e.Channel) {
// 		cb(centrifuge.PublishReply{}, centrifuge.ErrorPermissionDenied)

// 	return
//}

// r := gin.Default()
// router := router.NewCreate()
// print(router)
// r := router.AllRoutes()
// Basic CORS
// for more ideas, see: https://developer.github.com/v3/#cross-origin-resource-sharing
// r.Use(cors.New(cors.Config{
// 	// AllowOrigins:   []string{"https://userapiserver.com"}, // Use this to allow specific origin hosts
// 	AllowOrigins: []string{"https://*", "http://*"},
// 	// AllowOriginFunc:  func(r *http.Request, origin string) bool { return true },
// 	AllowMethods: []string{"GET", "POST"},
// 	AllowHeaders: []string{"accessToken", "Accept", "Authorization", "Content-Type", "X-CSRF-Token"},
// 	//ExposHeaders:   []string{"Link"},
// 	//AllowWebSockets: false,
// 	AllowCredentials: false,
// 	MaxAge:           180, // Maximum value not ignored by any of major browsers
// }))

//for template view (for testing only remove later)
// r.LoadHTMLGlob("views/*")
//route configuration
// routers.AllRoutes(r)
// port := 8085
// err := http.ListenAndServe(os.Getenv("LOCAL_HOST"), r)
// log.Println("hi")
// err := http.ListenAndServe(os.Getenv("LOCAL_HOST"), r)
// if err != nil {
// 	log.Print("ERROR: error starting kline http server :: ", err.Error())
// 	return
// }
