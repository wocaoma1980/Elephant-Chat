package handler

import (
	"encoding/json"
	"log"
	"net/http"

	"github.com/apache/rocketmq-client-go/v2"
	"github.com/go-socket/db"
	"github.com/go-socket/entity"
	"github.com/go-socket/logger"
	"github.com/go-socket/utility"
	"github.com/go-socket/service"
)

type ChatHandler struct {
}

func (handler ChatHandler) ChatFunction(p *rocketmq.Producer, rq *db.RocketMQ, body []byte, c *http.Request) {
	//1.get user info from request body
	// lang := c.GetHeader("lang")
	chatmessage := entity.ChatDTO{}
	// data, err := ioutil.ReadAll(c.Request.Body)
	// if err != nil {
	// 	log.Printf("ERROR: unable to read message from request : %#v", err)
	// 	return
	// }
	//write request log
	_ = json.Unmarshal(body, &chatmessage)

	var sv service.RocketService
	//if input check has error, return to client

	status := "200"
	code := "S0000"
	message := "Input check success"

	obj, err := json.Marshal(&chatmessage)
	if err != nil {
		log.Println("stupiderror")
	} else {
		// os.Stdout.Write(obj)
	}
	log.Println(obj)
	response := &entity.ResponseBody{
		ClientId:    "test",
		HttpStatus:  status,
		MessageCode: code,
		Message:     message,
		Solution:    "test",
		Error:       "test",
		Data:        obj,
		AccessToken: "test",
		Apiname:     ChatmessageAPI,
	}

	//call service to send response message
	traceID := sv.SentResponseMessageForTrace(ChatmessageAPI, p, rq, response)
	// Log the same traceId to chat log for end-to-end grep across gateway/chat-go/java.
	line, _ := json.Marshal(map[string]interface{}{
		"traceId": traceID,
		"uid":     chatmessage.Uid,
		"touid":   chatmessage.Touid,
		"receive": chatmessage.Receive,
		"type":    chatmessage.Type,
		"content": utility.ChatContentForLog(chatmessage.Content),
	})
	logger.ChatLog.Sugar().Infof("chat - %s", string(line))
}
