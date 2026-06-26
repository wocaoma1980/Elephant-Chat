package handler

import (
	"encoding/json"
	"log"
	"net/http"

	"github.com/apache/rocketmq-client-go/v2"
	"github.com/go-proxy/db"
	"github.com/go-proxy/entity"
	"github.com/go-proxy/entity/gen"
	"github.com/go-proxy/service"
	"google.golang.org/protobuf/proto"
)

type JoinHandler struct {
}

func (handler ChatMessageHandler) JoinFunction(p *rocketmq.Producer, rq *db.RocketMQ, body []byte, c *http.Request) {

	var sv service.RocketService
	msgs := &entity.TwoDTO{}
	// key := os.Getenv("AES_KEY")
	// plaintext := DecryptAES([]byte(key), string(e.Data))
	_ = json.Unmarshal(body, &msgs)
	log.Print("print data start")
	log.Print(msgs)
	protodata := msgs.Proto

	msg := msgs.Json
	// log.Print("Json Data")
	// log.Print(msg)

	// log.Print("proto frontend data")
	// log.Print(protodata)
	protofrontend, _ := json.Marshal(protodata)
	protomsg := &gen.ChatDTOProto{

		Touid:   &msg.ChannelId,
		Content: &msg.Content,
		Uid:     &msg.Uid,
		Receive: &msg.Receive,
		Type:    &msg.Type,
	}
	log.Print("Proto Message Content")
	// log.Print(protomsg)
	data, _ := proto.Marshal(protomsg)

	if msg.Receive == 1 {
		status := "200"
		code := "S0000"
		message := msg.Uid
		solution := "test"
		errs := "test"
		accesstoken := "test"
		apiname := "test"
		responseproto := &gen.ResponseDataDTOProto{
			Httpstatus:  &status,
			Messagecode: &code,
			Message:     &message,
			Solution:    &solution,
			Error:       &errs,
			Data:        protofrontend,
			Accesstoken: &accesstoken,
			Apiname:     &apiname,
		}
		response, _ := proto.Marshal(responseproto)

		_ = sv.SentResponseMessageProtoTrace("frontendsocketapi", p, rq, response)

	} else {
		status := "200"
		code := "S0000"
		message := msg.ChannelId
		solution := "test"
		errs := "test"
		accesstoken := "test"
		apiname := "test"
		responseproto := &gen.ResponseDataDTOProto{
			Httpstatus:  &status,
			Messagecode: &code,
			Message:     &message,
			Solution:    &solution,
			Error:       &errs,
			Data:        protofrontend,
			Accesstoken: &accesstoken,
			Apiname:     &apiname,
		}
		response, _ := proto.Marshal(responseproto)

		_ = sv.SentResponseMessageProtoTrace("backendsocketapi", p, rq, response)

	}

	status := "200"
	code := "S0000"
	message := "Input check success"
	solution := "test"
	errs := "test"
	accesstoken := "test"
	apiname := "test"
	responseproto := &gen.ResponseDataDTOProto{
		Httpstatus:  &status,
		Messagecode: &code,
		Message:     &message,
		Solution:    &solution,
		Error:       &errs,
		Data:        data,
		Accesstoken: &accesstoken,
		Apiname:     &apiname,
	}
	response, _ := proto.Marshal(responseproto)

	if msg.Type == "message" {
		_ = sv.SentResponseMessageForTrace("chatmessageapi", p, rq, response)
	}

}
