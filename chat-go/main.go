package main

import (
	"context"
	"crypto/aes"
	"crypto/cipher"
	"encoding/hex"
	"encoding/json"
	"errors"
	"flag"
	"fmt"
	"log"
	"net/http"
	"os"
	"os/signal"
	"strconv"
	"strings"
	"syscall"
	"time"

	"github.com/centrifugal/centrifuge"
	"github.com/prometheus/client_golang/prometheus/promhttp"
	"github.com/redis/go-redis/v9"
	"go.uber.org/zap"

	"github.com/go-socket/db"
	"github.com/go-socket/entity"
	"github.com/go-socket/logger"
	"github.com/go-socket/utility"
	"github.com/go-socket/routers"
	"github.com/go-socket/service"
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

var port = flag.Int("port", 8865, "Port to bind app to")

// type clientMessage struct {
// 	Timestamp int64  `json:"timestamp"`
// 	Input     string `json:"input"`
// }

func handleLog(e centrifuge.LogEntry) {
	log.Printf("%s: %v", e.Message, e.Fields)
}

// parseChatPayloadForLog returns chat fields from Centrifuge publish data.
// Clients may send either {"json":{...ChatDTO...},"proto":[...]} (TwoDTO) or a flat ChatDTO object.
func parseChatPayloadForLog(data []byte) (entity.ChatDTO, bool) {
	var two entity.TwoDTO
	if err := json.Unmarshal(data, &two); err == nil {
		if two.Json.Uid != "" || two.Json.Content != "" || two.Json.Type != "" || two.Json.Touid != "" {
			return two.Json, true
		}
	}
	var flat entity.ChatDTO
	if err := json.Unmarshal(data, &flat); err != nil {
		return entity.ChatDTO{}, false
	}
	if flat.Uid == "" && flat.Content == "" && flat.Type == "" && flat.Touid == "" {
		return entity.ChatDTO{}, false
	}
	return flat, true
}

func logChatPublish(userID, channel string, data []byte) {
	const maxRunes = 2000
	msg, ok := parseChatPayloadForLog(data)
	if !ok {
		s := string(data)
		if r := []rune(s); len(r) > maxRunes {
			s = string(r[:maxRunes])
		}
		fallback, _ := json.Marshal(map[string]interface{}{
			"user": userID, "channel": channel, "raw": s,
		})
		logger.ChatLog.Sugar().Infof("chat - %s", string(fallback))
		return
	}
	content := utility.ChatContentForLog(msg.Content)
	if r := []rune(content); len(r) > maxRunes {
		content = string(r[:maxRunes])
	}
	line, err := json.Marshal(map[string]interface{}{
		"uid":        msg.Uid,
		"touid":      msg.Touid,
		"receive":    msg.Receive,
		"type":       msg.Type,
		"customerId": msg.Uid,
		"csid":       0,
		"rid":        "",
		"channel":    channel,
		"user":       userID,
		"content":    content,
	})
	if err != nil {
		return
	}
	logger.ChatLog.Sugar().Infof("chat - %s", string(line))
}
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
func authMiddleware(h http.Handler) http.Handler {
	return http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) {
		log.Print("connecting")
		log.Print(r.Header)
		log.Print(r.RequestURI)
		log.Print(r.Context())
		log.Print(r.URL)
		log.Print(r.UserAgent())
		ctx := r.Context()
		newCtx := centrifuge.SetCredentials(ctx, &centrifuge.Credentials{

			UserID: r.RemoteAddr,

			// UserID:   "42",
			// ExpireAt: time.Now().Unix() + 60,
			// Info:     []byte(`{"name": "Alexander"}`),
		})
		r = r.WithContext(newCtx)
		h.ServeHTTP(w, r)
		// allowedOrigins := []string{"https://www.hualong.xyz", "https://www.hl9999.xyz", "https://customerservice.hualong.xyz", "localhost:22599"}
		// origin := r.Header.Get("Origin")
		// log.Print(r.Header)

		// for _, o := range allowedOrigins {
		// 	if o == origin {
		// 		r = r.WithContext(newCtx)
		// 		h.ServeHTTP(w, r)
		// 	}

		// }

	})

}

func waitExitSignal(n *centrifuge.Node, s *http.Server) {
	sigCh := make(chan os.Signal, 1)
	done := make(chan bool, 1)
	signal.Notify(sigCh, syscall.SIGINT, syscall.SIGTERM)
	go func() {
		<-sigCh
		ctx, cancel := context.WithTimeout(context.Background(), 10*time.Second)
		defer cancel()
		_ = n.Shutdown(ctx)
		_ = s.Shutdown(ctx)
		done <- true
	}()
	<-done
}

// const exampleChannel = "chat"

// Check whether channel is allowed for subscribing. In real case permission
// check will probably be more complex than in this example.
func channelSubscribeAllowed(channel string) bool {
	return true
}

func mustGetHexEnv(key string, expectedLen int) string {
	v := strings.TrimSpace(os.Getenv(key))
	if v == "" {
		log.Fatalf("missing required env var: %s", key)
	}
	if len(v) != expectedLen {
		log.Fatalf("invalid %s length: got %d expected %d", key, len(v), expectedLen)
	}
	return v
}

var sv service.RocketService
var ctx = context.Background()

func decryptcgpt(key, iv, encryptedData string) (string, error) {
	keyBytes, err := hex.DecodeString(key)
	if err != nil {
		return "", err
	}
	ivBytes, err := hex.DecodeString(iv)
	if err != nil {
		return "", err
	}
	ciphertext, err := hex.DecodeString(encryptedData)
	if err != nil {
		return "", err
	}

	block, err := aes.NewCipher(keyBytes)
	if err != nil {
		return "", err
	}

	if len(ciphertext) < aes.BlockSize {
		return "", fmt.Errorf("ciphertext too short")
	}

	if len(ciphertext)%aes.BlockSize != 0 {
		return "", fmt.Errorf("ciphertext is not a multiple of the block size")
	}

	mode := cipher.NewCBCDecrypter(block, ivBytes)
	mode.CryptBlocks(ciphertext, ciphertext)

	// Remove padding
	paddingLen := int(ciphertext[len(ciphertext)-1])
	plaintext := ciphertext[:len(ciphertext)-paddingLen]

	return string(plaintext), nil
}

type ApiResponse struct {
	Success bool `json:"success"`
}

func checkStatusHandler(w http.ResponseWriter, r *http.Request) {
	setCors(w, r)
	// Set the response header to JSON content type
	w.Header().Set("Content-Type", "application/json")

	// Create a response object
	response := ApiResponse{
		Success: true, // The response is always true for /checkstatus
	}

	// Encode the response as JSON and send it
	json.NewEncoder(w).Encode(response)
}

func setCors(w http.ResponseWriter, r *http.Request) {
	allowedOrigins := []string{"https://customerservice.hl9999.club"}
	origin := r.Header.Get("Origin")

	for _, o := range allowedOrigins {
		if o == origin {
			w.Header().Set("Access-Control-Allow-Origin", origin)
			w.Header().Add("Connection", "keep-alive")
			w.Header().Add("Access-Control-Allow-Methods", "POST, OPTIONS, GET, DELETE, PUT")
			w.Header().Add("Access-Control-Allow-Headers", "content-type, token")
			break
		}
	}
}

// main function
func main() {
	decryptKeyHex := mustGetHexEnv("CHAT_DECRYPT_KEY_HEX", 64)
	decryptIVHex := mustGetHexEnv("CHAT_DECRYPT_IV_HEX", 32)

	redisdb := 8
	if v := os.Getenv("REDIS_DB"); v != "" {
		if n, err := strconv.Atoi(v); err == nil {
			redisdb = n
		}
	}

	rdb := redis.NewClient(&redis.Options{
		// Addr: "192.168.110.59:6379",
		// Addr: "192.168.110.220:6379",
		// Addr: "172.22.144.15:6379",
		Addr:     os.Getenv("REDIS_ADDR"),     // e.g. "localhost:6379"
		Password: os.Getenv("REDIS_PASSWORD"), // "" if no password
		DB:       redisdb,
	})
	rdb.Set(ctx, "test", "test123", 60*time.Second)

	// err := rdb.Set(ctx, "key2", "s s s", 0).Err()
	// if err != nil {
	// 	panic(err)
	// }

	// pong, err := redisclient.Ping().Result()
	// log.Println(pong, err)
	// conn, err := redis.Dial("tcp", "localhost:6379")
	// if err != nil {
	// 	log.Fatal(err)
	// }
	// defer conn.Close()
	// ctx := context.Background()

	rocket := routers.NewCreate()
	rq := &db.RocketMQ{}
	rq.Producer = rocket.Producer
	
	// Initialize custom logger
	logger.Init("chat-go")
	defer logger.Sync()

	node, _ := centrifuge.New(centrifuge.Config{
		LogLevel:       centrifuge.LogLevelInfo,
		LogHandler:     handleLog,
		HistoryMetaTTL: 24 * time.Hour,
	})

	node.OnConnecting(func(ctx context.Context, e centrifuge.ConnectEvent) (centrifuge.ConnectReply, error) {
		cred, _ := centrifuge.GetCredentials(ctx)
		// log.Print("creden ")
		// log.Print(cred.UserID)
		// log.Print(e.Name)
		// log.Print(e.Channels)
		// log.Print(e.Transport)
		// log.Print(e.Transport.Protocol())
		var s = strings.Split(cred.UserID, ":")[0]
		length := len(s)
		if length < 10 {
			s = ""

		}
		strings.Split(cred.UserID, ":")
		log.Print(string(e.Data[:]))
		// if len(e.Data) == 0 {
		// 	log.Print("Data is blank")
		// 	log.Printf("Connection denied for user %s", cred.UserID) // Log the error
		// 	return centrifuge.ConnectReply{}, errors.New("data blank:  connection denied")
		// }
		// encryptedData := string(e.Data[:])
		// key := "example key 1234" // Key length must be 16, 24, or 32 bytes

		// Decrypt the data
		// decrypted, err := decryptAES(encryptedData, key)

		joindto := entity.JoinDTO{}

		_ = json.Unmarshal(e.Data, &joindto)

		if joindto.Userid != "" {
			var topic = strings.Split(joindto.Userid, ":")[0]
			if topic == "balance" {
				log.Print("it is from balance")
				return centrifuge.ConnectReply{
					Data: []byte(`{}`),
					// Subscribe to a personal server-side channel.
					Subscriptions: map[string]centrifuge.SubscribeOptions{
						"#" + cred.UserID: {
							EnableRecovery: true,
							EmitPresence:   true,
							EmitJoinLeave:  true,
							PushJoinLeave:  true,
						},
					},
				}, nil
			}

		}

		if joindto.Data != "" {
			// encryptedData := "c473565ac0995eeff0feb3e7e5d26d788e4e0c39677fa4287ae0d8a3c26ac44326713d2711802e7788a7738a3542fba3737908440c9e429663535aaff3d7531e"
			decrypted, err := decryptcgpt(decryptKeyHex, decryptIVHex, joindto.Data)

			decrypteddata := entity.DecryptData{}

			_ = json.Unmarshal([]byte(decrypted), &decrypteddata)

			if err != nil {
				log.Fatalf("Error decrypting data: %v", err)
			}
			if decrypteddata.Username == "" {
				decrypteddata.Username = decrypteddata.Realname
			}
			joindto.Username = decrypteddata.Username
			joindto.Realname = decrypteddata.Realname

			joindto.PhoneNumber = decrypteddata.Username

			// -------------------
			// joindto.Username = decrypteddata.Username
			// joindto.Realname = decrypteddata.Realname

			// joindto.PhoneNumber = decrypteddata.Username
		}

		log.Print(joindto.IP + " " + joindto.Jointype + " " + joindto.Userid + " " + joindto.PhoneNumber)

		data, _ := json.Marshal(joindto)
		if joindto.Jointype == "client" {
			log.Print(cred.UserID, strings.Split(joindto.Userid, ":")[1])
			rdb.Set(ctx, cred.UserID, strings.Split(joindto.Userid, ":")[1], 0)
			status := "200"
			code := "S0000"
			message := "Input check success"
			response := &entity.ResponseBody{

				ClientId:    joindto.Userid,
				HttpStatus:  status,
				MessageCode: code,
				Message:     message,
				Solution:    "test",
				Error:       "test",
				Data:        data,
				AccessToken: "test",
				Apiname:     "joinapi",
			}

			// call service to send response message
			sv.SentResponseMessageFor("joinapi", rocket.Producer, rq, response)
			// log.Print("rocket complete")
			// err := rdb.Set(ctx, "chat:"+joindto.Userid, "client", 0).Err()
			// if err != nil {
			// 	panic(err)
			// }

		} else {
			// err := rdb.Set(ctx, "chat:"+joindto.Userid, "client", 0).Err()
			// if err != nil {
			// 	panic(err)
			// }
		}

		return centrifuge.ConnectReply{
			Data: []byte(`{}`),
			// Subscribe to a personal server-side channel.
			Subscriptions: map[string]centrifuge.SubscribeOptions{
				"#" + cred.UserID: {
					EnableRecovery: true,
					EmitPresence:   true,
					EmitJoinLeave:  true,
					PushJoinLeave:  true,
				},
			},
		}, nil
	})

	node.OnConnect(func(client *centrifuge.Client) {
		transport := client.Transport()
		log.Printf("[user %s] connected via %s with protocol: %s", client.UserID(), transport.Name(), transport.Protocol())

		// Event handler should not block, so start separate goroutine to
		// periodically send messages to client.
		// go func() {
		// 	for {
		// 		select {
		// 		case <-client.Context().Done():
		// 			return
		// 		case <-time.After(5 * time.Second):
		// 			err := client.Send([]byte(`{"time": "` + strconv.FormatInt(time.Now().Unix(), 10) + `"}`))
		// 			if err != nil {
		// 				if err == io.EOF {
		// 					return
		// 				}
		// 				log.Printf("error sending message: %s", err)
		// 			}
		// 		}
		// 	}
		// }()

		client.OnRefresh(func(e centrifuge.RefreshEvent, cb centrifuge.RefreshCallback) {
			log.Printf("[user %s] connection is going to expire, refreshing", client.UserID())

			cb(centrifuge.RefreshReply{
				ExpireAt: time.Now().Unix() + 60,
			}, nil)
		})

		client.OnSubscribe(func(e centrifuge.SubscribeEvent, cb centrifuge.SubscribeCallback) {
			log.Printf("[user %s] subscribes on %s", client.UserID(), e.Channel)

			if !channelSubscribeAllowed(e.Channel) {
				cb(centrifuge.SubscribeReply{}, centrifuge.ErrorPermissionDenied)
				return
			}

			cb(centrifuge.SubscribeReply{
				Options: centrifuge.SubscribeOptions{
					EnableRecovery: true,
					EmitPresence:   true,
					EmitJoinLeave:  true,
					PushJoinLeave:  true,
					Data:           []byte(`{"msg": "welcome"}`),
				},
			}, nil)
		})
		client.OnPublish(func(e centrifuge.PublishEvent, cb centrifuge.PublishCallback) {
			logChatPublish(client.UserID(), e.Channel, e.Data)

			result, err := node.Publish(
				e.Channel, e.Data,
				centrifuge.WithHistory(300, time.Minute),
				centrifuge.WithClientInfo(e.ClientInfo),
			)
			cb(centrifuge.PublishReply{Result: &result}, err)
		})
		// client.OnPublish(func(e centrifuge.PublishEvent, cb centrifuge.PublishCallback) {
		// 	log.Printf("[user %s] publishes into channel %s: %s", client.UserID(), e.Channel, "")
		// 	log.Printf("user channel test info %s %s %s", e.ClientInfo.ConnInfo, e.ClientInfo, " test")

		// 	if !client.IsSubscribed(e.Channel) {
		// 		cb(centrifuge.PublishReply{}, centrifuge.ErrorPermissionDenied)
		// 		return
		// 	}

		// 	msgs := &entity.TwoDTO{}
		// 	// key := os.Getenv("AES_KEY")
		// 	// plaintext := DecryptAES([]byte(key), string(e.Data))
		// 	_ = json.Unmarshal(e.Data, &msgs)

		// 	protodata := msgs.Proto

		// 	msg := msgs.Json
		// 	// log.Print("Json Data")
		// 	// log.Print(msg)

		// 	// log.Print("proto frontend data")
		// 	// log.Print(protodata)
		// 	protofrontend, _ := json.Marshal(protodata)
		// 	protomsg := &gen.ChatDTOProto{

		// 		Touid:   &msg.Touid,
		// 		Content: &msg.Content,
		// 		Uid:     &msg.Uid,
		// 		Receive: &msg.Receive,
		// 		Type:    &msg.Type,
		// 	}
		// 	// log.Print("Proto Message Content")
		// 	// log.Print(protomsg)
		// 	data, _ := proto.Marshal(protomsg)
		// 	// protomsg := &gen.ChatDTOProto{}
		// 	// // // msg := &entity.ChatDTOProto{}
		// 	// // // msg := entity.ChatDTO{}
		// 	// var ori = string(e.Data)
		// 	// var s = strings.Replace(ori, "[", "", -1)
		// 	// s = strings.Replace(s, "]", "", -1)
		// 	// s = strings.Replace(s, ",", " ", -1)
		// 	// log.Print(s)
		// 	// err := proto.Unmarshal([]byte(s), protomsg)

		// 	// if err != nil {
		// 	// 	log.Print(err)

		// 	// 	cb(centrifuge.PublishReply{}, centrifuge.ErrorBadRequest)
		// 	// 	return
		// 	// }
		// 	// log.Print("content test " + *protomsg.Content)
		// 	//
		// 	// result, err := node.Publish(
		// 	// 	"chat:"+msg.Uid, []byte(protofrontend),
		// 	// 	centrifuge.WithHistory(300, time.Minute),
		// 	// 	centrifuge.WithClientInfo(e.ClientInfo),
		// 	// )
		// 	// log.Print(result)
		// 	// cb(centrifuge.PublishReply{Result: &result}, err)
		// 	if msg.Receive == 1 {
		// 		var csid = strings.Split(e.Channel, ":")[1]
		// 		log.Print(csid)

		// 		val, err := rdb.Get(ctx, csid).Result()
		// 		if err != nil {
		// 			log.Print(err)
		// 		}
		// 		log.Print(val)
		// 		var allids []string = strings.Split(val, " ")
		// 		// msg.Timestamp = time.Now().Unix()
		// 		// var channel = "test"
		// 		for _, channel := range allids {
		// 			log.Print("publish into " + channel)
		// 			result, err := node.Publish(
		// 				"chat:"+channel, []byte(protofrontend),
		// 				centrifuge.WithHistory(300, time.Minute),
		// 				centrifuge.WithClientInfo(e.ClientInfo),
		// 			)
		// 			cb(centrifuge.PublishReply{Result: &result}, err)
		// 		}
		// 		// }

		// 	} else {

		// 		log.Printf("publishes into client channel %s: %s", "chat:"+msg.Touid, string(e.Data))
		// 		result, err := node.Publish(
		// 			"chat:"+msg.Touid, protofrontend,
		// 			centrifuge.WithHistory(300, time.Minute),
		// 			centrifuge.WithClientInfo(e.ClientInfo),
		// 		)
		// 		cb(centrifuge.PublishReply{Result: &result}, err)
		// 	}

		// 	status := "200"
		// 	code := "S0000"
		// 	message := "Input check success"
		// 	solution := "test"
		// 	errs := "test"
		// 	accesstoken := "test"
		// 	apiname := "test"
		// 	responseproto := &gen.ResponseDataDTOProto{
		// 		Httpstatus:  &status,
		// 		Messagecode: &code,
		// 		Message:     &message,
		// 		Solution:    &solution,
		// 		Error:       &errs,
		// 		Data:        data,
		// 		Accesstoken: &accesstoken,
		// 		Apiname:     &apiname,
		// 	}
		// 	response, _ := proto.Marshal(responseproto)
		// 	// response := &entity.ResponseBody{

		// 	// 	ClientId:    string(e.ClientInfo.ConnInfo[:]),
		// 	// 	HttpStatus:  status,
		// 	// 	MessageCode: code,
		// 	// 	Message:     message,
		// 	// 	Solution:    "test",
		// 	// 	Error:       "test",
		// 	// 	Data:        data,
		// 	// 	AccessToken: "test",
		// 	// 	Apiname:     "chatmessageapi",
		// 	// }

		// 	// call service to send response message
		// 	if msg.Type == "message" {
		// 		sv.SentResponseMessageProto("chatmessageapi", rocket.Producer, rq, response)
		// 	}

		// })

		client.OnRPC(func(e centrifuge.RPCEvent, cb centrifuge.RPCCallback) {
			log.Printf("[user %s] sent RPC, data: %s, method: %s", client.UserID(), string(e.Data), e.Method)
			switch e.Method {
			case "getCurrentYear":
				cb(centrifuge.RPCReply{Data: []byte(`{"year": "2020"}`)}, nil)
			default:
				logger.Log.Warn("unknown RPC method",
					zap.String("user", client.UserID()),
					zap.String("method", e.Method))
				cb(centrifuge.RPCReply{}, centrifuge.ErrorMethodNotFound)
			}
		})

		client.OnPresence(func(e centrifuge.PresenceEvent, cb centrifuge.PresenceCallback) {
			log.Printf("[user %s] calls presence on %s", client.UserID(), e.Channel)

			if !client.IsSubscribed(e.Channel) {
				cb(centrifuge.PresenceReply{}, centrifuge.ErrorPermissionDenied)
				return
			}
			cb(centrifuge.PresenceReply{}, nil)
		})

		client.OnUnsubscribe(func(e centrifuge.UnsubscribeEvent) {

			// leavemsg := entity.LeaveDTO{}
			// leavemsg.Customerid = strings.Split(e.Channel, ":")[1]

			// data, _ := json.Marshal(leavemsg)
			// status := "200"
			// code := "S0000"
			// message := "Input check success"
			// response := &entity.ResponseBody{

			// 	ClientId:    "test",
			// 	HttpStatus:  status,
			// 	MessageCode: code,
			// 	Message:     message,
			// 	Solution:    "test",
			// 	Error:       "test",
			// 	Data:        data,
			// 	AccessToken: "test",
			// 	Apiname:     "leaveapi",
			// }

			// sv.SentResponseMessageFor("leaveapi", rocket.Producer, rq, response)

		})

		client.OnAlive(func() {
			log.Printf("[user %s] connection is still active", client.UserID())
		})

		client.OnDisconnect(func(e centrifuge.DisconnectEvent) {
			log.Print("Disconnect event")
			leavemsg := entity.LeaveDTO{}

			// channelcosed := rdb.Get(ctx, cred.UserID)
			channelcosed, err := rdb.Get(ctx, client.UserID()).Result()
			if err != nil {
				log.Print(err)
			}
			log.Print("channelcosed " + channelcosed)

			leavemsg.Customerid = channelcosed
			data, _ := json.Marshal(leavemsg)
			log.Print("Disconnect event")
			status := "200"
			code := "S0000"
			message := "Input check success"
			response := &entity.ResponseBody{

				ClientId:    "test",
				HttpStatus:  status,
				MessageCode: code,
				Message:     message,
				Solution:    "test",
				Error:       "test",
				Data:        data,
				AccessToken: "test",
				Apiname:     "leaveapi",
			}

			sv.SentResponseMessageFor("leaveapi", rocket.Producer, rq, response)

			log.Printf("[user %s] disconnected: %s", client.UserID(), e.Reason)
		})
	})

	if err := node.Run(); err != nil {
		log.Fatal(err)
	}

	// go func() {
	// 	// Publish personal notifications for user 42 periodically.
	// 	i := 1
	// 	for {
	// 		_, err := node.Publish(
	// 			"#42",
	// 			[]byte(`{"personal": "`+strconv.Itoa(i)+`"}`),
	// 			centrifuge.WithHistory(300, time.Minute),
	// 		)
	// 		if err != nil {
	// 			log.Printf("error publishing to personal channel: %s", err)
	// 		}
	// 		i++
	// 		time.Sleep(5000 * time.Millisecond)
	// 	}
	// }()

	// go func() {
	// 	// Publish to channel periodically.
	// 	i := 1
	// 	for {
	// 		_, err := node.Publish(
	// 			"chat:index",
	// 			[]byte(`{"input": "Publish from server `+strconv.Itoa(i)+`"}`),
	// 			centrifuge.WithHistory(300, time.Minute),
	// 		)
	// 		if err != nil {
	// 			log.Printf("error publishing to channel: %s", err)
	// 		}
	// 		i++
	// 		time.Sleep(10000 * time.Millisecond)
	// 	}
	// }()
	// c := cors.New(cors.Options{
	// 	AllowedOrigins: []string{"http://localhost:22599"}, // your allowed origins here
	// 	AllowedMethods: []string{"GET", "POST", "PUT", "DELETE", "OPTIONS"},
	// 	// AllowedHeaders:   []string{"Authorization", "Content-Type"},
	// 	AllowCredentials: true,
	// 	Debug:            true,
	// })
	mux := http.DefaultServeMux

	websocketHandler := centrifuge.NewWebsocketHandler(node, centrifuge.WebsocketConfig{
		ReadBufferSize:     1024,
		UseWriteBufferPool: true,
		CheckOrigin: func(r *http.Request) bool {
			return true

		},
	})
	// corsHandler := c.Handler(websocketHandler)

	mux.Handle("/connection/websocket", authMiddleware(websocketHandler))

	mux.Handle("/metrics", promhttp.Handler())
	mux.Handle("/", http.FileServer(http.Dir("./")))

	mux.HandleFunc("/checkstatus", checkStatusHandler)

	server := &http.Server{
		Handler:      mux,
		Addr:         ":" + strconv.Itoa(*port),
		ReadTimeout:  10 * time.Second,
		WriteTimeout: 10 * time.Second,
	}

	go func() {
		if err := server.ListenAndServe(); err != nil && !errors.Is(err, http.ErrServerClosed) {
			log.Fatal(err)
		}
	}()

	waitExitSignal(node, server)
	log.Println("bye!")
}
