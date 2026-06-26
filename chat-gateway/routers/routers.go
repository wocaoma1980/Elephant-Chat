package routers

import (
	"context"
	"encoding/json"
	"io"
	"log"
	"net"
	"net/http"
	"os"
	"strconv"
	"strings"
	"time"

	"github.com/apache/rocketmq-client-go/v2"
	"github.com/go-proxy/db"
	"github.com/go-proxy/handler"
	"github.com/go-redis/redis/v8"
	"github.com/gorilla/mux"
)

type Router struct {
	Producer *rocketmq.Producer
}

func NewCreate() *Router {
	returnvalue := new(Router)
	p := db.InitRocketMQServer()
	returnvalue.Producer = p
	return returnvalue

}
func (router *Router) checkMultipleAPIs(apis []string) bool {
	client := http.Client{
		Timeout: 2 * time.Second, // Set a timeout for each request (5 seconds max)
	}

	for _, api := range apis {
		resp, err := client.Get(api)
		if err != nil {
			// log.Printf("Error connecting to API: %s, Error: %v\n", api, err)
			return false // If any API times out or has an error, return false
		}
		defer resp.Body.Close()
		// log.Println(api + " " + resp.Status)
		// Check if the status code is 200 OK
		if resp.StatusCode != http.StatusOK {
			// log.Printf("API: %s returned status: %d\n", api, resp.StatusCode)
			return false
		}
	}

	// If all APIs returned 200 OK and no timeouts/errors, return true
	return true
}
func (router *Router) checkStatusHandler(w http.ResponseWriter, r *http.Request) {
	w.Header().Set("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0")
	w.Header().Set("Pragma", "no-cache")
	w.Header().Set("Expires", "0")

	log.Println("call api")
	if r.Method == "OPTIONS" {

		setCors(w, r)
		return
	}
	// Comma-separated list of URLs to check, e.g.
	// CHECKSTATUS_APIS="https://chatcs.example.com/checkstatus,https://chat.example.com/checkstatus"
	apisEnv := strings.TrimSpace(os.Getenv("CHECKSTATUS_APIS"))
	var apis []string
	if apisEnv != "" {
		for _, api := range strings.Split(apisEnv, ",") {
			api = strings.TrimSpace(api)
			if api != "" {
				apis = append(apis, api)
			}
		}
	}
	status := router.checkMultipleAPIs(apis)

	// Set response header to application/json
	w.Header().Set("Content-Type", "application/json")

	// Return JSON response
	json.NewEncoder(w).Encode(map[string]bool{"status": status})

}
func (router *Router) sseHandlerOne(w http.ResponseWriter, r *http.Request) {
	log.Print("call sseone")

	// Set headers for SSE
	w.Header().Set("Content-Type", "text/event-stream")
	w.Header().Set("Cache-Control", "no-cache")
	w.Header().Set("Connection", "keep-alive")
	w.Header().Set("Access-Control-Allow-Origin", "*")

	if r.Method == "OPTION" {
		return
	}

	// redisClient := redis.NewClient(&redis.Options{

	// 	// Addr: "192.168.110.59:6379",
	// 	// Addr: "192.168.110.220:6379",
	// 	//190.92.208.103
	// 	Addr: "127.0.0.1:6379",
	// 	// Addr: "localhost:6379",
	// 	// Addr:     "172.22.0.11:6379",
	// 	// Addr:     "23.225.228.227:6379",
	// 	Password: "orcBFC9lIvDSFWS", //
	// 	DB:       8,
	// })
	// var ctx = context.Background()
	// // Subscribe to Redis Pub/Sub channel
	// pubsub := redisClient.Subscribe(ctx, "serverone_channel")
	// defer pubsub.Close()
	// flusher, ok := w.(http.Flusher)
	// if !ok {
	// 	http.Error(w, "Streaming unsupported!", http.StatusInternalServerError)
	// 	log.Println("ResponseWriter does not support flushing")
	// 	return
	// }
	// Stream messages from Redis Pub/Sub to the client
	for {
		// msg, err := pubsub.ReceiveMessage(ctx)
		// if err != nil {
		// 	http.Error(w, "Failed to receive message", http.StatusInternalServerError)
		// 	return
		// }
		// log.Print("msg print on one")
		// log.Print(msg.Payload)

		// //if server one is failed, then serverone_status is false, then change will be true
		// if msg.Payload == "false" {
		// 	msg.Payload = "true"
		// }
		// fmt.Fprintf(w, "test"+"\n\n")
		// flusher.Flush()
		_, err := w.Write([]byte("data: " + "test" + "\n\n"))
		if err != nil {
			log.Printf("Error writing to SSE stream: %v", err)
			return
		}

		// Flush the data to the client
		w.(http.Flusher).Flush()
		time.Sleep(1 * time.Second)
		// Send message to the SSE stream
		// _, err = w.Write([]byte(msg.Payload + "\n\n"))
		// if err != nil {
		// 	log.Printf("Error writing to SSE stream: %v", err)
		// 	return
		// }

		// // Flush the data to the client
		// w.(http.Flusher).Flush()
		log.Print("sent done")
	}
}

func (router *Router) sseHandlerTwo(w http.ResponseWriter, r *http.Request) {
	// Set headers for SSE
	w.Header().Set("Content-Type", "text/event-stream")
	w.Header().Set("Cache-Control", "no-cache")
	w.Header().Set("Connection", "keep-alive")
	w.Header().Set("Access-Control-Allow-Origin", "*")

	if r.Method == "OPTION" {
		return
	}
	redisdb := 8
	if v := os.Getenv("REDIS_DB"); v != "" {
		if n, err := strconv.Atoi(v); err == nil {
			redisdb = n
		}
	}
	redisClient := redis.NewClient(&redis.Options{

		// Addr: "192.168.110.59:6379",
		// Addr: "192.168.110.220:6379",
		//190.92.208.103
		// Addr: "127.0.0.1:6379",
		// Addr: "localhost:6379",
		// Addr:     "172.22.0.11:6379",
		// Addr:     "23.225.228.227:6379",
		// Password: "orcBFC9lIvDSFWS", //
		// DB:       8,
		Addr:     os.Getenv("REDIS_ADDR"),     // e.g. "localhost:6379"
		Password: os.Getenv("REDIS_PASSWORD"), // "" if no password
		DB:       redisdb,
	})
	var ctx = context.Background()
	// Subscribe to Redis Pub/Sub channel
	pubsub := redisClient.Subscribe(ctx, "servertwo_channel")
	defer pubsub.Close()

	// Stream messages from Redis Pub/Sub to the client
	for {
		msg, err := pubsub.ReceiveMessage(ctx)
		if err != nil {
			http.Error(w, "Failed to receive message", http.StatusInternalServerError)
			return
		}
		log.Print("message print")
		log.Print(msg.Payload)

		// Send message to the SSE stream
		_, err = w.Write([]byte(msg.Payload + "\n\n"))
		if err != nil {
			log.Printf("Error writing to SSE stream: %v", err)
			return
		}

		// Flush the data to the client
		w.(http.Flusher).Flush()
	}
}
func (router *Router) sseHandler(w http.ResponseWriter, r *http.Request) {
	w.Header().Set("Content-Type", "text/event-stream")
	w.Header().Set("Cache-Control", "no-cache")
	w.Header().Set("Connection", "keep-alive")
	w.Header().Set("Access-Control-Allow-Origin", "*") // Allow CORS
	log.Print("testing handler")
	// Send a heartbeat every 30 seconds
	ticker := time.NewTicker(30 * time.Second)
	defer ticker.Stop()

	for {
		select {
		case <-ticker.C:
			_, err := w.Write([]byte("data: heartbeat\n\n"))
			if err != nil {
				return // Exit if the connection is closed
			}
			if flusher, ok := w.(http.Flusher); ok {
				flusher.Flush() // Flush to send data immediately
			}
			log.Print("every 30 sec")
		}
	}
}
func (router *Router) AllRoutes() *mux.Router {

	route := mux.NewRouter()

	route.HandleFunc("/sendmessage", router.sendMessageHandler).Methods("POST")
	route.HandleFunc("/sendmessage", router.sendMessageHandler).Methods("OPTIONS")
	route.HandleFunc("/checkstatustwo", router.checkStatusHandler).Methods("GET")
	route.HandleFunc("/checkstatustwo", router.checkStatusHandler).Methods("OPTIONS")
	route.HandleFunc("/eventsseone", router.sseHandlerOne).Methods("GET")
	route.HandleFunc("/eventsseone", router.sseHandlerOne).Methods("OPTIONS")
	route.HandleFunc("/eventssetwo", router.sseHandlerTwo).Methods("GET")
	route.HandleFunc("/eventssetwo", router.sseHandlerTwo).Methods("OPTIONS")
	route.HandleFunc("/eventsse", router.sseHandler)
	route.HandleFunc("/myip", router.myip).Methods("GET")
	route.HandleFunc("/myip", router.myip).Methods("OPTIONS")
	return route
}

var sendMessageHandler handler.ChatMessageHandler

func setCors(w http.ResponseWriter, r *http.Request) {
	origin := r.Header.Get("Origin")
	allowed := strings.TrimSpace(os.Getenv("CORS_ALLOWED_ORIGINS"))
	if allowed != "" {
		allowedOrigins := map[string]struct{}{}
		for _, o := range strings.Split(allowed, ",") {
			o = strings.TrimSpace(o)
			if o != "" {
				allowedOrigins[o] = struct{}{}
			}
		}
		if _, ok := allowedOrigins[origin]; ok {
			w.Header().Set("Access-Control-Allow-Origin", origin)
		}
	} else {
		// Default behavior: reflect Origin (keeps backward compatibility).
		w.Header().Set("Access-Control-Allow-Origin", origin)
	}
	w.Header().Add("Connection", "keep-alive")
	w.Header().Add("Access-Control-Allow-Methods", "POST, OPTIONS, GET, DELETE, PUT")
	w.Header().Add("Access-Control-Allow-Headers", "content-type, token")
}
func (router *Router) sendMessageHandler(w http.ResponseWriter, r *http.Request) {

	if r.Method == "OPTIONS" {
		log.Print("in option")
		//handle preflight in here
		log.Print(r.Method)
		setCors(w, r)
		// w.Header().Set("Access-Control-Allow-Origin", "*")
		// w.Header().Add("Connection", "keep-alive")
		// w.Header().Add("Access-Control-Allow-Methods", "POST, OPTIONS, GET, DELETE, PUT")
		// w.Header().Add("Access-Control-Allow-Headers", "content-type, token")
	} else {
		setCors(w, r)
		// w.Header().Set("Access-Control-Allow-Origin", "*")
		// w.Header().Add("Connection", "keep-alive")
		// w.Header().Add("Access-Control-Allow-Methods", "POST, OPTIONS, GET, DELETE, PUT")
		// w.Header().Add("Access-Control-Allow-Headers", "content-type, token")
		log.Print(r.Method)

		tokenString := "token" + r.Header.Get("token")

		log.Print(tokenString)
		var ctx = context.Background()
		redisdb := 8
		if v := os.Getenv("REDIS_DB"); v != "" {
			if n, err := strconv.Atoi(v); err == nil {
				redisdb = n
			}
		}

		rdb := redis.NewClient(&redis.Options{
			Addr:     os.Getenv("REDIS_ADDR"),
			Password: os.Getenv("REDIS_PASSWORD"),
			DB:       redisdb,
		})

		_, err := rdb.Get(ctx, tokenString).Result()
		rq := &db.RocketMQ{}
		rq.Producer = router.Producer
		body, _ := io.ReadAll(r.Body)

		sendMessageHandler.ChatMessageFunction(router.Producer, rq, body, r)

		w.Write([]byte("success"))
		if err != nil {
			log.Print("f")
		}
		// if err != nil || tokenString == "token" {
		// 	rdb.Set(ctx, tokenString, "test123", 0*time.Second)

		// 	rq := &db.RocketMQ{}
		// 	rq.Producer = router.Producer
		// 	body, _ := io.ReadAll(r.Body)

		// 	sendMessageHandler.ChatMessageFunction(router.Producer, rq, body, r)

		// 	w.Write([]byte("success"))
		// 	// rdb.Set(ctx, tokenString, "test123", 3*time.Second)
		// } else {
		// 	log.Print("found keys")
		// 	w.WriteHeader(http.StatusBadRequest)

		// 	return
		// }

	}
	// }
}
func getClientIP(r *http.Request) string {
	if ip := r.Header.Get("X-Real-IP"); ip != "" {
		return ip
	}
	log.Print(r.Header.Get("X-Forwarded-For"))
	log.Print(r.Header.Get("X-Real-IP"))
	if ip := r.Header.Get("X-Forwarded-For"); ip != "" {
		// take the first IP in the list
		parts := strings.Split(ip, ",")
		return strings.TrimSpace(parts[0])
	}
	host, _, _ := net.SplitHostPort(r.RemoteAddr)
	return host
}
func (router *Router) myip(w http.ResponseWriter, r *http.Request) {

	if r.Method == "OPTIONS" {
		log.Print("in option")
		//handle preflight in here
		log.Print(r.Method)
		setCors(w, r)
		// w.Header().Set("Access-Control-Allow-Origin", "*")
		// w.Header().Add("Connection", "keep-alive")
		// w.Header().Add("Access-Control-Allow-Methods", "POST, OPTIONS, GET, DELETE, PUT")
		// w.Header().Add("Access-Control-Allow-Headers", "content-type, token")
	} else {
		setCors(w, r)
		ip := getClientIP(r)

		w.Header().Set("Content-Type", "application/json")
		_ = json.NewEncoder(w).Encode(map[string]string{
			"ip": ip,
		})

	}
	// w.Header().Set("Access-Control-Allow-Origin", "*")
	// w.Header().Add("Connection", "keep-alive")
	// w.Header().Add("Access-Control-Allow-Methods", "POST, OPTIONS, GET, DELETE, PUT")
	// w.Header().Add("Access-Control-Allow-Headers", "content-type, token")

	// }
}

// func (router *Router) sendMessageHandler(w http.ResponseWriter, r *http.Request) {

// 	rq := &db.RocketMQ{}
// 	rq.Producer = router.Producer
// 	body, _ := io.ReadAll(r.Body)
// 	log.Print("here arrived")
// 	sendMessageHandler.ChatMessageFunction(router.Producer, rq, body, r)
// 	// p := db.InitRocketMQServer()
// 	// p := Router
// }
