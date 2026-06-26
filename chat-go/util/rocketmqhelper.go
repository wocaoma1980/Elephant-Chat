package util

import (
	"github.com/apache/rocketmq-client-go/v2"
	"github.com/go-socket/db"
	"github.com/go-socket/entity"
	"github.com/go-socket/service"
)

type RocketMqHelper struct {
	Producer *rocketmq.Producer
}

func NewCreate() *RocketMqHelper {
	returnvalue := new(RocketMqHelper)
	p := db.InitRocketMQServer()
	returnvalue.Producer = p
	return returnvalue

}

var sv service.RocketService

func (util *RocketMqHelper) send(p *rocketmq.Producer, rq *db.RocketMQ, body []byte, sendmessage string) {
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
		Data:        body,
		AccessToken: "test",
		Apiname:     sendmessage,
	}

	// call service to send response message
	sv.SentResponseMessageFor(sendmessage, p, rq, response)
}
