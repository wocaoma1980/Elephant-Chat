package producers

import (
	"fmt"
	"log"
	"net/http"

	"github.com/go-socket/db"
)

type Producers struct {
}

func (producer Producers) ProduceMessageHandler(w http.ResponseWriter, r *http.Request) {
	//connect to Rocketmq nameserver
	var rocketmq db.RocketMQ
	p := rocketmq.Producer
	if p == nil {
		log.Print("RocketMQ DB is not connected.", p)
	}
	//create a message to send
	msg := rocketmq.CreateTopicMessage("", []byte{})
	fmt.Println("Created message :", msg)
	//retrieve or create consumer for sending

	//send message to Rocketmq through websocket
	rocketmq.SendSyncMessage(*p, msg)
	//rocketmq.SendAsyncMessage(p, msg)
	//rocketmq.SendOneWayMessage(p, msg)

	fmt.Println("sent Message ")
	fmt.Fprintf(w, msg.Topic)
}
