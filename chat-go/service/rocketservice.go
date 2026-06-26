package service

import (
	"encoding/json"
	"log"

	"github.com/apache/rocketmq-client-go/v2"
	"github.com/go-socket/db"
	"github.com/go-socket/entity"
)

type RocketService struct {
}

//Send Async message to broker
// func (service RocketService) SentChatMessage(p *rocketmq.Producer, rq *db.RocketMQ, data *spec.RocketMQMessage) {
// 	//connect to Rocketmq nameserver
// 	if rq == nil || p == nil {
// 		log.Print("ERROR: rocketmq db is not connected.")
// 	}
// 	//create a message to send
// 	sendData, err := proto.Marshal(data)
// 	if err != nil {
// 		log.Printf("ERROR: fail marshal: %s", err.Error())
// 	}
// 	msg := rq.CreateTopicMessage(
// 		*data.MessageId,
// 		sendData)

// 	//send message to Rocketmq through websocket
// 	rq.SendAsyncMessage(*p, msg)
// 	//log.Printf("INFO: sucess message: [%#v]", msg)
// }

// //Send Async message to broker
//
//	func (service RocketService) SentResponseMessage(tag string, p *rocketmq.Producer, rq *db.RocketMQ, data *spec.Response) {
//		//connect to Rocketmq nameserver
//		if rq == nil || p == nil {
//			log.Print("ERROR: rocketmq db is not connected.")
//		}
//		//create a message to send
//		sendData, err := json.Marshal(&data)
//		if err != nil {
//			log.Printf("ERROR: fail marshal: %s", err.Error())
//		}
//		msg := rq.CreateTopicMessage(
//			"kline-api",
//			sendData)
//		msg.WithTag(tag)
//		//send message to Rocketmq through websocket
//		rq.SendAsyncMessage(*p, msg)
//		//log.Printf("INFO: sucess message: [%#v]", msg)
//	}
func (service RocketService) SentResponseMessageFor(tag string, p *rocketmq.Producer, rq *db.RocketMQ, data *entity.ResponseBody) {
	//connect to Rocketmq nameserver
	if rq == nil || p == nil {
		log.Print("ERROR: rocketmq db is not connected.")
	}
	log.Print(tag)
	// os.Stdout.Write(&data);
	//create a message to send
	sendData, err := json.Marshal(&data)
	if err != nil {
		log.Printf("ERROR: fail marshal: %s", err.Error())
	}
	log.Print(tag)
	// log.Println("teeee")
	// log.Println(sendData)
	// os.Stdout.Write(sendData)
	msg := rq.CreateTopicMessage(
		"chat",
		sendData)
	msg.WithTag(tag)
	//send message to Rocketmq through websocket
	rq.SendAsyncMessage(*p, msg)
	//log.Printf("INFO: sucess message: [%#v]", msg)
}

func (service RocketService) SentResponseMessageForTrace(tag string, p *rocketmq.Producer, rq *db.RocketMQ, data *entity.ResponseBody) string {
	if rq == nil || p == nil {
		log.Print("ERROR: rocketmq db is not connected.")
		return ""
	}
	sendData, err := json.Marshal(&data)
	if err != nil {
		log.Printf("ERROR: fail marshal: %s", err.Error())
		return ""
	}
	msg := rq.CreateTopicMessage("chat", sendData)
	msg.WithTag(tag)
	traceID := msg.GetProperty("traceId")
	rq.SendAsyncMessage(*p, msg)
	return traceID
}
func (service RocketService) SentResponseMessageProto(tag string, p *rocketmq.Producer, rq *db.RocketMQ, data []byte) {
	//connect to Rocketmq nameserver
	if rq == nil || p == nil {
		log.Print("ERROR: rocketmq db is not connected.")
	}
	log.Print("byte print")

	// log.Print(string(data))
	log.Print(tag)
	// os.Stdout.Write(&data);
	//create a message to send
	// sendData, err := json.Marshal(&data)
	// if err != nil {
	// 	log.Printf("ERROR: fail marshal: %s", err.Error())
	// }
	log.Print(tag)
	// log.Println("teeee")
	// log.Println(sendData)
	// os.Stdout.Write(sendData)
	msg := rq.CreateTopicMessage(
		"chat",
		data)
	msg.WithTag(tag)
	//send message to Rocketmq through websocket
	rq.SendAsyncMessage(*p, msg)
	//log.Printf("INFO: sucess message: [%#v]", msg)
}

func (service RocketService) SentResponseMessageProtoTrace(tag string, p *rocketmq.Producer, rq *db.RocketMQ, data []byte) string {
	if rq == nil || p == nil {
		log.Print("ERROR: rocketmq db is not connected.")
		return ""
	}
	msg := rq.CreateTopicMessage("chat", data)
	msg.WithTag(tag)
	traceID := msg.GetProperty("traceId")
	rq.SendAsyncMessage(*p, msg)
	return traceID
}
